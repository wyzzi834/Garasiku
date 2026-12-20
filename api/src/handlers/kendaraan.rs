// =====================================================================
// handlers/kendaraan.rs - CRUD MOTOR + PENGINGAT SERVIS
//
//   GET    /kendaraan          -> daftar
//   POST   /kendaraan          -> tambah
//   GET    /kendaraan/{id}     -> detail
//   PUT    /kendaraan/{id}     -> ubah
//   DELETE /kendaraan/{id}     -> hapus
//   PATCH  /kendaraan/{id}/km  -> ubah_km
// =====================================================================

use axum::{
    extract::{Path, State},
    http::StatusCode,
    Json,
};
use sqlx::PgPool;

use crate::error::{AppError, Hasil, HasilBaru};
use crate::models::{
    DetailKendaraan, Kendaraan, KendaraanInput, KendaraanRingkas, Pengingat, Pesan, RingkasanBiaya,
    ServisDetail, ServisTerakhir, UpdateKm,
};

/// Cek isian form motor sebelum disimpan.
fn validasi(input: &KendaraanInput) -> Result<(), AppError> {
    if input.nama.trim().is_empty() {
        return Err(AppError::Validasi("Nama motor tidak boleh kosong".into()));
    }
    if input.plat_nomor.trim().is_empty() {
        return Err(AppError::Validasi("Plat nomor tidak boleh kosong".into()));
    }
    if input.tahun < 1950 || input.tahun > 2100 {
        return Err(AppError::Validasi("Tahun motor tidak valid".into()));
    }
    if input.km_sekarang < 0 {
        return Err(AppError::Validasi("Km tidak boleh negatif".into()));
    }
    Ok(())
}

/// Ambil satu motor berdasarkan id. Kalau tidak ada -> error 404.
async fn cari(pool: &PgPool, id: i64) -> Result<Kendaraan, AppError> {
    sqlx::query_as::<_, Kendaraan>(
        "SELECT id, nama, plat_nomor, tahun, km_sekarang FROM kendaraan WHERE id = $1",
    )
    .bind(id)
    .fetch_optional(pool)
    .await?
    .ok_or(AppError::TidakDitemukan(format!("Motor dengan id {id} tidak ditemukan")))
}

/// Jumlah servis dan total biaya servis satu motor.
async fn ringkasan_biaya(pool: &PgPool, kendaraan_id: i64) -> Result<RingkasanBiaya, AppError> {
    // SUM(bigint) di PostgreSQL menghasilkan numeric, jadi di-cast ke bigint (i64).
    let ringkasan = sqlx::query_as::<_, RingkasanBiaya>(
        "SELECT COUNT(*) AS jumlah_servis, COALESCE(SUM(biaya), 0)::bigint AS total_biaya
         FROM servis WHERE kendaraan_id = $1",
    )
    .bind(kendaraan_id)
    .fetch_one(pool)
    .await?;
    Ok(ringkasan)
}

/// [PENGINGAT SERVIS] - fitur utama Garasiku.
///
/// Langkah:
/// 1. Query: untuk setiap jenis servis yang pernah dilakukan motor ini,
///    ambil km servis TERAKHIR (MAX) dan interval km-nya.
/// 2. Hitung di Rust:
///      jatuh_tempo_km = km_terakhir + interval_km
///      sisa_km        = jatuh_tempo_km - km_sekarang
/// 3. Tentukan status: sisa < 0 -> "lewat", sisa <= 500 -> "segera", selain itu "aman".
///
/// Contoh: ganti oli terakhir 10.450 km, interval 2.000 -> jatuh tempo 12.450.
///         Motor sekarang 12.600 km -> sisa -150 -> "lewat".
pub async fn hitung_pengingat(
    pool: &PgPool,
    kendaraan_id: i64,
    km_sekarang: i32,
) -> Result<Vec<Pengingat>, AppError> {
    let daftar_terakhir = sqlx::query_as::<_, ServisTerakhir>(
        "SELECT j.id AS jenis_id, j.nama AS jenis, j.interval_km, MAX(s.km) AS km_terakhir
         FROM servis s
         JOIN jenis_servis j ON j.id = s.jenis_id
         WHERE s.kendaraan_id = $1
         GROUP BY j.id, j.nama, j.interval_km",
    )
    .bind(kendaraan_id)
    .fetch_all(pool)
    .await?;

    let mut pengingat: Vec<Pengingat> = daftar_terakhir
        .into_iter()
        .map(|terakhir| {
            let jatuh_tempo_km = terakhir.km_terakhir + terakhir.interval_km;
            let sisa_km = jatuh_tempo_km - km_sekarang;
            let status = if sisa_km < 0 {
                "lewat"
            } else if sisa_km <= 500 {
                "segera"
            } else {
                "aman"
            };
            Pengingat {
                jenis_id: terakhir.jenis_id,
                jenis: terakhir.jenis,
                km_terakhir: terakhir.km_terakhir,
                interval_km: terakhir.interval_km,
                jatuh_tempo_km,
                sisa_km,
                status: status.to_string(),
            }
        })
        .collect();

    // Paling mendesak (sisa km paling kecil) ditaruh paling atas
    pengingat.sort_by_key(|p| p.sisa_km);
    Ok(pengingat)
}

/// [DAFTAR MOTOR] GET /kendaraan
/// Setiap motor dilengkapi total biaya dan pengingat paling mendesak.
pub async fn daftar(State(pool): State<PgPool>) -> Hasil<Vec<KendaraanRingkas>> {
    let semua = sqlx::query_as::<_, Kendaraan>(
        "SELECT id, nama, plat_nomor, tahun, km_sekarang FROM kendaraan ORDER BY nama",
    )
    .fetch_all(&pool)
    .await?;

    let mut hasil = Vec::new();
    for kendaraan in semua {
        let biaya = ringkasan_biaya(&pool, kendaraan.id).await?;
        let pengingat = hitung_pengingat(&pool, kendaraan.id, kendaraan.km_sekarang).await?;
        hasil.push(KendaraanRingkas {
            jumlah_servis: biaya.jumlah_servis,
            total_biaya: biaya.total_biaya,
            // ambil yang pertama = paling mendesak (sudah diurutkan)
            pengingat_terdekat: pengingat.into_iter().next(),
            kendaraan,
        });
    }
    Ok(Json(hasil))
}

/// [DETAIL MOTOR] GET /kendaraan/{id}
/// Data motor + total biaya + semua pengingat + riwayat servis (JOIN 3 tabel).
pub async fn detail(State(pool): State<PgPool>, Path(id): Path<i64>) -> Hasil<DetailKendaraan> {
    let kendaraan = cari(&pool, id).await?;
    let biaya = ringkasan_biaya(&pool, id).await?;
    let pengingat = hitung_pengingat(&pool, id, kendaraan.km_sekarang).await?;

    let riwayat = sqlx::query_as::<_, ServisDetail>(
        "SELECT s.id, s.kendaraan_id, s.jenis_id, s.bengkel_id, s.tanggal, s.km, s.biaya, s.catatan,
                j.nama AS jenis, b.nama AS bengkel
         FROM servis s
         JOIN jenis_servis j ON j.id = s.jenis_id
         LEFT JOIN bengkel b ON b.id = s.bengkel_id
         WHERE s.kendaraan_id = $1
         ORDER BY s.tanggal DESC, s.id DESC",
    )
    .bind(id)
    .fetch_all(&pool)
    .await?;

    Ok(Json(DetailKendaraan {
        kendaraan,
        jumlah_servis: biaya.jumlah_servis,
        total_biaya: biaya.total_biaya,
        pengingat,
        riwayat,
    }))
}

/// [TAMBAH MOTOR] POST /kendaraan
pub async fn tambah(State(pool): State<PgPool>, Json(input): Json<KendaraanInput>) -> HasilBaru<Kendaraan> {
    validasi(&input)?;
    let baru = sqlx::query_as::<_, Kendaraan>(
        "INSERT INTO kendaraan (nama, plat_nomor, tahun, km_sekarang)
         VALUES ($1, $2, $3, $4)
         RETURNING id, nama, plat_nomor, tahun, km_sekarang",
    )
    .bind(input.nama.trim())
    .bind(input.plat_nomor.trim().to_uppercase())
    .bind(input.tahun)
    .bind(input.km_sekarang)
    .fetch_one(&pool)
    .await?;
    Ok((StatusCode::CREATED, Json(baru)))
}

/// [UBAH MOTOR] PUT /kendaraan/{id}
pub async fn ubah(
    State(pool): State<PgPool>,
    Path(id): Path<i64>,
    Json(input): Json<KendaraanInput>,
) -> Hasil<Kendaraan> {
    validasi(&input)?;
    sqlx::query_as::<_, Kendaraan>(
        "UPDATE kendaraan SET nama = $1, plat_nomor = $2, tahun = $3, km_sekarang = $4
         WHERE id = $5
         RETURNING id, nama, plat_nomor, tahun, km_sekarang",
    )
    .bind(input.nama.trim())
    .bind(input.plat_nomor.trim().to_uppercase())
    .bind(input.tahun)
    .bind(input.km_sekarang)
    .bind(id)
    .fetch_optional(&pool)
    .await?
    .map(Json)
    .ok_or(AppError::TidakDitemukan(format!("Motor dengan id {id} tidak ditemukan")))
}

/// [UBAH KM] PATCH /kendaraan/{id}/km
/// PATCH = mengubah sebagian data saja (hanya km), beda dengan PUT yang mengganti semua.
pub async fn ubah_km(
    State(pool): State<PgPool>,
    Path(id): Path<i64>,
    Json(input): Json<UpdateKm>,
) -> Hasil<Kendaraan> {
    if input.km_sekarang < 0 {
        return Err(AppError::Validasi("Km tidak boleh negatif".into()));
    }
    sqlx::query_as::<_, Kendaraan>(
        "UPDATE kendaraan SET km_sekarang = $1 WHERE id = $2
         RETURNING id, nama, plat_nomor, tahun, km_sekarang",
    )
    .bind(input.km_sekarang)
    .bind(id)
    .fetch_optional(&pool)
    .await?
    .map(Json)
    .ok_or(AppError::TidakDitemukan(format!("Motor dengan id {id} tidak ditemukan")))
}

/// [HAPUS MOTOR] DELETE /kendaraan/{id}
/// Semua catatan servis motor ini ikut terhapus (ON DELETE CASCADE di database).
pub async fn hapus(State(pool): State<PgPool>, Path(id): Path<i64>) -> Hasil<Pesan> {
    let hasil = sqlx::query("DELETE FROM kendaraan WHERE id = $1")
        .bind(id)
        .execute(&pool)
        .await?;
    if hasil.rows_affected() == 0 {
        return Err(AppError::TidakDitemukan(format!("Motor dengan id {id} tidak ditemukan")));
    }
    Ok(Json(Pesan { pesan: "Motor dan riwayat servisnya dihapus".into() }))
}

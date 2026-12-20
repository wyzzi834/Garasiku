// =====================================================================
// handlers/servis.rs - CRUD CATATAN SERVIS
//
//   POST   /servis       -> tambah
//   PUT    /servis/{id}  -> ubah
//   DELETE /servis/{id}  -> hapus
//
// Daftar riwayat servis diambil lewat GET /kendaraan/{id} (lihat kendaraan.rs).
// =====================================================================

use axum::{
    extract::{Path, State},
    http::StatusCode,
    Json,
};
use sqlx::PgPool;

use crate::error::{AppError, Hasil, HasilBaru};
use crate::models::{Pesan, ServisDetail, ServisInput};

fn validasi(input: &ServisInput) -> Result<(), AppError> {
    if input.km < 0 {
        return Err(AppError::Validasi("Km tidak boleh negatif".into()));
    }
    if input.biaya < 0 {
        return Err(AppError::Validasi("Biaya tidak boleh negatif".into()));
    }
    Ok(())
}

/// Ambil satu catatan servis lengkap dengan nama jenis & bengkel (JOIN).
async fn cari_detail(pool: &PgPool, id: i64) -> Result<ServisDetail, AppError> {
    sqlx::query_as::<_, ServisDetail>(
        "SELECT s.id, s.kendaraan_id, s.jenis_id, s.bengkel_id, s.tanggal, s.km, s.biaya, s.catatan,
                j.nama AS jenis, b.nama AS bengkel
         FROM servis s
         JOIN jenis_servis j ON j.id = s.jenis_id
         LEFT JOIN bengkel b ON b.id = s.bengkel_id
         WHERE s.id = $1",
    )
    .bind(id)
    .fetch_optional(pool)
    .await?
    .ok_or(AppError::TidakDitemukan(format!("Servis dengan id {id} tidak ditemukan")))
}

/// [TAMBAH SERVIS] POST /servis
///
/// Memakai TRANSAKSI: dua perintah SQL dijalankan sebagai satu paket.
///   1. INSERT catatan servis
///   2. UPDATE km motor kalau km servis lebih besar dari km motor sekarang
/// Kalau salah satu gagal, keduanya dibatalkan (data tidak setengah tersimpan).
pub async fn tambah(State(pool): State<PgPool>, Json(input): Json<ServisInput>) -> HasilBaru<ServisDetail> {
    validasi(&input)?;

    let mut tx = pool.begin().await?;

    let (id_baru,): (i64,) = sqlx::query_as(
        "INSERT INTO servis (kendaraan_id, jenis_id, bengkel_id, tanggal, km, biaya, catatan)
         VALUES ($1, $2, $3, $4, $5, $6, $7)
         RETURNING id",
    )
    .bind(input.kendaraan_id)
    .bind(input.jenis_id)
    .bind(input.bengkel_id)
    .bind(input.tanggal)
    .bind(input.km)
    .bind(input.biaya)
    .bind(input.catatan.trim())
    .fetch_one(&mut *tx)
    .await?;

    // GREATEST = ambil yang lebih besar, supaya km motor tidak pernah mundur
    sqlx::query("UPDATE kendaraan SET km_sekarang = GREATEST(km_sekarang, $1) WHERE id = $2")
        .bind(input.km)
        .bind(input.kendaraan_id)
        .execute(&mut *tx)
        .await?;

    tx.commit().await?;

    let baru = cari_detail(&pool, id_baru).await?;
    Ok((StatusCode::CREATED, Json(baru)))
}

/// [UBAH SERVIS] PUT /servis/{id}
pub async fn ubah(
    State(pool): State<PgPool>,
    Path(id): Path<i64>,
    Json(input): Json<ServisInput>,
) -> Hasil<ServisDetail> {
    validasi(&input)?;

    let mut tx = pool.begin().await?;

    let hasil = sqlx::query(
        "UPDATE servis
         SET kendaraan_id = $1, jenis_id = $2, bengkel_id = $3, tanggal = $4,
             km = $5, biaya = $6, catatan = $7
         WHERE id = $8",
    )
    .bind(input.kendaraan_id)
    .bind(input.jenis_id)
    .bind(input.bengkel_id)
    .bind(input.tanggal)
    .bind(input.km)
    .bind(input.biaya)
    .bind(input.catatan.trim())
    .bind(id)
    .execute(&mut *tx)
    .await?;

    if hasil.rows_affected() == 0 {
        // tx otomatis dibatalkan (rollback) saat keluar dari fungsi tanpa commit
        return Err(AppError::TidakDitemukan(format!("Servis dengan id {id} tidak ditemukan")));
    }

    sqlx::query("UPDATE kendaraan SET km_sekarang = GREATEST(km_sekarang, $1) WHERE id = $2")
        .bind(input.km)
        .bind(input.kendaraan_id)
        .execute(&mut *tx)
        .await?;

    tx.commit().await?;

    Ok(Json(cari_detail(&pool, id).await?))
}

/// [HAPUS SERVIS] DELETE /servis/{id}
pub async fn hapus(State(pool): State<PgPool>, Path(id): Path<i64>) -> Hasil<Pesan> {
    let hasil = sqlx::query("DELETE FROM servis WHERE id = $1")
        .bind(id)
        .execute(&pool)
        .await?;
    if hasil.rows_affected() == 0 {
        return Err(AppError::TidakDitemukan(format!("Servis dengan id {id} tidak ditemukan")));
    }
    Ok(Json(Pesan { pesan: "Catatan servis dihapus".into() }))
}

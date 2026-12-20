// =====================================================================
// handlers/jenis_servis.rs - CRUD JENIS SERVIS
//
//   GET    /jenis-servis       -> daftar
//   POST   /jenis-servis       -> tambah
//   PUT    /jenis-servis/{id}  -> ubah
//   DELETE /jenis-servis/{id}  -> hapus
// =====================================================================

use axum::{
    extract::{Path, State},
    http::StatusCode,
    Json,
};
use sqlx::PgPool;

use crate::error::{AppError, Hasil, HasilBaru};
use crate::models::{JenisServis, JenisServisInput, Pesan};

fn validasi(input: &JenisServisInput) -> Result<(), AppError> {
    if input.nama.trim().is_empty() {
        return Err(AppError::Validasi("Nama jenis servis tidak boleh kosong".into()));
    }
    if input.interval_km <= 0 {
        return Err(AppError::Validasi("Interval km harus lebih dari 0".into()));
    }
    Ok(())
}

/// [DAFTAR JENIS SERVIS] GET /jenis-servis
pub async fn daftar(State(pool): State<PgPool>) -> Hasil<Vec<JenisServis>> {
    let semua = sqlx::query_as::<_, JenisServis>(
        "SELECT id, nama, interval_km FROM jenis_servis ORDER BY nama",
    )
    .fetch_all(&pool)
    .await?;
    Ok(Json(semua))
}

/// [TAMBAH JENIS SERVIS] POST /jenis-servis
pub async fn tambah(
    State(pool): State<PgPool>,
    Json(input): Json<JenisServisInput>,
) -> HasilBaru<JenisServis> {
    validasi(&input)?;
    let baru = sqlx::query_as::<_, JenisServis>(
        "INSERT INTO jenis_servis (nama, interval_km) VALUES ($1, $2)
         RETURNING id, nama, interval_km",
    )
    .bind(input.nama.trim())
    .bind(input.interval_km)
    .fetch_one(&pool)
    .await?;
    Ok((StatusCode::CREATED, Json(baru)))
}

/// [UBAH JENIS SERVIS] PUT /jenis-servis/{id}
pub async fn ubah(
    State(pool): State<PgPool>,
    Path(id): Path<i64>,
    Json(input): Json<JenisServisInput>,
) -> Hasil<JenisServis> {
    validasi(&input)?;
    sqlx::query_as::<_, JenisServis>(
        "UPDATE jenis_servis SET nama = $1, interval_km = $2 WHERE id = $3
         RETURNING id, nama, interval_km",
    )
    .bind(input.nama.trim())
    .bind(input.interval_km)
    .bind(id)
    .fetch_optional(&pool)
    .await?
    .map(Json)
    .ok_or(AppError::TidakDitemukan(format!("Jenis servis dengan id {id} tidak ditemukan")))
}

/// [HAPUS JENIS SERVIS] DELETE /jenis-servis/{id}
/// Ditolak (409) kalau masih dipakai catatan servis (ON DELETE RESTRICT).
pub async fn hapus(State(pool): State<PgPool>, Path(id): Path<i64>) -> Hasil<Pesan> {
    let hasil = sqlx::query("DELETE FROM jenis_servis WHERE id = $1")
        .bind(id)
        .execute(&pool)
        .await?;
    if hasil.rows_affected() == 0 {
        return Err(AppError::TidakDitemukan(format!("Jenis servis dengan id {id} tidak ditemukan")));
    }
    Ok(Json(Pesan { pesan: "Jenis servis dihapus".into() }))
}

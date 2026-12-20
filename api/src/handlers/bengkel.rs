// =====================================================================
// handlers/bengkel.rs - CRUD BENGKEL
//
//   GET    /bengkel       -> daftar
//   POST   /bengkel       -> tambah
//   PUT    /bengkel/{id}  -> ubah
//   DELETE /bengkel/{id}  -> hapus
// =====================================================================

use axum::{
    extract::{Path, State},
    http::StatusCode,
    Json,
};
use sqlx::PgPool;

use crate::error::{AppError, Hasil, HasilBaru};
use crate::models::{Bengkel, BengkelInput, Pesan};

fn validasi(input: &BengkelInput) -> Result<(), AppError> {
    if input.nama.trim().is_empty() {
        return Err(AppError::Validasi("Nama bengkel tidak boleh kosong".into()));
    }
    Ok(())
}

/// [DAFTAR BENGKEL] GET /bengkel
pub async fn daftar(State(pool): State<PgPool>) -> Hasil<Vec<Bengkel>> {
    let semua = sqlx::query_as::<_, Bengkel>(
        "SELECT id, nama, alamat, no_hp FROM bengkel ORDER BY nama",
    )
    .fetch_all(&pool)
    .await?;
    Ok(Json(semua))
}

/// [TAMBAH BENGKEL] POST /bengkel
pub async fn tambah(State(pool): State<PgPool>, Json(input): Json<BengkelInput>) -> HasilBaru<Bengkel> {
    validasi(&input)?;
    let baru = sqlx::query_as::<_, Bengkel>(
        "INSERT INTO bengkel (nama, alamat, no_hp) VALUES ($1, $2, $3)
         RETURNING id, nama, alamat, no_hp",
    )
    .bind(input.nama.trim())
    .bind(input.alamat.trim())
    .bind(input.no_hp.trim())
    .fetch_one(&pool)
    .await?;
    Ok((StatusCode::CREATED, Json(baru)))
}

/// [UBAH BENGKEL] PUT /bengkel/{id}
pub async fn ubah(
    State(pool): State<PgPool>,
    Path(id): Path<i64>,
    Json(input): Json<BengkelInput>,
) -> Hasil<Bengkel> {
    validasi(&input)?;
    sqlx::query_as::<_, Bengkel>(
        "UPDATE bengkel SET nama = $1, alamat = $2, no_hp = $3 WHERE id = $4
         RETURNING id, nama, alamat, no_hp",
    )
    .bind(input.nama.trim())
    .bind(input.alamat.trim())
    .bind(input.no_hp.trim())
    .bind(id)
    .fetch_optional(&pool)
    .await?
    .map(Json)
    .ok_or(AppError::TidakDitemukan(format!("Bengkel dengan id {id} tidak ditemukan")))
}

/// [HAPUS BENGKEL] DELETE /bengkel/{id}
/// Catatan servis di bengkel ini tetap ada, kolom bengkelnya jadi kosong (ON DELETE SET NULL).
pub async fn hapus(State(pool): State<PgPool>, Path(id): Path<i64>) -> Hasil<Pesan> {
    let hasil = sqlx::query("DELETE FROM bengkel WHERE id = $1")
        .bind(id)
        .execute(&pool)
        .await?;
    if hasil.rows_affected() == 0 {
        return Err(AppError::TidakDitemukan(format!("Bengkel dengan id {id} tidak ditemukan")));
    }
    Ok(Json(Pesan { pesan: "Bengkel dihapus".into() }))
}

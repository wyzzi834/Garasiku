// =====================================================================
// error.rs - PENANGANAN ERROR
// Semua error diubah menjadi balasan JSON: {"pesan": "..."} + kode status HTTP.
// =====================================================================

use axum::{
    http::StatusCode,
    response::{IntoResponse, Response},
    Json,
};
use serde_json::json;

/// Jenis-jenis error di API ini.
pub enum AppError {
    /// 404: data dengan id tersebut tidak ada
    TidakDitemukan(String),
    /// 400: isian dari aplikasi tidak valid (misal nama kosong)
    Validasi(String),
    /// error dari database (koneksi putus, data kembar, dll.)
    Database(sqlx::Error),
}

/// Balasan handler yang berhasil: 200 OK + data JSON.
pub type Hasil<T> = Result<Json<T>, AppError>;

/// Balasan handler yang membuat data baru: 201 Created + data JSON.
pub type HasilBaru<T> = Result<(StatusCode, Json<T>), AppError>;

/// Supaya tanda `?` bisa langsung mengubah error sqlx menjadi AppError.
impl From<sqlx::Error> for AppError {
    fn from(error: sqlx::Error) -> Self {
        AppError::Database(error)
    }
}

/// [ERROR -> JSON]
/// Mengubah AppError menjadi response HTTP yang dikirim ke Android.
impl IntoResponse for AppError {
    fn into_response(self) -> Response {
        let (status, pesan) = match self {
            AppError::TidakDitemukan(pesan) => (StatusCode::NOT_FOUND, pesan),
            AppError::Validasi(pesan) => (StatusCode::BAD_REQUEST, pesan),
            AppError::Database(error) => {
                // Kode error PostgreSQL: 23505 = data kembar, 23503 = foreign key, 23514 = check
                let kode = match &error {
                    sqlx::Error::Database(db) => db.code().map(|k| k.to_string()),
                    _ => None,
                };
                match kode.as_deref() {
                    Some("23505") => (StatusCode::CONFLICT, "Data sudah ada, tidak boleh kembar".to_string()),
                    Some("23503") => (
                        StatusCode::CONFLICT,
                        "Data masih dipakai, atau data terkait tidak ditemukan".to_string(),
                    ),
                    Some("23514") => (StatusCode::BAD_REQUEST, "Nilai tidak boleh negatif".to_string()),
                    _ => {
                        eprintln!("Error database: {error}");
                        (StatusCode::INTERNAL_SERVER_ERROR, "Terjadi kesalahan di server".to_string())
                    }
                }
            }
        };
        (status, Json(json!({ "pesan": pesan }))).into_response()
    }
}

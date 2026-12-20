// =====================================================================
// db.rs - KONEKSI KE DATABASE SUPABASE
// =====================================================================

use sqlx::postgres::{PgPool, PgPoolOptions};

/// [KONEKSI DATABASE]
/// Membuka "pool" koneksi ke Supabase (PostgreSQL).
/// Pool = kumpulan koneksi yang dipakai bergantian, supaya tidak membuka
/// koneksi baru setiap ada request (lebih cepat).
pub async fn sambung() -> PgPool {
    // Alamat database dibaca dari file .env, BUKAN ditulis di kode,
    // supaya password tidak ikut ter-upload ke GitHub.
    let url = std::env::var("DATABASE_URL")
        .expect("DATABASE_URL belum diisi. Salin .env.example menjadi .env lalu isi.");

    PgPoolOptions::new()
        .max_connections(5)
        .connect(&url)
        .await
        .expect("Gagal terhubung ke Supabase. Cek DATABASE_URL dan koneksi internet.")
}

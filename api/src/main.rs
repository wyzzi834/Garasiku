// =====================================================================
// main.rs - TITIK AWAL API GARASIKU
//
// Tugas file ini:
// 1. Membaca .env dan menyambung ke database Supabase
// 2. Mendaftarkan semua ROUTE (alamat endpoint -> fungsi handler)
// 3. Menjalankan server di port 3000
//
// Jalankan dengan:  cargo run
// =====================================================================

mod db;
mod error;
mod handlers;
mod models;

use axum::{
    extract::Request,
    middleware::{self, Next},
    response::Response,
    routing::{get, patch, post, put},
    Router,
};

use handlers::{bengkel, jenis_servis, kendaraan, servis, statistik};

#[tokio::main]
async fn main() {
    // Baca file .env (berisi DATABASE_URL)
    dotenvy::dotenv().ok();

    // Sambung ke Supabase
    let pool = db::sambung().await;
    println!("Terhubung ke database Supabase");

    // [DAFTAR ROUTE] alamat + method HTTP -> fungsi yang dijalankan
    let app = Router::new()
        .route("/", get(|| async { "Garasiku API jalan" }))
        // Kendaraan (motor)
        .route("/kendaraan", get(kendaraan::daftar).post(kendaraan::tambah))
        .route(
            "/kendaraan/{id}",
            get(kendaraan::detail).put(kendaraan::ubah).delete(kendaraan::hapus),
        )
        .route("/kendaraan/{id}/km", patch(kendaraan::ubah_km))
        // Jenis servis
        .route("/jenis-servis", get(jenis_servis::daftar).post(jenis_servis::tambah))
        .route("/jenis-servis/{id}", put(jenis_servis::ubah).delete(jenis_servis::hapus))
        // Bengkel
        .route("/bengkel", get(bengkel::daftar).post(bengkel::tambah))
        .route("/bengkel/{id}", put(bengkel::ubah).delete(bengkel::hapus))
        // Servis
        .route("/servis", post(servis::tambah))
        .route("/servis/{id}", put(servis::ubah).delete(servis::hapus))
        // Statistik
        .route("/statistik", get(statistik::ringkasan))
        // Catat setiap request ke terminal (berguna saat demo)
        .layer(middleware::from_fn(catat_request))
        // Bagikan pool database ke semua handler (diambil lewat State(pool))
        .with_state(pool);

    // 0.0.0.0 = bisa diakses dari emulator (10.0.2.2) maupun HP di Wi-Fi yang sama
    let listener = tokio::net::TcpListener::bind("0.0.0.0:3000")
        .await
        .expect("Port 3000 sedang dipakai program lain");
    println!("Garasiku API jalan di http://localhost:3000");

    axum::serve(listener, app).await.expect("Server berhenti karena error");
}

/// [LOG REQUEST]
/// Middleware: dijalankan untuk SETIAP request, mencetak misalnya
///   POST /servis -> 201
pub async fn catat_request(request: Request, next: Next) -> Response {
    let metode = request.method().clone();
    let alamat = request.uri().clone();
    let response = next.run(request).await;
    println!("{metode} {alamat} -> {}", response.status().as_u16());
    response
}

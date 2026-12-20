// =====================================================================
// models.rs - BENTUK DATA (CETAKAN)
//
// #[derive(Serialize)]   -> struct bisa diubah menjadi JSON (dikirim ke Android)
// #[derive(Deserialize)] -> JSON dari Android bisa diubah menjadi struct
// #[derive(FromRow)]     -> satu baris hasil query SQL bisa diubah menjadi struct
//
// Nama field memakai snake_case (plat_nomor), sama dengan nama kolom di database
// dan nama field di JSON.
// =====================================================================

use chrono::NaiveDate;
use serde::{Deserialize, Serialize};
use sqlx::FromRow;

// ---------------------------------------------------------------------
// KENDARAAN
// ---------------------------------------------------------------------

/// Satu baris tabel `kendaraan`.
#[derive(Serialize, FromRow)]
pub struct Kendaraan {
    pub id: i64,
    pub nama: String,
    pub plat_nomor: String,
    pub tahun: i32,
    pub km_sekarang: i32,
}

/// Isian form tambah / ubah motor dari Android.
#[derive(Deserialize)]
pub struct KendaraanInput {
    pub nama: String,
    pub plat_nomor: String,
    pub tahun: i32,
    pub km_sekarang: i32,
}

/// Isian untuk memperbarui km motor saja (PATCH /kendaraan/{id}/km).
#[derive(Deserialize)]
pub struct UpdateKm {
    pub km_sekarang: i32,
}

/// Data untuk kartu motor di beranda: data motor + ringkasan biaya + pengingat paling mendesak.
#[derive(Serialize)]
pub struct KendaraanRingkas {
    /// flatten: isi Kendaraan (id, nama, ...) ditaruh langsung di level JSON yang sama
    #[serde(flatten)]
    pub kendaraan: Kendaraan,
    pub jumlah_servis: i64,
    pub total_biaya: i64,
    pub pengingat_terdekat: Option<Pengingat>,
}

/// Data lengkap halaman detail motor.
#[derive(Serialize)]
pub struct DetailKendaraan {
    pub kendaraan: Kendaraan,
    pub jumlah_servis: i64,
    pub total_biaya: i64,
    pub pengingat: Vec<Pengingat>,
    pub riwayat: Vec<ServisDetail>,
}

/// Hasil query COUNT + SUM biaya servis satu motor.
#[derive(FromRow)]
pub struct RingkasanBiaya {
    pub jumlah_servis: i64,
    pub total_biaya: i64,
}

// ---------------------------------------------------------------------
// PENGINGAT SERVIS
// ---------------------------------------------------------------------

/// Hasil query: km servis terakhir untuk setiap jenis servis pada satu motor.
#[derive(FromRow)]
pub struct ServisTerakhir {
    pub jenis_id: i64,
    pub jenis: String,
    pub interval_km: i32,
    pub km_terakhir: i32,
}

/// Hasil perhitungan pengingat (dihitung di Rust, lihat handlers/kendaraan.rs).
#[derive(Serialize)]
pub struct Pengingat {
    pub jenis_id: i64,
    pub jenis: String,
    pub km_terakhir: i32,
    pub interval_km: i32,
    /// km_terakhir + interval_km
    pub jatuh_tempo_km: i32,
    /// jatuh_tempo_km - km_sekarang (negatif = sudah lewat)
    pub sisa_km: i32,
    /// "lewat", "segera", atau "aman"
    pub status: String,
}

// ---------------------------------------------------------------------
// JENIS SERVIS
// ---------------------------------------------------------------------

#[derive(Serialize, FromRow)]
pub struct JenisServis {
    pub id: i64,
    pub nama: String,
    pub interval_km: i32,
}

#[derive(Deserialize)]
pub struct JenisServisInput {
    pub nama: String,
    pub interval_km: i32,
}

// ---------------------------------------------------------------------
// BENGKEL
// ---------------------------------------------------------------------

#[derive(Serialize, FromRow)]
pub struct Bengkel {
    pub id: i64,
    pub nama: String,
    pub alamat: String,
    pub no_hp: String,
}

#[derive(Deserialize)]
pub struct BengkelInput {
    pub nama: String,
    #[serde(default)]
    pub alamat: String,
    #[serde(default)]
    pub no_hp: String,
}

// ---------------------------------------------------------------------
// SERVIS
// ---------------------------------------------------------------------

/// Satu catatan servis + nama jenis & nama bengkel (hasil JOIN 3 tabel).
#[derive(Serialize, FromRow)]
pub struct ServisDetail {
    pub id: i64,
    pub kendaraan_id: i64,
    pub jenis_id: i64,
    /// Option = boleh kosong (null)
    pub bengkel_id: Option<i64>,
    pub tanggal: NaiveDate,
    pub km: i32,
    pub biaya: i64,
    pub catatan: String,
    pub jenis: String,
    pub bengkel: Option<String>,
}

/// Isian form tambah / ubah servis dari Android.
#[derive(Deserialize)]
pub struct ServisInput {
    pub kendaraan_id: i64,
    pub jenis_id: i64,
    pub bengkel_id: Option<i64>,
    /// format JSON: "2026-12-10"
    pub tanggal: NaiveDate,
    pub km: i32,
    pub biaya: i64,
    #[serde(default)]
    pub catatan: String,
}

// ---------------------------------------------------------------------
// STATISTIK
// ---------------------------------------------------------------------

/// Query string: /statistik?tahun=2026 (tahun boleh tidak diisi)
#[derive(Deserialize)]
pub struct StatistikQuery {
    pub tahun: Option<i32>,
}

#[derive(FromRow)]
pub struct TotalBulan {
    pub bulan: i32,
    pub total: i64,
}

#[derive(Serialize)]
pub struct BiayaBulan {
    pub bulan: i32,
    pub nama_bulan: String,
    pub total: i64,
}

#[derive(Serialize, FromRow)]
pub struct BiayaJenis {
    pub jenis: String,
    pub jumlah: i64,
    pub total: i64,
}

#[derive(Serialize)]
pub struct Statistik {
    pub tahun: i32,
    pub total_biaya: i64,
    pub jumlah_servis: i64,
    pub per_bulan: Vec<BiayaBulan>,
    pub per_jenis: Vec<BiayaJenis>,
}

// ---------------------------------------------------------------------
// UMUM
// ---------------------------------------------------------------------

/// Balasan sederhana, misalnya setelah menghapus data.
#[derive(Serialize)]
pub struct Pesan {
    pub pesan: String,
}

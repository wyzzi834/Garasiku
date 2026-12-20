package com.example.garasiku.data

/**
 * Bentuk data yang dikirim / diterima dari REST API Rust (format JSON).
 *
 * Nama field Kotlin memakai camelCase (platNomor), sedangkan JSON dari Rust memakai
 * snake_case (plat_nomor). Gson otomatis menerjemahkannya karena di ApiClient dipasang
 * FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES.
 */

// ---------- Kendaraan ----------

data class Kendaraan(
    val id: Long,
    val nama: String,
    val platNomor: String,
    val tahun: Int,
    val kmSekarang: Int
)

/** Kartu motor di beranda (GET /kendaraan). */
data class KendaraanRingkas(
    val id: Long,
    val nama: String,
    val platNomor: String,
    val tahun: Int,
    val kmSekarang: Int,
    val jumlahServis: Long,
    val totalBiaya: Long,
    val pengingatTerdekat: Pengingat?
)

/** Halaman detail motor (GET /kendaraan/{id}). */
data class DetailKendaraan(
    val kendaraan: Kendaraan,
    val jumlahServis: Long,
    val totalBiaya: Long,
    val pengingat: List<Pengingat>,
    val riwayat: List<ServisDetail>
)

/** Body POST/PUT /kendaraan. */
data class KendaraanInput(
    val nama: String,
    val platNomor: String,
    val tahun: Int,
    val kmSekarang: Int
)

/** Body PATCH /kendaraan/{id}/km. */
data class UpdateKm(val kmSekarang: Int)

// ---------- Pengingat (dihitung di API Rust) ----------

data class Pengingat(
    val jenisId: Long,
    val jenis: String,
    val kmTerakhir: Int,
    val intervalKm: Int,
    val jatuhTempoKm: Int,
    val sisaKm: Int,
    /** "lewat", "segera", atau "aman" */
    val status: String
)

// ---------- Jenis servis & bengkel ----------

data class JenisServis(
    val id: Long,
    val nama: String,
    val intervalKm: Int
)

data class Bengkel(
    val id: Long,
    val nama: String,
    val alamat: String,
    val noHp: String
)

data class BengkelInput(
    val nama: String,
    val alamat: String,
    val noHp: String
)

// ---------- Servis ----------

data class ServisDetail(
    val id: Long,
    val kendaraanId: Long,
    val jenisId: Long,
    val bengkelId: Long?,
    /** format "2026-12-10" */
    val tanggal: String,
    val km: Int,
    val biaya: Long,
    val catatan: String,
    val jenis: String,
    val bengkel: String?
)

/** Body POST/PUT /servis. */
data class ServisInput(
    val kendaraanId: Long,
    val jenisId: Long,
    val bengkelId: Long?,
    val tanggal: String,
    val km: Int,
    val biaya: Long,
    val catatan: String
)

// ---------- Statistik ----------

data class Statistik(
    val tahun: Int,
    val totalBiaya: Long,
    val jumlahServis: Long,
    val perBulan: List<BiayaBulan>,
    val perJenis: List<BiayaJenis>
)

data class BiayaBulan(val bulan: Int, val namaBulan: String, val total: Long)

data class BiayaJenis(val jenis: String, val jumlah: Long, val total: Long)

// ---------- Umum ----------

/** Balasan singkat dari API, misalnya setelah menghapus data. */
data class PesanRespon(val pesan: String)

package com.example.garasiku.data

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

/**
 * Satu-satunya pintu data bagi ViewModel (pola yang sama dengan tugas Room sebelumnya).
 *
 * ViewModel tidak tahu bahwa data berasal dari REST API lewat Retrofit.
 * Kalau sumber data diganti, cukup kelas ini yang berubah.
 */
class GarasikuRepository(
    private val api: ApiService = ApiClient.api
) {
    // ---------- Kendaraan ----------
    suspend fun daftarKendaraan() = api.daftarKendaraan()
    suspend fun detailKendaraan(id: Long) = api.detailKendaraan(id)
    suspend fun tambahKendaraan(input: KendaraanInput) = api.tambahKendaraan(input)
    suspend fun ubahKendaraan(id: Long, input: KendaraanInput) = api.ubahKendaraan(id, input)
    suspend fun ubahKm(id: Long, km: Int) = api.ubahKm(id, UpdateKm(km))
    suspend fun hapusKendaraan(id: Long) = api.hapusKendaraan(id)

    // ---------- Jenis servis ----------
    suspend fun daftarJenisServis() = api.daftarJenisServis()

    // ---------- Bengkel ----------
    suspend fun daftarBengkel() = api.daftarBengkel()
    suspend fun tambahBengkel(input: BengkelInput) = api.tambahBengkel(input)
    suspend fun ubahBengkel(id: Long, input: BengkelInput) = api.ubahBengkel(id, input)
    suspend fun hapusBengkel(id: Long) = api.hapusBengkel(id)

    // ---------- Servis ----------
    suspend fun tambahServis(input: ServisInput) = api.tambahServis(input)
    suspend fun ubahServis(id: Long, input: ServisInput) = api.ubahServis(id, input)
    suspend fun hapusServis(id: Long) = api.hapusServis(id)

    // ---------- Statistik ----------
    suspend fun statistik(tahun: Int) = api.statistik(tahun)
}

/**
 * [PESAN ERROR]
 * Mengubah error jaringan / error dari API menjadi kalimat yang ramah untuk ditampilkan.
 *
 * - HttpException : API membalas, tapi kode 4xx/5xx. Pesan diambil dari JSON {"pesan": "..."}.
 * - IOException   : API tidak bisa dihubungi sama sekali (belum `cargo run`, alamat salah).
 */
fun Throwable.keteranganError(): String = when (this) {
    is HttpException -> {
        val body = response()?.errorBody()?.string().orEmpty()
        runCatching { JSONObject(body).getString("pesan") }.getOrNull()
            ?: "Server membalas error ${code()}"
    }
    is IOException -> "Tidak bisa terhubung ke API. Pastikan API Rust sudah jalan (cargo run)."
    else -> message ?: "Terjadi kesalahan"
}

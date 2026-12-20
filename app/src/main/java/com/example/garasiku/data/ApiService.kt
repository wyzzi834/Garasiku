package com.example.garasiku.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * [DAFTAR ENDPOINT] - pasangan dari route di api/src/main.rs.
 *
 * Retrofit membuat kode HTTP-nya otomatis dari anotasi:
 *   @GET("kendaraan")  -> GET http://10.0.2.2:3000/kendaraan
 *   @Path("id")        -> mengisi {id} di alamat
 *   @Body              -> data class dikirim sebagai JSON
 *   @Query("tahun")    -> menambah ?tahun=2026 di alamat
 *
 * Semua fungsi `suspend` supaya dijalankan di coroutine (tidak membekukan layar).
 */
interface ApiService {

    // ---------- Kendaraan ----------
    @GET("kendaraan")
    suspend fun daftarKendaraan(): List<KendaraanRingkas>

    @GET("kendaraan/{id}")
    suspend fun detailKendaraan(@Path("id") id: Long): DetailKendaraan

    @POST("kendaraan")
    suspend fun tambahKendaraan(@Body input: KendaraanInput): Kendaraan

    @PUT("kendaraan/{id}")
    suspend fun ubahKendaraan(@Path("id") id: Long, @Body input: KendaraanInput): Kendaraan

    @PATCH("kendaraan/{id}/km")
    suspend fun ubahKm(@Path("id") id: Long, @Body input: UpdateKm): Kendaraan

    @DELETE("kendaraan/{id}")
    suspend fun hapusKendaraan(@Path("id") id: Long): PesanRespon

    // ---------- Jenis servis ----------
    @GET("jenis-servis")
    suspend fun daftarJenisServis(): List<JenisServis>

    // ---------- Bengkel ----------
    @GET("bengkel")
    suspend fun daftarBengkel(): List<Bengkel>

    @POST("bengkel")
    suspend fun tambahBengkel(@Body input: BengkelInput): Bengkel

    @PUT("bengkel/{id}")
    suspend fun ubahBengkel(@Path("id") id: Long, @Body input: BengkelInput): Bengkel

    @DELETE("bengkel/{id}")
    suspend fun hapusBengkel(@Path("id") id: Long): PesanRespon

    // ---------- Servis ----------
    @POST("servis")
    suspend fun tambahServis(@Body input: ServisInput): ServisDetail

    @PUT("servis/{id}")
    suspend fun ubahServis(@Path("id") id: Long, @Body input: ServisInput): ServisDetail

    @DELETE("servis/{id}")
    suspend fun hapusServis(@Path("id") id: Long): PesanRespon

    // ---------- Statistik ----------
    @GET("statistik")
    suspend fun statistik(@Query("tahun") tahun: Int): Statistik
}

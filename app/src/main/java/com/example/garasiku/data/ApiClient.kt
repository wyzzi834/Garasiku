package com.example.garasiku.data

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * [KONEKSI KE API] - satu-satunya tempat alamat server ditulis.
 *
 * object = hanya ada SATU instance di seluruh aplikasi (singleton).
 */
object ApiClient {

    /**
     * [BASE_URL]
     * 10.0.2.2 adalah alamat khusus emulator Android untuk menuju "localhost" laptop.
     * (localhost di dalam emulator = emulator itu sendiri, bukan laptop.)
     *
     * Kalau memakai HP asli: ganti dengan IP laptop di Wi-Fi yang sama,
     * misalnya "http://192.168.1.5:3000/" (cek IP dengan perintah ipconfig).
     */
    const val BASE_URL = "http://10.0.2.2:3000/"

    /** Gson: JSON snake_case (plat_nomor) <-> Kotlin camelCase (platNomor). */
    private val gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    /** by lazy = Retrofit baru dibuat saat pertama kali dipakai. */
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}

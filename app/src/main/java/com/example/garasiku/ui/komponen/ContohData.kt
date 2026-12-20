package com.example.garasiku.ui.komponen

import com.example.garasiku.data.BiayaBulan
import com.example.garasiku.data.BiayaJenis
import com.example.garasiku.data.Bengkel
import com.example.garasiku.data.DetailKendaraan
import com.example.garasiku.data.JenisServis
import com.example.garasiku.data.Kendaraan
import com.example.garasiku.data.KendaraanRingkas
import com.example.garasiku.data.Pengingat
import com.example.garasiku.data.ServisDetail
import com.example.garasiku.data.Statistik

/**
 * Data palsu KHUSUS untuk @Preview di Android Studio.
 * Dengan ini tampilan bisa dilihat tanpa menjalankan API.
 * Aplikasi yang berjalan sungguhan TIDAK memakai data ini.
 */
object ContohData {
    private val pengingatOli = Pengingat(1, "Ganti oli", 10450, 2000, 12450, -150, "lewat")
    private val pengingatCvt = Pengingat(2, "Servis CVT", 11900, 8000, 19900, 7300, "aman")
    private val pengingatRem = Pengingat(3, "Ganti kampas rem", 10300, 5000, 15300, 2700, "aman")

    val daftarMotor = listOf(
        KendaraanRingkas(1, "Honda Beat", "W 1234 AB", 2019, 12600, 3, 285000, pengingatOli),
        KendaraanRingkas(
            2, "Yamaha NMAX", "L 5678 CD", 2022, 4200, 1, 70000,
            Pengingat(1, "Ganti oli", 3000, 2000, 5000, 800, "aman")
        )
    )

    val jenisServis = listOf(
        JenisServis(1, "Ganti oli", 2000),
        JenisServis(2, "Servis CVT", 8000),
        JenisServis(3, "Ganti kampas rem", 5000)
    )

    val bengkel = listOf(
        Bengkel(1, "AHASS Sidoarjo", "Jl. Pahlawan No. 10, Sidoarjo", "081234567890"),
        Bengkel(2, "Bengkel Jaya", "Jl. Mojopahit No. 5, Sidoarjo", "085678901234")
    )

    val detailBeat = DetailKendaraan(
        kendaraan = Kendaraan(1, "Honda Beat", "W 1234 AB", 2019, 12600),
        jumlahServis = 3,
        totalBiaya = 285000,
        pengingat = listOf(pengingatOli, pengingatRem, pengingatCvt),
        riwayat = listOf(
            ServisDetail(2, 1, 2, 2, "2026-11-02", 11900, 150000, "Ganti roller", "Servis CVT", "Bengkel Jaya"),
            ServisDetail(1, 1, 1, 1, "2026-10-01", 10450, 55000, "Oli MPX 0,8 L", "Ganti oli", "AHASS Sidoarjo"),
            ServisDetail(3, 1, 3, 1, "2026-09-15", 10300, 80000, "", "Ganti kampas rem", "AHASS Sidoarjo")
        )
    )

    val statistik = Statistik(
        tahun = 2026,
        totalBiaya = 355000,
        jumlahServis = 4,
        perBulan = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
            .mapIndexed { i, nama ->
                val total = when (i + 1) { 9 -> 80000L; 10 -> 125000L; 11 -> 150000L; else -> 0L }
                BiayaBulan(i + 1, nama, total)
            },
        perJenis = listOf(
            BiayaJenis("Servis CVT", 1, 150000),
            BiayaJenis("Ganti oli", 2, 125000),
            BiayaJenis("Ganti kampas rem", 1, 80000)
        )
    )
}

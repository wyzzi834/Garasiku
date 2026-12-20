package com.example.garasiku.ui.detail

import com.example.garasiku.data.ServisDetail

/**
 * Semua tindakan pengguna di layar detail motor.
 */
sealed interface DetailEvent {
    data class Muat(val kendaraanId: Long) : DetailEvent

    // Form servis
    data object BukaFormTambah : DetailEvent
    data class BukaFormUbah(val servis: ServisDetail) : DetailEvent
    data object TutupFormServis : DetailEvent
    data class JenisDipilih(val id: Long) : DetailEvent
    /** null = tanpa bengkel */
    data class BengkelDipilih(val id: Long?) : DetailEvent
    data class TanggalBerubah(val nilai: String) : DetailEvent
    data class KmBerubah(val nilai: String) : DetailEvent
    data class BiayaBerubah(val nilai: String) : DetailEvent
    data class CatatanBerubah(val nilai: String) : DetailEvent
    data object SimpanServis : DetailEvent

    // Hapus servis
    data class MintaHapus(val servis: ServisDetail) : DetailEvent
    data object BatalHapus : DetailEvent
    data object KonfirmasiHapus : DetailEvent

    // Ubah km motor
    data object BukaFormKm : DetailEvent
    data object TutupFormKm : DetailEvent
    data class KmBaruBerubah(val nilai: String) : DetailEvent
    data object SimpanKm : DetailEvent
}

package com.example.garasiku.ui.motor

import com.example.garasiku.data.KendaraanRingkas

/**
 * Semua tindakan pengguna di layar Motor. UI mengirim event, ViewModel yang memprosesnya.
 */
sealed interface MotorEvent {
    data object Muat : MotorEvent

    // Form motor
    data object BukaFormTambah : MotorEvent
    data class BukaFormUbah(val motor: KendaraanRingkas) : MotorEvent
    data object TutupForm : MotorEvent
    data class NamaBerubah(val nilai: String) : MotorEvent
    data class PlatBerubah(val nilai: String) : MotorEvent
    data class TahunBerubah(val nilai: String) : MotorEvent
    data class KmBerubah(val nilai: String) : MotorEvent
    data object Simpan : MotorEvent

    // Hapus (dengan konfirmasi)
    data class MintaHapus(val motor: KendaraanRingkas) : MotorEvent
    data object BatalHapus : MotorEvent
    data object KonfirmasiHapus : MotorEvent
}

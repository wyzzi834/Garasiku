package com.example.garasiku.ui.bengkel

import com.example.garasiku.data.Bengkel

/**
 * Semua tindakan pengguna di layar Bengkel.
 */
sealed interface BengkelEvent {
    data object Muat : BengkelEvent

    data object BukaFormTambah : BengkelEvent
    data class BukaFormUbah(val bengkel: Bengkel) : BengkelEvent
    data object TutupForm : BengkelEvent
    data class NamaBerubah(val nilai: String) : BengkelEvent
    data class AlamatBerubah(val nilai: String) : BengkelEvent
    data class NoHpBerubah(val nilai: String) : BengkelEvent
    data object Simpan : BengkelEvent

    data class MintaHapus(val bengkel: Bengkel) : BengkelEvent
    data object BatalHapus : BengkelEvent
    data object KonfirmasiHapus : BengkelEvent
}

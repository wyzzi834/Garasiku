package com.example.garasiku.ui.motor

import com.example.garasiku.data.KendaraanRingkas

/**
 * Foto seluruh layar beranda (daftar motor) pada satu waktu.
 */
data class MotorUiState(
    val daftar: List<KendaraanRingkas> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val pesanGagal: Boolean = false,

    // Form tambah / ubah motor (dialog)
    val formTerbuka: Boolean = false,
    val motorYangDiedit: KendaraanRingkas? = null,
    val namaInput: String = "",
    val platInput: String = "",
    val tahunInput: String = "",
    val kmInput: String = "",
    val sedangMenyimpan: Boolean = false,

    // Dialog konfirmasi hapus
    val motorAkanDihapus: KendaraanRingkas? = null
) {
    val sedangMengedit: Boolean get() = motorYangDiedit != null

    /** Jumlah motor yang servisnya sudah lewat jadwal (untuk kotak peringatan merah). */
    val jumlahPerluServis: Int get() = daftar.count { it.pengingatTerdekat?.status == "lewat" }
}

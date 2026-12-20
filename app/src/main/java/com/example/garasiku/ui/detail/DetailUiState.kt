package com.example.garasiku.ui.detail

import com.example.garasiku.data.Bengkel
import com.example.garasiku.data.DetailKendaraan
import com.example.garasiku.data.JenisServis
import com.example.garasiku.data.ServisDetail

/**
 * Foto layar detail motor: data motor, pengingat, riwayat, dan form servis.
 */
data class DetailUiState(
    val kendaraanId: Long = 0,
    val detail: DetailKendaraan? = null,
    val daftarJenis: List<JenisServis> = emptyList(),
    val daftarBengkel: List<Bengkel> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val pesanGagal: Boolean = false,

    // Form tambah / ubah servis
    val formServisTerbuka: Boolean = false,
    val servisYangDiedit: ServisDetail? = null,
    val jenisIdInput: Long? = null,
    val bengkelIdInput: Long? = null,
    val tanggalInput: String = "",
    val kmInput: String = "",
    val biayaInput: String = "",
    val catatanInput: String = "",
    val sedangMenyimpan: Boolean = false,

    // Form ubah km motor
    val formKmTerbuka: Boolean = false,
    val kmBaruInput: String = "",

    // Konfirmasi hapus servis
    val servisAkanDihapus: ServisDetail? = null
) {
    val sedangMengeditServis: Boolean get() = servisYangDiedit != null
    val adaFormTerbuka: Boolean get() = formServisTerbuka || formKmTerbuka
}

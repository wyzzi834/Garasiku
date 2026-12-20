package com.example.garasiku.ui.bengkel

import com.example.garasiku.data.Bengkel

/**
 * Foto layar Bengkel.
 */
data class BengkelUiState(
    val daftar: List<Bengkel> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val pesanGagal: Boolean = false,

    // Form tambah / ubah bengkel
    val formTerbuka: Boolean = false,
    val bengkelYangDiedit: Bengkel? = null,
    val namaInput: String = "",
    val alamatInput: String = "",
    val noHpInput: String = "",
    val sedangMenyimpan: Boolean = false,

    val bengkelAkanDihapus: Bengkel? = null
) {
    val sedangMengedit: Boolean get() = bengkelYangDiedit != null
}

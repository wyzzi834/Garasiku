package com.example.garasiku.ui.statistik

import com.example.garasiku.data.Statistik
import com.example.garasiku.ui.komponen.tahunSekarang

/**
 * Foto layar Statistik.
 */
data class StatistikUiState(
    val tahun: Int = tahunSekarang(),
    val data: Statistik? = null,
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
)

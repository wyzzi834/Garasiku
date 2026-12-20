package com.example.garasiku.ui.statistik

/**
 * Tindakan pengguna di layar Statistik.
 */
sealed interface StatistikEvent {
    data object Muat : StatistikEvent
    data object TahunSebelumnya : StatistikEvent
    data object TahunBerikutnya : StatistikEvent
}

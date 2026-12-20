package com.example.garasiku.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.garasiku.ui.bengkel.BengkelScreen
import com.example.garasiku.ui.detail.DetailScreen
import com.example.garasiku.ui.motor.MotorScreen
import com.example.garasiku.ui.statistik.StatistikScreen

/**
 * [NAVIGASI] kerangka aplikasi: 3 tab di bawah + layar detail motor.
 *
 * - tabAktif   : 0 = Motor, 1 = Bengkel, 2 = Statistik
 * - motorDibuka: id motor yang sedang dibuka detailnya (null = tidak ada)
 *
 * rememberSaveable = nilai tetap tersimpan walau layar diputar.
 */
@Composable
fun GarasikuApp() {
    var tabAktif by rememberSaveable { mutableIntStateOf(0) }
    var motorDibuka by rememberSaveable { mutableStateOf<Long?>(null) }

    val idMotor = motorDibuka
    if (idMotor != null) {
        // Tombol back HP menutup detail, bukan keluar aplikasi
        BackHandler { motorDibuka = null }
        Scaffold { padding ->
            Box(modifier = Modifier.padding(padding)) {
                DetailScreen(kendaraanId = idMotor, onKembali = { motorDibuka = null })
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    daftarTab.forEachIndexed { indeks, tab ->
                        NavigationBarItem(
                            selected = tabAktif == indeks,
                            onClick = { tabAktif = indeks },
                            icon = { Text(tab.ikon) },
                            label = { Text(tab.judul) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (tabAktif) {
                    0 -> MotorScreen(onBukaDetail = { motorDibuka = it })
                    1 -> BengkelScreen()
                    else -> StatistikScreen()
                }
            }
        }
    }
}

private data class Tab(val ikon: String, val judul: String)

private val daftarTab = listOf(
    Tab("🏍", "Motor"),
    Tab("🔧", "Bengkel"),
    Tab("📊", "Statistik")
)

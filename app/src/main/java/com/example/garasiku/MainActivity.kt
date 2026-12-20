package com.example.garasiku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.garasiku.ui.GarasikuApp
import com.example.garasiku.ui.theme.GarasikuTheme

/**
 * Titik masuk aplikasi. Hanya memasang tema dan memanggil GarasikuApp (navigasi).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GarasikuTheme {
                GarasikuApp()
            }
        }
    }
}

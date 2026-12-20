package com.example.garasiku.ui.statistik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garasiku.data.GarasikuRepository
import com.example.garasiku.data.keteranganError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar Statistik. Semua perhitungan (SUM, GROUP BY) dilakukan di API Rust,
 * aplikasi tinggal menampilkan hasilnya.
 */
class StatistikViewModel(
    private val repository: GarasikuRepository = GarasikuRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatistikUiState())
    val uiState: StateFlow<StatistikUiState> = _uiState.asStateFlow()

    fun onEvent(event: StatistikEvent) {
        when (event) {
            StatistikEvent.Muat -> muat()
            StatistikEvent.TahunSebelumnya -> {
                _uiState.update { it.copy(tahun = it.tahun - 1) }
                muat()
            }
            StatistikEvent.TahunBerikutnya -> {
                _uiState.update { it.copy(tahun = it.tahun + 1) }
                muat()
            }
        }
    }

    /** [MUAT STATISTIK] GET /statistik?tahun=... */
    private fun muat() {
        val tahun = _uiState.value.tahun
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesan = null) }
            try {
                val data = repository.statistik(tahun)
                _uiState.update { it.copy(data = data, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.keteranganError()) }
            }
        }
    }
}

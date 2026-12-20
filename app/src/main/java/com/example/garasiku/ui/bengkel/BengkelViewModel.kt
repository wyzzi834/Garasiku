package com.example.garasiku.ui.bengkel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garasiku.data.BengkelInput
import com.example.garasiku.data.GarasikuRepository
import com.example.garasiku.data.keteranganError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar Bengkel. Polanya sama persis dengan MotorViewModel.
 */
class BengkelViewModel(
    private val repository: GarasikuRepository = GarasikuRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BengkelUiState())
    val uiState: StateFlow<BengkelUiState> = _uiState.asStateFlow()

    fun onEvent(event: BengkelEvent) {
        when (event) {
            BengkelEvent.Muat -> muat()

            BengkelEvent.BukaFormTambah -> _uiState.update {
                it.copy(
                    formTerbuka = true, bengkelYangDiedit = null,
                    namaInput = "", alamatInput = "", noHpInput = "", pesan = null
                )
            }
            is BengkelEvent.BukaFormUbah -> _uiState.update {
                it.copy(
                    formTerbuka = true,
                    bengkelYangDiedit = event.bengkel,
                    namaInput = event.bengkel.nama,
                    alamatInput = event.bengkel.alamat,
                    noHpInput = event.bengkel.noHp,
                    pesan = null
                )
            }
            BengkelEvent.TutupForm -> _uiState.update { it.copy(formTerbuka = false, bengkelYangDiedit = null) }
            is BengkelEvent.NamaBerubah -> _uiState.update { it.copy(namaInput = event.nilai) }
            is BengkelEvent.AlamatBerubah -> _uiState.update { it.copy(alamatInput = event.nilai) }
            is BengkelEvent.NoHpBerubah -> _uiState.update { it.copy(noHpInput = event.nilai) }
            BengkelEvent.Simpan -> simpan()

            is BengkelEvent.MintaHapus -> _uiState.update { it.copy(bengkelAkanDihapus = event.bengkel) }
            BengkelEvent.BatalHapus -> _uiState.update { it.copy(bengkelAkanDihapus = null) }
            BengkelEvent.KonfirmasiHapus -> hapus()
        }
    }

    /** [MUAT BENGKEL] GET /bengkel */
    private fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val daftar = repository.daftarBengkel()
                _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    /** [SIMPAN BENGKEL] POST /bengkel atau PUT /bengkel/{id} */
    private fun simpan() {
        val state = _uiState.value
        if (state.namaInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama bengkel tidak boleh kosong", pesanGagal = true) }
            return
        }
        val input = BengkelInput(
            nama = state.namaInput.trim(),
            alamat = state.alamatInput.trim(),
            noHp = state.noHpInput.trim()
        )
        val yangDiedit = state.bengkelYangDiedit

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                if (yangDiedit == null) {
                    repository.tambahBengkel(input)
                } else {
                    repository.ubahBengkel(yangDiedit.id, input)
                }
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        formTerbuka = false,
                        bengkelYangDiedit = null,
                        pesan = if (yangDiedit == null) "Bengkel ditambahkan" else "Bengkel diperbarui",
                        pesanGagal = false
                    )
                }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    /** [HAPUS BENGKEL] DELETE /bengkel/{id} */
    private fun hapus() {
        val bengkel = _uiState.value.bengkelAkanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(bengkelAkanDihapus = null) }
            try {
                val respon = repository.hapusBengkel(bengkel.id)
                _uiState.update { it.copy(pesan = respon.pesan, pesanGagal = false) }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }
}

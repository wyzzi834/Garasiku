package com.example.garasiku.ui.motor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garasiku.data.GarasikuRepository
import com.example.garasiku.data.KendaraanInput
import com.example.garasiku.data.keteranganError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar Motor.
 * Alur: Screen kirim event -> ViewModel panggil Repository -> Repository panggil API -> state diperbarui.
 */
class MotorViewModel(
    private val repository: GarasikuRepository = GarasikuRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MotorUiState())
    val uiState: StateFlow<MotorUiState> = _uiState.asStateFlow()

    fun onEvent(event: MotorEvent) {
        when (event) {
            MotorEvent.Muat -> muat()

            MotorEvent.BukaFormTambah -> _uiState.update {
                it.copy(
                    formTerbuka = true, motorYangDiedit = null,
                    namaInput = "", platInput = "", tahunInput = "", kmInput = "", pesan = null
                )
            }
            is MotorEvent.BukaFormUbah -> _uiState.update {
                it.copy(
                    formTerbuka = true,
                    motorYangDiedit = event.motor,
                    namaInput = event.motor.nama,
                    platInput = event.motor.platNomor,
                    tahunInput = event.motor.tahun.toString(),
                    kmInput = event.motor.kmSekarang.toString(),
                    pesan = null
                )
            }
            MotorEvent.TutupForm -> _uiState.update { it.copy(formTerbuka = false, motorYangDiedit = null) }
            is MotorEvent.NamaBerubah -> _uiState.update { it.copy(namaInput = event.nilai) }
            is MotorEvent.PlatBerubah -> _uiState.update { it.copy(platInput = event.nilai) }
            is MotorEvent.TahunBerubah -> _uiState.update { it.copy(tahunInput = event.nilai.filter(Char::isDigit)) }
            is MotorEvent.KmBerubah -> _uiState.update { it.copy(kmInput = event.nilai.filter(Char::isDigit)) }
            MotorEvent.Simpan -> simpan()

            is MotorEvent.MintaHapus -> _uiState.update { it.copy(motorAkanDihapus = event.motor) }
            MotorEvent.BatalHapus -> _uiState.update { it.copy(motorAkanDihapus = null) }
            MotorEvent.KonfirmasiHapus -> hapus()
        }
    }

    /** [MUAT DAFTAR MOTOR] memanggil GET /kendaraan */
    private fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val daftar = repository.daftarKendaraan()
                _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    private fun tampilkanGagal(pesan: String) {
        _uiState.update { it.copy(pesan = pesan, pesanGagal = true) }
    }

    /** [SIMPAN MOTOR] validasi di sini dulu, lalu POST /kendaraan atau PUT /kendaraan/{id} */
    private fun simpan() {
        val state = _uiState.value
        val tahun = state.tahunInput.toIntOrNull()
        val km = state.kmInput.toIntOrNull()
        when {
            state.namaInput.isBlank() -> return tampilkanGagal("Nama motor tidak boleh kosong")
            state.platInput.isBlank() -> return tampilkanGagal("Plat nomor tidak boleh kosong")
            tahun == null || tahun !in 1950..2100 -> return tampilkanGagal("Tahun motor tidak valid")
            km == null -> return tampilkanGagal("Km motor tidak boleh kosong")
        }
        val input = KendaraanInput(
            nama = state.namaInput.trim(),
            platNomor = state.platInput.trim(),
            tahun = tahun!!,
            kmSekarang = km!!
        )
        val yangDiedit = state.motorYangDiedit

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                if (yangDiedit == null) {
                    repository.tambahKendaraan(input)
                } else {
                    repository.ubahKendaraan(yangDiedit.id, input)
                }
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        formTerbuka = false,
                        motorYangDiedit = null,
                        pesan = if (yangDiedit == null) "Motor ditambahkan" else "Motor diperbarui",
                        pesanGagal = false
                    )
                }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    /** [HAPUS MOTOR] DELETE /kendaraan/{id} */
    private fun hapus() {
        val motor = _uiState.value.motorAkanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(motorAkanDihapus = null) }
            try {
                val respon = repository.hapusKendaraan(motor.id)
                _uiState.update { it.copy(pesan = respon.pesan, pesanGagal = false) }
                muat()
            } catch (e: Exception) {
                tampilkanGagal(e.keteranganError())
            }
        }
    }
}

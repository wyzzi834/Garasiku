package com.example.garasiku.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.garasiku.data.GarasikuRepository
import com.example.garasiku.data.ServisInput
import com.example.garasiku.data.keteranganError
import com.example.garasiku.ui.komponen.tanggalHariIni
import com.example.garasiku.ui.komponen.tanggalValid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar detail motor.
 */
class DetailViewModel(
    private val repository: GarasikuRepository = GarasikuRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun onEvent(event: DetailEvent) {
        when (event) {
            is DetailEvent.Muat -> muat(event.kendaraanId)

            DetailEvent.BukaFormTambah -> _uiState.update {
                it.copy(
                    formServisTerbuka = true,
                    servisYangDiedit = null,
                    jenisIdInput = it.daftarJenis.firstOrNull()?.id,
                    bengkelIdInput = null,
                    tanggalInput = tanggalHariIni(),
                    kmInput = it.detail?.kendaraan?.kmSekarang?.toString().orEmpty(),
                    biayaInput = "",
                    catatanInput = "",
                    pesan = null
                )
            }
            is DetailEvent.BukaFormUbah -> _uiState.update {
                it.copy(
                    formServisTerbuka = true,
                    servisYangDiedit = event.servis,
                    jenisIdInput = event.servis.jenisId,
                    bengkelIdInput = event.servis.bengkelId,
                    tanggalInput = event.servis.tanggal,
                    kmInput = event.servis.km.toString(),
                    biayaInput = event.servis.biaya.toString(),
                    catatanInput = event.servis.catatan,
                    pesan = null
                )
            }
            DetailEvent.TutupFormServis -> _uiState.update { it.copy(formServisTerbuka = false, servisYangDiedit = null) }
            is DetailEvent.JenisDipilih -> _uiState.update { it.copy(jenisIdInput = event.id) }
            is DetailEvent.BengkelDipilih -> _uiState.update { it.copy(bengkelIdInput = event.id) }
            is DetailEvent.TanggalBerubah -> _uiState.update { it.copy(tanggalInput = event.nilai) }
            is DetailEvent.KmBerubah -> _uiState.update { it.copy(kmInput = event.nilai.filter(Char::isDigit)) }
            is DetailEvent.BiayaBerubah -> _uiState.update { it.copy(biayaInput = event.nilai.filter(Char::isDigit)) }
            is DetailEvent.CatatanBerubah -> _uiState.update { it.copy(catatanInput = event.nilai) }
            DetailEvent.SimpanServis -> simpanServis()

            is DetailEvent.MintaHapus -> _uiState.update { it.copy(servisAkanDihapus = event.servis) }
            DetailEvent.BatalHapus -> _uiState.update { it.copy(servisAkanDihapus = null) }
            DetailEvent.KonfirmasiHapus -> hapusServis()

            DetailEvent.BukaFormKm -> _uiState.update {
                it.copy(
                    formKmTerbuka = true,
                    kmBaruInput = it.detail?.kendaraan?.kmSekarang?.toString().orEmpty(),
                    pesan = null
                )
            }
            DetailEvent.TutupFormKm -> _uiState.update { it.copy(formKmTerbuka = false) }
            is DetailEvent.KmBaruBerubah -> _uiState.update { it.copy(kmBaruInput = event.nilai.filter(Char::isDigit)) }
            DetailEvent.SimpanKm -> simpanKm()
        }
    }

    /** [MUAT DETAIL] GET /kendaraan/{id} + daftar jenis servis + daftar bengkel (untuk form) */
    private fun muat(kendaraanId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(kendaraanId = kendaraanId, sedangMemuat = true) }
            try {
                val detail = repository.detailKendaraan(kendaraanId)
                val jenis = repository.daftarJenisServis()
                val bengkel = repository.daftarBengkel()
                _uiState.update {
                    it.copy(detail = detail, daftarJenis = jenis, daftarBengkel = bengkel, sedangMemuat = false)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    private fun tampilkanGagal(pesan: String) {
        _uiState.update { it.copy(pesan = pesan, pesanGagal = true) }
    }

    /** [SIMPAN SERVIS] POST /servis atau PUT /servis/{id} */
    private fun simpanServis() {
        val state = _uiState.value
        val jenisId = state.jenisIdInput
        val km = state.kmInput.toIntOrNull()
        val biaya = state.biayaInput.toLongOrNull()
        when {
            jenisId == null -> return tampilkanGagal("Pilih jenis servis dulu")
            !tanggalValid(state.tanggalInput) -> return tampilkanGagal("Tanggal harus berformat YYYY-MM-DD, contoh 2026-12-20")
            km == null -> return tampilkanGagal("Km saat servis tidak boleh kosong")
            biaya == null -> return tampilkanGagal("Biaya tidak boleh kosong")
        }
        val input = ServisInput(
            kendaraanId = state.kendaraanId,
            jenisId = jenisId!!,
            bengkelId = state.bengkelIdInput,
            tanggal = state.tanggalInput,
            km = km!!,
            biaya = biaya!!,
            catatan = state.catatanInput.trim()
        )
        val yangDiedit = state.servisYangDiedit

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                if (yangDiedit == null) {
                    repository.tambahServis(input)
                } else {
                    repository.ubahServis(yangDiedit.id, input)
                }
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        formServisTerbuka = false,
                        servisYangDiedit = null,
                        pesan = if (yangDiedit == null) "Servis dicatat" else "Servis diperbarui",
                        pesanGagal = false
                    )
                }
                muat(state.kendaraanId)
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesan = e.keteranganError(), pesanGagal = true) }
            }
        }
    }

    /** [HAPUS SERVIS] DELETE /servis/{id} */
    private fun hapusServis() {
        val servis = _uiState.value.servisAkanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(servisAkanDihapus = null) }
            try {
                val respon = repository.hapusServis(servis.id)
                _uiState.update { it.copy(pesan = respon.pesan, pesanGagal = false) }
                muat(_uiState.value.kendaraanId)
            } catch (e: Exception) {
                tampilkanGagal(e.keteranganError())
            }
        }
    }

    /** [UBAH KM MOTOR] PATCH /kendaraan/{id}/km. Setelah itu pengingat dihitung ulang oleh API. */
    private fun simpanKm() {
        val state = _uiState.value
        val km = state.kmBaruInput.toIntOrNull() ?: return tampilkanGagal("Km tidak boleh kosong")
        viewModelScope.launch {
            try {
                repository.ubahKm(state.kendaraanId, km)
                _uiState.update { it.copy(formKmTerbuka = false, pesan = "Km motor diperbarui", pesanGagal = false) }
                muat(state.kendaraanId)
            } catch (e: Exception) {
                tampilkanGagal(e.keteranganError())
            }
        }
    }
}

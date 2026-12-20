package com.example.garasiku.ui.motor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garasiku.data.KendaraanRingkas
import com.example.garasiku.ui.komponen.ContohData
import com.example.garasiku.ui.komponen.JudulLayar
import com.example.garasiku.ui.komponen.KotakPesan
import com.example.garasiku.ui.komponen.LabelStatus
import com.example.garasiku.ui.komponen.formatAngka
import com.example.garasiku.ui.komponen.formatRupiah
import com.example.garasiku.ui.theme.GarasikuTheme

/**
 * [LAYAR MOTOR] Beranda: daftar motor + peringatan servis.
 * Screen hanya membaca state dan mengirim event. Preview yang aman adalah [MotorContent].
 */
@Composable
fun MotorScreen(
    onBukaDetail: (Long) -> Unit,
    viewModel: MotorViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Muat ulang setiap kali layar ini tampil (misalnya setelah kembali dari detail)
    LaunchedEffect(Unit) { viewModel.onEvent(MotorEvent.Muat) }

    MotorContent(state = state, onEvent = viewModel::onEvent, onBukaDetail = onBukaDetail)
}

@Composable
fun MotorContent(
    state: MotorUiState,
    onEvent: (MotorEvent) -> Unit,
    onBukaDetail: (Long) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            JudulLayar("Garasiku", "Buku servis motor digital · ${state.daftar.size} motor")

            if (state.jumlahPerluServis > 0) {
                KotakPesan(
                    pesan = "⚠ ${state.jumlahPerluServis} motor sudah lewat jadwal servis",
                    gagal = true
                )
            }

            if (!state.formTerbuka) {
                state.pesan?.let { KotakPesan(it, state.pesanGagal) }
            }

            when {
                state.sedangMemuat && state.daftar.isEmpty() -> CircularProgressIndicator()
                state.daftar.isEmpty() -> Text("Belum ada motor. Tekan tombol + untuk menambah.")
                else -> state.daftar.forEach { motor ->
                    KartuMotor(
                        motor = motor,
                        onKlik = { onBukaDetail(motor.id) },
                        onUbah = { onEvent(MotorEvent.BukaFormUbah(motor)) },
                        onHapus = { onEvent(MotorEvent.MintaHapus(motor)) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { onEvent(MotorEvent.BukaFormTambah) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("+", style = MaterialTheme.typography.headlineSmall)
        }
    }

    if (state.formTerbuka) FormMotor(state = state, onEvent = onEvent)

    state.motorAkanDihapus?.let { motor ->
        AlertDialog(
            onDismissRequest = { onEvent(MotorEvent.BatalHapus) },
            title = { Text("Hapus ${motor.nama}?") },
            text = { Text("Semua riwayat servis motor ini juga akan terhapus.") },
            confirmButton = {
                TextButton(onClick = { onEvent(MotorEvent.KonfirmasiHapus) }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(MotorEvent.BatalHapus) }) { Text("Batal") }
            }
        )
    }
}

/** Kartu satu motor: nama, plat, km, status servis, total biaya. */
@Composable
private fun KartuMotor(
    motor: KendaraanRingkas,
    onKlik: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(motor.nama, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${motor.platNomor} · ${formatAngka(motor.kmSekarang)} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LabelStatus(motor.pengingatTerdekat?.status)
            }

            motor.pengingatTerdekat?.let { p ->
                Text(
                    "${p.jenis}: ${formatAngka(motor.kmSekarang)} / ${formatAngka(p.jatuhTempoKm)} km",
                    style = MaterialTheme.typography.bodySmall
                )
                // Progress = sudah berapa km ditempuh sejak servis terakhir, dibanding intervalnya
                val progres = ((motor.kmSekarang - p.kmTerakhir).toFloat() / p.intervalKm).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progres },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (p.status == "lewat") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            Text(
                "${motor.jumlahServis} servis · total ${formatRupiah(motor.totalBiaya)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row {
                TextButton(onClick = onKlik) { Text("Riwayat") }
                TextButton(onClick = onUbah) { Text("Ubah") }
                TextButton(onClick = onHapus) { Text("Hapus") }
            }
        }
    }
}

/** Dialog form tambah / ubah motor. */
@Composable
private fun FormMotor(state: MotorUiState, onEvent: (MotorEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(MotorEvent.TutupForm) },
        title = { Text(if (state.sedangMengedit) "Ubah motor" else "Tambah motor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.namaInput,
                    onValueChange = { onEvent(MotorEvent.NamaBerubah(it)) },
                    label = { Text("Nama motor (contoh: Honda Beat)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.platInput,
                    onValueChange = { onEvent(MotorEvent.PlatBerubah(it)) },
                    label = { Text("Plat nomor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.tahunInput,
                        onValueChange = { onEvent(MotorEvent.TahunBerubah(it)) },
                        label = { Text("Tahun") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.kmInput,
                        onValueChange = { onEvent(MotorEvent.KmBerubah(it)) },
                        label = { Text("Km sekarang") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                state.pesan?.takeIf { state.pesanGagal }?.let { KotakPesan(it, gagal = true) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(MotorEvent.Simpan) }, enabled = !state.sedangMenyimpan) {
                Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(MotorEvent.TutupForm) }) { Text("Batal") }
        }
    )
}

@Preview(showBackground = true, name = "Beranda")
@Composable
private fun MotorPreview() {
    GarasikuTheme {
        MotorContent(
            state = MotorUiState(daftar = ContohData.daftarMotor, sedangMemuat = false),
            onEvent = {},
            onBukaDetail = {}
        )
    }
}

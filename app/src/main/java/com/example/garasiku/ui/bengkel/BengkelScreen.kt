package com.example.garasiku.ui.bengkel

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
import com.example.garasiku.data.Bengkel
import com.example.garasiku.ui.komponen.ContohData
import com.example.garasiku.ui.komponen.JudulLayar
import com.example.garasiku.ui.komponen.KotakPesan
import com.example.garasiku.ui.theme.GarasikuTheme

/**
 * [LAYAR BENGKEL] daftar bengkel langganan.
 */
@Composable
fun BengkelScreen(viewModel: BengkelViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onEvent(BengkelEvent.Muat) }
    BengkelContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun BengkelContent(state: BengkelUiState, onEvent: (BengkelEvent) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            JudulLayar("Bengkel", "${state.daftar.size} bengkel langganan")

            if (!state.formTerbuka) {
                state.pesan?.let { KotakPesan(it, state.pesanGagal) }
            }

            when {
                state.sedangMemuat && state.daftar.isEmpty() -> CircularProgressIndicator()
                state.daftar.isEmpty() -> Text("Belum ada bengkel. Tekan tombol + untuk menambah.")
                else -> state.daftar.forEach { bengkel ->
                    KartuBengkel(
                        bengkel = bengkel,
                        onUbah = { onEvent(BengkelEvent.BukaFormUbah(bengkel)) },
                        onHapus = { onEvent(BengkelEvent.MintaHapus(bengkel)) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { onEvent(BengkelEvent.BukaFormTambah) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("+", style = MaterialTheme.typography.headlineSmall)
        }
    }

    if (state.formTerbuka) FormBengkel(state = state, onEvent = onEvent)

    state.bengkelAkanDihapus?.let { bengkel ->
        AlertDialog(
            onDismissRequest = { onEvent(BengkelEvent.BatalHapus) },
            title = { Text("Hapus ${bengkel.nama}?") },
            text = { Text("Catatan servis di bengkel ini tetap ada, hanya nama bengkelnya yang jadi kosong.") },
            confirmButton = { TextButton(onClick = { onEvent(BengkelEvent.KonfirmasiHapus) }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { onEvent(BengkelEvent.BatalHapus) }) { Text("Batal") } }
        )
    }
}

@Composable
private fun KartuBengkel(bengkel: Bengkel, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(bengkel.nama, fontWeight = FontWeight.SemiBold)
            if (bengkel.alamat.isNotBlank()) {
                Text(bengkel.alamat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (bengkel.noHp.isNotBlank()) {
                Text("📞 ${bengkel.noHp}", style = MaterialTheme.typography.bodySmall)
            }
            Row {
                TextButton(onClick = onUbah) { Text("Ubah") }
                TextButton(onClick = onHapus) { Text("Hapus") }
            }
        }
    }
}

@Composable
private fun FormBengkel(state: BengkelUiState, onEvent: (BengkelEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(BengkelEvent.TutupForm) },
        title = { Text(if (state.sedangMengedit) "Ubah bengkel" else "Tambah bengkel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.namaInput,
                    onValueChange = { onEvent(BengkelEvent.NamaBerubah(it)) },
                    label = { Text("Nama bengkel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.alamatInput,
                    onValueChange = { onEvent(BengkelEvent.AlamatBerubah(it)) },
                    label = { Text("Alamat (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.noHpInput,
                    onValueChange = { onEvent(BengkelEvent.NoHpBerubah(it)) },
                    label = { Text("No. HP (opsional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                state.pesan?.takeIf { state.pesanGagal }?.let { KotakPesan(it, gagal = true) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(BengkelEvent.Simpan) }, enabled = !state.sedangMenyimpan) {
                Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = { onEvent(BengkelEvent.TutupForm) }) { Text("Batal") } }
    )
}

@Preview(showBackground = true, name = "Bengkel")
@Composable
private fun BengkelPreview() {
    GarasikuTheme {
        BengkelContent(
            state = BengkelUiState(daftar = ContohData.bengkel, sedangMemuat = false),
            onEvent = {}
        )
    }
}

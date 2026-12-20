package com.example.garasiku.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import com.example.garasiku.data.DetailKendaraan
import com.example.garasiku.data.Pengingat
import com.example.garasiku.data.ServisDetail
import com.example.garasiku.ui.komponen.ContohData
import com.example.garasiku.ui.komponen.KotakPesan
import com.example.garasiku.ui.komponen.formatAngka
import com.example.garasiku.ui.komponen.formatRupiah
import com.example.garasiku.ui.komponen.formatTanggal
import com.example.garasiku.ui.theme.GarasikuTheme

/**
 * [LAYAR DETAIL MOTOR] total biaya, jadwal servis berikutnya, dan riwayat servis.
 */
@Composable
fun DetailScreen(
    kendaraanId: Long,
    onKembali: () -> Unit,
    // key berbeda per motor supaya setiap motor punya ViewModel sendiri
    viewModel: DetailViewModel = viewModel(key = "detail-$kendaraanId")
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(kendaraanId) { viewModel.onEvent(DetailEvent.Muat(kendaraanId)) }
    DetailContent(state = state, onEvent = viewModel::onEvent, onKembali = onKembali)
}

@Composable
fun DetailContent(
    state: DetailUiState,
    onEvent: (DetailEvent) -> Unit,
    onKembali: () -> Unit
) {
    val detail = state.detail
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onKembali) { Text("← Kembali") }

            if (!state.adaFormTerbuka) {
                state.pesan?.let { KotakPesan(it, state.pesanGagal) }
            }

            when {
                detail == null && state.sedangMemuat -> CircularProgressIndicator()
                detail == null -> Text("Data motor tidak bisa dimuat.")
                else -> IsiDetail(detail = detail, onEvent = onEvent)
            }
        }

        if (detail != null) {
            FloatingActionButton(
                onClick = { onEvent(DetailEvent.BukaFormTambah) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }

    if (state.formServisTerbuka) FormServis(state = state, onEvent = onEvent)
    if (state.formKmTerbuka) FormKm(state = state, onEvent = onEvent)

    state.servisAkanDihapus?.let { servis ->
        AlertDialog(
            onDismissRequest = { onEvent(DetailEvent.BatalHapus) },
            title = { Text("Hapus catatan servis?") },
            text = { Text("${servis.jenis} · ${formatTanggal(servis.tanggal)} · ${formatRupiah(servis.biaya)}") },
            confirmButton = { TextButton(onClick = { onEvent(DetailEvent.KonfirmasiHapus) }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { onEvent(DetailEvent.BatalHapus) }) { Text("Batal") } }
        )
    }
}

@Composable
private fun IsiDetail(detail: DetailKendaraan, onEvent: (DetailEvent) -> Unit) {
    val motor = detail.kendaraan

    // Judul + km motor
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(motor.nama, style = MaterialTheme.typography.headlineSmall)
            Text(
                "${motor.platNomor} · ${motor.tahun} · ${formatAngka(motor.kmSekarang)} km",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = { onEvent(DetailEvent.BukaFormKm) }) { Text("Ubah km") }
    }

    // Kotak total biaya
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("Total biaya servis", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
        Text(
            formatRupiah(detail.totalBiaya),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text("${detail.jumlahServis} kali servis", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
    }

    // Jadwal servis berikutnya (hasil hitungan API Rust)
    Text("Jadwal servis berikutnya", style = MaterialTheme.typography.titleMedium)
    if (detail.pengingat.isEmpty()) {
        Text("Belum ada riwayat servis, jadi jadwal belum bisa dihitung.", style = MaterialTheme.typography.bodyMedium)
    } else {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                detail.pengingat.forEachIndexed { indeks, p ->
                    if (indeks > 0) HorizontalDivider()
                    BarisPengingat(p)
                }
            }
        }
    }

    // Riwayat servis
    Text("Riwayat servis", style = MaterialTheme.typography.titleMedium)
    if (detail.riwayat.isEmpty()) {
        Text("Belum ada catatan. Tekan tombol + untuk mencatat servis.")
    } else {
        detail.riwayat.forEach { servis ->
            KartuServis(
                servis = servis,
                onUbah = { onEvent(DetailEvent.BukaFormUbah(servis)) },
                onHapus = { onEvent(DetailEvent.MintaHapus(servis)) }
            )
        }
    }
}

@Composable
private fun BarisPengingat(p: Pengingat) {
    val (teks, warna) = when (p.status) {
        "lewat" -> "lewat ${formatAngka(-p.sisaKm)} km" to MaterialTheme.colorScheme.error
        "segera" -> "sisa ${formatAngka(p.sisaKm)} km" to MaterialTheme.colorScheme.tertiary
        else -> "sisa ${formatAngka(p.sisaKm)} km" to MaterialTheme.colorScheme.onSurface
    }
    Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(p.jenis)
            Text(
                "Terakhir ${formatAngka(p.kmTerakhir)} km · tiap ${formatAngka(p.intervalKm)} km",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(teks, color = warna, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun KartuServis(servis: ServisDetail, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(servis.jenis, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(formatRupiah(servis.biaya), fontWeight = FontWeight.SemiBold)
            }
            Text(
                "${formatTanggal(servis.tanggal)} · ${formatAngka(servis.km)} km · ${servis.bengkel ?: "Tanpa bengkel"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (servis.catatan.isNotBlank()) {
                Text(servis.catatan, modifier = Modifier.padding(top = 4.dp))
            }
            Row {
                TextButton(onClick = onUbah) { Text("Ubah") }
                TextButton(onClick = onHapus) { Text("Hapus") }
            }
        }
    }
}

/** Dialog form tambah / ubah servis. Jenis & bengkel dipilih lewat chip. */
@Composable
private fun FormServis(state: DetailUiState, onEvent: (DetailEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(DetailEvent.TutupFormServis) },
        title = { Text(if (state.sedangMengeditServis) "Ubah servis" else "Catat servis") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Jenis servis", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.daftarJenis.forEach { jenis ->
                        FilterChip(
                            selected = jenis.id == state.jenisIdInput,
                            onClick = { onEvent(DetailEvent.JenisDipilih(jenis.id)) },
                            label = { Text(jenis.nama) }
                        )
                    }
                }

                Text("Bengkel", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = state.bengkelIdInput == null,
                        onClick = { onEvent(DetailEvent.BengkelDipilih(null)) },
                        label = { Text("Tanpa bengkel") }
                    )
                    state.daftarBengkel.forEach { bengkel ->
                        FilterChip(
                            selected = bengkel.id == state.bengkelIdInput,
                            onClick = { onEvent(DetailEvent.BengkelDipilih(bengkel.id)) },
                            label = { Text(bengkel.nama) }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.tanggalInput,
                    onValueChange = { onEvent(DetailEvent.TanggalBerubah(it)) },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.kmInput,
                        onValueChange = { onEvent(DetailEvent.KmBerubah(it)) },
                        label = { Text("Km") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.biayaInput,
                        onValueChange = { onEvent(DetailEvent.BiayaBerubah(it)) },
                        label = { Text("Biaya (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = state.catatanInput,
                    onValueChange = { onEvent(DetailEvent.CatatanBerubah(it)) },
                    label = { Text("Catatan (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                state.pesan?.takeIf { state.pesanGagal }?.let { KotakPesan(it, gagal = true) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEvent(DetailEvent.SimpanServis) }, enabled = !state.sedangMenyimpan) {
                Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = { onEvent(DetailEvent.TutupFormServis) }) { Text("Batal") } }
    )
}

/** Dialog ubah km motor (dipakai saat speedometer bertambah). */
@Composable
private fun FormKm(state: DetailUiState, onEvent: (DetailEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(DetailEvent.TutupFormKm) },
        title = { Text("Km motor sekarang") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Lihat angka di speedometer, lalu isi di sini. Jadwal servis akan dihitung ulang.")
                OutlinedTextField(
                    value = state.kmBaruInput,
                    onValueChange = { onEvent(DetailEvent.KmBaruBerubah(it)) },
                    label = { Text("Km") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                state.pesan?.takeIf { state.pesanGagal }?.let { KotakPesan(it, gagal = true) }
            }
        },
        confirmButton = { TextButton(onClick = { onEvent(DetailEvent.SimpanKm) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = { onEvent(DetailEvent.TutupFormKm) }) { Text("Batal") } }
    )
}

@Preview(showBackground = true, name = "Detail motor")
@Composable
private fun DetailPreview() {
    GarasikuTheme {
        DetailContent(
            state = DetailUiState(kendaraanId = 1, detail = ContohData.detailBeat, sedangMemuat = false),
            onEvent = {},
            onKembali = {}
        )
    }
}

package com.example.garasiku.ui.statistik

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.garasiku.data.BiayaBulan
import com.example.garasiku.data.Statistik
import com.example.garasiku.ui.komponen.ContohData
import com.example.garasiku.ui.komponen.JudulLayar
import com.example.garasiku.ui.komponen.KotakPesan
import com.example.garasiku.ui.komponen.formatRupiah
import com.example.garasiku.ui.theme.GarasikuTheme

/**
 * [LAYAR STATISTIK] pengeluaran servis per tahun, per bulan, dan per jenis.
 */
@Composable
fun StatistikScreen(viewModel: StatistikViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onEvent(StatistikEvent.Muat) }
    StatistikContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun StatistikContent(state: StatistikUiState, onEvent: (StatistikEvent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        JudulLayar("Statistik", "Pengeluaran servis semua motor")

        // Pemilih tahun: ‹ 2026 ›
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { onEvent(StatistikEvent.TahunSebelumnya) }) { Text("‹ Sebelumnya") }
            Text(
                "${state.tahun}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onEvent(StatistikEvent.TahunBerikutnya) }) { Text("Berikutnya ›") }
        }

        state.pesan?.let { KotakPesan(it, gagal = true) }

        val data = state.data
        when {
            data == null && state.sedangMemuat -> CircularProgressIndicator()
            data == null -> Text("Statistik belum bisa dimuat.")
            else -> IsiStatistik(data)
        }
    }
}

@Composable
private fun IsiStatistik(data: Statistik) {
    // Total setahun
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text("Total tahun ${data.tahun}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
        Text(
            formatRupiah(data.totalBiaya),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text("${data.jumlahServis} kali servis", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
    }

    // Grafik batang per bulan
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Per bulan", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            GrafikBulan(data.perBulan)
        }
    }

    // Daftar per jenis servis
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Per jenis servis", fontWeight = FontWeight.SemiBold)
            if (data.perJenis.isEmpty()) {
                Text("Belum ada servis di tahun ini.", modifier = Modifier.padding(top = 8.dp))
            }
            data.perJenis.forEachIndexed { indeks, jenis ->
                if (indeks > 0) HorizontalDivider()
                Row(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("${jenis.jenis} (${jenis.jumlah}x)", modifier = Modifier.weight(1f))
                    Text(formatRupiah(jenis.total), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Grafik batang sederhana tanpa library: tinggi setiap batang = total bulan itu / total terbesar.
 */
@Composable
private fun GrafikBulan(perBulan: List<BiayaBulan>) {
    val terbesar = perBulan.maxOfOrNull { it.total }?.takeIf { it > 0 } ?: 1L
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        perBulan.forEach { bulan ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                val tinggi = bulan.total.toFloat() / terbesar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (tinggi > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(tinggi)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        )
                    }
                }
                Text(bulan.namaBulan, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Preview(showBackground = true, name = "Statistik")
@Composable
private fun StatistikPreview() {
    GarasikuTheme {
        StatistikContent(
            state = StatistikUiState(tahun = 2026, data = ContohData.statistik, sedangMemuat = false),
            onEvent = {}
        )
    }
}

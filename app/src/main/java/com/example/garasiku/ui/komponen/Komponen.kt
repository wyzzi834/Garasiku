package com.example.garasiku.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Komponen & fungsi bantu yang dipakai di banyak layar.
 */

private val localeIndonesia: Locale = Locale.forLanguageTag("id-ID")

/** 285000 -> "Rp 285.000" */
fun formatRupiah(nilai: Long): String =
    "Rp " + NumberFormat.getNumberInstance(localeIndonesia).format(nilai)

/** 12600 -> "12.600" */
fun formatAngka(nilai: Int): String =
    NumberFormat.getNumberInstance(localeIndonesia).format(nilai)

/** "2026-12-10" -> "10 Des 2026". Kalau format salah, teks aslinya yang ditampilkan. */
fun formatTanggal(tanggal: String): String = runCatching {
    val masuk = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val keluar = SimpleDateFormat("dd MMM yyyy", localeIndonesia)
    keluar.format(masuk.parse(tanggal)!!)
}.getOrDefault(tanggal)

/** Tanggal hari ini dalam format API: "2026-12-20" */
fun tanggalHariIni(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** Cek tanggal valid dan berformat yyyy-MM-dd. */
fun tanggalValid(tanggal: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(tanggal)) return false
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    return runCatching { format.parse(tanggal) }.isSuccess
}

fun tahunSekarang(): Int = Calendar.getInstance().get(Calendar.YEAR)

/** Pesan berhasil (biru) atau gagal (merah) di bawah judul layar. */
@Composable
fun KotakPesan(pesan: String, gagal: Boolean, modifier: Modifier = Modifier) {
    val latar = if (gagal) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    val teks = if (gagal) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Text(
        text = pesan,
        color = teks,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .fillMaxWidth()
            .background(latar, RoundedCornerShape(12.dp))
            .padding(12.dp)
    )
}

/** Warna & teks label status pengingat. */
data class GayaStatus(val teks: String, val latar: Color, val warnaTeks: Color)

fun gayaStatus(status: String?): GayaStatus = when (status) {
    "lewat" -> GayaStatus("Segera servis", Color(0xFFFFDAD6), Color(0xFF93000A))
    "segera" -> GayaStatus("Hampir waktunya", Color(0xFFFFE8C2), Color(0xFF6B4500))
    "aman" -> GayaStatus("Aman", Color(0xFFC8F0D2), Color(0xFF0B5223))
    else -> GayaStatus("Belum ada servis", Color(0xFFE3E2EA), Color(0xFF44464F))
}

/** Label kecil berwarna, misalnya "Segera servis". */
@Composable
fun LabelStatus(status: String?, modifier: Modifier = Modifier) {
    val gaya = gayaStatus(status)
    Text(
        text = gaya.teks,
        color = gaya.warnaTeks,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(gaya.latar, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** Judul besar + subjudul di atas setiap layar. */
@Composable
fun JudulLayar(judul: String, subjudul: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(judul, style = MaterialTheme.typography.headlineSmall)
        Text(
            subjudul,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

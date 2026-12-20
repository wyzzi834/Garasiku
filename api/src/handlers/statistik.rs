// =====================================================================
// handlers/statistik.rs - STATISTIK PENGELUARAN SERVIS
//
//   GET /statistik?tahun=2026
// =====================================================================

use axum::{
    extract::{Query, State},
    Json,
};
use chrono::Datelike;
use sqlx::PgPool;

use crate::error::Hasil;
use crate::models::{BiayaBulan, BiayaJenis, RingkasanBiaya, Statistik, StatistikQuery, TotalBulan};

const NAMA_BULAN: [&str; 12] = [
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des",
];

/// [STATISTIK] GET /statistik?tahun=2026
/// Kalau tahun tidak diisi, dipakai tahun sekarang.
pub async fn ringkasan(
    State(pool): State<PgPool>,
    Query(query): Query<StatistikQuery>,
) -> Hasil<Statistik> {
    let tahun = query.tahun.unwrap_or_else(|| chrono::Local::now().year());

    // 1. Total biaya & jumlah servis dalam setahun
    let total = sqlx::query_as::<_, RingkasanBiaya>(
        "SELECT COUNT(*) AS jumlah_servis, COALESCE(SUM(biaya), 0)::bigint AS total_biaya
         FROM servis WHERE EXTRACT(YEAR FROM tanggal)::int = $1",
    )
    .bind(tahun)
    .fetch_one(&pool)
    .await?;

    // 2. Total biaya per bulan (GROUP BY bulan). Hanya bulan yang ada servisnya.
    let ada_data = sqlx::query_as::<_, TotalBulan>(
        "SELECT EXTRACT(MONTH FROM tanggal)::int AS bulan, COALESCE(SUM(biaya), 0)::bigint AS total
         FROM servis WHERE EXTRACT(YEAR FROM tanggal)::int = $1
         GROUP BY 1 ORDER BY 1",
    )
    .bind(tahun)
    .fetch_all(&pool)
    .await?;

    // Lengkapi menjadi 12 bulan: bulan tanpa servis diisi 0 supaya grafik selalu utuh
    let per_bulan: Vec<BiayaBulan> = (1..=12)
        .map(|bulan| BiayaBulan {
            bulan,
            nama_bulan: NAMA_BULAN[(bulan - 1) as usize].to_string(),
            total: ada_data
                .iter()
                .find(|b| b.bulan == bulan)
                .map(|b| b.total)
                .unwrap_or(0),
        })
        .collect();

    // 3. Total biaya per jenis servis (JOIN + GROUP BY), terbesar di atas
    let per_jenis = sqlx::query_as::<_, BiayaJenis>(
        "SELECT j.nama AS jenis, COUNT(*) AS jumlah, COALESCE(SUM(s.biaya), 0)::bigint AS total
         FROM servis s
         JOIN jenis_servis j ON j.id = s.jenis_id
         WHERE EXTRACT(YEAR FROM s.tanggal)::int = $1
         GROUP BY j.nama
         ORDER BY total DESC",
    )
    .bind(tahun)
    .fetch_all(&pool)
    .await?;

    Ok(Json(Statistik {
        tahun,
        total_biaya: total.total_biaya,
        jumlah_servis: total.jumlah_servis,
        per_bulan,
        per_jenis,
    }))
}

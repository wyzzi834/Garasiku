# Garasiku: Buku Servis Motor Digital

Aplikasi Android untuk mencatat servis motor, mengingatkan jadwal servis berdasarkan kilometer,
dan menampilkan statistik pengeluaran.

```
Android (Kotlin + Compose + Retrofit)  →  REST API (Rust + axum + sqlx)  →  Supabase (PostgreSQL)
           "wajah"                                "otak"                        "lemari data"
```

---

## 1. Struktur folder

```
Garasiku/
├── app/                                  ← APLIKASI ANDROID (Kotlin)
│   └── src/main/java/com/example/garasiku/
│       ├── MainActivity.kt               titik masuk, memasang tema + GarasikuApp
│       ├── data/                         ── LAPISAN DATA ──
│       │   ├── Model.kt                  bentuk JSON (data class)
│       │   ├── ApiService.kt             daftar endpoint (@GET, @POST, ...)
│       │   ├── ApiClient.kt              alamat server (BASE_URL) + Retrofit
│       │   └── GarasikuRepository.kt     pintu data untuk ViewModel + pesan error
│       └── ui/                           ── LAPISAN TAMPILAN ──
│           ├── GarasikuApp.kt            navigasi 3 tab + layar detail
│           ├── motor/                    tab Motor (beranda)
│           │   ├── MotorUiState.kt         isi layar
│           │   ├── MotorEvent.kt           aksi pengguna
│           │   ├── MotorViewModel.kt       logika + panggil repository
│           │   └── MotorScreen.kt          tampilan Compose
│           ├── detail/                   detail motor: pengingat, riwayat, form servis
│           ├── bengkel/                  tab Bengkel
│           ├── statistik/                tab Statistik + grafik
│           ├── komponen/                 format rupiah/tanggal, label status, data preview
│           └── theme/                    warna & huruf
│
├── api/                                  ← REST API (Rust)
│   ├── Cargo.toml                        daftar library
│   ├── .env.example                      contoh isi .env (alamat database)
│   └── src/
│       ├── main.rs                       start server + DAFTAR ROUTE
│       ├── db.rs                         koneksi ke Supabase
│       ├── models.rs                     bentuk data (struct)
│       ├── error.rs                      error → JSON {"pesan": "..."}
│       └── handlers/                     isi setiap endpoint
│           ├── kendaraan.rs              CRUD motor + PENGINGAT SERVIS
│           ├── jenis_servis.rs           CRUD jenis servis
│           ├── bengkel.rs                CRUD bengkel
│           ├── servis.rs                 CRUD servis (pakai transaksi)
│           └── statistik.rs              statistik per bulan & per jenis
│
└── database/
    ├── schema.sql                        membuat 4 tabel + data jenis servis
    └── data-contoh.sql                   data demo (opsional)
```

Setiap fitur Android memakai pola yang sama: **UiState → Event → ViewModel → Screen**.
Kalau paham satu folder (misalnya `motor/`), folder lain tinggal mengikuti.

---

## 2. Database (4 tabel)

| Tabel | Isi | Relasi |
|---|---|---|
| `kendaraan` | nama, plat_nomor (unik), tahun, km_sekarang | — |
| `jenis_servis` | nama, interval_km (jarak servis) | — |
| `bengkel` | nama, alamat, no_hp | — |
| `servis` | tanggal, km, biaya, catatan | `kendaraan_id` → kendaraan (CASCADE)<br>`jenis_id` → jenis_servis (RESTRICT)<br>`bengkel_id` → bengkel (SET NULL) |

- **CASCADE**: motor dihapus → semua catatan servisnya ikut terhapus.
- **RESTRICT**: jenis servis tidak bisa dihapus kalau masih dipakai.
- **SET NULL**: bengkel dihapus → catatan servis tetap ada, kolom bengkel jadi kosong.

---

## 3. Daftar endpoint REST

| Method | Alamat | Fungsi | File Rust |
|---|---|---|---|
| GET | `/kendaraan` | daftar motor + pengingat terdekat | `kendaraan.rs` → `daftar` |
| POST | `/kendaraan` | tambah motor | `kendaraan.rs` → `tambah` |
| GET | `/kendaraan/{id}` | detail + pengingat + riwayat | `kendaraan.rs` → `detail` |
| PUT | `/kendaraan/{id}` | ubah motor | `kendaraan.rs` → `ubah` |
| PATCH | `/kendaraan/{id}/km` | ubah km saja | `kendaraan.rs` → `ubah_km` |
| DELETE | `/kendaraan/{id}` | hapus motor | `kendaraan.rs` → `hapus` |
| GET/POST | `/jenis-servis` | daftar / tambah jenis | `jenis_servis.rs` |
| PUT/DELETE | `/jenis-servis/{id}` | ubah / hapus jenis | `jenis_servis.rs` |
| GET/POST | `/bengkel` | daftar / tambah bengkel | `bengkel.rs` |
| PUT/DELETE | `/bengkel/{id}` | ubah / hapus bengkel | `bengkel.rs` |
| POST | `/servis` | catat servis | `servis.rs` → `tambah` |
| PUT/DELETE | `/servis/{id}` | ubah / hapus servis | `servis.rs` |
| GET | `/statistik?tahun=2026` | statistik setahun | `statistik.rs` → `ringkasan` |

Kode status yang dipakai: `200` OK, `201` Created (data baru), `400` isian salah,
`404` tidak ditemukan, `409` konflik (data kembar / masih dipakai), `500` error server.

---

## 4. Alur penyambungan kode (contoh: mencatat servis)

```
[Tombol Simpan]     ui/detail/DetailScreen.kt     onEvent(DetailEvent.SimpanServis)
       ↓
[ViewModel]         ui/detail/DetailViewModel.kt  simpanServis(): validasi isian
       ↓
[Repository]        data/GarasikuRepository.kt    tambahServis(input)
       ↓
[Retrofit]          data/ApiService.kt            @POST("servis")
       ↓  HTTP POST http://10.0.2.2:3000/servis  + body JSON
[Route]             api/src/main.rs               .route("/servis", post(servis::tambah))
       ↓
[Handler]           api/src/handlers/servis.rs    tambah(): validasi + TRANSAKSI
       ↓  INSERT INTO servis ... ; UPDATE kendaraan SET km_sekarang = GREATEST(...)
[Supabase]          tabel servis & kendaraan
       ↑  JSON balasan (201 Created) naik lagi → ViewModel memuat ulang → layar berubah
```

---

## 5. Cara menjalankan

### a. Siapkan database (sekali saja)
1. Buat project di [supabase.com](https://supabase.com).
2. Buka **SQL Editor**, tempel isi `database/schema.sql`, lalu klik **Run**.
3. (Opsional, untuk demo) jalankan juga `database/data-contoh.sql`.

### b. Jalankan API Rust
1. Salin `api/.env.example` menjadi `api/.env`.
2. Di Supabase: tombol **Connect** → pilih **Session pooler** → salin URI → tempel ke `DATABASE_URL`
   dan ganti `[YOUR-PASSWORD]` dengan password database.
3. Di terminal (Android Studio: Alt+F12):
   ```
   cd api
   cargo run
   ```
   Tunggu tulisan `Garasiku API jalan di http://localhost:3000`.
   Compile pertama kali butuh beberapa menit dan internet untuk mengunduh library.
4. Cek di browser: buka `http://localhost:3000/kendaraan`, harus muncul data JSON.

### c. Jalankan aplikasi Android
1. Buka folder `Garasiku` di Android Studio, tunggu Gradle sync.
2. Klik **▶ Run** ke emulator.
3. Emulator memanggil API lewat `http://10.0.2.2:3000/` (sudah diatur di `ApiClient.kt`).
   Kalau memakai HP asli, ganti `BASE_URL` dengan IP laptop (cek dengan `ipconfig`).

> Panel kiri Android Studio: ganti tampilan **Android ▾** menjadi **Project ▾** supaya folder
> `api/` dan `database/` terlihat.

---

## 6. Peta kode: "kalau ditanya X, buka file Y"

| Pertanyaan | File | Cari (Ctrl+F / Ctrl+Shift+F) |
|---|---|---|
| Endpoint dan route didaftarkan di mana? | `api/src/main.rs` | `DAFTAR ROUTE` |
| Koneksi ke Supabase | `api/src/db.rs` | `KONEKSI DATABASE` |
| Rumus pengingat servis | `api/src/handlers/kendaraan.rs` | `PENGINGAT SERVIS` |
| Transaksi database | `api/src/handlers/servis.rs` | `TRANSAKSI` |
| Query JOIN 3 tabel | `api/src/handlers/kendaraan.rs` | `LEFT JOIN bengkel` |
| Query GROUP BY statistik | `api/src/handlers/statistik.rs` | `GROUP BY` |
| Error diubah jadi JSON | `api/src/error.rs` | `ERROR -> JSON` |
| Log request di terminal | `api/src/main.rs` | `LOG REQUEST` |
| Relasi / foreign key | `database/schema.sql` | `references` |
| Alamat API di Android | `app/.../data/ApiClient.kt` | `BASE_URL` |
| Daftar endpoint di Android | `app/.../data/ApiService.kt` | `DAFTAR ENDPOINT` |
| JSON snake_case ↔ camelCase | `app/.../data/ApiClient.kt` | `LOWER_CASE_WITH_UNDERSCORES` |
| Pesan "tidak bisa terhubung" | `app/.../data/GarasikuRepository.kt` | `PESAN ERROR` |
| Validasi form motor | `app/.../ui/motor/MotorViewModel.kt` | `tidak boleh kosong` |
| Navigasi tab | `app/.../ui/GarasikuApp.kt` | `NAVIGASI` |
| Grafik batang | `app/.../ui/statistik/StatistikScreen.kt` | `GrafikBulan` |
| Izin internet & http | `app/src/main/AndroidManifest.xml` | `INTERNET` |

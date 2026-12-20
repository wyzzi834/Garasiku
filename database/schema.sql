-- =====================================================================
-- GARASIKU - struktur database (4 tabel)
-- Cara pakai: Supabase > SQL Editor > New query > tempel isi file ini > Run
-- =====================================================================

-- [TABEL 1] kendaraan: motor milik pengguna
create table kendaraan (
    id          bigint generated always as identity primary key,
    nama        text    not null,                     -- contoh: Honda Beat
    plat_nomor  text    not null unique,              -- unik: plat tidak boleh kembar
    tahun       integer not null,
    km_sekarang integer not null default 0 check (km_sekarang >= 0),
    dibuat_pada timestamptz not null default now()
);

-- [TABEL 2] jenis_servis: daftar jenis servis + jaraknya (dasar pengingat)
create table jenis_servis (
    id          bigint generated always as identity primary key,
    nama        text    not null unique,              -- contoh: Ganti oli
    interval_km integer not null check (interval_km > 0) -- contoh: 2000 = tiap 2.000 km
);

-- [TABEL 3] bengkel: tempat servis langganan
create table bengkel (
    id     bigint generated always as identity primary key,
    nama   text not null,
    alamat text not null default '',
    no_hp  text not null default ''
);

-- [TABEL 4] servis: catatan setiap kali motor diservis.
-- Tabel ini MENGHUBUNGKAN 3 tabel lain lewat foreign key.
create table servis (
    id           bigint generated always as identity primary key,

    -- motor dihapus -> semua catatan servisnya ikut terhapus
    kendaraan_id bigint not null references kendaraan(id) on delete cascade,

    -- jenis servis tidak boleh dihapus kalau masih dipakai catatan servis
    jenis_id     bigint not null references jenis_servis(id) on delete restrict,

    -- bengkel boleh kosong; kalau bengkel dihapus, catatan tetap ada (bengkel jadi kosong)
    bengkel_id   bigint references bengkel(id) on delete set null,

    tanggal      date    not null default current_date,
    km           integer not null check (km >= 0),   -- km motor saat diservis
    biaya        bigint  not null check (biaya >= 0), -- rupiah, tanpa desimal
    catatan      text    not null default '',
    dibuat_pada  timestamptz not null default now()
);

-- Index supaya pencarian riwayat per motor / per jenis tetap cepat
create index idx_servis_kendaraan on servis(kendaraan_id);
create index idx_servis_jenis     on servis(jenis_id);

-- Data awal jenis servis (wajib, dipakai form servis di aplikasi)
insert into jenis_servis (nama, interval_km) values
    ('Ganti oli',        2000),
    ('Servis CVT',       8000),
    ('Ganti kampas rem', 5000),
    ('Ganti busi',       8000),
    ('Servis rutin',     4000);

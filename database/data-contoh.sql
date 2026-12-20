-- =====================================================================
-- GARASIKU - data contoh untuk demo (opsional)
-- Jalankan SETELAH schema.sql. Isinya 2 motor, 2 bengkel, 4 catatan servis.
-- Hasilnya: Honda Beat muncul dengan peringatan "Ganti oli lewat 150 km".
-- =====================================================================

insert into bengkel (nama, alamat, no_hp) values
    ('AHASS Sidoarjo', 'Jl. Pahlawan No. 10, Sidoarjo', '081234567890'),
    ('Bengkel Jaya',   'Jl. Mojopahit No. 5, Sidoarjo', '085678901234');

insert into kendaraan (nama, plat_nomor, tahun, km_sekarang) values
    ('Honda Beat',  'W 1234 AB', 2019, 12600),
    ('Yamaha NMAX', 'L 5678 CD', 2022, 4200);

-- Subquery dipakai supaya tidak perlu hafal id (id dibuat otomatis oleh database)
insert into servis (kendaraan_id, jenis_id, bengkel_id, tanggal, km, biaya, catatan) values
    ((select id from kendaraan where plat_nomor = 'W 1234 AB'),
     (select id from jenis_servis where nama = 'Ganti oli'),
     (select id from bengkel where nama = 'AHASS Sidoarjo'),
     '2026-10-01', 10450, 55000, 'Oli MPX 0,8 L'),

    ((select id from kendaraan where plat_nomor = 'W 1234 AB'),
     (select id from jenis_servis where nama = 'Servis CVT'),
     (select id from bengkel where nama = 'Bengkel Jaya'),
     '2026-11-02', 11900, 150000, 'Ganti roller'),

    ((select id from kendaraan where plat_nomor = 'W 1234 AB'),
     (select id from jenis_servis where nama = 'Ganti kampas rem'),
     (select id from bengkel where nama = 'AHASS Sidoarjo'),
     '2026-09-15', 10300, 80000, ''),

    ((select id from kendaraan where plat_nomor = 'L 5678 CD'),
     (select id from jenis_servis where nama = 'Ganti oli'),
     (select id from bengkel where nama = 'AHASS Sidoarjo'),
     '2026-10-20', 3000, 70000, 'Oli Yamalube');

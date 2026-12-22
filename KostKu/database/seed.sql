-- ============================================================
-- Seed Data Awal KostKu (Sesuai SRS v1.2)
-- Password demo:
--   Pemilik (silvi@kostku.id)   : pemilik123
--   Penyewa (fikrii@kostku.id)  : penyewa123
--   Penyewa (radika@kostku.id)  : penyewa123
-- ============================================================

USE kostku_db;

-- Reset data jika dijalankan ulang
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE PEMBAYARAN;
TRUNCATE TABLE SEWA;
TRUNCATE TABLE KAMAR_FASILITAS;
TRUNCATE TABLE FASILITAS;
TRUNCATE TABLE KAMAR;
TRUNCATE TABLE USER;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Data USER (Password sudah di-hash SHA-256)
INSERT INTO USER (nama, email, password, noHp, roleUser, fotoUser) VALUES
('Silvi Nurfazri', 'silvi@kostku.id', '19412f55c5fec07a10b4702cd19103f93ac1039b6c7a163c05d3b823f497d4ab', '081234567890', 'PEMILIK', 'uploads/profil/silvi.jpg'),
('Fikrii Abdillah', 'fikrii@kostku.id', 'bb8eef8dd8888b313f5c579f716e4377708d879ef98890947776563e64993af2', '081298765432', 'PENYEWA', 'uploads/profil/fikrii.jpg'),
('Radika Putra', 'radika@kostku.id', 'bb8eef8dd8888b313f5c579f716e4377708d879ef98890947776563e64993af2', '085612345678', 'PENYEWA', NULL);

-- 2. Data KAMAR (Pemilik = idUser 1)
INSERT INTO KAMAR (nomorKamar, hargaPerBulan, deskripsi, statusKamar, statusSewa, idUser_pemilik) VALUES
('A-01', 800000.00, 'Kamar lantai 1 menghadap taman, ventilasi baik', 'TERISI', 'AKTIF', 1),
('A-02', 850000.00, 'Kamar lantai 1 dekat ruang tamu bersama', 'KOSONG', 'TERSEDIA', 1),
('A-03', 1000000.00, 'Kamar lantai 2 ukuran luas dengan jendela besar', 'KOSONG', 'TERSEDIA', 1),
('B-01', 1200000.00, 'Kamar lantai 2 tipe VIP lengkap dengan AC', 'KOSONG', 'MENUNGGU_VERIFIKASI', 1),
('B-02', 950000.00, 'Kamar lantai 2 nyaman dan tenang untuk belajar', 'KOSONG', 'TERSEDIA', 1);

-- 3. Data FASILITAS
INSERT INTO FASILITAS (namaFasilitas, keterangan) VALUES
('Kasur & Lemari', 'Kasur springbed single dan lemari pakaian 2 pintu'),
('Wi-Fi 50 Mbps', 'Akses internet cepat 24 jam'),
('Kamar Mandi Dalam', 'Kamar mandi pribadi lengkap dengan shower dan kloset duduk'),
('AC', 'Pendingin ruangan 1/2 PK'),
('Meja Belajar', 'Meja belajar dan kursi ergonomis');

-- 4. Data KAMAR_FASILITAS
INSERT INTO KAMAR_FASILITAS (idKamar, idFasilitas) VALUES
(1, 1), (1, 2), (1, 5),
(2, 1), (2, 2), (2, 3),
(3, 1), (3, 2), (3, 3), (3, 5),
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5),
(5, 1), (5, 2), (5, 5);

-- 5. Data SEWA
-- Sewa 1: Fikrii menyewa kamar A-01 selama 12 bulan (2 termin x 6 bulan)
-- Sewa 2: Radika mengajukan sewa kamar B-01 selama 1 bulan (1 termin lunas, menunggu verifikasi)
INSERT INTO SEWA (idUser_penyewa, idKamar, tanggalSewa, durasiSewa) VALUES
(2, 1, '2026-12-01', 12),
(3, 4, '2026-12-15', 1);

-- 6. Data PEMBAYARAN (Per termin)
INSERT INTO PEMBAYARAN (
    idSewa, terminKe, jumlahBulanDibayar, tanggalJatuhTempo,
    tanggalBayar, buktiBayar, nominal, statusVerifikasi, keterangan
) VALUES
-- Termin 1 untuk Sewa 1 (sudah VALID -> menjadi pemasukan)
(1, 1, 6, '2026-12-01', '2026-12-01 10:15:00', 'uploads/bukti/sewa1_termin1.jpg', 4800000.00, 'VALID', 'Transfer BCA diterima, lunas termin 1'),
-- Termin 2 untuk Sewa 1 (BELUM_DIBAYAR)
(1, 2, 6, '2027-06-01', NULL, NULL, 4800000.00, 'BELUM_DIBAYAR', NULL),
-- Termin 1 untuk Sewa 2 (PENDING -> siap diverifikasi Pemilik)
(2, 1, 1, '2026-12-15', '2026-12-15 14:30:00', 'uploads/bukti/sewa2_termin1.jpg', 1200000.00, 'PENDING', NULL);

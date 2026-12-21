-- ============================================================
-- Schema Database KostKu (Sesuai SRS v1.2)
-- 6 Tabel Utama: USER, KAMAR, FASILITAS, KAMAR_FASILITAS, SEWA, PEMBAYARAN
-- ============================================================

CREATE DATABASE IF NOT EXISTS kostku_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kostku_db;

-- Hapus tabel jika ingin reset bersih (urutan memperhatikan foreign key)
DROP TABLE IF EXISTS PEMBAYARAN;
DROP TABLE IF EXISTS SEWA;
DROP TABLE IF EXISTS KAMAR_FASILITAS;
DROP TABLE IF EXISTS FASILITAS;
DROP TABLE IF EXISTS KAMAR;
DROP TABLE IF EXISTS USER;

-- 1. Tabel USER
CREATE TABLE USER (
    idUser      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    noHp        VARCHAR(20)  NULL,
    roleUser    VARCHAR(20)  NOT NULL,
    fotoUser    VARCHAR(255) NULL,
    CONSTRAINT chk_user_role CHECK (roleUser IN ('PEMILIK', 'PENYEWA'))
);

-- 2. Tabel KAMAR
CREATE TABLE KAMAR (
    idKamar         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nomorKamar      VARCHAR(20)    NOT NULL UNIQUE,
    hargaPerBulan   DECIMAL(12, 2) NOT NULL,
    deskripsi       TEXT           NULL,
    statusKamar     VARCHAR(20)    NOT NULL DEFAULT 'KOSONG',
    statusSewa      VARCHAR(30)    NOT NULL DEFAULT 'TERSEDIA',
    idUser_pemilik  BIGINT         NOT NULL,
    CONSTRAINT chk_kamar_harga CHECK (hargaPerBulan > 0),
    CONSTRAINT chk_kamar_status CHECK (statusKamar IN ('KOSONG', 'TERISI')),
    CONSTRAINT chk_kamar_status_sewa CHECK (
        statusSewa IN ('TERSEDIA', 'MENUNGGU_PEMBAYARAN', 'MENUNGGU_VERIFIKASI', 'AKTIF', 'SELESAI', 'DITOLAK')
    ),
    CONSTRAINT fk_kamar_pemilik FOREIGN KEY (idUser_pemilik)
        REFERENCES USER(idUser)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 3. Tabel FASILITAS
CREATE TABLE FASILITAS (
    idFasilitas     BIGINT AUTO_INCREMENT PRIMARY KEY,
    namaFasilitas   VARCHAR(100) NOT NULL UNIQUE,
    keterangan      TEXT         NULL
);

-- 4. Tabel KAMAR_FASILITAS (Composite Primary Key)
CREATE TABLE KAMAR_FASILITAS (
    idKamar     BIGINT NOT NULL,
    idFasilitas BIGINT NOT NULL,
    PRIMARY KEY (idKamar, idFasilitas),
    CONSTRAINT fk_kf_kamar FOREIGN KEY (idKamar)
        REFERENCES KAMAR(idKamar)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_kf_fasilitas FOREIGN KEY (idFasilitas)
        REFERENCES FASILITAS(idFasilitas)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- 5. Tabel SEWA
CREATE TABLE SEWA (
    idSewa          BIGINT AUTO_INCREMENT PRIMARY KEY,
    idUser_penyewa  BIGINT NOT NULL,
    idKamar         BIGINT NOT NULL,
    tanggalSewa     DATE   NOT NULL,
    durasiSewa      INT    NOT NULL,
    CONSTRAINT chk_sewa_durasi CHECK (durasiSewa IN (1, 12)),
    CONSTRAINT fk_sewa_penyewa FOREIGN KEY (idUser_penyewa)
        REFERENCES USER(idUser)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_sewa_kamar FOREIGN KEY (idKamar)
        REFERENCES KAMAR(idKamar)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 6. Tabel PEMBAYARAN (Pembayaran per termin; UNIQUE gabungan idSewa + terminKe)
CREATE TABLE PEMBAYARAN (
    idBayar             BIGINT AUTO_INCREMENT PRIMARY KEY,
    idSewa              BIGINT           NOT NULL,
    terminKe            TINYINT UNSIGNED NOT NULL,
    jumlahBulanDibayar  TINYINT UNSIGNED NOT NULL,
    tanggalJatuhTempo   DATE             NOT NULL,
    tanggalBayar        DATETIME         NULL,
    buktiBayar          VARCHAR(255)     NULL,
    nominal             DECIMAL(12, 2)   NOT NULL,
    statusVerifikasi    VARCHAR(20)      NOT NULL DEFAULT 'BELUM_DIBAYAR',
    keterangan          TEXT             NULL,
    CONSTRAINT uq_pembayaran_sewa_termin UNIQUE (idSewa, terminKe),
    CONSTRAINT chk_pembayaran_termin CHECK (terminKe IN (1, 2)),
    CONSTRAINT chk_pembayaran_bulan CHECK (jumlahBulanDibayar IN (1, 6)),
    CONSTRAINT chk_pembayaran_nominal CHECK (nominal > 0),
    CONSTRAINT chk_pembayaran_status CHECK (
        statusVerifikasi IN ('BELUM_DIBAYAR', 'PENDING', 'VALID', 'DITOLAK')
    ),
    CONSTRAINT fk_pembayaran_sewa FOREIGN KEY (idSewa)
        REFERENCES SEWA(idSewa)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

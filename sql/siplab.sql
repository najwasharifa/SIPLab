-- ============================================================
-- SIPLab - Sistem Informasi Peminjaman Alat Laboratorium
-- Script MySQL 8 (InnoDB): DDL 5 tabel + data contoh
-- Cara pakai:  mysql -u root -p < sql/siplab.sql
-- ============================================================
DROP DATABASE IF EXISTS siplab;
CREATE DATABASE siplab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siplab;

-- 1) petugas (login; password disimpan sebagai hash SHA-256)
CREATE TABLE petugas (
    id        INT          NOT NULL AUTO_INCREMENT,
    username  VARCHAR(30)  NOT NULL,
    password  CHAR(64)     NOT NULL,
    nama      VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_petugas_username (username)
) ENGINE=InnoDB;

-- 2) anggota (kolom jenis: MAHASISWA / DOSEN)
--    nomor_induk = NIM atau NIDN, prodi_unit = prodi atau unit
CREATE TABLE anggota (
    id           INT          NOT NULL AUTO_INCREMENT,
    jenis        ENUM('MAHASISWA','DOSEN') NOT NULL,
    nama         VARCHAR(100) NOT NULL,
    no_hp        VARCHAR(15)  NOT NULL,
    nomor_induk  VARCHAR(20)  NOT NULL,
    prodi_unit   VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_anggota_nomor_induk (nomor_induk)
) ENGINE=InnoDB;

-- 3) alat (kolom jenis: ELEKTRONIK / NONELEKTRONIK); stok = jumlah tersedia
CREATE TABLE alat (
    kode   VARCHAR(20)  NOT NULL,
    nama   VARCHAR(100) NOT NULL,
    stok   INT          NOT NULL DEFAULT 0,
    jenis  ENUM('ELEKTRONIK','NONELEKTRONIK') NOT NULL,
    PRIMARY KEY (kode),
    CONSTRAINT ck_alat_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

-- 4) peminjaman (header transaksi)
CREATE TABLE peminjaman (
    no          VARCHAR(20) NOT NULL,
    tanggal     DATE        NOT NULL,
    id_anggota  INT         NOT NULL,
    id_petugas  INT         NOT NULL,
    status      ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    PRIMARY KEY (no),
    CONSTRAINT fk_pinjam_anggota FOREIGN KEY (id_anggota) REFERENCES anggota (id),
    CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas) REFERENCES petugas (id)
) ENGINE=InnoDB;

-- 5) detail_peminjaman (composition: ikut terhapus bersama header)
CREATE TABLE detail_peminjaman (
    id             INT         NOT NULL AUTO_INCREMENT,
    no_peminjaman  VARCHAR(20) NOT NULL,
    kode_alat      VARCHAR(20) NOT NULL,
    jumlah         INT         NOT NULL,
    tgl_kembali    DATE        NULL,
    denda          INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_detail_pinjam FOREIGN KEY (no_peminjaman) REFERENCES peminjaman (no) ON DELETE CASCADE,
    CONSTRAINT fk_detail_alat   FOREIGN KEY (kode_alat)     REFERENCES alat (kode),
    CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0)
) ENGINE=InnoDB;

-- ============================================================
-- DATA CONTOH
-- ============================================================

-- Login:  admin / admin123
INSERT INTO petugas (username, password, nama) VALUES
    ('admin',  SHA2('admin123', 256), 'Petugas Laboratorium'),
    ('petugas2', SHA2('petugas123', 256), 'Petugas Shift Sore');

INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES
    ('MAHASISWA', 'Andi Pratama',      '081234567801', '202251001',  'Sistem Informasi'),
    ('MAHASISWA', 'Siti Nurhaliza',    '081234567802', '202251002',  'Sistem Informasi'),
    ('MAHASISWA', 'Rudi Hartono',      '081234567803', '202251003',  'Teknik Informatika'),
    ('MAHASISWA', 'Dewi Lestari',      '081234567804', '202251004',  'Teknik Elektro'),
    ('DOSEN',     'Dr. Budi Santoso',  '081298765401', '0612345678', 'Fakultas Teknik'),
    ('DOSEN',     'Ir. Sari Wulandari','081298765402', '0623456789', 'Laboratorium Komputer');

-- stok = jumlah TERSEDIA saat ini (sudah dikurangi pinjaman yang masih aktif)
INSERT INTO alat (kode, nama, stok, jenis) VALUES
    ('ALT-001', 'Multimeter Digital', 10, 'ELEKTRONIK'),
    ('ALT-002', 'Osiloskop',           5, 'ELEKTRONIK'),
    ('ALT-003', 'Laptop Praktikum',    7, 'ELEKTRONIK'),
    ('ALT-004', 'Obeng Set',          12, 'NONELEKTRONIK'),
    ('ALT-005', 'Kabel Jumper',       30, 'NONELEKTRONIK'),
    ('ALT-006', 'Breadboard',         14, 'NONELEKTRONIK');

-- Transaksi 1: mahasiswa, KEMBALI, multimeter terlambat 1 hari (jatuh tempo 04-12, kembali 05-12)
INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES
    ('PJ-20261201-001', '2026-12-01', 1, 1, 'KEMBALI');
INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
    ('PJ-20261201-001', 'ALT-001', 1, '2026-12-05', 5000),   -- 1 hari x 1 x Rp5.000
    ('PJ-20261201-001', 'ALT-004', 1, '2026-12-04', 0);      -- tepat waktu

-- Transaksi 2: dosen, KEMBALI, terlambat 2 hari (jatuh tempo 12-12, kembali 14-12)
INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES
    ('PJ-20261205-001', '2026-12-05', 5, 1, 'KEMBALI');
INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
    ('PJ-20261205-001', 'ALT-002', 1, '2026-12-14', 10000),  -- 2 x 1 x Rp5.000
    ('PJ-20261205-001', 'ALT-005', 3, '2026-12-14', 12000);  -- 2 x 3 x Rp2.000

-- Transaksi 3: mahasiswa, masih DIPINJAM (jatuh tempo 19-12); stok sudah dikurangi di tabel alat
INSERT INTO peminjaman (no, tanggal, id_anggota, id_petugas, status) VALUES
    ('PJ-20261216-001', '2026-12-16', 2, 1, 'DIPINJAM');
INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
    ('PJ-20261216-001', 'ALT-003', 1, NULL, 0),
    ('PJ-20261216-001', 'ALT-006', 1, NULL, 0);

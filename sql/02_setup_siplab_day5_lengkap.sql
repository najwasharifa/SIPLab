-- SIPLab, Day 2. Tidak menghapus tabel/data lama.
CREATE DATABASE IF NOT EXISTS siplab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siplab;
CREATE TABLE IF NOT EXISTS petugas (
 id INT AUTO_INCREMENT PRIMARY KEY,
 username VARCHAR(50) NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,
 nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS anggota (
 id VARCHAR(20) PRIMARY KEY,
 nama VARCHAR(100) NOT NULL,
 no_hp VARCHAR(20) NOT NULL,
 jenis ENUM('MAHASISWA','DOSEN') NOT NULL,
 nim VARCHAR(30) NULL,
 prodi VARCHAR(100) NULL,
 nidn VARCHAR(30) NULL,
 unit VARCHAR(100) NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS alat (
 kode VARCHAR(20) PRIMARY KEY,
 nama VARCHAR(100) NOT NULL,
 jenis ENUM('ELEKTRONIK','NON_ELEKTRONIK') NOT NULL,
 stok INT NOT NULL CHECK (stok >= 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS peminjaman (
 no VARCHAR(30) PRIMARY KEY,
 tanggal DATE NOT NULL,
 anggota_id VARCHAR(20) NOT NULL,
 petugas_id INT NOT NULL,
 status ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
 FOREIGN KEY (anggota_id) REFERENCES anggota(id),
 FOREIGN KEY (petugas_id) REFERENCES petugas(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS detail_peminjaman (
 no_peminjaman VARCHAR(30) NOT NULL,
 kode_alat VARCHAR(20) NOT NULL,
 jumlah INT NOT NULL CHECK (jumlah > 0),
 tgl_kembali DATE NULL,
 denda BIGINT NOT NULL DEFAULT 0 CHECK (denda >= 0),
 PRIMARY KEY (no_peminjaman,kode_alat),
 FOREIGN KEY (no_peminjaman) REFERENCES peminjaman(no),
 FOREIGN KEY (kode_alat) REFERENCES alat(kode)
) ENGINE=InnoDB;

-- Akun demo lokal: demo / demo123 (password disimpan sebagai hash PBKDF2).
-- Data fiktif untuk uji; INSERT IGNORE tidak mengganti baris yang sudah ada.
INSERT IGNORE INTO petugas(username,password,nama) VALUES
('demo','210000:U0lQTGFiLWRlbW8tc2FsdA==:nAGP28nTqnLWTYR6q2800LPdx7/HdNbEwwo2L6oZzR4=','Petugas Demo');
INSERT IGNORE INTO anggota (id,nama,no_hp,jenis,nim,prodi,nidn,unit) VALUES
('AG001','Dina Demo','081234567890','MAHASISWA','M001','Sistem Informasi',NULL,NULL),
('AG002','Raka Demo','081234567891','DOSEN',NULL,NULL,'D001','Fakultas Teknik'),
('AG003','Nisa Demo','081234567892','MAHASISWA','M002','Sistem Informasi',NULL,NULL),
('AG004','Bayu Demo','081234567893','MAHASISWA','M003','Teknik Informatika',NULL,NULL),
('AG005','Sari Demo','081234567894','DOSEN',NULL,NULL,'D002','Fakultas Teknik');
INSERT IGNORE INTO alat(kode,nama,jenis,stok) VALUES
('ALT001','Multimeter','ELEKTRONIK',8),
('ALT002','Obeng','NON_ELEKTRONIK',12),
('ALT003','Osiloskop','ELEKTRONIK',3),
('ALT004','Tang','NON_ELEKTRONIK',10),
('ALT005','Kabel uji','NON_ELEKTRONIK',20);
-- Header/detail transaksi tetap kosong pada Day 2; data transaksi dibuat pada Day 4.
SHOW TABLES;
SELECT id,nama,jenis FROM anggota ORDER BY id;

-- DATA CONTOH DAY 5 (tiga transaksi fiktif; jalankan pada database kosong untuk ujian).
-- Jangan impor ulang pada database pengujian laptop yang sudah berjalan.
-- Tidak membuat transaksi baru bila tabel peminjaman telah berisi data.
START TRANSACTION;
SET @seed := (
    (SELECT COUNT(*) FROM peminjaman)=0
    AND (SELECT COUNT(*) FROM detail_peminjaman)=0
    AND (SELECT COUNT(*) FROM petugas WHERE username='demo')=1
    AND (SELECT COUNT(*) FROM anggota WHERE id='AG001' AND jenis='MAHASISWA')=1
    AND (SELECT COUNT(*) FROM anggota WHERE id='AG002' AND jenis='DOSEN')=1
    AND (SELECT COUNT(*) FROM alat WHERE kode='ALT001' AND jenis='ELEKTRONIK' AND stok=8)=1
    AND (SELECT COUNT(*) FROM alat WHERE kode='ALT002' AND jenis='NON_ELEKTRONIK' AND stok=12)=1
);
INSERT INTO peminjaman(no,tanggal,anggota_id,petugas_id,status)
SELECT 'PJ004-01','2026-12-24','AG001',id,'KEMBALI' FROM petugas WHERE username='demo' AND @seed=1;
INSERT INTO peminjaman(no,tanggal,anggota_id,petugas_id,status)
SELECT 'PJ004-03','2026-12-19','AG001',id,'KEMBALI' FROM petugas WHERE username='demo' AND @seed=1;
INSERT INTO peminjaman(no,tanggal,anggota_id,petugas_id,status)
SELECT 'PJ004-06','2026-12-24','AG002',id,'DIPINJAM' FROM petugas WHERE username='demo' AND @seed=1;
INSERT INTO detail_peminjaman(no_peminjaman,kode_alat,jumlah,tgl_kembali,denda)
SELECT 'PJ004-01','ALT001',1,'2026-12-24',0 WHERE @seed=1
UNION ALL SELECT 'PJ004-01','ALT002',1,'2026-12-24',0 WHERE @seed=1
UNION ALL SELECT 'PJ004-03','ALT001',1,'2026-12-24',10000 WHERE @seed=1
UNION ALL SELECT 'PJ004-03','ALT002',1,'2026-12-24',4000 WHERE @seed=1
UNION ALL SELECT 'PJ004-06','ALT001',5,NULL,0 WHERE @seed=1;
UPDATE alat SET stok=stok-5 WHERE kode='ALT001' AND @seed=1;
COMMIT;
SELECT IF(@seed=1,'3 transaksi contoh ditambahkan.','Data transaksi contoh tidak ditambahkan (database tidak kosong atau data master tidak sesuai).') AS hasil_seed;
SELECT no,tanggal,anggota_id,status FROM peminjaman ORDER BY no;

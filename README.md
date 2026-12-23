# SIPLab — Sistem Informasi Peminjaman Alat Laboratorium
UAS Praktik PBO SOB213 | Varian 0 | Day 4, lanjutan Day 1–3.


## Cara update proyek Najwa
1. Tutup aplikasi GUI. Ekstrak ZIP di luar folder proyek.
2. Di folder SIPLab hasil ekstrak, salin folder src dan README.md ke folder proyek lama SIPLab - day 1. Pilih Replace. Salin docs/README_DAY3.md, docs/RENCANA_UJI_DAY4.md dan docs/hasil-uji-day4.txt ke docs proyek.
3. Jangan menimpa db.properties, jangan hapus .git, jangan git init. Jangan membuat subfolder proyek ganda.
4. Jalankan MySQL XAMPP. Database day 2/3 sudah memiliki lima tabel yang diperlukan. Tidak perlu DROP atau impor ulang. SQL dan pom.xml tidak berubah.
5. Buka hanya folder proyek lama di VS Code. Tunggu Java Ready, lalu buka App.java dan klik Run Java. Login demo / demo123. Menu Transaksi sekarang aktif.
6. Jika instalasi benar-benar baru, gunakan sql/01_setup_siplab.sql dan buat db.properties berdasarkan db.properties.example. Jika sudah berjalan sebelumnya, jangan mengganti konfigurasi.

## Fitur Day 4
- Peminjaman master–detail: nomor transaksi, tanggal pinjam, anggota, satu atau beberapa alat, jumlah. Item kode sama digabung. Petugas berasal dari login.
- Daftar transaksi, pencarian nomor/nama, filter status, detail per alat dan jatuh tempo.
- Batas pinjaman total aktif: mahasiswa 2 unit/3 hari; dosen 5 unit/7 hari. Stok diperiksa dari database.
- Pengembalian seluruh detail satu transaksi, tanggal kembali, status KEMBALI, stok dipulihkan, denda per alat. Pengembalian sebagian belum diterapkan.
- Denda: elektronik Rp5.000 per unit per hari terlambat, non-elektronik Rp2.000. Perhitungan melalui polymorphism Alat.hitungDenda().
- Hari lampau diizinkan untuk pencatatan dan uji denda; tanggal masa depan ditolak. Tanggal kembali tidak boleh sebelum tanggal pinjam.
- Jenis anggota/alat yang sudah memiliki riwayat transaksi tidak boleh diubah untuk menjaga perhitungan jatuh tempo/denda dengan skema lima tabel tanpa snapshot jenis. Nama masih dapat diperbarui; laporan akan membaca nama terkini, bukan snapshot nama lama.
- PeminjamanDao menjalankan SQL PreparedStatement; service mengatur aturan dan alur; TransaksiJdbc menjalankan transaksi atomik dengan READ_COMMITTED, setAutoCommit(false), commit dan rollback, serta menutup connection. Row lock FOR UPDATE membatasi perubahan bersamaan.
- Login dan master Day 3 tetap tersedia. Menu Laporan baru di Day 5.

## Uji aktual sebelum commit
Ikuti docs/RENCANA_UJI_DAY4.md. Siapkan minimal tiga transaksi contoh dari GUI (jangan impor data transaksi semu). Ambil screenshot sebelum dan sesudah stok, header, detail, notifikasi, status dan denda. Isi hasil yang benar-benar muncul; jangan menandai lulus sebelum uji.
Untuk membuktikan rollback, gunakan dosen tanpa pinjaman aktif: alat pertama stok cukup, alat kedua stok kurang namun total permintaan tidak melebihi 5 unit. DAO menyimpan header dan memproses alat pertama sebelum menolak alat berikutnya. Setelah penolakan, pastikan header/detail tidak ada dan stok alat pertama tidak berubah.
 
## Commit setelah semua uji
Di terminal folder proyek lama:
```powershell
git status
git log -1 --oneline
git check-ignore db.properties
```
Pastikan commit sebelumnya hari-3 (b8e0cd2) dan konfigurasi pribadi diabaikan. Lanjut:
```powershell
git add .
git --no-pager diff --cached --name-only
```
Jika db.properties terlihat, jangan commit. Periksa sebelum:
```powershell
git commit -m "hari-4"
git push origin main:day-4
git --no-pager log --oneline -9
```
Tidak perlu merge atau force push. Jangan push ke branch day-1, day-2 atau day-3. Catat hash yang benar-benar muncul.

## Uji otomatis (opsional jika Maven CLI tersedia)
```powershell
mvn test-compile
java -cp "target/classes;target/test-classes" id.ac.umk.siplab.Day4SmokeTest
```
Hasil workspace ada pada docs/hasil-uji-day4.txt. Tes kontrol transaksi memakai Connection tiruan dan tidak membuktikan perilaku MySQL aktual. GUI/MySQL harus diuji melalui laptop. Jelaskan dan pahami kode sendiri untuk ujian lisan serta catat bantuan AI pada template.

## Perbaikan JDBC Day 4
Aktifkan MySQL XAMPP. Salin db.properties dari proyek lama bila konfigurasi berbeda. Jalankan JALANKAN_SIPLAB.bat (internet diperlukan pada unduhan pertama, JDK 17+ harus tersedia di PATH). Tidak perlu impor ulang SQL.
## Day 4 - Transaksi Peminjaman dan Pengembalian

### Fitur yang dikembangkan
- Transaksi peminjaman master-detail.
- Validasi batas peminjaman mahasiswa dan dosen.
- Perhitungan jatuh tempo otomatis.
- Pengurangan dan pengembalian stok alat.
- Perhitungan denda alat elektronik dan non-elektronik.
- Validasi stok, tanggal, jumlah, dan nomor transaksi.
- Pencegahan pengembalian ganda melalui antarmuka.
- Pencarian dan filter transaksi.
- Perlindungan jenis alat yang memiliki riwayat transaksi.
- Implementasi JDBC commit dan rollback.
- Perbaikan koneksi driver JDBC MySQL.

### Hasil pengujian
Pengujian fungsional dilakukan melalui GUI Java Swing dan pemeriksaan data melalui phpMyAdmin. Hasil pengujian menunjukkan bahwa fitur utama peminjaman, pengembalian, validasi, dan perhitungan denda berjalan sesuai skenario pengujian.


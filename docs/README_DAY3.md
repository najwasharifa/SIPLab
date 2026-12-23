# SIPLab — Sistem Informasi Peminjaman Alat Laboratorium
UAS Praktik PBO SOB213 | Varian 0 | Day 3 (lanjutan Day 1–2)

## Target Day 3
- Master Alat aktif: tambah, tampil, ubah, hapus, pencarian kode/nama.
- AlatDao dan AnggotaDao mengimplementasikan interface Dao<T>.
- Validasi kode, nama, jenis, stok bilangan bulat nonnegatif serta duplikat ID/kode pada kedua master.
- Login, Master Anggota, model dan demo OOP sebelumnya dipertahankan.
- Transaksi dan laporan belum aktif (Day 4–5).

## 1. Gabungkan ke proyek Git yang sama (untuk Najwa)
1. Tutup aplikasi SIPLab yang berjalan. Ekstrak ZIP di folder sementara, di luar folder proyek VS Code.
2. Buka folder SIPLab hasil ekstrak. Salin folder **src** dan file **README.md** ke folder proyek yang sudah digunakan, yaitu SIPLab - day 1. Pilih Replace jika diminta. Salin juga tiga file baru docs/RENCANA_UJI_DAY3.md, docs/hasil-uji-day3.txt, docs/README_DAY2.md ke folder docs proyek.
3. Jangan menimpa db.properties, jangan menghapus .git, jangan melakukan git init, jangan menaruh folder ZIP sebagai subfolder proyek.
4. Buka hanya folder SIPLab - day 1 melalui File > Open Folder di VS Code, agar class Main/App tidak ganda.
5. Terminal harus berada di folder berisi pom.xml, db.properties dan src.

ZIP ini juga merupakan source lengkap hingga Day 3 untuk ekstraksi baru. Tidak memuat .git, target, atau konfigurasi DB pribadi. File pom.xml serta SQL sama dengan Day 2, sehingga tidak perlu disalin ulang saat upgrade.

## 2. Database
Tidak perlu DROP database atau impor SQL ulang jika Day 2 sudah berjalan dan tabel alat sudah tersedia. Aktifkan MySQL melalui XAMPP seperti Day 2. Di phpMyAdmin pilih siplab dan jalankan:
```sql
SELECT kode, nama, jenis, stok FROM alat ORDER BY kode;
```
Untuk database Day 2 yang baru, contoh default ALT001–ALT005 tersedia. Jika data sudah berubah, jangan reset data. Untuk instalasi baru saja, jalankan sql/01_setup_siplab.sql. Script non-destruktif, tetapi tidak memigrasikan skema lama yang berbeda.
Pertahankan db.properties yang sudah berfungsi; jika belum ada, salin db.properties.example dan isi konfigurasi MySQL lokal. Jangan unggah db.properties.

## 3. Jalankan
Buka src/main/java/id/ac/umk/siplab/App.java di VS Code, klik Run Java. Tunggu Java Ready. Main.java tetap demo konsol Day 1, bukan aplikasi GUI. Login demo / demo123 (akun aplikasi demo lokal).
Menu Master Anggota dan Master Alat aktif. Menu Transaksi dan Laporan masih nonaktif.
Jika Maven CLI tersedia, alternatif:
```powershell
mvn clean package
mvn exec:java
```
JDK minimal 17. Jika mvn tidak dikenal, gunakan Run Java seperti Day 2. Pastikan folder proyek menjadi working directory agar db.properties terbaca.

## 4. Uji dan screenshot
Buka Master Alat. Gunakan kode uji yang belum dipakai, misalnya ALT006. Nama: Kamera Uji; jenis ELEKTRONIK; stok 5. Simpan, cari kode dan nama, pilih baris, ubah stok menjadi 7, cek hasil.
Setelah Reset, coba masukkan kode yang sama: harus ditolak. Coba stok -1, abc, kosong, dan nama kosong: harus ditolak. Uji hapus ALT006 (hanya data uji sendiri) setelah konfirmasi. Coba cari anggota dengan ID/nama, dan coba ID duplikat dari form kosong.
Lihat docs/RENCANA_UJI_DAY3.md untuk langkah lengkap dan kolom hasil aktual. Jangan mencatat lulus tanpa menjalankan uji. Hasil pengujian otomatis workspace berada di docs/hasil-uji-day3.txt; bukan bukti MySQL atau GUI berjalan di laptop.

## 5. Commit dan push Day 3 (setelah uji)
Tetap gunakan branch lokal main yang berisi hari-2. Jangan push ke day-1 atau day-2.
```powershell
git status
git log -1 --oneline
git check-ignore db.properties
```
Pastikan commit awal adalah hari-2 dan db.properties terabaikan. Jika berbeda, hentikan dan minta bantuan. Kemudian:
```powershell
git add .
git diff --cached --stat
git diff --cached --name-only
```
Pastikan db.properties tidak terdaftar. Commit dan push:
```powershell
git commit -m "hari-3"
git push origin main:day-3
git --no-pager log --oneline -8
```
Refresh GitHub, pilih branch day-3. Periksa commit hari-3 serta riwayat hari-1 dan hari-2. Tidak perlu merge atau force push. Catat hash aktual dan screenshot.

## 6. Alur kode untuk verifikasi lisan
AlatFrame menampilkan form dan tabel Swing; AlatService memvalidasi teks dan membuat subclass Alat; AlatDao menjalankan SQL parameterized via PreparedStatement dan Koneksi. Tipe jenis di DB dipetakan menjadi AlatElektronik atau AlatNonElektronik. Model tetap menjaga nama dan stok dalam setter; denda dihitung secara polimorfis.
Sebelum insert, DAO memeriksa ID/kode dengan SELECT parameterized, dan primary key database tetap mencegah duplikat yang terjadi bersamaan. Tidak ada SQL di form.
GUI menggunakan SwingWorker untuk menjalankan pekerjaan database di luar UI thread.
Catat bantuan AI pada template dan pahami kode untuk ujian lisan.

## 7. Tes otomatis opsional jika Maven tersedia
```powershell
mvn test-compile
java -cp "target/classes;target/test-classes" id.ac.umk.siplab.Day3SmokeTest
java -cp "target/classes;target/test-classes" id.ac.umk.siplab.Day2SmokeTest
java -cp target/classes id.ac.umk.siplab.Main
```

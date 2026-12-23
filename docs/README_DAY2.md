# SIPLab — Sistem Informasi Peminjaman Alat Laboratorium
UAS Praktik PBO SOB213 | Varian 0 | Day 2 (lanjutan Day 1)

## Target Day 2
- SQL 5 tabel (petugas, anggota, alat, peminjaman, detail_peminjaman).
- JDBC melalui Koneksi, konfigurasi lokal db.properties, MySQL Connector/J.
- Package model, dao, service, view, util. Interface Dao<T> dipakai AnggotaDao.
- Login petugas, menu utama, master Anggota: simpan, tampil, ubah, hapus, pencarian.
- Main.java dan sembilan model Day 1 tetap utuh. App.java adalah entry point GUI Day 2.
- Menu Alat, Transaksi, Laporan masih nonaktif; fitur masuk Day 3–5.

## 1. Gabungkan ZIP dengan folder Git yang sudah digunakan
1. Ekstrak ZIP di folder sementara. Di dalamnya ada folder SIPLab.
2. Buka folder SIPLab hasil ekstrak, salin seluruh isi (termasuk .gitignore) ke folder proyek Day 1 yang sudah memiliki .git. Pilih Replace jika diminta. Jangan salin folder SIPLab sebagai subfolder baru.
3. Jangan hapus folder .git, jangan menjalankan git init, dan jangan membuat repository baru. Backup lokal tetap aman.
4. Buka folder proyek lama di VS Code; pastikan terminal PowerShell berada di folder yang mengandung pom.xml.
5. Jalankan git status untuk memeriksa perubahan. Belum commit sebelum menguji.

## 2. Persiapan JDK, Maven, MySQL
Dari terminal VS Code:
```powershell
java -version
javac -version
mvn -version
git status
```
Maven menargetkan Java 17; JDK 17 atau lebih baru diperlukan. Gunakan JDK yang dikenali Maven. Jika mvn belum dikenali, instal Maven/atur PATH sesuai docs/README_DAY1.md. MySQL 8 diperlukan; MySQL Workbench hanya alat untuk terhubung ke server.

## 3. Siapkan database
1. Buka MySQL Workbench dan sambungkan ke server lokal (biasanya localhost port 3306).
2. Buka file sql/01_setup_siplab.sql, lalu jalankan seluruh script.
3. Pastikan muncul lima tabel pada schema siplab. Jalankan:
```sql
USE siplab;
SHOW TABLES;
SELECT VERSION();
SELECT id, nama, jenis FROM anggota;
```
Script tidak menjalankan DROP atau mengganti data lama. Jika schema lama dari ZIP proyek lengkap telah diimpor dengan kolom berbeda, jangan hapus data; buat backup dan verifikasi skema terlebih dahulu. Data contoh fiktif: 1 petugas, 5 anggota, 5 alat. Tidak ada transaksi contoh sampai Day 4. Bila akun demo sudah ada tetapi hash-nya berbeda, gunakan database khusus latihan yang baru atau minta bantuan sebelum mengubah akun.

## 4. Konfigurasi lokal (jangan unggah password)
Di terminal PowerShell:
```powershell
Copy-Item db.properties.example db.properties
```
Jalankan hanya jika db.properties belum ada. Buka file db.properties dan ubah db.user/db.password sesuai akun MySQL lokal. Contoh:
```properties
db.url=jdbc:mysql://localhost:3306/siplab?serverTimezone=Asia/Jakarta&connectTimeout=5000&socketTimeout=10000
db.user=root
db.password=PASSWORD_MYSQL_KAMU
```
Password yang mengandung backslash harus ditulis sebagai dua backslash pada Java Properties. File db.properties diabaikan Git, jangan commit atau bagikan. File example aman untuk dibagikan. Akun root digunakan sebagai contoh setup lokal saja; akun database khusus dengan akses hanya ke schema siplab lebih baik.

## 5. Jalankan GUI
Dari root proyek:
```powershell
mvn clean package
mvn exec:java
```
Maven pertama kali mengunduh dependency, perlu internet. Window Login SIPLab akan muncul. Akun aplikasi DEMO (bukan password MySQL): username **demo**, password **demo123**. Data ini hanya contoh lokal dengan hash PBKDF2, bukan akun untuk produksi. Login salah akan ditolak.

Pilih Master Anggota. Isi ID, Nama, No. HP, Jenis, NIM/NIDN, dan Prodi/Unit. Simpan menambah ID baru; pilih baris untuk Ubah/Hapus; ID tidak dapat diubah; Reset membersihkan form. Tombol Cari mencari ID/nama. Data SQL hanya diakses melalui DAO dengan PreparedStatement.

Demo konsol Day 1 masih dapat dijalankan:
```powershell
java -cp target/classes id.ac.umk.siplab.Main
```
## 6. Checklist uji di laptop (isi hasil nyata)
- Login demo123; menu terbuka.
- Login password salah; ditolak.
- Lihat 5 data awal anggota.
- Simpan AG006 (mahasiswa, nama Uji Day2, HP 081234567895, NIM M006, prodi SI).
- Cari AG006; pilih, ubah nama, cek hasil.
- Coba simpan ID duplikat AG001 dari form kosong; ditolak.
- Coba nama kosong dan HP tidak valid; ditolak.
- Hapus AG006 setelah konfirmasi; cari kembali memastikan hilang.
- Tutup aplikasi; buka ulang memastikan perubahan persisten.
Simpan screenshot dari laptop (jangan tampilkan password), termasuk hasil mvn clean package, login, menu utama, CRUD dan validasi. Lihat docs/RENCANA_UJI_DAY2.md untuk tabel pengujian. Hasil uji workspace tercatat terpisah di docs/hasil-uji-day2.txt. Workspace belum menguji server MySQL, GUI, dan Maven; jangan mengklaim bahwa uji tersebut telah dijalankan.

## 7. Commit Day 2 setelah uji
Gunakan folder dan branch lokal main yang sama. Periksa supaya db.properties tidak ikut staging:
```powershell
git status
git check-ignore db.properties
git add .
git diff --cached --stat
git commit -m "hari-2"
git push origin main:day-2
git log -1 --oneline
```
Catatan historis: Day 2 sekarang memiliki branch day-2 tersendiri. Jangan mengulang push Day 2 ketika mengerjakan Day 3. Jangan force push atau merge dengan backup-github. Bila status/branch berbeda, minta bantuan sebelum push. Catat hash asli dan waktu pengerjaan aktual.

## 8. Struktur dan penjelasan lisan
- model: sembilan class Day 1; OOP fundamental.
- util: Koneksi membaca file konfigurasi; PasswordHash memeriksa hash.
- dao: Dao<T>, AnggotaDao (CRUD), PetugasDao (login); semua input SQL lewat parameter PreparedStatement.
- service: LoginService dan AnggotaService memvalidasi input serta memanggil DAO.
- view: LoginFrame, MenuUtamaFrame, AnggotaFrame; tidak ada SQL di form.
- App: entry point GUI. Main: entry point demo Day 1.
- sql: skema lima tabel dan seed data fiktif.
- docs: rancangan Day 1, catatan uji dan panduan Day 2.

Catat bantuan AI di Bagian 8 laporan. Pahami alur form → service → DAO → JDBC sebelum ujian. Interface Dao<T> baru dipakai AnggotaDao; implementasi kedua untuk Alat direncanakan Day 3. Belum ada transaksi atomik maupun laporan PDF.

### Mengulang smoke test (opsional di Windows)
```powershell
mvn test-compile
java -cp "target/classes;target/test-classes" id.ac.umk.siplab.Day2SmokeTest
```
Smoke test memeriksa hash demo dan validasi tanpa database. Tes konfigurasi hilang hanya dijalankan bila db.properties belum dibuat.

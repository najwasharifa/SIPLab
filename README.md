# SIPLab — Sistem Informasi Peminjaman Alat Laboratorium
UAS Praktik PBO | Varian 0 | Day 5 (lanjutan Day 1–4)

## Coba Day 5 tanpa mengganggu Day 4
1. Tutup aplikasi Day 4. Ekstrak ZIP ke folder terpisah.
2. Salin file pribadi db.properties dari proyek yang sudah berhasil ke folder SIPLab hasil ekstrak. Jika driver sudah ada, salin lib/mysql-connector-j-8.4.0.jar dari proyek lama; jika tidak, BAT akan mencoba mengunduhnya.
3. Hidupkan MySQL di XAMPP. **Jangan hapus database dan jangan impor SQL ulang jika sudah memiliki data Day 4.**
4. Jalankan JALANKAN_SIPLAB.bat di folder hasil ekstrak (JDK 17+ di PATH). Login demo / demo123.
5. Klik Laporan. Pilih L1 Bukti Peminjaman atau L2 Rekap Periode, isi parameter, Preview, lalu Ekspor PDF.
6. Ikuti docs/RENCANA_UJI_DAY5.md. Coba PDF di pembaca PDF. Hasil tabel harus sama dengan database.

Untuk instalasi yang benar-benar baru, sql/02_setup_siplab_day5_lengkap.sql menyiapkan skema lima tabel, lima anggota, lima alat, satu akun demo dan tiga transaksi fiktif; gunakan hanya jika database kosong. Sesuaikan db.properties dari contoh. sql/01_setup_siplab.sql tetap tersedia sebagai skema awal tanpa transaksi.

## Fitur Day 5
- L1 bukti peminjaman berdasarkan nomor persis, JOIN lima tabel, header dan detail, jatuh tempo, tanggal kembali, total unit dan denda.
- L2 rekap per anggota selama rentang tanggal inklusif, JOIN tiga tabel, COUNT DISTINCT transaksi, SUM unit dan denda, GROUP BY anggota, total keseluruhan.
- Preview dan ekspor PDF A4 multipage menggunakan Java standar tanpa dependensi baru. PDF berbasis gambar halaman, bisa dibuka/dicetak tetapi teks tidak dapat dipilih atau dicari.
- Validasi parameter, pengosongan preview setelah parameter berubah, pesan kesalahan, try-with-resources, PreparedStatement, pekerjaan JDBC/PDF di SwingWorker.
- Dua refactoring: utilitas TanggalInput dan Tampilan.penyebab.
- Seluruh fitur login, master data, peminjaman dan pengembalian Day 1–4 dipertahankan. Batas mahasiswa 2 unit/3 hari, dosen 5 unit/7 hari; denda elektronik Rp5.000/unit/hari dan non-elektronik Rp2.000/unit/hari terlambat.
- Laporan menunjukkan data master terkini dan denda tersimpan (bukan denda proyeksi untuk peminjaman aktif).

## Integrasikan ke repositori setelah pengujian aktual
Dari folder proyek lama, pastikan branch day-4 sudah sinkron dengan origin:
```powershell
git status -sb
git switch -c day-5
```
Salin src, docs, sql, README.md, JALANKAN_SIPLAB.bat, .gitignore, serta konfigurasi proyek dari hasil ekstrak ke folder proyek lama. Jangan menimpa db.properties, jangan hapus .git dan jangan git init. Jika day-5 sudah ada, gunakan git switch day-5, jangan buat ulang.
```powershell
git add src docs sql README.md JALANKAN_SIPLAB.bat .gitignore .vscode lib/README.txt pom.xml db.properties.example
git status -sb
git --no-pager diff --cached --stat
git commit -m "hari-5"
git push -u origin day-5
```
Periksa bahwa db.properties, lib/*.jar, target, out tidak masuk commit. Jangan force push. Jangan mengubah branch day-1 sampai day-4.

## Uji otomatis
Kompilasi Java target 17 berhasil. Smoke test Day 2–5 total 67 lulus, termasuk validasi dan PDF fixture. Query laporan juga diperiksa dengan fixture SQLite. Lihat docs/hasil-uji-day5.txt. Ini bukan bukti uji langsung terhadap MySQL/XAMPP atau Windows.
Jika Maven tersedia:
```powershell
mvn test-compile
java -cp "target/classes;target/test-classes" id.ac.umk.siplab.Day5SmokeTest
```
Lengkapi bukti aktual dan PDF menggunakan GUI. Jangan mengaku lulus sebelum hasilnya diperiksa; dokumentasikan penggunaan bantuan AI dan pahami kode untuk ujian lisan.

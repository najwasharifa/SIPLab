# SIPLab — Sistem Informasi Peminjaman Alat Laboratorium
UAS Praktik PBO (SOB213), varian NIM 0–1. Day 1: rancangan dan fundamental OOP.

## 1. Persiapan Windows (sekali saja)
1. Instal Eclipse Temurin **JDK 21 LTS**, pilih Windows x64 dan paket JDK (bukan JRE), MSI: https://adoptium.net/temurin/releases/?version=21 . Aktifkan pengaturan PATH dan JAVA_HOME bila ditawarkan oleh installer.
2. Instal VS Code: https://code.visualstudio.com/download . Buka Extensions (Ctrl+Shift+X), cari dan instal **Extension Pack for Java** dari Microsoft.
3. Instal Git for Windows: https://git-scm.com/download/win . Pilihan default instalasi umumnya cukup.
4. Instal Apache Maven: https://maven.apache.org/download.cgi . Unduh binary zip, ekstrak (contoh C:\\Tools\\apache-maven), tambah folder bin Maven ke Path melalui Environment Variables Windows. Pastikan JAVA_HOME mengarah ke folder JDK, bukan subfolder bin. Panduan: https://maven.apache.org/install.html .
5. Siapkan MySQL Server 8 dan Workbench: https://dev.mysql.com/downloads/installer/ . Pilih MySQL Server serta Workbench. Simpan password root sendiri; jangan kirimkan ke chat/GitHub. Day 1 belum menggunakan database; database mulai Day 2.
6. Tutup dan buka ulang VS Code serta terminal. Di Terminal PowerShell jalankan:

```powershell
java -version
javac -version
mvn -version
git --version
```
Jika perintah tidak dikenali, periksa instalasi dan PATH lalu buka ulang terminal.

## 2. Letakkan file Day 1
Buat satu folder proyek bernama SIPLab. Salin file sesuai struktur ini (folder docs berisi bukti dan rancangan). Simpan template Word terpisah; tidak perlu memasukkannya ke repository.

```
SIPLab/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── Class_Diagram.png
│   ├── ERD.png
│   ├── Sketsa_Form.png
│   └── hasil-uji-day1.txt
└── src/main/java/id/ac/umk/siplab/
    ├── Main.java
    └── model/
        ├── Anggota.java
        ├── Mahasiswa.java
        ├── Dosen.java
        ├── Alat.java
        ├── AlatElektronik.java
        ├── AlatNonElektronik.java
        ├── Petugas.java
        ├── Peminjaman.java
        └── DetailPeminjaman.java
```

File .gitignore harus bernama tepat demikian (bukan .gitignore.txt). Buat lewat Explorer VS Code bila nama tidak dipertahankan oleh browser.
Day 2–5 akan menambah atau memperbarui file di proyek **yang sama**, bukan membuat proyek Java dan repositori baru.

## 3. Jalankan di VS Code
File > Open Folder > SIPLab. Tunggu proyek Maven dikenali. Buka Main.java dan klik Run di atas main method, atau pada Terminal dari folder SIPLab:

```powershell
mvn clean package
java -cp target/classes id.ac.umk.siplab.Main
```

Output yang diharapkan: aturan mahasiswa 2 unit / 3 hari; dosen 5 unit / 7 hari; estimasi denda dua hari Rp14000; delapan pemeriksaan lulus. Contoh tanggal adalah data demonstrasi, bukan catatan waktu kerja. Ambil screenshot terminal VS Code yang menampilkan hasil aktual di komputer sendiri. File hasil-uji-day1.txt berisi hasil uji di workspace AI, bukan bukti pengujian pribadi.

Kode telah diuji dengan compiler Java 21 melalui modul jdk.compiler, target bytecode 17; Maven CLI dan VS Code belum diuji di workspace. Jalankan Maven sendiri untuk bukti T1.

## 4. Repository GitHub privat
1. Buat atau masuk akun https://github.com/ . Buka https://github.com/new .
2. Nama repository: SIPLab-UAS-PBO; pilih **Private**. Jangan centang Add README, .gitignore, atau lisensi karena file lokal sudah ada. Klik Create repository.
3. Salin URL HTTPS repository yang tampil (akhiran .git).
4. Di terminal VS Code, pastikan folder aktif SIPLab. Ganti NAMA_KAMU, EMAIL_GITHUB, USERNAME_GITHUB dengan data sendiri. Email dapat menggunakan alamat noreply GitHub jika telah dikonfigurasi.

```powershell
git init
git config user.name "NAMA_KAMU"
git config user.email "EMAIL_GITHUB"
git add .
git status
git commit -m "hari-1"
git branch -M main
git remote add origin https://github.com/USERNAME_GITHUB/SIPLab-UAS-PBO.git
git push -u origin main
git log -1 --oneline
```

Git dapat meminta autentikasi melalui browser; login sendiri. Jangan menempel password atau token GitHub ke chat. Jika GitHub sudah terhubung ke VS Code, opsi Publish Branch ke repository privat juga tersedia. Panduan resmi: https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github .

5. Buka kembali repository di GitHub, cek file dan commit berjudul hari-1. Catat hash yang benar-benar muncul di terminal/template. Jika dosen harus mengakses repository privat, undang akun dosen sesuai petunjuk pengumpulan (Settings > Collaborators). Jangan mengubah waktu commit. Bila beberapa tahap diselesaikan satu tanggal, log harus merefleksikan tanggal aktual.
6. Tahap berikut: setelah file Day 2 ditambahkan/diperbarui, ulangi git add .; git commit -m "hari-2"; git push. Lanjut hingga hari-5.

## 5. Penjelasan untuk ujian lisan
- Anggota dan Alat merupakan abstract class: mendefinisikan data serta kontrak aturan untuk subclass, tidak diinstansiasi secara langsung.
- Mahasiswa dan Dosen mewarisi Anggota via extends dan memanggil constructor induk via super. Masing-masing meng-override batas dan lama pinjam.
- AlatElektronik dan AlatNonElektronik memberikan implementasi tarif denda yang berbeda melalui @Override. Perhitungan di Peminjaman mengulang daftar detail sebagai referensi Alat tanpa if jenis atau instanceof.
- Private + getter/setter menjaga encapsulation. Setter menolak nama kosong, stok negatif, serta jumlah nonpositif.
- hitungDenda(int hari) adalah overload untuk satu unit, dan hitungDenda(int hari, int jumlah) untuk jumlah unit tertentu.
- Peminjaman mempunyai Anggota (aggregation), Petugas (association), dan List<DetailPeminjaman> (composition; detail dibuat melalui tambahDetail).

## 6. Checklist Day 1 untuk mahasiswa
- [ ] Verifikasi Java, VS Code, Git, dan Maven terpasang. Siapkan MySQL untuk Day 2.
- [ ] Buka proyek di VS Code dan jalankan Main tanpa error.
- [ ] Verifikasi diagram UML, ERD dan sketsa; pahami aturan bisnis.
- [ ] Buat repository privat, commit hari-1, dan push.
- [ ] Isi nama, NIM lengkap, kelas, tanggal aktual, versi perangkat lunak, URL, dan hash asli pada template.
- [ ] Tempel screenshot hasil run lokal dan cek bahwa Anda dapat menjelaskan kode.

Catatan: batas pinjam, validasi lintas data, CRUD, koneksi MySQL, laporan dan transaksi atomik merupakan pekerjaan Day 2–5; belum diimplementasikan atau diuji pada Day 1. Draf rancangan ERD memakai 5 tabel, jenis anggota dan alat sebagai discriminator subclass, dan key gabungan nomor peminjaman + kode alat untuk detail. Di Day 4 satu jenis alat akan dicatat satu kali dengan jumlah unit; detail minimal satu untuk transaksi yang valid.

Sumber bantuan: Soal Praktek PBO UAS Ganjil 2026/2027, template dosen, ChatGPT (draf class model, rancangan UML/ERD, panduan setup, dan demonstrasi kode). Pahami dan cantumkan bantuan AI pada Bagian 8 template sesuai ketentuan.

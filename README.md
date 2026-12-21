# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

UAS Praktek Pemrograman Berorientasi Objek (SOB213) - varian digit akhir NIM 0/1: **SIPLab (kasus utama)**.

Java 17+ - Swing - JDBC (mysql-connector-j, tanpa ORM) - MySQL 8 - Maven - VS Code.

## Fitur
- Login petugas (password disimpan sebagai hash SHA-256)
- CRUD **Anggota** (Mahasiswa/Dosen) dan **Alat** (Elektronik/NonElektronik) + pencarian + validasi
- Transaksi **peminjaman** master-detail (satu transaksi JDBC: `setAutoCommit(false)`, `commit`, `rollback`),
  cek batas pinjam & stok, **pengembalian** dengan denda polimorfis dan stok kembali
- Laporan **L1** bukti peminjaman dan **L2** rekap per periode (JOIN 3 tabel + agregasi), preview, cetak, ekspor PDF

## Aturan bisnis (overriding)
| Class | Batas pinjam | Lama pinjam | Denda / unit / hari |
|---|---|---|---|
| Mahasiswa | 2 alat | 3 hari | - |
| Dosen | 5 alat | 7 hari | - |
| AlatElektronik | - | - | Rp5.000 |
| AlatNonElektronik | - | - | Rp2.000 |

Batas pinjam dihitung dari total unit yang sedang dipinjam anggota ditambah unit pada transaksi baru.

## Struktur package
```
siplab
 |- Main, DemoPolimorfisme
 |- model    Anggota*, Mahasiswa, Dosen, Alat*, AlatElektronik, AlatNonElektronik,
 |           Petugas, Peminjaman, DetailPeminjaman         (* = abstract)
 |- dao      Dao<T>, AnggotaDao, AlatDao, PetugasDao, PeminjamanDao, LaporanDao
 |- service  PeminjamanService, LaporanService
 |- view     LoginForm, MenuUtama, FormAnggota, FormAlat, FormTransaksi, FormLaporan, PreviewLaporan, Ui
 |- util     Koneksi, HashUtil, Validasi, Sesi, Rupiah, Dokumen, DokumenHtml, PdfExporter
```

## Cara menjalankan
1. Pasang JDK 17+, Maven, MySQL 8, dan VS Code + *Extension Pack for Java*.
2. Buat database dan data contoh:
   ```
   mysql -u root -p < sql/siplab.sql
   ```
3. Sesuaikan `src/main/resources/db.properties` (`db.user`, `db.password`). File `db.properties` di folder kerja
   (di samping `pom.xml`) akan dipakai lebih dulu bila ada.
4. Jalankan:
   ```
   mvn compile exec:java            # GUI (login: admin / admin123)
   mvn compile exec:java -Dexec.args=demo   # demo polymorphism di konsol, tanpa database
   mvn package                      # menghasilkan target/siplab-1.0-jar-with-dependencies.jar
   ```
   Atau di VS Code: buka folder proyek, buka `Main.java`, klik **Run**.

## Uji tanpa database
```
mvn compile
javac -cp target/classes -d target/test-classes src/test/java/siplab/*.java
java -cp target/classes:target/test-classes siplab.UjiModel          # 20 pemeriksaan model, denda, PDF
java -cp target/classes:target/test-classes siplab.ContohLaporan laporan   # contoh PDF L1 & L2
```
(Di Windows pisahkan classpath dengan `;` bukan `:`.)

## Commit harian (bukti proses)
```
git init && git add . && git commit -m "hari-1"     # ulangi hari-2 ... hari-5, lalu uas-live saat ujian
```

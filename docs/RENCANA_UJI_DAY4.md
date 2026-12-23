# Rencana uji Day 4 — catat hasil aktual
Buka Master Alat sebelum uji. Asumsi data awal ALT001 Multimeter stok 8, ALT002 Obeng stok 12, ALT003 Osiloskop stok 3. Jika stok berubah, catat nilai aktual dan hitung selisih. AG001 Dina mahasiswa dan AG002 Raka dosen; AG003 Nisa mahasiswa. Gunakan nomor unik berikut bila belum ada. Klik tab Peminjaman baru, isi tanggal ISO, pilih anggota, pilih alat, isi jumlah, klik Tambah alat untuk setiap item, lalu Simpan pinjam.
Tanggal "hari ini" berarti tanggal yang sudah muncul otomatis pada form. Untuk pengujian terlambat, pilih lima hari sebelum hari ini. Contoh: 23 Desember 2026 → 18 Desember 2026.

| No | Uji | Input dan hasil yang diharapkan | Hasil aktual |
|---|---|---|---|
| 1 | Pinjam banyak detail | PJ004-01, AG001, hari ini, ALT001 1 + ALT002 1. Status DIPINJAM, jatuh tempo +3 hari, stok 8→7 dan 12→11. | Belum diuji |
| 2 | Cek tabel | Cari PJ004-01 di tab daftar; satu header dan dua detail. Bisa SELECT di phpMyAdmin. | Belum diuji |
| 3 | Batas aktif | PJ004-GAGAL1, AG001, ALT003 1; ditolak karena masih meminjam dua unit. | Belum diuji |
| 4 | Kembali tepat waktu | Pilih PJ004-01 di daftar, tanggal kembali hari ini, Kembalikan semua alat; denda Rp0; status KEMBALI; stok 8/12 kembali. | Belum diuji |
| 5 | Kembali kedua kali | Pilih PJ004-01; tombol kembali nonaktif, stok tidak bertambah lagi. | Belum diuji |
| 6 | Keterlambatan | PJ004-02, AG003, tanggal pinjam 5 hari lalu, ALT001 1 + ALT002 1. Jatuh tempo 2 hari lalu; kembalikan hari ini; denda elektronik Rp10.000 + non-elektronik Rp4.000 = Rp14.000. | Belum diuji |
| 7 | Batas dosen | PJ004-GAGAL2, AG002, ALT002 6; ditolak batas 5 unit. | Belum diuji |
| 8 | Rollback stok | PJ004-GAGAL3, AG002 tanpa pinjaman aktif, ALT001 1 + ALT003 4 (jika ALT003 stok 3). Total 5 lolos batas, alat pertama diproses, kedua ditolak karena stok. Setelah gagal, cari nomor: tidak ada header/detail dan ALT001 tetap stok awal. | Belum diuji |
| 9 | Pinjam dosen valid | PJ004-03, AG002, hari ini, ALT003 1; jatuh tempo +7 hari, stok 3→2, status DIPINJAM. Biarkan sebagai contoh aktif untuk Day 5 atau kembalikan jika perlu. | Belum diuji |
| 10 | Tanggal tidak valid | Pilih transaksi aktif, tanggal kembali lebih awal dari pinjam; ditolak, status dan stok tetap. | Belum diuji |
| 11 | Jumlah salah | Masukkan 0 atau abc pada jumlah; klik Tambah alat; ditolak. | Belum diuji |
| 12 | Filter dan pencarian | Cari PJ004-01, filter KEMBALI; cocok. Filter DIPINJAM menampilkan transaksi aktif. | Belum diuji |
| 13 | Duplikat transaksi | Pakai nomor PJ004-01 yang sudah ada dengan anggota yang masih boleh meminjam dan data valid; ditolak, stok tidak berubah. | Belum diuji |
| 14 | Tipe master terpakai | Pilih alat/anggota yang punya riwayat transaksi lalu coba ubah jenis; ditolak agar aturan historis tidak berubah. | Belum diuji |

## SQL read-only untuk pembuktian di phpMyAdmin
Pilih database siplab, buka tab SQL, tempel query satu per satu dan klik Go. Tidak mengubah data.
```sql
SELECT kode,nama,stok FROM alat ORDER BY kode;
SELECT no,tanggal,anggota_id,petugas_id,status FROM peminjaman ORDER BY no;
SELECT no_peminjaman,kode_alat,jumlah,tgl_kembali,denda FROM detail_peminjaman ORDER BY no_peminjaman,kode_alat;
SELECT * FROM peminjaman WHERE no='PJ004-GAGAL3';
SELECT * FROM detail_peminjaman WHERE no_peminjaman='PJ004-GAGAL3';
```
Screenshot hasil SELECT sebelum dan sesudah transaksi. Untuk uji rollback dua query terakhir harus kosong, nilai stok alat pertama dan kedua tetap. Jika stok ALT003 bukan 3, sesuaikan kombinasi agar permintaan melebihi stok alat kedua tetapi total maksimal 5 (misalnya gunakan alat uji dengan stok 1).
 
## Bukti
Catat tanggal aktual pengujian, pesan hasil, nilai stok, denda, dan screenshot. Jangan mencantumkan password database. Commit hari-4: isi hash setelah push ke day-4.

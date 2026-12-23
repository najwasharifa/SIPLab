# Day 5 — Laporan, ekspor PDF, pengujian akhir
Jalankan MySQL XAMPP, jalankan JALANKAN_SIPLAB.bat, login, pilih Laporan.
**Jangan impor SQL ulang** jika data Day 4 sudah ada. Tabel berikut memakai contoh transaksi Day 4. Periksa bahwa data yang tersimpan memang sama; jika berbeda, cocokan hasil laporan dengan data aktual, bukan memaksa angka contoh.

| No | Uji | Langkah | Hasil yang diharapkan |
|---|---|---|---|
| 1 | Login benar | demo / demo123 | Menu Utama terbuka |
| 2 | Login salah | Password salah | Ditolak dengan pesan ramah |
| 3 | Master anggota | Lihat daftar dan cari nama | Data tampil sesuai basis data |
| 4 | Master alat | Lihat stok | Stok aktual tampil |
| 5 | Batas mahasiswa | Peminjaman lebih dari 2 unit | Ditolak, stok tetap |
| 6 | Batas dosen | Peminjaman lebih dari 5 unit | Ditolak, stok tetap |
| 7 | Stok kurang | Jumlah melampaui stok meski dalam batas anggota | Ditolak, header/detail dan stok konsisten |
| 8 | Peminjaman valid | Gunakan anggota bebas pinjaman dengan stok cukup | Transaksi tercatat dan stok berkurang |
| 9 | Pengembalian | Kembalikan transaksi valid | Status kembali, stok pulih, denda sesuai |
| 10 | L1 terlambat | Nomor PJ004-03 → Preview | Dina Demo, 2 alat, denda Rp14.000 jika kedua alat terlambat 2 hari |
| 11 | L1 aktif | Nomor PJ004-06 → Preview | Status DIPINJAM, detail dan tanggal jatuh tempo |
| 12 | L1 tidak ada | Nomor tidak terdaftar → Preview | Pesan data tidak ditemukan; PDF tidak dapat diekspor |
| 13 | L1 kosong | Kosongkan nomor → Preview | Pesan validasi |
| 14 | L2 sebulan | 2026-12-01 s.d. 2026-12-31 → Preview | Jika hanya 3 transaksi contoh: 2 anggota, 3 transaksi, 9 unit, Rp14.000 |
| 15 | L2 sehari | 2026-12-19 s.d. 2026-12-19 | Jika hanya contoh: 1 anggota, 1 transaksi, 2 unit, Rp14.000 |
| 16 | L2 kosong | Pilih periode tanpa transaksi | Tabel kosong, total 0 |
| 17 | L2 terbalik | Awal 2026-12-31, akhir 2026-12-01 | Pesan validasi |
| 18 | Tanggal tidak valid | 2026-02-30 | Pesan format/tanggal |
| 19 | PDF L1 | Preview nomor valid, Ekspor PDF | PDF terbuka, header dan detail sesuai preview |
| 20 | PDF L2 | Preview periode valid, Ekspor PDF | PDF terbuka, rekap dan total sesuai preview |
| 21 | Preview kedaluwarsa | Ubah nomor/tanggal setelah preview | Ekspor dinonaktifkan sampai preview baru |
| 22 | Batal simpan | Batal pada dialog penyimpanan PDF | Tidak ada file baru |

## Bukti yang disimpan
- Screenshot L1 PJ004-03, PDF L1 terbuka, L2 bulan Desember, PDF L2 terbuka.
- Screenshot penolakan nomor/tanggal tidak valid.
- Salin bukti hasil Day 1–4 yang benar-benar telah diuji ke laporan kumulatif.
- Simpan dua PDF aktual di folder pengumpulan UAS (bukan fixture tes otomatis).
- Isi kolom hasil aktual dan status di laporan sesuai pengamatan; tabel ini hanya skenario/ekspektasi, bukan klaim lulus GUI.
- Uji fitur lama yang menulis database dapat mengubah angka L2. Sebaiknya uji laporan terhadap data Day 4 dahulu; gunakan bukti Day 1–4 yang sudah dikonfirmasi.

## Q3 — Dua refactoring
1. Sebelum: parsing LocalDate dan validasi input tersebar pada form transaksi. Sesudah: util/TanggalInput.java menyediakan pembacaan tanggal yang sama untuk transaksi dan laporan. Tujuan: konsistensi aturan dan mengurangi pengulangan.
2. Sebelum: setiap SwingWorker di LoginFrame dan TransaksiFrame mengambil penyebab exception sendiri. Sesudah: Tampilan.penyebab(Exception) menjadi utilitas bersama untuk login, transaksi dan laporan. Tujuan: pesan kesalahan lebih konsisten tanpa mengubah alur kerja.
Lihat perubahan kode Git untuk membandingkan sebelum/sesudah dan jelaskan tujuannya dalam laporan UAS.

## Makna query
- L1: JOIN peminjaman, anggota, petugas, detail_peminjaman, alat; WHERE p.no = ?.
- L2: JOIN anggota, peminjaman, detail_peminjaman; BETWEEN tanggal awal dan akhir; COUNT(DISTINCT p.no), SUM(d.jumlah), SUM(d.denda), GROUP BY anggota. DISTINCT mencegah transaksi dengan beberapa alat terhitung berulang. Pengelompokan berdasarkan anggota untuk seluruh periode.
- Denda yang dilaporkan adalah denda tersimpan setelah pengembalian, bukan proyeksi bagi peminjaman aktif.

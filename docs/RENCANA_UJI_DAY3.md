# Pengujian Day 3 (diisi setelah uji di laptop)
Pakai data uji fiktif. Pastikan ALT006 belum terpakai; jika sudah, gunakan kode lain yang belum ada. Jangan menghapus data awal. Ambil screenshot setelah tiap operasi, tanpa menampilkan password database.
 
| No | Skenario | Langkah / hasil yang diharapkan | Hasil aktual |
|---|---|---|---|
| 1 | Login dan menu | Login demo; Master Anggota dan Master Alat aktif | Belum diuji |
| 2 | Read alat | Buka Master Alat; daftar sesuai tabel alat di phpMyAdmin | Belum diuji |
| 3 | Create | ALT006, Kamera Uji, ELEKTRONIK, 5; Simpan; muncul di tabel | Belum diuji |
| 4 | Search kode | Cari ALT006; hanya hasil sesuai kode | Belum diuji |
| 5 | Search nama | Cari Kamera Uji; hasil sesuai nama | Belum diuji |
| 6 | Update | Pilih ALT006; ubah stok ke 7; Ubah; stok menjadi 7 | Belum diuji |
| 7 | Duplikat alat | Reset; isi ALT006 dan data valid; Simpan ditolak | Belum diuji |
| 8 | Stok negatif | Reset; kode unik, nama valid, stok -1; ditolak | Belum diuji |
| 9 | Stok nonangka | Stok abc; ditolak | Belum diuji |
| 10 | Field kosong | Kode atau nama kosong atau stok kosong; ditolak | Belum diuji |
| 11 | Persistensi | Tutup dan buka ulang; ALT006 tetap stok 7 | Belum diuji |
| 12 | Delete | Cari ALT006, pilih Hapus dan Ya; tidak ditemukan lagi | Belum diuji |
| 13 | Pencarian anggota | Cari AG001, lalu nama Dina jika data awal belum diubah; hasil sesuai | Belum diuji |
| 14 | ID anggota duplikat | Reset, isi ID anggota yang sudah ada dan field lain valid; Simpan ditolak | Belum diuji |
| 15 | Jenis non-elektronik | Simpan kode baru ALT007, Tang Uji, NON_ELEKTRONIK, 0; tampil; hapus data uji setelah selesai | Belum diuji |

## Bukti Git
- Hash commit hari-3: isi setelah commit.
- Branch: day-3.
- Tanggal aktual: isi setelah pengerjaan.

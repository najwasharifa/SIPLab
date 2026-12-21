package siplab.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import siplab.dao.AlatDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.util.Koneksi;
import siplab.util.Rupiah;

/** Aturan bisnis transaksi + pengelolaan transaksi JDBC (commit/rollback). Form tidak boleh berisi SQL. */
public class PeminjamanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AlatDao alatDao = new AlatDao();

    /**
     * Menyimpan peminjaman (header + semua detail) dalam SATU transaksi JDBC.
     * Ditolak bila jumlah unit melebihi batas pinjam anggota atau stok tidak cukup.
     */
    public Peminjaman pinjam(Anggota anggota, Petugas petugas, LocalDate tanggal,
                             List<DetailPeminjaman> permintaan) throws SQLException {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        if (permintaan == null || permintaan.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu alat untuk dipinjam.");
        }
        Peminjaman p = new Peminjaman(null, tanggal, anggota, petugas);
        for (DetailPeminjaman d : permintaan) {
            p.tambahDetail(d.getAlat(), d.getJumlah());
        }

        try (Connection c = Koneksi.getConnection()) {
            try {
                c.setAutoCommit(false);

                int aktif = peminjamanDao.hitungUnitAktif(c, anggota.getId());
                int batas = anggota.getBatasPinjam();
                if (aktif + p.getJumlahUnit() > batas) {
                    throw new IllegalArgumentException(String.format(
                            "Melebihi batas pinjam %s: batas %d alat, sedang dipinjam %d, diminta %d.",
                            anggota.getJenis().toLowerCase(), batas, aktif, p.getJumlahUnit()));
                }

                p.setNo(peminjamanDao.nomorBerikut(c, tanggal));
                peminjamanDao.simpanHeader(c, p);

                for (DetailPeminjaman d : p.getDetail()) {
                    Alat terkini = alatDao.ambilDikunci(c, d.getAlat().getKode());
                    if (terkini == null) {
                        throw new IllegalArgumentException("Alat " + d.getAlat().getKode() + " tidak ditemukan.");
                    }
                    if (terkini.getStok() < d.getJumlah()) {
                        throw new IllegalArgumentException(String.format(
                                "Stok %s tidak cukup (tersedia %d, diminta %d).",
                                terkini.getNama(), terkini.getStok(), d.getJumlah()));
                    }
                    peminjamanDao.simpanDetail(c, p.getNo(), d);
                    alatDao.ubahStok(c, terkini.getKode(), -d.getJumlah());
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
        return p;
    }

    /**
     * Pengembalian seluruh alat pada satu transaksi: denda dihitung polimorfis
     * (Peminjaman.kembalikan -> DetailPeminjaman -> Alat.hitungDenda), stok dikembalikan.
     */
    public Peminjaman kembalikan(String no, LocalDate tglKembali) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            try {
                c.setAutoCommit(false);

                String status = peminjamanDao.kunciStatus(c, no);
                if (status == null) {
                    throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan.");
                }
                Peminjaman p = peminjamanDao.cariByNo(c, no);
                p.kembalikan(tglKembali); // menolak bila sudah KEMBALI atau tanggal tidak sah

                for (DetailPeminjaman d : p.getDetail()) {
                    peminjamanDao.ubahDetailKembali(c, d);
                    alatDao.ubahStok(c, d.getAlat().getKode(), d.getJumlah());
                }
                peminjamanDao.ubahStatus(c, no, Peminjaman.KEMBALI);
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /** Ringkasan teks hasil pengembalian untuk ditampilkan ke petugas. */
    public static String ringkasanDenda(Peminjaman p) {
        StringBuilder sb = new StringBuilder();
        sb.append("Transaksi ").append(p.getNo()).append(" dikembalikan.\n");
        for (DetailPeminjaman d : p.getDetail()) {
            sb.append("- ").append(d.getAlat().getNama()).append(" x").append(d.getJumlah())
              .append(": ").append(Rupiah.format(d.getDenda())).append('\n');
        }
        sb.append("Total denda: ").append(Rupiah.format(p.getTotalDenda()));
        return sb.toString();
    }
}

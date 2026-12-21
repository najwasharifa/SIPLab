package siplab.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import siplab.dao.LaporanDao;
import siplab.dao.LaporanDao.BarisRekap;
import siplab.dao.PeminjamanDao;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.util.Dokumen;
import siplab.util.Rupiah;

/** Menyusun data laporan menjadi Dokumen (siap di-preview dan diekspor PDF). */
public class LaporanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1: bukti peminjaman per nomor transaksi (header + detail). */
    public Dokumen buktiPeminjaman(String no) throws SQLException {
        Peminjaman p = peminjamanDao.cariByNo(no.trim());
        if (p == null) {
            throw new IllegalArgumentException("Transaksi dengan nomor " + no.trim() + " tidak ditemukan.");
        }
        return susunBukti(p);
    }

    /** L2: rekap per anggota pada rentang tanggal. */
    public Dokumen rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi.");
        }
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal.");
        }
        return susunRekap(laporanDao.rekapPerAnggota(awal, akhir), awal, akhir);
    }

    // ---- fungsi murni (tanpa database), dipakai juga oleh contoh/uji ----

    public static Dokumen susunBukti(Peminjaman p) {
        Dokumen d = new Dokumen("BUKTI PEMINJAMAN ALAT",
                new String[] {"No", "Kode", "Nama Alat", "Jenis", "Jumlah", "Tgl Kembali", "Denda"},
                new double[] {0.5, 1.1, 2.6, 2.1, 0.9, 1.5, 1.4},
                new boolean[] {false, false, false, false, true, false, true});
        d.tambahInfo("No. Transaksi", p.getNo())
         .tambahInfo("Tanggal Pinjam", p.getTanggal().toString())
         .tambahInfo("Jatuh Tempo", p.getJatuhTempo().toString())
         .tambahInfo("Anggota", p.getAnggota().getNama() + " (" + p.getAnggota().getNomorInduk() + ")")
         .tambahInfo("Jenis Anggota", p.getAnggota().getJenis())
         .tambahInfo("Petugas", p.getPetugas() == null ? "-" : p.getPetugas().getNama())
         .tambahInfo("Status", p.getStatus());
        int i = 1;
        for (DetailPeminjaman x : p.getDetail()) {
            d.tambahBaris(String.valueOf(i++), x.getAlat().getKode(), x.getAlat().getNama(),
                    x.getAlat().getJenis(), String.valueOf(x.getJumlah()),
                    x.getTglKembali() == null ? "-" : x.getTglKembali().toString(),
                    Rupiah.format(x.getDenda()));
        }
        d.tambahRingkasan("Total unit", String.valueOf(p.getJumlahUnit()))
         .tambahRingkasan("Total denda", Rupiah.format(p.getTotalDenda()));
        return d;
    }

    public static Dokumen susunRekap(List<BarisRekap> data, LocalDate awal, LocalDate akhir) {
        Dokumen d = new Dokumen("REKAP PEMINJAMAN PER PERIODE",
                new String[] {"No", "Nama Anggota", "Jenis", "Jml Pinjam", "Jml Unit", "Total Denda"},
                new double[] {0.5, 3.0, 1.6, 1.2, 1.1, 1.6},
                new boolean[] {false, false, false, true, true, true});
        d.tambahInfo("Periode", awal + " s.d. " + akhir);
        int no = 1;
        int sumPinjam = 0;
        int sumUnit = 0;
        long sumDenda = 0;
        for (BarisRekap b : data) {
            d.tambahBaris(String.valueOf(no++), b.nama(), b.jenis(), String.valueOf(b.jumlahPinjam()),
                    String.valueOf(b.jumlahUnit()), Rupiah.format(b.totalDenda()));
            sumPinjam += b.jumlahPinjam();
            sumUnit += b.jumlahUnit();
            sumDenda += b.totalDenda();
        }
        d.tambahRingkasan("Jumlah anggota", String.valueOf(data.size()))
         .tambahRingkasan("Total peminjaman", String.valueOf(sumPinjam))
         .tambahRingkasan("Total unit", String.valueOf(sumUnit))
         .tambahRingkasan("Total denda", Rupiah.format(sumDenda));
        return d;
    }
}

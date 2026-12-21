package siplab.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi. Aggregation ke Anggota dan Petugas (objek tetap hidup tanpa
 * peminjaman), composition ke DetailPeminjaman (detail dibuat/dikelola di sini).
 */
public class Peminjaman {

    public static final String DIPINJAM = "DIPINJAM";
    public static final String KEMBALI = "KEMBALI";

    private String no;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private String status = DIPINJAM;
    private final List<DetailPeminjaman> detail = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        this.no = no;
        setTanggal(tanggal);
        setAnggota(anggota);
        this.petugas = petugas;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal peminjaman wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<DetailPeminjaman> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    /** Menambah detail; alat yang sama digabung jumlahnya. */
    public DetailPeminjaman tambahDetail(Alat alat, int jumlah) {
        for (DetailPeminjaman d : detail) {
            if (d.getAlat().getKode().equals(alat.getKode())) {
                d.setJumlah(d.getJumlah() + jumlah);
                return d;
            }
        }
        DetailPeminjaman baru = new DetailPeminjaman(alat, jumlah);
        detail.add(baru);
        return baru;
    }

    /** Dipakai DAO saat memuat detail dari database. */
    public void tambahDetail(DetailPeminjaman d) {
        detail.add(d);
    }

    public int getJumlahUnit() {
        int total = 0;
        for (DetailPeminjaman d : detail) {
            total += d.getJumlah();
        }
        return total;
    }

    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public int hariTerlambat(LocalDate tglKembali) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(getJatuhTempo(), tglKembali));
    }

    /** Pengembalian: setiap detail menghitung dendanya sendiri secara polimorfis. */
    public void kembalikan(LocalDate tglKembali) {
        if (KEMBALI.equals(status)) {
            throw new IllegalStateException("Peminjaman " + no + " sudah dikembalikan.");
        }
        if (tglKembali == null || tglKembali.isBefore(tanggal)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        }
        int hari = hariTerlambat(tglKembali);
        for (DetailPeminjaman d : detail) {
            d.kembalikan(tglKembali, hari);
        }
        status = KEMBALI;
    }

    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : detail) {
            total += d.getDenda();
        }
        return total;
    }
}

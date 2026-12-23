package id.ac.umk.siplab.model;


import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Peminjaman {
    public static final String DIPINJAM = "DIPINJAM";
    public static final String KEMBALI = "KEMBALI";

    private String no;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private String status = DIPINJAM;
    private final List<DetailPeminjaman> detail = new ArrayList<>();

    public Peminjaman() {}
    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        setNo(no);
        setTanggal(tanggal);
        setAnggota(anggota);
        setPetugas(petugas);
    }

    public String getNo() { return no; }
    public LocalDate getTanggal() { return tanggal; }
    public Anggota getAnggota() { return anggota; }
    public Petugas getPetugas() { return petugas; }
    public String getStatus() { return status; }
    public List<DetailPeminjaman> getDetail() { return List.copyOf(detail); }

    public void setNo(String no) {
        if (no == null || no.isBlank()) throw new IllegalArgumentException("Nomor pinjam wajib diisi.");
        this.no = no.trim();
    }
    public void setTanggal(LocalDate tanggal) { this.tanggal = Objects.requireNonNull(tanggal, "Tanggal wajib diisi."); }
    public void setAnggota(Anggota anggota) { this.anggota = Objects.requireNonNull(anggota, "Anggota wajib dipilih."); }
    public void setPetugas(Petugas petugas) { this.petugas = Objects.requireNonNull(petugas, "Petugas wajib dipilih."); }
    public void setStatus(String status) {
        if (!DIPINJAM.equals(status) && !KEMBALI.equals(status))
            throw new IllegalArgumentException("Status peminjaman tidak valid.");
        this.status = status;
    }

    public void tambahDetail(Alat alat, int jumlah) {
        detail.add(new DetailPeminjaman(alat, jumlah));
    }

    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public int getTotalJumlah() {
        int total = 0;
        for (DetailPeminjaman item : detail) total += item.getJumlah();
        return total;
    }

    public long getTotalDenda() {
        long total = 0;
        for (DetailPeminjaman item : detail) total += item.getDenda();
        return total;
    }

    public long hitungTotalDenda(LocalDate tanggalKembali) {
        if (tanggalKembali == null || tanggalKembali.isBefore(tanggal))
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        int terlambat = Math.toIntExact(Math.max(0, ChronoUnit.DAYS.between(getJatuhTempo(), tanggalKembali)));
        long total = 0;
        for (DetailPeminjaman item : detail) {
            Alat alat = item.getAlat(); // upcasting: aturan dipilih oleh objek konkret
            total += alat.hitungDenda(terlambat, item.getJumlah());
        }
        return total;
    }
}

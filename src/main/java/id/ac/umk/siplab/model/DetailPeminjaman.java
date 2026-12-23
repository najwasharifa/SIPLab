package id.ac.umk.siplab.model;


import java.time.LocalDate;
import java.util.Objects;

public class DetailPeminjaman {
    private Alat alat;
    private int jumlah;
    private LocalDate tglKembali;
    private long denda;

    public DetailPeminjaman() {}
    public DetailPeminjaman(Alat alat, int jumlah) {
        setAlat(alat);
        setJumlah(jumlah);
    }
    public Alat getAlat() { return alat; }
    public int getJumlah() { return jumlah; }
    public LocalDate getTglKembali() { return tglKembali; }
    public long getDenda() { return denda; }

    public void setAlat(Alat alat) { this.alat = Objects.requireNonNull(alat, "Alat wajib dipilih."); }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah alat harus lebih dari nol.");
        this.jumlah = jumlah;
    }
    public void setTglKembali(LocalDate tglKembali) { this.tglKembali = tglKembali; }
    public void setDenda(long denda) {
        if (denda < 0) throw new IllegalArgumentException("Denda tidak boleh negatif.");
        this.denda = denda;
    }
}

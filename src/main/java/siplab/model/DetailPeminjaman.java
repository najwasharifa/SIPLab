package siplab.model;

import java.time.LocalDate;

/** Bagian dari Peminjaman (composition): tidak berdiri sendiri tanpa header. */
public class DetailPeminjaman {

    private int id;
    private Alat alat;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Alat alat, int jumlah) {
        setAlat(alat);
        setJumlah(jumlah);
    }

    public DetailPeminjaman(int id, Alat alat, int jumlah, LocalDate tglKembali, int denda) {
        this(alat, jumlah);
        this.id = id;
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Alat getAlat() {
        return alat;
    }

    public void setAlat(Alat alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat harus dipilih.");
        }
        this.alat = alat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    /** Dynamic binding: rumus denda ditentukan subclass Alat (upcasting, tanpa instanceof). */
    public void kembalikan(LocalDate tgl, int hariTerlambat) {
        this.tglKembali = tgl;
        this.denda = alat.hitungDenda(hariTerlambat, jumlah);
    }
}

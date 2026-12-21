package siplab.model;

/** Superclass abstract objek yang dipinjam (F4 polymorphism). */
public abstract class Alat {

    private String kode;
    private String nama;
    private int stok;

    protected Alat() {
    }

    protected Alat(String kode, String nama, int stok) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode alat tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Aturan bisnis denda keterlambatan (di-override subclass).
     * @param hari   jumlah hari terlambat (0 bila tepat waktu)
     * @param jumlah jumlah unit yang dikembalikan
     */
    public abstract int hitungDenda(int hari, int jumlah);

    /** Nilai kolom alat.jenis. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}

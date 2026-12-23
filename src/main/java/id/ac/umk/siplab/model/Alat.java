package id.ac.umk.siplab.model;


public abstract class Alat {
    private String kode;
    private String nama;
    private int stok;

    public Alat() {}
    public Alat(String kode, String nama, int stok) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public int getStok() { return stok; }
    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) throw new IllegalArgumentException("Kode alat wajib diisi.");
        this.kode = kode.trim();
    }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama alat wajib diisi.");
        this.nama = nama.trim();
    }
    public void setStok(int stok) {
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        this.stok = stok;
    }

    // Method overloading: tanpa jumlah berarti satu unit alat.
    public long hitungDenda(int hari) { return hitungDenda(hari, 1); }
    public abstract long hitungDenda(int hari, int jumlah);

    protected void validasiDenda(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
    }

    @Override
    public String toString() { return kode + " - " + nama; }
}

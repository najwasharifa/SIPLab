package siplab.model;

/** Superclass abstract aktor peminjam (F3). Atribut private (F2). */
public abstract class Anggota {

    private int id;
    private String nama;
    private String noHp;

    protected Anggota() {
    }

    protected Anggota(String nama, String noHp) {
        setNama(nama);
        setNoHp(noHp);
    }

    protected Anggota(int id, String nama, String noHp) {
        this(nama, noHp);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus 8-15 digit angka.");
        }
        this.noHp = noHp.trim();
    }

    /** Aturan bisnis: batas jumlah unit alat yang boleh dipinjam (di-override subclass). */
    public abstract int getBatasPinjam();

    /** Aturan bisnis: lama pinjam dalam hari (di-override subclass). */
    public abstract int getLamaPinjam();

    /** Nilai kolom anggota.jenis. */
    public abstract String getJenis();

    /** NIM (mahasiswa) atau NIDN (dosen) -> kolom nomor_induk. */
    public abstract String getNomorInduk();

    /** Prodi (mahasiswa) atau unit (dosen) -> kolom prodi_unit. */
    public abstract String getProdiUnit();

    @Override
    public String toString() {
        return nama + " (" + getNomorInduk() + ")";
    }
}

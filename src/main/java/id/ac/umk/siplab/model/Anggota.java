package id.ac.umk.siplab.model;


public abstract class Anggota {
    private String id;
    private String nama;
    private String noHp;

    public Anggota() {}
    public Anggota(String id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }
    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }

    public void setId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID anggota wajib diisi.");
        this.id = id.trim();
    }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama anggota wajib diisi.");
        this.nama = nama.trim();
    }
    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("[+]?[0-9][0-9 -]{6,18}[0-9]")
                || noHp.replaceAll("[^0-9]", "").length() < 8)
            throw new IllegalArgumentException("Nomor HP tidak valid.");
        this.noHp = noHp.trim();
    }

    public abstract int getBatasPinjam();
    public abstract int getLamaPinjam();

    @Override
    public String toString() { return id + " - " + nama; }
}

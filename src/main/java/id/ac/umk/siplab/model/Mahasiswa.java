package id.ac.umk.siplab.model;


public class Mahasiswa extends Anggota {
    private String nim;
    private String prodi;

    public Mahasiswa() {}
    public Mahasiswa(String id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }
    public String getNim() { return nim; }
    public String getProdi() { return prodi; }
    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) throw new IllegalArgumentException("NIM wajib diisi.");
        this.nim = nim.trim();
    }
    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) throw new IllegalArgumentException("Prodi wajib diisi.");
        this.prodi = prodi.trim();
    }

    @Override
    public int getBatasPinjam() { return 2; }
    @Override
    public int getLamaPinjam() { return 3; }
}

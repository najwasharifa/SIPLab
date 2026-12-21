package siplab.model;

public class Mahasiswa extends Anggota {

    public static final int BATAS_PINJAM = 2;
    public static final int LAMA_PINJAM = 3;

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(String nama, String noHp, String nim, String prodi) {
        super(nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || !nim.trim().matches("[0-9A-Za-z]{5,20}")) {
            throw new IllegalArgumentException("NIM harus 5-20 karakter huruf/angka.");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.trim().isEmpty()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong.");
        }
        this.prodi = prodi.trim();
    }

    @Override
    public int getBatasPinjam() {
        return BATAS_PINJAM;
    }

    @Override
    public int getLamaPinjam() {
        return LAMA_PINJAM;
    }

    @Override
    public String getJenis() {
        return "MAHASISWA";
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    @Override
    public String getProdiUnit() {
        return prodi;
    }
}

package siplab.model;

public class Dosen extends Anggota {

    public static final int BATAS_PINJAM = 5;
    public static final int LAMA_PINJAM = 7;

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(String nama, String noHp, String nidn, String unit) {
        super(nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        if (nidn == null || !nidn.trim().matches("[0-9A-Za-z]{5,20}")) {
            throw new IllegalArgumentException("NIDN harus 5-20 karakter huruf/angka.");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Unit tidak boleh kosong.");
        }
        this.unit = unit.trim();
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
        return "DOSEN";
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }

    @Override
    public String getProdiUnit() {
        return unit;
    }
}

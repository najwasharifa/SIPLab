package id.ac.umk.siplab.model;


public class Dosen extends Anggota {
    private String nidn;
    private String unit;

    public Dosen() {}
    public Dosen(String id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }
    public String getNidn() { return nidn; }
    public String getUnit() { return unit; }
    public void setNidn(String nidn) {
        if (nidn == null || nidn.isBlank()) throw new IllegalArgumentException("NIDN wajib diisi.");
        this.nidn = nidn.trim();
    }
    public void setUnit(String unit) {
        if (unit == null || unit.isBlank()) throw new IllegalArgumentException("Unit wajib diisi.");
        this.unit = unit.trim();
    }

    @Override
    public int getBatasPinjam() { return 5; }
    @Override
    public int getLamaPinjam() { return 7; }
}

package siplab.model;

public class AlatNonElektronik extends Alat {

    public static final int TARIF_PER_HARI = 2000;

    public AlatNonElektronik() {
        super();
    }

    public AlatNonElektronik(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        if (hari <= 0 || jumlah <= 0) {
            return 0;
        }
        return hari * jumlah * TARIF_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "NONELEKTRONIK";
    }
}

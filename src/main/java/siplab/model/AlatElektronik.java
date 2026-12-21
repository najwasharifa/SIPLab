package siplab.model;

public class AlatElektronik extends Alat {

    public static final int TARIF_PER_HARI = 5000;

    public AlatElektronik() {
        super();
    }

    public AlatElektronik(String kode, String nama, int stok) {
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
        return "ELEKTRONIK";
    }
}

package id.ac.umk.siplab.model;


public class AlatElektronik extends Alat {
    public AlatElektronik() {}
    public AlatElektronik(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public long hitungDenda(int hari, int jumlah) {
        validasiDenda(jumlah);
        return (long) Math.max(0, hari) * jumlah * 5000;
    }
}

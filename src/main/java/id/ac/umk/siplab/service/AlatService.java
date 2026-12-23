package id.ac.umk.siplab.service;

import id.ac.umk.siplab.dao.AlatDao;
import id.ac.umk.siplab.model.*;
import java.sql.SQLException;
import java.util.List;

public class AlatService {
    private final AlatDao dao = new AlatDao();

    public Alat buat(String kode, String nama, String jenis, String stokTeks) {
        panjang(kode, 20, "Kode alat");
        panjang(nama, 100, "Nama alat");
        if (stokTeks == null || stokTeks.isBlank())
            throw new IllegalArgumentException("Stok wajib diisi.");
        int stok;
        try { stok = Integer.parseInt(stokTeks.trim()); }
        catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat yang valid.");
        }
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        if (jenis == null) throw new IllegalArgumentException("Jenis alat wajib dipilih.");
        return switch (jenis) {
            case "ELEKTRONIK" -> new AlatElektronik(kode, nama, stok);
            case "NON_ELEKTRONIK" -> new AlatNonElektronik(kode, nama, stok);
            default -> throw new IllegalArgumentException("Jenis alat tidak valid.");
        };
    }

    private void panjang(String nilai, int maks, String label) {
        if (nilai == null || nilai.isBlank()) throw new IllegalArgumentException(label + " wajib diisi.");
        if (nilai.trim().length() > maks)
            throw new IllegalArgumentException(label + " maksimal " + maks + " karakter.");
    }
    public void simpan(Alat a) throws SQLException { dao.simpan(a); }
    public void ubah(Alat a) throws SQLException { dao.ubah(a); }
    public void hapus(String kode) throws SQLException { dao.hapus(kode); }
    public List<Alat> cari(String kata) throws SQLException { return dao.cari(kata); }
}

package id.ac.umk.siplab;

import id.ac.umk.siplab.dao.*;
import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.AlatService;

public class Day3SmokeTest {
    private static int lulus;
    public static void main(String[] args) {
        AlatService s = new AlatService();
        Alat a = s.buat(" ALT006 ", " Multimeter digital ", "ELEKTRONIK", " 5 ");
        Alat b = s.buat("ALT007", "Tang", "NON_ELEKTRONIK", "0");
        cek(a instanceof AlatElektronik && a.getKode().equals("ALT006")
                && a.getNama().equals("Multimeter digital") && a.getStok() == 5, "Elektronik dibuat dan input dirapikan");
        cek(b instanceof AlatNonElektronik && b.getStok() == 0, "Non-elektronik dan stok nol valid");
        cek(a.hitungDenda(2, 3) == 30000 && b.hitungDenda(2, 3) == 12000, "Denda polimorfis tetap benar");
        tolak(() -> s.buat("", "Alat", "ELEKTRONIK", "1"), "Kode kosong ditolak");
        tolak(() -> s.buat("ALT006", "", "ELEKTRONIK", "1"), "Nama kosong ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "ELEKTRONIK", ""), "Stok kosong ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "ELEKTRONIK", "-1"), "Stok negatif ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "ELEKTRONIK", "abc"), "Stok huruf ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "ELEKTRONIK", "1.5"), "Stok pecahan ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "ELEKTRONIK", "2147483648"), "Stok melebihi rentang int ditolak");
        tolak(() -> s.buat("X".repeat(21), "Alat", "ELEKTRONIK", "1"), "Kode terlalu panjang ditolak");
        tolak(() -> s.buat("ALT006", "X".repeat(101), "ELEKTRONIK", "1"), "Nama terlalu panjang ditolak");
        tolak(() -> s.buat("ALT006", "Alat", "LAINNYA", "1"), "Jenis tidak valid ditolak");
        tolak(() -> a.setStok(-1), "Setter Alat melindungi stok");
        tolak(() -> a.setNama(" "), "Setter Alat melindungi nama");
        cek(Dao.class.isAssignableFrom(AlatDao.class) && Dao.class.isAssignableFrom(AnggotaDao.class),
                "Dua DAO mengimplementasikan kontrak Dao");
        System.out.println("Total lulus: " + lulus);
        System.out.println("Tes ini tidak membuka MySQL atau GUI; CRUD nyata wajib diuji di laptop.");
    }

    private static void cek(boolean benar, String label) {
        if (!benar) throw new AssertionError(label);
        lulus++;
        System.out.println("[LULUS] " + label);
    }
    private static void tolak(Runnable r, String label) {
        try { r.run(); throw new AssertionError(label); }
        catch (IllegalArgumentException ex) { cek(true, label); }
    }
}

package id.ac.umk.siplab;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.*;
import id.ac.umk.siplab.util.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.regex.*;

public class Day2SmokeTest {
    private static int lulus;
    public static void main(String[] args) throws Exception {
        String sql = Files.readString(Path.of("sql/01_setup_siplab.sql"));
        Matcher m = Pattern.compile("'demo','([^']+)'").matcher(sql);
        cek(m.find(), "Hash akun demo tersedia di script SQL");
        String hash = m.group(1);
        cek(PasswordHash.cocok("demo123".toCharArray(), hash), "Password demo cocok dengan hash SQL");
        cek(!PasswordHash.cocok("salah".toCharArray(), hash), "Password salah ditolak oleh pemeriksa hash");
        cek(!PasswordHash.cocok("demo123".toCharArray(), "format-salah"), "Hash rusak ditolak");
        AnggotaService service = new AnggotaService();
        Anggota a = service.buat("AG006", "Uji", "081234567895", "MAHASISWA", "M006", "SI");
        cek(a instanceof Mahasiswa && a.getBatasPinjam() == 2, "Factory service membuat Mahasiswa");
        Anggota d = service.buat("AG007", "Dosen Uji", "081234567896", "DOSEN", "D007", "FT");
        cek(d instanceof Dosen && d.getLamaPinjam() == 7, "Factory service membuat Dosen");
        tolak(() -> service.buat("AG006", "", "081234567895", "MAHASISWA", "M006", "SI"), "Nama kosong ditolak");
        tolak(() -> service.buat("AG006", "Uji", "123", "MAHASISWA", "M006", "SI"), "HP tidak valid ditolak");
        tolak(() -> service.buat("A".repeat(21), "Uji", "081234567895", "MAHASISWA", "M006", "SI"), "ID terlalu panjang ditolak");
        tolak(() -> service.buat("AG006", "Uji", "081234567895", "DOSEN", "", "FT"), "NIDN kosong ditolak");
        try {
            new LoginService().login("", "demo123".toCharArray());
            throw new AssertionError("Username kosong seharusnya ditolak");
        } catch (IllegalArgumentException ex) { cek(true, "Username kosong ditolak sebelum akses DB"); }
        if (!Files.exists(Path.of("db.properties"))) {
            try {
                Koneksi.buka();
                throw new AssertionError("Konfigurasi hilang seharusnya ditolak");
            } catch (SQLException ex) {
                cek(ex.getMessage().contains("db.properties"), "Konfigurasi tidak ada menghasilkan pesan jelas");
            }
        }
        System.out.println("Total lulus: " + lulus);
        System.out.println("Bukan uji CRUD database/GUI; pengujian tersebut membutuhkan MySQL dan layar.");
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

package siplab;

import java.time.LocalDate;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.util.Rupiah;

/** Bukti Hari 1: polymorphism dan aturan bisnis lewat overriding, dijalankan di konsol. */
public final class DemoPolimorfisme {

    private DemoPolimorfisme() {
    }

    public static void jalankan() {
        Anggota[] anggota = {
            new Mahasiswa("Andi Pratama", "081234567890", "202251001", "Sistem Informasi"),
            new Dosen("Dr. Budi Santoso", "081298765432", "0612345678", "Fakultas Teknik")
        };
        System.out.println("=== Aturan anggota (upcasting ke Anggota) ===");
        for (Anggota a : anggota) {
            System.out.printf("%-10s batas %d alat, lama %d hari%n", a.getJenis(), a.getBatasPinjam(), a.getLamaPinjam());
        }

        Alat[] alat = {
            new AlatElektronik("ALT-001", "Multimeter Digital", 10),
            new AlatNonElektronik("ALT-004", "Obeng Set", 12)
        };
        System.out.println("\n=== Denda terlambat 3 hari, 2 unit (dynamic binding) ===");
        for (Alat a : alat) {
            System.out.printf("%-14s %s%n", a.getJenis(), Rupiah.format(a.hitungDenda(3, 2)));
        }

        Peminjaman p = new Peminjaman("PJ-DEMO-001", LocalDate.of(2026, 12, 1), anggota[0],
                new Petugas(1, "admin", null, "Petugas Lab"));
        p.tambahDetail(alat[0], 1);
        p.tambahDetail(alat[1], 1);
        p.kembalikan(LocalDate.of(2026, 12, 6)); // jatuh tempo 4 Des -> terlambat 2 hari
        System.out.println("\n=== Pengembalian terlambat " + p.hariTerlambat(LocalDate.of(2026, 12, 6)) + " hari ===");
        System.out.println("Total denda: " + Rupiah.format(p.getTotalDenda()));
    }
}

package id.ac.umk.siplab;

import id.ac.umk.siplab.model.*;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Anggota mahasiswa = new Mahasiswa("AG001", "Dina (demo)", "081234567890", "M001", "Sistem Informasi");
        Anggota dosen = new Dosen("AG002", "Raka (demo)", "081234567891", "D001", "Fakultas Teknik");
        Alat elektronik = new AlatElektronik("ALT001", "Multimeter", 8);
        Alat nonElektronik = new AlatNonElektronik("ALT002", "Obeng", 12);
        Petugas petugas = new Petugas(1, "demo", "contoh-bukan-password-asli", "Petugas Demo");

        System.out.println("=== SIPLab | Demo Day 1 ===");
        for (Anggota a : new Anggota[]{mahasiswa, dosen}) {
            System.out.printf("%s | batas %d unit | lama %d hari%n",
                    a.getNama(), a.getBatasPinjam(), a.getLamaPinjam());
        }
        cek(mahasiswa.getBatasPinjam() == 2 && mahasiswa.getLamaPinjam() == 3, "Aturan mahasiswa");
        cek(dosen.getBatasPinjam() == 5 && dosen.getLamaPinjam() == 7, "Aturan dosen");
        cek(elektronik.hitungDenda(2) == 10000, "Overloading denda satu unit");
        cek(nonElektronik.hitungDenda(2, 2) == 8000, "Denda alat non-elektronik");

        Peminjaman p = new Peminjaman("P001", LocalDate.of(2026, 12, 20), mahasiswa, petugas);
        p.tambahDetail(elektronik, 1);
        p.tambahDetail(nonElektronik, 1);
        long totalDenda = p.hitungTotalDenda(LocalDate.of(2026, 12, 25));
        System.out.println("Jatuh tempo: " + p.getJatuhTempo());
        System.out.println("Estimasi denda 2 hari: Rp" + totalDenda);
        cek(totalDenda == 14000, "Total denda dinamis");
        cek(p.hitungTotalDenda(p.getJatuhTempo()) == 0, "Kembali tepat waktu");
        try {
            elektronik.setStok(-1);
            throw new AssertionError("Stok negatif seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            System.out.println("[LULUS] " + e.getMessage());
        }
        try {
            mahasiswa.setNama(" ");
            throw new AssertionError("Nama kosong seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            System.out.println("[LULUS] " + e.getMessage());
        }
        System.out.println("Day 1: demo fundamental OOP selesai.");
    }

    private static void cek(boolean sesuai, String nama) {
        if (!sesuai) throw new AssertionError("GAGAL: " + nama);
        System.out.println("[LULUS] " + nama);
    }
}

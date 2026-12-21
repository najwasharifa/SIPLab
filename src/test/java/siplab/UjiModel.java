package siplab;

import java.time.LocalDate;
import siplab.dao.LaporanDao.BarisRekap;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.service.LaporanService;
import siplab.util.Dokumen;
import siplab.util.HashUtil;
import siplab.util.PdfExporter;

/**
 * Uji sederhana tanpa database (tanpa JUnit). Jalankan:
 *   java -cp target/classes:target/test-classes siplab.UjiModel
 */
public class UjiModel {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) throws Exception {
        // F2: setter menolak nilai tidak sah
        harusGagal("nama anggota kosong", () -> new Mahasiswa().setNama("  "));
        harusGagal("stok negatif", () -> new AlatElektronik().setStok(-1));
        harusGagal("jumlah detail 0", () -> new Peminjaman().tambahDetail(new AlatElektronik("A", "A", 1), 0));
        harusGagal("no HP bukan angka", () -> new Dosen().setNoHp("abc"));

        // F4: aturan lewat overriding
        Anggota m = new Mahasiswa("Andi", "081234567890", "202251001", "SI");
        Anggota d = new Dosen("Budi", "081234567891", "0612345678", "FT");
        cek("batas mahasiswa = 2", m.getBatasPinjam() == 2);
        cek("lama mahasiswa = 3", m.getLamaPinjam() == 3);
        cek("batas dosen = 5", d.getBatasPinjam() == 5);
        cek("lama dosen = 7", d.getLamaPinjam() == 7);
        Alat e = new AlatElektronik("E1", "Multimeter", 5);
        Alat n = new AlatNonElektronik("N1", "Obeng", 5);
        cek("denda elektronik 3 hari x 2 unit = 30000", e.hitungDenda(3, 2) == 30000);
        cek("denda non-elektronik 3 hari x 2 unit = 12000", n.hitungDenda(3, 2) == 12000);
        cek("tidak terlambat = 0", e.hitungDenda(0, 2) == 0 && n.hitungDenda(-1, 2) == 0);

        // total denda polimorfis + jatuh tempo
        Petugas t = new Petugas(1, "admin", null, "Petugas");
        Peminjaman p = new Peminjaman("PJ-1", LocalDate.of(2026, 12, 1), m, t);
        p.tambahDetail(e, 1);
        p.tambahDetail(n, 1);
        p.tambahDetail(e, 1); // alat sama digabung -> jumlah 2
        cek("detail alat sama digabung", p.getDetail().size() == 2 && p.getJumlahUnit() == 3);
        cek("jatuh tempo = tgl + lama pinjam", p.getJatuhTempo().equals(LocalDate.of(2026, 12, 4)));
        harusGagal("kembali sebelum tanggal pinjam", () -> p.kembalikan(LocalDate.of(2026, 11, 30)));
        p.kembalikan(LocalDate.of(2026, 12, 6)); // terlambat 2 hari: elektronik 2 unit + non 1 unit
        cek("total denda = 2*2*5000 + 2*1*2000 = 24000", p.getTotalDenda() == 24000);
        cek("status KEMBALI", Peminjaman.KEMBALI.equals(p.getStatus()));
        harusGagal("kembalikan dua kali", () -> p.kembalikan(LocalDate.of(2026, 12, 7)));

        // hash password sama dengan SHA2('admin123',256) di MySQL
        cek("sha256 admin123", HashUtil.sha256("admin123")
                .equals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"));

        // laporan -> PDF valid
        byte[] pdf = PdfExporter.buat(LaporanService.susunBukti(p));
        cek("PDF bukti diawali %PDF dan diakhiri %%EOF",
                new String(pdf, 0, 5).startsWith("%PDF-") && new String(pdf).trim().endsWith("%%EOF"));
        Dokumen rekap = LaporanService.susunRekap(
                java.util.List.of(new BarisRekap("Andi", "MAHASISWA", 1, 2, 5000)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        cek("rekap berisi 1 baris + ringkasan", rekap.baris.size() == 1 && rekap.ringkasan.size() == 4);

        System.out.printf("%nHasil: %d lulus, %d gagal%n", lulus, gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void cek(String nama, boolean ok) {
        System.out.println((ok ? "[LULUS] " : "[GAGAL] ") + nama);
        if (ok) {
            lulus++;
        } else {
            gagal++;
        }
    }

    private static void harusGagal(String nama, Runnable aksi) {
        try {
            aksi.run();
            cek(nama + " ditolak", false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            cek(nama + " ditolak (" + ex.getMessage() + ")", true);
        }
    }
}

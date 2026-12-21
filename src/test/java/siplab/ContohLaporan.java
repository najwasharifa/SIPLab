package siplab;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import siplab.dao.LaporanDao.BarisRekap;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Dosen;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.service.LaporanService;
import siplab.util.PdfExporter;

/** Membuat contoh PDF L1 dan L2 dari data contoh di sql/siplab.sql (tanpa database). */
public class ContohLaporan {
    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args.length > 0 ? args[0] : "laporan");
        Files.createDirectories(dir);

        Peminjaman p = new Peminjaman("PJ-20261205-001", LocalDate.of(2026, 12, 5),
                new Dosen(5, "Dr. Budi Santoso", "081298765401", "0612345678", "Fakultas Teknik"),
                new Petugas(1, "admin", null, "Petugas Laboratorium"));
        p.tambahDetail(new AlatElektronik("ALT-002", "Osiloskop", 5), 1);
        p.tambahDetail(new AlatNonElektronik("ALT-005", "Kabel Jumper", 30), 3);
        p.kembalikan(LocalDate.of(2026, 12, 14));
        PdfExporter.simpan(LaporanService.susunBukti(p), dir.resolve("L1-bukti-peminjaman.pdf"));

        List<BarisRekap> rekap = List.of(
                new BarisRekap("Dr. Budi Santoso", "DOSEN", 1, 4, 22000),
                new BarisRekap("Andi Pratama", "MAHASISWA", 1, 2, 5000),
                new BarisRekap("Siti Nurhaliza", "MAHASISWA", 1, 2, 0));
        PdfExporter.simpan(LaporanService.susunRekap(rekap, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 18)),
                dir.resolve("L2-rekap-periode.pdf"));
        System.out.println("PDF dibuat di " + dir.toAbsolutePath());
    }
}

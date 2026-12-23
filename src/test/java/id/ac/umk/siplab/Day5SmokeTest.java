package id.ac.umk.siplab;

import id.ac.umk.siplab.dao.LaporanDao;
import id.ac.umk.siplab.report.*;
import id.ac.umk.siplab.service.LaporanService;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public final class Day5SmokeTest {
    private static int lulus;
    private static void cek(boolean ok,String pesan){if(!ok)throw new AssertionError(pesan);lulus++;System.out.println("[LULUS] "+pesan);}
    private static void tolak(Runnable r,String pesan){try{r.run();throw new AssertionError(pesan);}catch(IllegalArgumentException e){cek(true,pesan);}}
    public static void main(String[] args)throws Exception{
        LocalDate a=LocalDate.parse("2026-12-01"),b=LocalDate.parse("2026-12-31"),k=LocalDate.parse("2026-12-24");
        cek(LaporanService.nomorValid(" PJ004-03 ").equals("PJ004-03"),"Nomor transaksi dipangkas");
        tolak(()->LaporanService.nomorValid(""),"Nomor kosong ditolak");
        tolak(()->LaporanService.nomorValid("x".repeat(31)),"Nomor terlalu panjang ditolak");
        cek(LaporanService.tanggal("2026-12-24").equals(k),"Tanggal valid diterima");
        tolak(()->LaporanService.tanggal("2026-02-30"),"Tanggal mustahil ditolak");
        tolak(()->LaporanService.tanggal("24/12/2026"),"Format tanggal salah ditolak");
        tolak(()->LaporanService.periodeValid(b,a),"Rentang tanggal terbalik ditolak");
        LaporanService.periodeValid(k,k);cek(true,"Rentang satu hari diterima");
        var data=new LaporanDao.Bukti("PJ004-03",k.minusDays(5),"KEMBALI","AG001","Dina Demo","MAHASISWA","Petugas Demo",
            List.of(new LaporanDao.Item("ALT001","Multimeter","ELEKTRONIK",1,k,10000),
                new LaporanDao.Item("ALT002","Obeng","NON_ELEKTRONIK",1,k,4000)));
        DataLaporan l1=LaporanService.formatBukti(data);
        cek(l1.baris().size()==2,"L1 berisi dua detail");
        cek(l1.ringkasan().contains("Rp14.000"),"L1 total denda Rp14.000");
        cek(l1.info().get(3).contains("2026-12-22"),"L1 jatuh tempo mahasiswa");
        var data2=new LaporanDao.Bukti("PJ004-06",k,"DIPINJAM","AG002","Raka Demo","DOSEN","Petugas Demo",List.of(new LaporanDao.Item("ALT001","Multimeter","ELEKTRONIK",5,null,0)));
        var aktif=LaporanService.formatBukti(data2);
        cek(aktif.info().get(3).contains("2026-12-31")&&aktif.baris().get(0).get(4).equals("Belum kembali"),"L1 dosen dan transaksi aktif");
        DataLaporan l2=LaporanService.formatRekap(a,b,List.of(new LaporanDao.Rekap("AG001","Dina Demo","MAHASISWA",2,4,14000),
            new LaporanDao.Rekap("AG002","Raka Demo","DOSEN",1,5,0)));
        cek(l2.baris().size()==2 && l2.ringkasan().contains("3 transaksi")&&l2.ringkasan().contains("9 unit")&&l2.ringkasan().contains("Rp14.000"),"L2 agregasi fixture tepat");
        DataLaporan kosong=LaporanService.formatRekap(a,b,List.of());
        cek(kosong.baris().isEmpty()&&kosong.ringkasan().contains("0 transaksi"),"L2 periode kosong");
        cek(LaporanDao.SQL_L1.contains("WHERE p.no=?"),"L1 parameter nomor");
        cek(LaporanDao.SQL_L2.contains("COUNT(DISTINCT p.no)")&&LaporanDao.SQL_L2.contains("GROUP BY")&&LaporanDao.SQL_L2.contains("BETWEEN ? AND ?"),"L2 DISTINCT, GROUP BY dan parameter tanggal");
        Path output=args.length>0?Path.of(args[0]):Files.createTempDirectory("siplab-day5");
        Files.createDirectories(output);
        for(var pair:List.of(Map.entry("fixture-L1.pdf",l1),Map.entry("fixture-L2.pdf",l2),Map.entry("fixture-kosong.pdf",kosong))) {
            Path file=output.resolve(pair.getKey());EksporPdf.simpan(pair.getValue(),file);
            byte[] bytes=Files.readAllBytes(file);
            cek(bytes.length>1000&&new String(bytes,0,8,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-1.4"),"PDF valid secara struktur dasar: "+pair.getKey());
        }
        List<LaporanDao.Rekap> banyak=new ArrayList<>();
        for(int i=0;i<80;i++)banyak.add(new LaporanDao.Rekap("AG"+i,"Nama Anggota "+i+" Contoh Nama Panjang","MAHASISWA",1,2,0));
        DataLaporan multipage=LaporanService.formatRekap(a,b,banyak);
        cek(EksporPdf.render(multipage).size()>1,"PDF banyak data dipaginasi");
        EksporPdf.simpan(multipage,output.resolve("fixture-multipage.pdf"));
        System.out.println("Total lulus: "+lulus);
        System.out.println("Fixture buatan, bukan query database laptop; PDF ini bukan hasil pengujian GUI aktual.");
    }
}

package id.ac.umk.siplab;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.PeminjamanService;
import id.ac.umk.siplab.service.PeminjamanService.Item;
import id.ac.umk.siplab.util.TransaksiJdbc;
import java.lang.reflect.Proxy;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class Day4SmokeTest {
    private static int lulus;
    public static void main(String[] args) throws Exception {
        Anggota m = new Mahasiswa("AG001","Dina","081234567890","M001","SI");
        Anggota d = new Dosen("AG002","Raka","081234567891","D001","FT");
        Petugas p = new Petugas(1,"demo","hash","Petugas Demo");
        Alat e = new AlatElektronik("ALT001","Multimeter",8);
        Alat n = new AlatNonElektronik("ALT002","Obeng",12);
        var satu=PeminjamanService.gabung(List.of(new Item("ALT001",1),new Item("ALT001",1)));
        cek(satu.size()==1 && satu.get("ALT001")==2,"Item sejenis digabung");
        tolak(()->PeminjamanService.gabung(List.of()),"Detail kosong ditolak");
        tolak(()->PeminjamanService.gabung(List.of(new Item("ALT001",0))),"Jumlah nol ditolak");
        tolak(()->PeminjamanService.gabung(List.of(new Item("ALT001",-1))),"Jumlah negatif ditolak");
        PeminjamanService.cekBatas(m,0,satu);cek(true,"Mahasiswa boleh 2 unit");
        tolak(()->PeminjamanService.cekBatas(m,1,satu),"Batas mahasiswa menghitung pinjaman aktif");
        PeminjamanService.cekBatas(d,0,Map.of("ALT001",5));cek(true,"Dosen boleh 5 unit");
        tolak(()->PeminjamanService.cekBatas(d,0,Map.of("ALT001",6)),"Dosen melebihi 5 ditolak");
        PeminjamanService.cekStok(e,8);cek(true,"Jumlah sama dengan stok diterima");
        tolak(()->PeminjamanService.cekStok(e,9),"Jumlah melebihi stok ditolak");
        var hari=LocalDate.now();var pinjam=new Peminjaman("UJI",hari.minusDays(5),m,p);
        pinjam.tambahDetail(e,1);pinjam.tambahDetail(n,1);
        cek(pinjam.getJatuhTempo().equals(hari.minusDays(2)),"Jatuh tempo mahasiswa 3 hari");
        cek(PeminjamanService.hitungKembali(pinjam,hari)==14000,"Denda dua hari: Rp14.000 untuk 2 jenis");
        cek(pinjam.getDetail().get(0).getDenda()==10000 && pinjam.getDetail().get(1).getDenda()==4000,"Denda per detail tercatat");
        cek(PeminjamanService.hitungKembali(pinjam,hari.minusDays(2))==0,"Kembali tepat waktu bebas denda");
        tolak(()->PeminjamanService.hitungKembali(pinjam,hari.minusDays(6)),"Tanggal kembali sebelum pinjam ditolak");
        tolak(()->PeminjamanService.cekTanggal(hari.plusDays(1)),"Tanggal masa depan ditolak");
        // JDBC tiruan hanya menguji kontrol alur, bukan perilaku server MySQL.
        List<String> log=new ArrayList<>();
        int hasil=TransaksiJdbc.jalankan(tiruan(log),c->42);
        cek(hasil==42 && log.equals(List.of("isolation","auto:false","commit","close")),"Alur sukses: commit dan close");
        log.clear();
        try {TransaksiJdbc.jalankan(tiruan(log),c->{throw new SQLException("simulasi");});throw new AssertionError("SQL harus gagal");}
        catch(SQLException ex){cek(log.equals(List.of("isolation","auto:false","rollback","close")),"SQL gagal: rollback dan close");}
        log.clear();
        try {TransaksiJdbc.jalankan(tiruan(log),c->{throw new IllegalArgumentException("simulasi stok");});throw new AssertionError("Validasi harus gagal");}
        catch(IllegalArgumentException ex){cek(log.equals(List.of("isolation","auto:false","rollback","close")),"Validasi gagal: rollback dan close");}
        System.out.println("Total lulus: "+lulus);
        System.out.println("Tes transaksi memakai Connection tiruan; belum menguji MySQL/GUI maupun perubahan stok aktual.");
    }
    private static Connection tiruan(List<String> log) {
        return (Connection)Proxy.newProxyInstance(Day4SmokeTest.class.getClassLoader(),new Class[]{Connection.class},(obj,met,args)->{
            switch(met.getName()){
                case "setTransactionIsolation" -> log.add("isolation");
                case "setAutoCommit" -> log.add("auto:"+args[0]);
                case "commit","rollback","close" -> log.add(met.getName());
                default -> throw new UnsupportedOperationException(met.getName());
            }
            return null;
        });
    }
    private static void cek(boolean benar,String label){if(!benar)throw new AssertionError(label);lulus++;System.out.println("[LULUS] "+label);}
    private static void tolak(Runnable r,String label){try{r.run();throw new AssertionError(label);}catch(IllegalArgumentException ex){cek(true,label);}}
}

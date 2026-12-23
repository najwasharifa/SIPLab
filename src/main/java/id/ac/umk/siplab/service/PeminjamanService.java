package id.ac.umk.siplab.service;

import id.ac.umk.siplab.dao.*;
import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.util.Koneksi;
import id.ac.umk.siplab.util.TransaksiJdbc;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class PeminjamanService {
    private final PeminjamanDao dao=new PeminjamanDao();
    public record Item(String kode,int jumlah) {}

    public static Map<String,Integer> gabung(List<Item> items) {
        if(items==null || items.isEmpty()) throw new IllegalArgumentException("Tambahkan minimal satu alat.");
        Map<String,Integer> hasil=new TreeMap<>();
        for(Item i:items) {
            if(i==null || i.kode()==null || i.kode().isBlank()) throw new IllegalArgumentException("Kode alat wajib dipilih.");
            if(i.jumlah()<=0) throw new IllegalArgumentException("Jumlah alat harus lebih dari nol.");
            try { hasil.merge(i.kode().trim(),i.jumlah(),Math::addExact); }
            catch(ArithmeticException e) { throw new IllegalArgumentException("Jumlah alat terlalu besar."); }
        }
        return hasil;
    }
    public static void cekBatas(Anggota a,int aktif,Map<String,Integer> items) {
        long total=aktif;
        for(int n:items.values()) total+=n;
        if(total>a.getBatasPinjam())
            throw new IllegalArgumentException("Batas pinjam "+a.getBatasPinjam()+" unit; sedang dipinjam "+aktif+" unit.");
    }
    public static void cekStok(Alat a,int jumlah) {
        if(jumlah<=0 || jumlah>a.getStok()) throw new IllegalArgumentException("Stok "+a.getKode()+" tidak cukup (tersedia "+a.getStok()+").");
    }
    public static void cekTanggal(LocalDate t) {
        if(t==null || t.isAfter(LocalDate.now()) || t.getYear()<1000)
            throw new IllegalArgumentException("Tanggal harus valid dan tidak boleh melebihi hari ini.");
    }
    public static long hitungKembali(Peminjaman p,LocalDate kembali) {
        cekTanggal(kembali);
        if(kembali.isBefore(p.getTanggal())) throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        int terlambat=Math.toIntExact(Math.max(0,ChronoUnit.DAYS.between(p.getJatuhTempo(),kembali)));
        long total=0;
        for(DetailPeminjaman d:p.getDetail()) {
            Alat alat=d.getAlat(); // dynamic binding tanpa percabangan jenis
            long denda=alat.hitungDenda(terlambat,d.getJumlah());
            d.setTglKembali(kembali);d.setDenda(denda);total=Math.addExact(total,denda);
        }
        return total;
    }
    public void pinjam(String no,LocalDate tanggal,String anggotaId,Petugas petugas,List<Item> items) throws SQLException {
        if(no==null || no.isBlank() || no.trim().length()>30) throw new IllegalArgumentException("Nomor transaksi wajib diisi (maksimal 30 karakter).");
        if(anggotaId==null || anggotaId.isBlank() || petugas==null) throw new IllegalArgumentException("Anggota dan petugas wajib ada.");
        cekTanggal(tanggal);
        Map<String,Integer> daftar=gabung(items);
        TransaksiJdbc.jalankan(Koneksi.buka(),c->{
            Anggota anggota=dao.kunciAnggota(c,anggotaId);
            cekBatas(anggota,dao.jumlahAktif(c,anggotaId),daftar);
            Peminjaman p=new Peminjaman(no,tanggal,anggota,petugas);
            // Header dan perubahan stok terdahulu ikut rollback jika item berikutnya gagal.
            dao.simpanHeader(c,p);
            for(var e:daftar.entrySet()) {
                Alat a=dao.kunciAlat(c,e.getKey());
                cekStok(a,e.getValue());
                p.tambahDetail(a,e.getValue());
                DetailPeminjaman d=p.getDetail().get(p.getDetail().size()-1);
                dao.simpanDetail(c,p.getNo(),d);
                dao.kurangiStok(c,a.getKode(),d.getJumlah());
            }
            return null;
        });
    }
    public long kembali(String no,LocalDate tanggal,Petugas petugas) throws SQLException {
        if(no==null || no.isBlank() || petugas==null) throw new IllegalArgumentException("Pilih transaksi terlebih dahulu.");
        cekTanggal(tanggal);
        return TransaksiJdbc.jalankan(Koneksi.buka(),c->{
            var h=dao.kunciHeader(c,no);
            if(!Peminjaman.DIPINJAM.equals(h.status())) throw new IllegalArgumentException("Transaksi sudah dikembalikan.");
            Anggota a=dao.kunciAnggota(c,h.anggota());
            Peminjaman p=new Peminjaman(no,h.tanggal(),a,petugas);
            for(var e:dao.detailAktif(c,no).entrySet())
                p.tambahDetail(dao.kunciAlat(c,e.getKey()),e.getValue());
            long total=hitungKembali(p,tanggal);
            for(DetailPeminjaman d:p.getDetail()) {
                dao.simpanKembali(c,no,d);
                dao.tambahStok(c,d.getAlat().getKode(),d.getJumlah());
            }
            dao.tutupTransaksi(c,no);
            return total;
        });
    }
    public List<Anggota> anggota() throws SQLException {return new AnggotaDao().cariSemua();}
    public List<Alat> alat() throws SQLException {return new AlatDao().cariSemua();}
    public List<PeminjamanDao.Ringkas> cari(String kata,String status) throws SQLException {return dao.cari(kata,status);}
    public List<PeminjamanDao.Detail> detail(String no) throws SQLException {return dao.detail(no);}
}

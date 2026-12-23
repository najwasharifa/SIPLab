package id.ac.umk.siplab.service;

import id.ac.umk.siplab.dao.LaporanDao;
import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.report.DataLaporan;
import java.sql.SQLException;
import java.time.*;
import id.ac.umk.siplab.util.TanggalInput;
import java.util.*;

public final class LaporanService {
    private final LaporanDao dao=new LaporanDao();
    public static String nomorValid(String no) {
        if(no==null||no.isBlank()||no.trim().length()>30)
            throw new IllegalArgumentException("Nomor transaksi wajib diisi (maksimal 30 karakter).");
        return no.trim();
    }
    public static LocalDate tanggal(String t) {
        return TanggalInput.baca(t);
    }
    public static void periodeValid(LocalDate awal,LocalDate akhir) {
        if(awal==null||akhir==null||awal.isAfter(akhir))
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
    }
    public DataLaporan bukti(String no) throws SQLException {
        var b=dao.bukti(nomorValid(no)).orElseThrow(()->new IllegalArgumentException("Nomor transaksi tidak ditemukan."));
        return formatBukti(b);
    }
    public DataLaporan rekap(String awal,String akhir) throws SQLException {
        LocalDate a=tanggal(awal),b=tanggal(akhir); periodeValid(a,b);
        return formatRekap(a,b,dao.rekap(a,b));
    }
    static String rupiah(long n) {return "Rp"+String.format(Locale.forLanguageTag("id-ID"),"%,d",n);}
    public static DataLaporan formatBukti(LaporanDao.Bukti b) {
        int lama=switch(b.jenis()) {
            case "MAHASISWA" -> new Mahasiswa().getLamaPinjam();
            case "DOSEN" -> new Dosen().getLamaPinjam();
            default -> throw new IllegalArgumentException("Jenis anggota tidak dikenal.");
        };
        List<List<String>> rows=new ArrayList<>();
        long total=0,unit=0;
        for(var i:b.items()) {
            total=Math.addExact(total,i.denda()); unit=Math.addExact(unit,i.jumlah());
            rows.add(List.of(i.kode(),i.nama(),i.jenis().replace('_',' '),Integer.toString(i.jumlah()),
                i.kembali()==null?"Belum kembali":i.kembali().toString(),rupiah(i.denda())));
        }
        return new DataLaporan("L1 - Bukti Peminjaman",
            List.of("Nomor transaksi: "+b.no()+"   Status: "+b.status(),
                "Anggota: "+b.anggotaId()+" - "+b.anggota()+" ("+b.jenis()+")",
                "Petugas: "+b.petugas(),
                "Tanggal pinjam: "+b.tanggal()+"   Jatuh tempo: "+b.tanggal().plusDays(lama)),
            List.of("Kode","Nama alat","Jenis","Jumlah","Kembali","Denda"),rows,
            "Total alat: "+unit+" unit   |   Total denda tercatat: "+rupiah(total));
    }
    public static DataLaporan formatRekap(LocalDate awal,LocalDate akhir,List<LaporanDao.Rekap> data) {
        periodeValid(awal,akhir);
        List<List<String>> rows=new ArrayList<>();
        long tr=0,unit=0,denda=0;
        for(var r:data) {
            tr=Math.addExact(tr,r.transaksi());unit=Math.addExact(unit,r.unit());denda=Math.addExact(denda,r.denda());
            rows.add(List.of(r.id(),r.nama(),r.jenis(),Long.toString(r.transaksi()),Long.toString(r.unit()),rupiah(r.denda())));
        }
        return new DataLaporan("L2 - Rekap Peminjaman per Periode",
            List.of("Periode tanggal pinjam: "+awal+" s.d. "+akhir,
                "Agregasi per anggota; jumlah transaksi unik, unit alat dan denda tercatat.",
                "Status DIPINJAM dan KEMBALI termasuk dalam rekap."),
            List.of("ID","Nama anggota","Jenis","Transaksi","Unit","Denda"),rows,
            "Total: "+tr+" transaksi   |   "+unit+" unit   |   "+rupiah(denda));
    }
}

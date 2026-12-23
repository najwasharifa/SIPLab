package id.ac.umk.siplab.dao;

import id.ac.umk.siplab.util.Koneksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public final class LaporanDao {
    public static final String SQL_L1 = """
        SELECT p.no,p.tanggal,p.status,a.id AS anggota_id,a.nama AS anggota,a.jenis AS jenis_anggota,
               pt.nama AS petugas,d.kode_alat,al.nama AS nama_alat,al.jenis AS jenis_alat,
               d.jumlah,d.tgl_kembali,d.denda
        FROM peminjaman p JOIN anggota a ON a.id=p.anggota_id
        JOIN petugas pt ON pt.id=p.petugas_id
        JOIN detail_peminjaman d ON d.no_peminjaman=p.no
        JOIN alat al ON al.kode=d.kode_alat
        WHERE p.no=? ORDER BY d.kode_alat
        """;
    public static final String SQL_L2 = """
        SELECT a.id,a.nama,a.jenis,COUNT(DISTINCT p.no) AS transaksi,
               SUM(d.jumlah) AS unit,COALESCE(SUM(d.denda),0) AS denda
        FROM anggota a JOIN peminjaman p ON p.anggota_id=a.id
        JOIN detail_peminjaman d ON d.no_peminjaman=p.no
        WHERE p.tanggal BETWEEN ? AND ?
        GROUP BY a.id,a.nama,a.jenis ORDER BY transaksi DESC,a.id
        """;
    public record Item(String kode,String nama,String jenis,int jumlah,LocalDate kembali,long denda) {}
    public record Bukti(String no,LocalDate tanggal,String status,String anggotaId,String anggota,
                        String jenis,String petugas,List<Item> items) {}
    public record Rekap(String id,String nama,String jenis,long transaksi,long unit,long denda) {}

    public Optional<Bukti> bukti(String no) throws SQLException {
        try (Connection c=Koneksi.buka(); PreparedStatement ps=c.prepareStatement(SQL_L1)) {
            ps.setString(1,no);
            try(ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) return Optional.empty();
                String nomor=rs.getString("no"), status=rs.getString("status"),
                    anggotaId=rs.getString("anggota_id"), anggota=rs.getString("anggota"),
                    jenis=rs.getString("jenis_anggota"), petugas=rs.getString("petugas");
                LocalDate tanggal=rs.getDate("tanggal").toLocalDate();
                List<Item> items=new ArrayList<>();
                do {
                    java.sql.Date kembali=rs.getDate("tgl_kembali");
                    items.add(new Item(rs.getString("kode_alat"),rs.getString("nama_alat"),
                        rs.getString("jenis_alat"),rs.getInt("jumlah"),
                        kembali==null?null:kembali.toLocalDate(),rs.getLong("denda")));
                } while(rs.next());
                return Optional.of(new Bukti(nomor,tanggal,status,anggotaId,anggota,jenis,petugas,List.copyOf(items)));
            }
        }
    }
    public List<Rekap> rekap(LocalDate awal,LocalDate akhir) throws SQLException {
        List<Rekap> rows=new ArrayList<>();
        try(Connection c=Koneksi.buka(); PreparedStatement ps=c.prepareStatement(SQL_L2)) {
            ps.setDate(1,java.sql.Date.valueOf(awal)); ps.setDate(2,java.sql.Date.valueOf(akhir));
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) rows.add(new Rekap(rs.getString("id"),rs.getString("nama"),
                    rs.getString("jenis"),rs.getLong("transaksi"),rs.getLong("unit"),rs.getLong("denda")));
            }
        }
        return List.copyOf(rows);
    }
}

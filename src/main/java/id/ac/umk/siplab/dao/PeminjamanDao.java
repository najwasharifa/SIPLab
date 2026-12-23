package id.ac.umk.siplab.dao;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.util.Koneksi;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PeminjamanDao {
    public record Ringkas(String no, LocalDate tanggal, String anggota, String namaAnggota,
                          LocalDate jatuhTempo, String status, int jumlah, long denda) {}
    public record Detail(String kode, String nama, String jenis, int jumlah, LocalDate kembali, long denda) {}

    // Semua method tulis menerima Connection yang sama dari service.
    public Anggota kunciAnggota(Connection c, String id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM anggota WHERE id=? FOR UPDATE")) {
            ps.setString(1,id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Anggota tidak ditemukan.");
                return switch(r.getString("jenis")) {
                    case "MAHASISWA" -> new Mahasiswa(r.getString("id"),r.getString("nama"),r.getString("no_hp"),r.getString("nim"),r.getString("prodi"));
                    case "DOSEN" -> new Dosen(r.getString("id"),r.getString("nama"),r.getString("no_hp"),r.getString("nidn"),r.getString("unit"));
                    default -> throw new SQLException("Jenis anggota tidak dikenal.");
                };
            }
        }
    }
    public Alat kunciAlat(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM alat WHERE kode=? FOR UPDATE")) {
            ps.setString(1,kode);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Alat " + kode + " tidak ditemukan.");
                return switch(r.getString("jenis")) {
                    case "ELEKTRONIK" -> new AlatElektronik(r.getString("kode"),r.getString("nama"),r.getInt("stok"));
                    case "NON_ELEKTRONIK" -> new AlatNonElektronik(r.getString("kode"),r.getString("nama"),r.getInt("stok"));
                    default -> throw new SQLException("Jenis alat tidak dikenal.");
                };
            }
        }
    }
    public int jumlahAktif(Connection c, String id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("""
            SELECT COALESCE(SUM(d.jumlah),0)
            FROM peminjaman p JOIN detail_peminjaman d ON d.no_peminjaman=p.no
            WHERE p.anggota_id=? AND p.status='DIPINJAM'
            """)) {
            ps.setString(1,id);
            try (ResultSet r=ps.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
    public void simpanHeader(Connection c, Peminjaman p) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement(
                "INSERT INTO peminjaman(no,tanggal,anggota_id,petugas_id,status) VALUES(?,?,?,?,?)")) {
            ps.setString(1,p.getNo()); ps.setDate(2,java.sql.Date.valueOf(p.getTanggal()));
            ps.setString(3,p.getAnggota().getId()); ps.setInt(4,p.getPetugas().getId());
            ps.setString(5,Peminjaman.DIPINJAM); ps.executeUpdate();
        }
    }
    public void simpanDetail(Connection c, String no, DetailPeminjaman d) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement(
                "INSERT INTO detail_peminjaman(no_peminjaman,kode_alat,jumlah) VALUES(?,?,?)")) {
            ps.setString(1,no); ps.setString(2,d.getAlat().getKode()); ps.setInt(3,d.getJumlah()); ps.executeUpdate();
        }
    }
    public void kurangiStok(Connection c,String kode,int jumlah) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("UPDATE alat SET stok=stok-? WHERE kode=? AND stok>=?")) {
            ps.setInt(1,jumlah); ps.setString(2,kode); ps.setInt(3,jumlah);
            if(ps.executeUpdate()!=1) throw new IllegalArgumentException("Stok "+kode+" tidak cukup.");
        }
    }
    public void tambahStok(Connection c,String kode,int jumlah) throws SQLException {
        try (PreparedStatement ps=c.prepareStatement("UPDATE alat SET stok=stok+? WHERE kode=?")) {
            ps.setInt(1,jumlah); ps.setString(2,kode);
            if(ps.executeUpdate()!=1) throw new SQLException("Alat tidak ditemukan.");
        }
    }
    public record Header(LocalDate tanggal,String anggota,String status) {}
    public Header kunciHeader(Connection c,String no) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("SELECT tanggal,anggota_id,status FROM peminjaman WHERE no=? FOR UPDATE")) {
            ps.setString(1,no);
            try(ResultSet r=ps.executeQuery()) {
                if(!r.next()) throw new IllegalArgumentException("Transaksi tidak ditemukan.");
                return new Header(r.getDate(1).toLocalDate(),r.getString(2),r.getString(3));
            }
        }
    }
    public Map<String,Integer> detailAktif(Connection c,String no) throws SQLException {
        Map<String,Integer> hasil=new TreeMap<>();
        try(PreparedStatement ps=c.prepareStatement(
                "SELECT kode_alat,jumlah FROM detail_peminjaman WHERE no_peminjaman=? ORDER BY kode_alat FOR UPDATE")) {
            ps.setString(1,no);try(ResultSet r=ps.executeQuery()) {
                while(r.next()) hasil.put(r.getString(1),r.getInt(2));
            }
        }
        if(hasil.isEmpty()) throw new SQLException("Detail transaksi kosong.");
        return hasil;
    }
    public void simpanKembali(Connection c,String no,DetailPeminjaman d) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("""
                UPDATE detail_peminjaman SET tgl_kembali=?,denda=?
                WHERE no_peminjaman=? AND kode_alat=? AND tgl_kembali IS NULL
                """)) {
            ps.setDate(1,java.sql.Date.valueOf(d.getTglKembali())); ps.setLong(2,d.getDenda());
            ps.setString(3,no); ps.setString(4,d.getAlat().getKode());
            if(ps.executeUpdate()!=1) throw new SQLException("Detail sudah dikembalikan atau tidak ditemukan.");
        }
    }
    public void tutupTransaksi(Connection c,String no) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement("UPDATE peminjaman SET status='KEMBALI' WHERE no=? AND status='DIPINJAM'")) {
            ps.setString(1,no); if(ps.executeUpdate()!=1) throw new SQLException("Status transaksi tidak valid.");
        }
    }
    public List<Ringkas> cari(String kata,String status) throws SQLException {
        List<Ringkas> hasil=new ArrayList<>();
        String sql="""
            SELECT p.no,p.tanggal,p.anggota_id,a.nama,a.jenis,p.status,
                   COALESCE(SUM(d.jumlah),0) AS total_jumlah,COALESCE(SUM(d.denda),0) AS total_denda
            FROM peminjaman p JOIN anggota a ON a.id=p.anggota_id
            LEFT JOIN detail_peminjaman d ON d.no_peminjaman=p.no
            WHERE (p.no LIKE ? OR a.nama LIKE ?) AND (?='SEMUA' OR p.status=?)
            GROUP BY p.no,p.tanggal,p.anggota_id,a.nama,a.jenis,p.status
            ORDER BY p.tanggal DESC,p.no DESC
            """;
        try(Connection c=Koneksi.buka();PreparedStatement ps=c.prepareStatement(sql)) {
            String pola="%"+(kata==null?"":kata.trim())+"%";
            ps.setString(1,pola);ps.setString(2,pola);ps.setString(3,status);ps.setString(4,status);
            try(ResultSet r=ps.executeQuery()) {
                while(r.next()) {
                    LocalDate t=r.getDate("tanggal").toLocalDate();
                    int lama="MAHASISWA".equals(r.getString("jenis"))?new Mahasiswa().getLamaPinjam():new Dosen().getLamaPinjam();
                    hasil.add(new Ringkas(r.getString("no"),t,r.getString("anggota_id"),r.getString("nama"),
                          t.plusDays(lama),r.getString("status"),r.getInt("total_jumlah"),r.getLong("total_denda")));
                }
            }
        }
        return hasil;
    }
    public List<Detail> detail(String no) throws SQLException {
        List<Detail> hasil=new ArrayList<>();
        try(Connection c=Koneksi.buka();PreparedStatement ps=c.prepareStatement("""
                SELECT d.kode_alat,a.nama,a.jenis,d.jumlah,d.tgl_kembali,d.denda
                FROM detail_peminjaman d JOIN alat a ON a.kode=d.kode_alat
                WHERE d.no_peminjaman=? ORDER BY d.kode_alat
                """)) {
            ps.setString(1,no);try(ResultSet r=ps.executeQuery()) {
                while(r.next()) {
                    java.sql.Date t=r.getDate("tgl_kembali");
                    hasil.add(new Detail(r.getString(1),r.getString(2),r.getString(3),r.getInt(4),t==null?null:t.toLocalDate(),r.getLong(6)));
                }
            }
        }
        return hasil;
    }
}

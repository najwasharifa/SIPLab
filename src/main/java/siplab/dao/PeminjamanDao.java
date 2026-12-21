package siplab.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.util.Koneksi;

/** Akses data header + detail peminjaman. Method bertanda Connection ikut transaksi service. */
public class PeminjamanDao {

    private static final String SQL_HEADER =
            "SELECT p.no, p.tanggal, p.status, "
          + "       a.id AS a_id, a.jenis AS a_jenis, a.nama AS a_nama, a.no_hp, a.nomor_induk, a.prodi_unit, "
          + "       t.id AS t_id, t.username, t.nama AS t_nama "
          + "FROM peminjaman p "
          + "JOIN anggota a ON a.id = p.id_anggota "
          + "JOIN petugas t ON t.id = p.id_petugas ";

    private static final String SQL_DETAIL =
            "SELECT d.id, d.jumlah, d.tgl_kembali, d.denda, "
          + "       l.kode, l.nama, l.stok, l.jenis "
          + "FROM detail_peminjaman d JOIN alat l ON l.kode = d.kode_alat "
          + "WHERE d.no_peminjaman = ? ORDER BY d.id";

    // ------------------------------------------------------------------ tulis (dalam transaksi)

    public String nomorBerikut(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "PJ-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no, ?) AS UNSIGNED)), 0) FROM peminjaman WHERE no LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, awalan.length() + 1);
            ps.setString(2, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return awalan + String.format("%03d", rs.getInt(1) + 1);
            }
        }
    }

    public void simpanHeader(Connection c, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman(no, tanggal, id_anggota, id_petugas, status) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setInt(3, p.getAnggota().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
        }
    }

    public void simpanDetail(Connection c, String no, DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman(no_peminjaman, kode_alat, jumlah, denda) VALUES (?,?,?,0)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, no);
            ps.setString(2, d.getAlat().getKode());
            ps.setInt(3, d.getJumlah());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getInt(1));
                }
            }
        }
    }

    public void ubahDetailKembali(Connection c, DetailPeminjaman d) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE detail_peminjaman SET tgl_kembali=?, denda=? WHERE id=?")) {
            ps.setDate(1, Date.valueOf(d.getTglKembali()));
            ps.setInt(2, d.getDenda());
            ps.setInt(3, d.getId());
            ps.executeUpdate();
        }
    }

    public void ubahStatus(Connection c, String no, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE peminjaman SET status=? WHERE no=?")) {
            ps.setString(1, status);
            ps.setString(2, no);
            ps.executeUpdate();
        }
    }

    /** Total unit yang saat ini masih dipinjam anggota (status DIPINJAM). */
    public int hitungUnitAktif(Connection c, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM peminjaman p "
                   + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                   + "WHERE p.id_anggota=? AND p.status='DIPINJAM'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Mengunci baris header (SELECT ... FOR UPDATE) dan mengembalikan statusnya; null bila tidak ada. */
    public String kunciStatus(Connection c, String no) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT status FROM peminjaman WHERE no=? FOR UPDATE")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    // ------------------------------------------------------------------ baca

    public Peminjaman cariByNo(Connection c, String no) throws SQLException {
        Peminjaman p = null;
        try (PreparedStatement ps = c.prepareStatement(SQL_HEADER + "WHERE p.no=?")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = dariRow(rs);
                }
            }
        }
        if (p != null) {
            muatDetail(c, p);
        }
        return p;
    }

    public Peminjaman cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByNo(c, no);
        }
    }

    /** Daftar transaksi; status null/"SEMUA" berarti tanpa filter status. */
    public List<Peminjaman> cariDaftar(String status) throws SQLException {
        boolean semua = status == null || "SEMUA".equals(status);
        String sql = SQL_HEADER + (semua ? "" : "WHERE p.status=? ") + "ORDER BY p.tanggal DESC, p.no DESC";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (!semua) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariRow(rs));
                }
            }
            for (Peminjaman p : hasil) {
                muatDetail(c, p);
            }
        }
        return hasil;
    }

    private Peminjaman dariRow(ResultSet rs) throws SQLException {
        var anggota = AnggotaDao.buat(rs.getString("a_jenis"), rs.getInt("a_id"), rs.getString("a_nama"),
                rs.getString("no_hp"), rs.getString("nomor_induk"), rs.getString("prodi_unit"));
        Petugas petugas = new Petugas(rs.getInt("t_id"), rs.getString("username"), null, rs.getString("t_nama"));
        Peminjaman p = new Peminjaman(rs.getString("no"), rs.getDate("tanggal").toLocalDate(), anggota, petugas);
        p.setStatus(rs.getString("status"));
        return p;
    }

    private void muatDetail(Connection c, Peminjaman p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_DETAIL)) {
            ps.setString(1, p.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    var alat = AlatDao.buat(rs.getString("jenis"), rs.getString("kode"),
                            rs.getString("nama"), rs.getInt("stok"));
                    Date tgl = rs.getDate("tgl_kembali");
                    p.tambahDetail(new DetailPeminjaman(rs.getInt("id"), alat, rs.getInt("jumlah"),
                            tgl == null ? null : tgl.toLocalDate(), rs.getInt("denda")));
                }
            }
        }
    }
}

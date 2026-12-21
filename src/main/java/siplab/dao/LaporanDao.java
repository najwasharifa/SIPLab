package siplab.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siplab.util.Koneksi;

/** Query laporan (JOIN + agregasi). */
public class LaporanDao {

    public record BarisRekap(String nama, String jenis, int jumlahPinjam, int jumlahUnit, int totalDenda) {
    }

    /** L2: rekap per anggota dalam rentang tanggal (JOIN 3 tabel + COUNT/SUM/GROUP BY). */
    public List<BarisRekap> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.nama, a.jenis, "
                   + "       COUNT(DISTINCT p.no) AS jml_pinjam, "
                   + "       SUM(d.jumlah) AS jml_unit, "
                   + "       COALESCE(SUM(d.denda), 0) AS total_denda "
                   + "FROM peminjaman p "
                   + "JOIN anggota a ON a.id = p.id_anggota "
                   + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                   + "WHERE p.tanggal BETWEEN ? AND ? "
                   + "GROUP BY a.id, a.nama, a.jenis "
                   + "ORDER BY total_denda DESC, jml_pinjam DESC, a.nama";
        List<BarisRekap> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisRekap(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jml_pinjam"), rs.getInt("jml_unit"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }
}

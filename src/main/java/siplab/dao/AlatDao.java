package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.util.Koneksi;

public class AlatDao implements Dao<Alat> {

    /** Factory: membuat subclass Alat sesuai kolom jenis. */
    public static Alat buat(String jenis, String kode, String nama, int stok) {
        if ("ELEKTRONIK".equals(jenis)) {
            return new AlatElektronik(kode, nama, stok);
        }
        return new AlatNonElektronik(kode, nama, stok);
    }

    private static Alat dariRow(ResultSet rs) throws SQLException {
        return buat(rs.getString("jenis"), rs.getString("kode"), rs.getString("nama"), rs.getInt("stok"));
    }

    @Override
    public void simpan(Alat a) throws SQLException {
        if (kodeAda(a.getKode())) {
            throw new IllegalArgumentException("Kode alat " + a.getKode() + " sudah dipakai.");
        }
        String sql = "INSERT INTO alat(kode, nama, stok, jenis) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getKode());
            ps.setString(2, a.getNama());
            ps.setInt(3, a.getStok());
            ps.setString(4, a.getJenis());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Alat a) throws SQLException {
        String sql = "UPDATE alat SET nama=?, stok=?, jenis=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNama());
            ps.setInt(2, a.getStok());
            ps.setString(3, a.getJenis());
            ps.setString(4, a.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Alat a) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM alat WHERE kode=?")) {
            ps.setString(1, a.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Alat> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan kode / nama. */
    public List<Alat> cari(String kata) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        return ambilDaftar("SELECT kode, nama, stok, jenis FROM alat WHERE (kode LIKE ? OR nama LIKE ?) ORDER BY kode",
                pola, pola);
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (ELEKTRONIK/NONELEKTRONIK). */
    public List<Alat> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        return ambilDaftar("SELECT kode, nama, stok, jenis FROM alat WHERE (kode LIKE ? OR nama LIKE ?) AND jenis=? ORDER BY kode",
                pola, pola, jenis);
    }

    /** Hasil refactoring: satu tempat untuk membuka koneksi, mengisi parameter, dan memetakan baris. */
    private List<Alat> ambilDaftar(String sql, String... parameter) throws SQLException {
        List<Alat> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setString(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariRow(rs));
                }
            }
        }
        return hasil;
    }

    private boolean kodeAda(String kode) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM alat WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ---- method yang ikut dalam transaksi (memakai Connection milik service) ----

    /** Mengunci baris alat (SELECT ... FOR UPDATE) lalu mengembalikan stoknya; null bila tidak ada. */
    public Alat ambilDikunci(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT kode, nama, stok, jenis FROM alat WHERE kode=? FOR UPDATE")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariRow(rs) : null;
            }
        }
    }

    /** Menambah (delta positif) atau mengurangi (delta negatif) stok. */
    public void ubahStok(Connection c, String kode, int delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE alat SET stok = stok + ? WHERE kode=?")) {
            ps.setInt(1, delta);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }
}

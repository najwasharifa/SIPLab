package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.util.Koneksi;

public class AnggotaDao implements Dao<Anggota> {

    private static final String KOLOM = "id, jenis, nama, no_hp, nomor_induk, prodi_unit";

    /** Factory: membuat subclass Anggota yang sesuai dengan kolom jenis. */
    public static Anggota buat(String jenis, int id, String nama, String noHp, String induk, String prodiUnit) {
        if ("DOSEN".equals(jenis)) {
            return new Dosen(id, nama, noHp, induk, prodiUnit);
        }
        return new Mahasiswa(id, nama, noHp, induk, prodiUnit);
    }

    private static Anggota dariRow(ResultSet rs) throws SQLException {
        return buat(rs.getString("jenis"), rs.getInt("id"), rs.getString("nama"),
                rs.getString("no_hp"), rs.getString("nomor_induk"), rs.getString("prodi_unit"));
    }

    @Override
    public void simpan(Anggota a) throws SQLException {
        if (nomorIndukDipakai(a.getNomorInduk(), 0)) {
            throw new IllegalArgumentException("Nomor induk " + a.getNomorInduk() + " sudah terdaftar.");
        }
        String sql = "INSERT INTO anggota(jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        if (nomorIndukDipakai(a.getNomorInduk(), a.getId())) {
            throw new IllegalArgumentException("Nomor induk " + a.getNomorInduk() + " sudah dipakai anggota lain.");
        }
        String sql = "UPDATE anggota SET jenis=?, nama=?, no_hp=?, nomor_induk=?, prodi_unit=? WHERE id=?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getProdiUnit());
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Anggota a) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id=?")) {
            ps.setInt(1, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan nama / nomor induk. */
    public List<Anggota> cari(String kata) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        return ambilDaftar("SELECT " + KOLOM + " FROM anggota WHERE (nama LIKE ? OR nomor_induk LIKE ?) ORDER BY nama",
                pola, pola);
    }

    /** Overloading 2: cari berdasarkan kata kunci dan jenis (MAHASISWA/DOSEN). */
    public List<Anggota> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        return ambilDaftar("SELECT " + KOLOM + " FROM anggota WHERE (nama LIKE ? OR nomor_induk LIKE ?) AND jenis=? ORDER BY nama",
                pola, pola, jenis);
    }

    /** Hasil refactoring: satu tempat untuk membuka koneksi, mengisi parameter, dan memetakan baris. */
    private List<Anggota> ambilDaftar(String sql, String... parameter) throws SQLException {
        List<Anggota> hasil = new ArrayList<>();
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

    public Anggota cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM anggota WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariRow(rs) : null;
            }
        }
    }

    private boolean nomorIndukDipakai(String induk, int idPengecualian) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE nomor_induk=? AND id<>?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, induk);
            ps.setInt(2, idPengecualian);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}

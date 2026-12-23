package id.ac.umk.siplab.dao;

import id.ac.umk.siplab.model.Petugas;
import id.ac.umk.siplab.util.Koneksi;
import id.ac.umk.siplab.util.PasswordHash;
import java.sql.*;

public class PetugasDao {
    public Petugas login(String username, char[] password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordHash.cocok(password, rs.getString("password"))) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"),
                            rs.getString("password"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}

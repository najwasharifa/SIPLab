package id.ac.umk.siplab.util;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu tempat untuk membaca konfigurasi dan membuka koneksi JDBC. */
public final class Koneksi {
    private Koneksi() {}

    public static Connection buka() throws SQLException {
        Path file = Path.of("db.properties");
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(reader);
        } catch (IOException e) {
            throw new SQLException("File db.properties belum tersedia/terbaca. Salin db.properties.example lalu isi konfigurasi.", e);
        }
        String url = p.getProperty("db.url", "").trim();
        String user = p.getProperty("db.user", "").trim();
        if (url.isBlank() || user.isBlank()) {
            throw new SQLException("Isi db.url dan db.user pada db.properties.");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Jalankan JALANKAN_SIPLAB.bat untuk memasang driver.", e);
        }
        try {
            return DriverManager.getConnection(url, user, p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Koneksi MySQL gagal: " + e.getMessage() + "", e.getSQLState(), e.getErrorCode(), e);
        }
    }
}

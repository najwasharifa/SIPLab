package siplab.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya class yang membuka koneksi JDBC.
 * Konfigurasi dibaca dari db.properties (file di folder kerja diutamakan,
 * kalau tidak ada dipakai yang ada di classpath/resources).
 */
public final class Koneksi {

    private static final Properties PROP = new Properties();

    static {
        try {
            Path luar = Path.of("db.properties");
            if (Files.exists(luar)) {
                try (InputStream in = Files.newInputStream(luar)) {
                    PROP.load(in);
                }
            } else {
                try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                    if (in != null) {
                        PROP.load(in);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca db.properties: " + e.getMessage());
        }
    }

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        String url = PROP.getProperty("db.url", "jdbc:mysql://localhost:3306/siplab");
        String user = PROP.getProperty("db.user", "root");
        String pass = PROP.getProperty("db.password", "");
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database MySQL. "
                    + "Pastikan MySQL berjalan, database 'siplab' sudah dibuat dari sql/siplab.sql, "
                    + "dan db.properties benar.\nDetail: " + e.getMessage(),
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }
}

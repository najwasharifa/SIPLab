package id.ac.umk.siplab.util;

import java.sql.Connection;
import java.sql.SQLException;

/** Satu titik pengelolaan commit/rollback dan penutupan koneksi. */
public final class TransaksiJdbc {
    private TransaksiJdbc() {}
    @FunctionalInterface public interface Kerja<T> { T jalankan(Connection c) throws SQLException; }

    public static <T> T jalankan(Connection c,Kerja<T> kerja) throws SQLException {
        try(c) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T hasil=kerja.jalankan(c);
                c.commit();
                return hasil;
            } catch(SQLException | RuntimeException e) {
                try { c.rollback(); } catch(SQLException rb) { e.addSuppressed(rb); }
                throw e;
            }
        }
    }
}

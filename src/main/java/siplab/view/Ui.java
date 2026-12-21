package siplab.view;

import java.awt.Component;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/** Helper tampilan: pesan error ramah (Q1) dan model tabel read-only. */
public final class Ui {
    private Ui() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menerjemahkan exception menjadi pesan yang mudah dipahami pengguna. */
    public static void error(Component induk, Exception e) {
        String judul = "Peringatan";
        String pesan;
        int tipe = JOptionPane.WARNING_MESSAGE;
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException
                || e instanceof DateTimeParseException) {
            pesan = e.getMessage();
        } else if (e instanceof SQLException sql) {
            tipe = JOptionPane.ERROR_MESSAGE;
            judul = "Kesalahan Database";
            if (sql.getErrorCode() == 1062) {
                pesan = "Data duplikat: nilai tersebut sudah ada di database.";
            } else if (sql.getErrorCode() == 1451) {
                pesan = "Data tidak dapat dihapus karena masih dipakai pada transaksi peminjaman.";
            } else {
                pesan = sql.getMessage();
            }
        } else {
            tipe = JOptionPane.ERROR_MESSAGE;
            judul = "Kesalahan";
            pesan = "Terjadi kesalahan tak terduga: " + e;
        }
        JOptionPane.showMessageDialog(induk, pesan, judul, tipe);
    }

    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}

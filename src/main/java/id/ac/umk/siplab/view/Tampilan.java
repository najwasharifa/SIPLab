package id.ac.umk.siplab.view;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

final class Tampilan {
    static final Color NAVY = new Color(25, 50, 77);
    static final Color BLUE = new Color(30, 93, 147);
    static final Color PUTIH = new Color(248, 250, 252);
    private Tampilan() {}

    static JPanel judul(String utama, String sub) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setBackground(NAVY);
        p.setBorder(new EmptyBorder(17, 22, 17, 22));
        JLabel a = new JLabel(utama);
        a.setForeground(Color.WHITE);
        a.setFont(a.getFont().deriveFont(Font.BOLD, 22f));
        p.add(a, BorderLayout.NORTH);
        JLabel b = new JLabel(sub);
        b.setForeground(new Color(214, 229, 245));
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    static Exception penyebab(Exception ex) {
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() instanceof Exception e)
            return e;
        if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
        return ex;
    }

    static void pesanError(Component parent, Exception ex) {
        String pesan = ex.getMessage();
        if (ex instanceof java.io.IOException) pesan = "Gagal menyimpan atau membaca file. " + (pesan == null ? "Periksa lokasi file." : pesan);
        if (ex instanceof SQLException se) {
            if (se.getErrorCode() == 1062) pesan = "ID/kode atau data unik sudah digunakan.";
            else if (se.getErrorCode() == 1451) pesan = "Data masih digunakan oleh transaksi, sehingga tidak dapat dihapus.";
            else if (se.getSQLState() != null && se.getSQLState().startsWith("08"))
                pesan = se.getMessage();
            else if (pesan == null || pesan.isBlank()) pesan = "Operasi database gagal.";
        }
        if (pesan == null || pesan.isBlank()) pesan = "Operasi gagal. Silakan coba lagi.";
        JOptionPane.showMessageDialog(parent, pesan, "Periksa data", JOptionPane.ERROR_MESSAGE);
    }
}

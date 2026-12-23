package id.ac.umk.siplab.view;

import id.ac.umk.siplab.model.Petugas;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MenuUtamaFrame extends JFrame {
    private final Petugas petugas;
    public MenuUtamaFrame(Petugas petugas) {
        super("SIPLab — Menu Utama");
        this.petugas = petugas;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(Tampilan.judul("SIPLab | Menu Utama", "Petugas: " + petugas.getNama()), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBorder(new EmptyBorder(20, 24, 20, 24));
        JLabel label = new JLabel("Master data dan transaksi");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16));
        isi.add(label, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        JButton anggota = new JButton("Master Anggota");
        anggota.addActionListener(e -> new AnggotaFrame(this).setVisible(true));
        grid.add(anggota);
        JButton alat = new JButton("Master Alat");
        alat.addActionListener(e -> new AlatFrame(this).setVisible(true));
        grid.add(alat);
        JButton transaksi = new JButton("Transaksi");
        transaksi.addActionListener(e -> new TransaksiFrame(this, petugas).setVisible(true));
        grid.add(transaksi);
        grid.add(nanti("Laporan", "Day 5"));
        isi.add(grid, BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(new JLabel("Day 4: Peminjaman dan Pengembalian"), BorderLayout.WEST);
        JButton logout = new JButton("Keluar akun");
        logout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        bawah.add(logout, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi);
        setSize(650, 360); setLocationRelativeTo(null);
    }
    private JButton nanti(String nama, String hari) {
        JButton b = new JButton(nama + " (" + hari + ")");
        b.setEnabled(false);
        return b;
    }
}

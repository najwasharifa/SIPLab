package siplab.view;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import siplab.util.Sesi;

public class MenuUtama extends JFrame {

    public MenuUtama() {
        super("SIPLab - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JMenuBar bar = new JMenuBar();
        JMenu mData = new JMenu("Data");
        mData.add(item("Anggota", () -> new FormAnggota().setVisible(true)));
        mData.add(item("Alat", () -> new FormAlat().setVisible(true)));
        JMenu mTrx = new JMenu("Transaksi");
        mTrx.add(item("Peminjaman & Pengembalian", () -> new FormTransaksi().setVisible(true)));
        JMenu mLap = new JMenu("Laporan");
        mLap.add(item("Bukti & Rekap Peminjaman", () -> new FormLaporan().setVisible(true)));
        JMenu mSis = new JMenu("Sistem");
        mSis.add(item("Logout", () -> {
            Sesi.setPetugas(null);
            new LoginForm().setVisible(true);
            dispose();
        }));
        mSis.add(item("Keluar", () -> System.exit(0)));
        bar.add(mData);
        bar.add(mTrx);
        bar.add(mLap);
        bar.add(mSis);
        setJMenuBar(bar);

        JPanel p = new JPanel(new GridLayout(0, 1, 8, 8));
        p.setBorder(new EmptyBorder(20, 30, 20, 30));
        String nama = Sesi.getPetugas() == null ? "-" : Sesi.getPetugas().getNama();
        JLabel sapa = new JLabel("Selamat datang, " + nama, SwingConstants.CENTER);
        sapa.setFont(sapa.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        p.add(sapa);
        p.add(tombol("Data Anggota", () -> new FormAnggota().setVisible(true)));
        p.add(tombol("Data Alat", () -> new FormAlat().setVisible(true)));
        p.add(tombol("Peminjaman & Pengembalian", () -> new FormTransaksi().setVisible(true)));
        p.add(tombol("Laporan", () -> new FormLaporan().setVisible(true)));
        setContentPane(p);
        setSize(420, 380);
        setLocationRelativeTo(null);
    }

    private static JMenuItem item(String teks, Runnable aksi) {
        JMenuItem m = new JMenuItem(teks);
        m.addActionListener(e -> aksi.run());
        return m;
    }

    private static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }
}

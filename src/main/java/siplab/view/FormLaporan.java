package siplab.view;

import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import siplab.service.LaporanService;
import siplab.util.Dokumen;
import siplab.util.Validasi;

public class FormLaporan extends JFrame {

    private final LaporanService service = new LaporanService();
    private final JTextField tfNo = new JTextField(18);
    private final JTextField tfAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField tfAkhir = new JTextField(LocalDate.now().toString(), 10);

    public FormLaporan() {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel bukti = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        bukti.setBorder(new EmptyBorder(8, 8, 8, 8));
        JButton btnBukti = new JButton("Preview Bukti");
        bukti.add(new JLabel("No. Transaksi"));
        bukti.add(tfNo);
        bukti.add(btnBukti);

        JPanel rekap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        rekap.setBorder(new EmptyBorder(8, 8, 8, 8));
        JButton btnRekap = new JButton("Preview Rekap");
        rekap.add(new JLabel("Tanggal awal"));
        rekap.add(tfAwal);
        rekap.add(new JLabel("Tanggal akhir"));
        rekap.add(tfAkhir);
        rekap.add(btnRekap);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("L1 - Bukti Peminjaman", bukti);
        tab.addTab("L2 - Rekap per Periode", rekap);
        add(tab);

        btnBukti.addActionListener(e -> lihatBukti());
        btnRekap.addActionListener(e -> lihatRekap());

        setSize(640, 170);
        setLocationRelativeTo(null);
    }

    private void lihatBukti() {
        try {
            String no = Validasi.wajibIsi(tfNo.getText(), "No. transaksi");
            Dokumen d = service.buktiPeminjaman(no);
            new PreviewLaporan(d, "bukti-" + no + ".pdf").setVisible(true);
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void lihatRekap() {
        try {
            LocalDate awal = Validasi.tanggal(tfAwal.getText(), "Tanggal awal");
            LocalDate akhir = Validasi.tanggal(tfAkhir.getText(), "Tanggal akhir");
            Dokumen d = service.rekapPeriode(awal, akhir);
            new PreviewLaporan(d, "rekap-" + awal + "_" + akhir + ".pdf").setVisible(true);
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }
}

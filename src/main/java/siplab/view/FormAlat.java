package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import siplab.dao.AlatDao;
import siplab.model.Alat;
import siplab.util.Validasi;

public class FormAlat extends JFrame {

    private final AlatDao dao = new AlatDao();
    private final JTextField tfKode = new JTextField(16);
    private final JTextField tfNama = new JTextField(16);
    private final JTextField tfStok = new JTextField(16);
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"ELEKTRONIK", "NONELEKTRONIK"});
    private final JTextField tfCari = new JTextField(14);
    private final JComboBox<String> cbFilter =
            new JComboBox<>(new String[] {"SEMUA", "ELEKTRONIK", "NONELEKTRONIK"});
    private final DefaultTableModel model = Ui.modelTabel("Kode", "Nama", "Jenis", "Stok", "Denda/unit/hari");
    private final JTable tabel = new JTable(model);
    private List<Alat> data = new ArrayList<>();
    private Alat terpilih;

    public FormAlat() {
        super("Data Alat");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(new TitledBorder("Form Alat"));
        form.add(new JLabel("Kode"));
        form.add(tfKode);
        form.add(new JLabel("Nama"));
        form.add(tfNama);
        form.add(new JLabel("Stok"));
        form.add(tfStok);
        form.add(new JLabel("Jenis"));
        form.add(cbJenis);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel kiri = new JPanel(new BorderLayout(6, 6));
        kiri.setBorder(new EmptyBorder(8, 8, 8, 4));
        kiri.add(form, BorderLayout.NORTH);
        kiri.add(tombol, BorderLayout.CENTER);

        JButton btnCari = new JButton("Cari");
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari kode/nama"));
        cari.add(tfCari);
        cari.add(cbFilter);
        cari.add(btnCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBorder(new EmptyBorder(8, 4, 8, 8));
        kanan.add(cari, BorderLayout.NORTH);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(kiri, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat());
        tfCari.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });

        setSize(900, 380);
        setLocationRelativeTo(null);
        muat();
    }

    private Alat dariForm() {
        int stok = Validasi.angka(tfStok.getText(), "Stok");
        Alat a = AlatDao.buat((String) cbJenis.getSelectedItem(), "TMP", "TMP", 0);
        a.setKode(tfKode.getText());
        a.setNama(tfNama.getText());
        a.setStok(stok);
        return a;
    }

    private void muat() {
        try {
            String filter = (String) cbFilter.getSelectedItem();
            data = "SEMUA".equals(filter) ? dao.cari(tfCari.getText()) : dao.cari(tfCari.getText(), filter);
            model.setRowCount(0);
            for (Alat a : data) {
                model.addRow(new Object[] {a.getKode(), a.getNama(), a.getJenis(), a.getStok(),
                        a.hitungDenda(1, 1)});
            }
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        if (r < 0 || r >= data.size()) {
            return;
        }
        terpilih = data.get(r);
        tfKode.setText(terpilih.getKode());
        tfKode.setEditable(false);
        tfNama.setText(terpilih.getNama());
        tfStok.setText(String.valueOf(terpilih.getStok()));
        cbJenis.setSelectedItem(terpilih.getJenis());
    }

    private void simpan() {
        try {
            dao.simpan(dariForm());
            Ui.info(this, "Alat berhasil disimpan.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            Ui.info(this, "Pilih alat pada tabel terlebih dahulu.");
            return;
        }
        try {
            tfKode.setText(terpilih.getKode());
            dao.ubah(dariForm());
            Ui.info(this, "Alat berhasil diubah.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            Ui.info(this, "Pilih alat pada tabel terlebih dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus alat " + terpilih.getNama() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            bersihkan();
            muat();
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private void bersihkan() {
        terpilih = null;
        tfKode.setText("");
        tfKode.setEditable(true);
        tfNama.setText("");
        tfStok.setText("");
        tabel.clearSelection();
    }
}

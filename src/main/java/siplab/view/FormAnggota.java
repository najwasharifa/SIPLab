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
import siplab.dao.AnggotaDao;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;

public class FormAnggota extends JFrame {

    private final AnggotaDao dao = new AnggotaDao();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"MAHASISWA", "DOSEN"});
    private final JTextField tfNama = new JTextField(18);
    private final JTextField tfHp = new JTextField(18);
    private final JTextField tfInduk = new JTextField(18);
    private final JTextField tfProdi = new JTextField(18);
    private final JLabel lbInduk = new JLabel("NIM");
    private final JLabel lbProdi = new JLabel("Prodi");
    private final JTextField tfCari = new JTextField(14);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"SEMUA", "MAHASISWA", "DOSEN"});
    private final DefaultTableModel model = Ui.modelTabel(
            "ID", "Jenis", "Nama", "No HP", "NIM/NIDN", "Prodi/Unit", "Batas", "Lama (hari)");
    private final JTable tabel = new JTable(model);
    private List<Anggota> data = new ArrayList<>();
    private Anggota terpilih;

    public FormAnggota() {
        super("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(new TitledBorder("Form Anggota"));
        form.add(new JLabel("Jenis"));
        form.add(cbJenis);
        form.add(new JLabel("Nama"));
        form.add(tfNama);
        form.add(new JLabel("No HP"));
        form.add(tfHp);
        form.add(lbInduk);
        form.add(tfInduk);
        form.add(lbProdi);
        form.add(tfProdi);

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
        kiri.add(form, BorderLayout.CENTER);
        kiri.add(tombol, BorderLayout.SOUTH);

        JButton btnCari = new JButton("Cari");
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari nama/NIM/NIDN"));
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

        cbJenis.addActionListener(e -> aturLabel());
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

        setSize(960, 400);
        setLocationRelativeTo(null);
        muat();
    }

    private void aturLabel() {
        boolean mhs = "MAHASISWA".equals(cbJenis.getSelectedItem());
        lbInduk.setText(mhs ? "NIM" : "NIDN");
        lbProdi.setText(mhs ? "Prodi" : "Unit");
    }

    /** Membuat objek model dari isi form; setter model menolak nilai tidak sah. */
    private Anggota dariForm() {
        Anggota a = "MAHASISWA".equals(cbJenis.getSelectedItem()) ? new Mahasiswa() : new Dosen();
        a.setNama(tfNama.getText());
        a.setNoHp(tfHp.getText());
        if (a instanceof Mahasiswa m) {
            m.setNim(tfInduk.getText());
            m.setProdi(tfProdi.getText());
        } else if (a instanceof Dosen d) {
            d.setNidn(tfInduk.getText());
            d.setUnit(tfProdi.getText());
        }
        return a;
    }

    private void muat() {
        try {
            String kata = tfCari.getText();
            String filter = (String) cbFilter.getSelectedItem();
            data = "SEMUA".equals(filter) ? dao.cari(kata) : dao.cari(kata, filter);
            model.setRowCount(0);
            for (Anggota a : data) {
                model.addRow(new Object[] {a.getId(), a.getJenis(), a.getNama(), a.getNoHp(),
                        a.getNomorInduk(), a.getProdiUnit(), a.getBatasPinjam(), a.getLamaPinjam()});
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
        cbJenis.setSelectedItem(terpilih.getJenis());
        aturLabel();
        tfNama.setText(terpilih.getNama());
        tfHp.setText(terpilih.getNoHp());
        tfInduk.setText(terpilih.getNomorInduk());
        tfProdi.setText(terpilih.getProdiUnit());
    }

    private void simpan() {
        try {
            dao.simpan(dariForm());
            Ui.info(this, "Anggota berhasil disimpan.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            Ui.info(this, "Pilih anggota pada tabel terlebih dahulu.");
            return;
        }
        try {
            Anggota a = dariForm();
            a.setId(terpilih.getId());
            dao.ubah(a);
            Ui.info(this, "Anggota berhasil diubah.");
            bersihkan();
            muat();
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            Ui.info(this, "Pilih anggota pada tabel terlebih dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus anggota " + terpilih.getNama() + "?",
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
        tfNama.setText("");
        tfHp.setText("");
        tfInduk.setText("");
        tfProdi.setText("");
        tabel.clearSelection();
    }
}

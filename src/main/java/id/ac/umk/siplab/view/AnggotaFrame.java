package id.ac.umk.siplab.view;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.AnggotaService;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AnggotaFrame extends JDialog {
    private final AnggotaService service = new AnggotaService();
    private final JTextField id = new JTextField(14), nama = new JTextField(20), hp = new JTextField(16);
    private final JTextField nomor = new JTextField(15), jurusan = new JTextField(20), cari = new JTextField(20);
    private final JComboBox<String> jenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JLabel labelNomor = new JLabel("NIM"), labelJurusan = new JLabel("Prodi");
    private final JLabel status = new JLabel("Memuat data...");
    private final JButton simpan = new JButton("Simpan"), ubah = new JButton("Ubah"),
            hapus = new JButton("Hapus"), reset = new JButton("Reset"), tombolCari = new JButton("Cari");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "Jenis", "No. HP", "NIM/NIDN", "Prodi/Unit"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private List<Anggota> data = new ArrayList<>();
    private String idTerpilih;
    private boolean sibuk;

    public AnggotaFrame(JFrame owner) {
        super(owner, "SIPLab — Master Anggota", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(Tampilan.judul("Master Anggota", "Kelola anggota mahasiswa dan dosen"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(12, 12));
        isi.setBorder(new EmptyBorder(14, 18, 14, 18));
        JPanel form = new JPanel(new GridBagLayout());
        baris(form, 0, 0, new JLabel("ID"), id);
        baris(form, 0, 2, new JLabel("Nama"), nama);
        baris(form, 1, 0, new JLabel("No. HP"), hp);
        baris(form, 1, 2, new JLabel("Jenis"), jenis);
        baris(form, 2, 0, labelNomor, nomor);
        baris(form, 2, 2, labelJurusan, jurusan);
        JPanel tindakan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JButton b : new JButton[]{simpan, ubah, hapus, reset}) tindakan.add(b);
        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.add(form, BorderLayout.NORTH); atas.add(tindakan, BorderLayout.SOUTH);
        isi.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pencarian.add(new JLabel("Cari ID/nama:")); pencarian.add(cari); pencarian.add(tombolCari);
        tengah.add(pencarian, BorderLayout.NORTH);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.setRowHeight(24); tabel.setFillsViewportHeight(true);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(tengah, BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(status, BorderLayout.WEST);
        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> dispose()); bawah.add(tutup, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi);
        jenis.addActionListener(e -> ubahLabel());
        simpan.addActionListener(e -> simpanData(false));
        ubah.addActionListener(e -> simpanData(true));
        hapus.addActionListener(e -> hapusData());
        reset.addActionListener(e -> { bersihkan(); cari.setText(""); muat(); });
        tombolCari.addActionListener(e -> muat());
        cari.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sibuk) pilihBaris();
        });
        aturTombol();
        setSize(900, 540); setMinimumSize(new Dimension(760, 440)); setLocationRelativeTo(owner);
        muat();
    }

    private void baris(JPanel panel, int row, int kol, JLabel label, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row; g.gridx = kol; g.insets = new Insets(4, 5, 4, 5); g.anchor = GridBagConstraints.WEST;
        panel.add(label, g);
        g.gridx++; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, g);
    }

    private void ubahLabel() {
        boolean m = "MAHASISWA".equals(jenis.getSelectedItem());
        labelNomor.setText(m ? "NIM" : "NIDN");
        labelJurusan.setText(m ? "Prodi" : "Unit");
    }

    private void pilihBaris() {
        int selected = tabel.getSelectedRow();
        if (selected < 0) return;
        Anggota a = data.get(tabel.convertRowIndexToModel(selected));
        idTerpilih = a.getId();
        id.setText(a.getId()); id.setEditable(false); nama.setText(a.getNama()); hp.setText(a.getNoHp());
        if (a instanceof Mahasiswa m) {
            jenis.setSelectedItem("MAHASISWA"); nomor.setText(m.getNim()); jurusan.setText(m.getProdi());
        } else if (a instanceof Dosen d) {
            jenis.setSelectedItem("DOSEN"); nomor.setText(d.getNidn()); jurusan.setText(d.getUnit());
        }
        aturTombol();
    }

    private void bersihkan() {
        idTerpilih = null; id.setEditable(true);
        id.setText(""); nama.setText(""); hp.setText(""); nomor.setText(""); jurusan.setText("");
        jenis.setSelectedIndex(0); tabel.clearSelection(); aturTombol();
    }

    private void aturTombol() {
        simpan.setEnabled(!sibuk && idTerpilih == null);
        ubah.setEnabled(!sibuk && idTerpilih != null);
        hapus.setEnabled(!sibuk && idTerpilih != null);
        reset.setEnabled(!sibuk); tombolCari.setEnabled(!sibuk); tabel.setEnabled(!sibuk);
        cari.setEnabled(!sibuk); id.setEnabled(!sibuk); nama.setEnabled(!sibuk);
        hp.setEnabled(!sibuk); nomor.setEnabled(!sibuk); jurusan.setEnabled(!sibuk); jenis.setEnabled(!sibuk);
    }

    private void muat() {
        String kata = cari.getText();
        proses(() -> service.cari(kata), hasil -> {
            tampilkan(hasil); bersihkan();
            status.setText(hasil.size() + " anggota ditampilkan.");
        });
    }

    private void tampilkan(List<Anggota> hasil) {
        data = new ArrayList<>(hasil); model.setRowCount(0);
        for (Anggota a : data) {
            if (a instanceof Mahasiswa m)
                model.addRow(new Object[]{a.getId(), a.getNama(), "MAHASISWA", a.getNoHp(), m.getNim(), m.getProdi()});
            else if (a instanceof Dosen d)
                model.addRow(new Object[]{a.getId(), a.getNama(), "DOSEN", a.getNoHp(), d.getNidn(), d.getUnit()});
        }
    }

    private void simpanData(boolean edit) {
        if (sibuk || (edit && idTerpilih == null)) return;
        try {
            Anggota a = service.buat(id.getText(), nama.getText(), hp.getText(),
                    (String) jenis.getSelectedItem(), nomor.getText(), jurusan.getText());
            proses(() -> {
                if (edit) service.ubah(a); else service.simpan(a);
                return null;
            }, unused -> {
                bersihkan(); cari.setText("");
                JOptionPane.showMessageDialog(this, edit ? "Data berhasil diubah." : "Data berhasil disimpan.");
                muat();
            });
        } catch (IllegalArgumentException e) { Tampilan.pesanError(this, e); }
    }

    private void hapusData() {
        if (sibuk || idTerpilih == null) return;
        String target = idTerpilih;
        if (JOptionPane.showConfirmDialog(this, "Hapus anggota " + target + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        proses(() -> { service.hapus(target); return null; }, unused -> {
            bersihkan(); cari.setText("");
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus."); muat();
        });
    }

    private <T> void proses(Callable<T> kerja, Consumer<T> selesai) {
        if (sibuk) return;
        sibuk = true; aturTombol(); status.setText("Memproses...");
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return kerja.call(); }
            @Override protected void done() {
                sibuk = false; aturTombol();
                try { selesai.accept(get()); }
                catch (Exception ex) {
                    Throwable cause = ex.getCause();
                    status.setText("Operasi gagal.");
                    Tampilan.pesanError(AnggotaFrame.this, cause instanceof Exception e ? e : ex);
                }
            }
        }.execute();
    }
}

package id.ac.umk.siplab.view;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.AlatService;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AlatFrame extends JDialog {
    private final AlatService service = new AlatService();
    private final JTextField kode = new JTextField(14), nama = new JTextField(20), stok = new JTextField(12);
    private final JTextField cari = new JTextField(20);
    private final JComboBox<String> jenis = new JComboBox<>(new String[]{"ELEKTRONIK", "NON_ELEKTRONIK"});
    private final JLabel status = new JLabel("Memuat data...");
    private final JButton simpan = new JButton("Simpan"), ubah = new JButton("Ubah"),
            hapus = new JButton("Hapus"), reset = new JButton("Reset"), tombolCari = new JButton("Cari");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
        @Override public Class<?> getColumnClass(int col) { return col == 3 ? Integer.class : String.class; }
    };
    private final JTable tabel = new JTable(model);
    private List<Alat> data = new ArrayList<>();
    private String kodeTerpilih;
    private boolean sibuk;

    public AlatFrame(JFrame owner) {
        super(owner, "SIPLab — Master Alat", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(Tampilan.judul("Master Alat", "Kelola alat elektronik dan non-elektronik"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(12, 12));
        isi.setBorder(new EmptyBorder(14, 18, 14, 18));
        JPanel form = new JPanel(new GridBagLayout());
        baris(form, 0, 0, new JLabel("Kode"), kode);
        baris(form, 0, 2, new JLabel("Nama"), nama);
        baris(form, 1, 0, new JLabel("Stok"), stok);
        baris(form, 1, 2, new JLabel("Jenis"), jenis);
        JPanel tindakan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (JButton b : new JButton[]{simpan, ubah, hapus, reset}) tindakan.add(b);
        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.add(form, BorderLayout.NORTH); atas.add(tindakan, BorderLayout.SOUTH);
        isi.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pencarian.add(new JLabel("Cari kode/nama:")); pencarian.add(cari); pencarian.add(tombolCari);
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
        setSize(820, 520); setMinimumSize(new Dimension(650, 400)); setLocationRelativeTo(owner);
        muat();
    }

    private void baris(JPanel panel, int row, int kol, JLabel label, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row; g.gridx = kol; g.insets = new Insets(4, 5, 4, 5); g.anchor = GridBagConstraints.WEST;
        panel.add(label, g);
        g.gridx++; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, g);
    }

    private void pilihBaris() {
        int selected = tabel.getSelectedRow();
        if (selected < 0) return;
        Alat a = data.get(tabel.convertRowIndexToModel(selected));
        kodeTerpilih = a.getKode();
        kode.setText(a.getKode()); kode.setEditable(false);
        nama.setText(a.getNama()); stok.setText(Integer.toString(a.getStok()));
        jenis.setSelectedItem(a instanceof AlatElektronik ? "ELEKTRONIK" : "NON_ELEKTRONIK");
        aturTombol();
    }

    private void bersihkan() {
        kodeTerpilih = null; kode.setEditable(true);
        kode.setText(""); nama.setText(""); stok.setText("");
        jenis.setSelectedIndex(0); tabel.clearSelection(); aturTombol();
    }

    private void aturTombol() {
        simpan.setEnabled(!sibuk && kodeTerpilih == null);
        ubah.setEnabled(!sibuk && kodeTerpilih != null);
        hapus.setEnabled(!sibuk && kodeTerpilih != null);
        reset.setEnabled(!sibuk); tombolCari.setEnabled(!sibuk); tabel.setEnabled(!sibuk);
        cari.setEnabled(!sibuk); kode.setEnabled(!sibuk); nama.setEnabled(!sibuk);
        stok.setEnabled(!sibuk); jenis.setEnabled(!sibuk);
    }

    private void muat() {
        String kata = cari.getText();
        proses(() -> service.cari(kata), hasil -> {
            tampilkan(hasil); bersihkan();
            status.setText(hasil.size() + " alat ditampilkan.");
        });
    }

    private void tampilkan(List<Alat> hasil) {
        data = new ArrayList<>(hasil); model.setRowCount(0);
        for (Alat a : data) {
            model.addRow(new Object[]{a.getKode(), a.getNama(),
                    a instanceof AlatElektronik ? "ELEKTRONIK" : "NON_ELEKTRONIK", a.getStok()});
        }
    }

    private void simpanData(boolean edit) {
        if (sibuk || (edit && kodeTerpilih == null)) return;
        try {
            Alat a = service.buat(kode.getText(), nama.getText(),
                    (String) jenis.getSelectedItem(), stok.getText());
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
        if (sibuk || kodeTerpilih == null) return;
        String target = kodeTerpilih;
        if (JOptionPane.showConfirmDialog(this, "Hapus alat " + target + "?", "Konfirmasi",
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
                    Tampilan.pesanError(AlatFrame.this, cause instanceof Exception e ? e : ex);
                }
            }
        }.execute();
    }
}

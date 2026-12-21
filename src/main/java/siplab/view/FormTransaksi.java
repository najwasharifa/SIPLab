package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.service.LaporanService;
import siplab.service.PeminjamanService;
import siplab.util.Rupiah;
import siplab.util.Sesi;
import siplab.util.Validasi;

/** Form master-detail: tab Peminjaman (buat transaksi) dan tab Daftar & Pengembalian. */
public class FormTransaksi extends JFrame {

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();
    private final LaporanService laporanService = new LaporanService();

    // tab peminjaman
    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();
    private final JComboBox<Alat> cbAlat = new JComboBox<>();
    private final JTextField tfTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JLabel lbInfo = new JLabel(" ");
    private final DefaultTableModel modelKeranjang = Ui.modelTabel("Kode", "Nama Alat", "Jenis", "Jumlah");
    private final JTable tabelKeranjang = new JTable(modelKeranjang);
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();

    // tab daftar & pengembalian
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[] {"SEMUA", "DIPINJAM", "KEMBALI"});
    private final DefaultTableModel modelDaftar = Ui.modelTabel(
            "No", "Tanggal", "Anggota", "Jenis", "Jatuh Tempo", "Unit", "Status", "Denda");
    private final JTable tabelDaftar = new JTable(modelDaftar);
    private final DefaultTableModel modelDetail = Ui.modelTabel(
            "Kode", "Nama Alat", "Jumlah", "Tgl Kembali", "Denda");
    private final JTable tabelDetail = new JTable(modelDetail);
    private final JTextField tfTglKembali = new JTextField(LocalDate.now().toString(), 10);
    private List<Peminjaman> daftar = new ArrayList<>();

    public FormTransaksi() {
        super("Transaksi Peminjaman & Pengembalian");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Peminjaman Baru", panelPinjam());
        tab.addTab("Daftar & Pengembalian", panelDaftar());
        add(tab);

        setSize(900, 520);
        setLocationRelativeTo(null);
        muatMaster();
        muatDaftar();
    }

    // ------------------------------------------------------------------ tab 1: peminjaman

    private JPanel panelPinjam() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        header.add(new JLabel("Anggota"));
        header.add(cbAnggota);
        header.add(new JLabel("Tanggal pinjam"));
        header.add(tfTanggal);
        header.add(lbInfo);

        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnTambah = new JButton("Tambah ke Daftar");
        JButton btnHapusItem = new JButton("Hapus Item");
        tambah.add(new JLabel("Alat"));
        tambah.add(cbAlat);
        tambah.add(new JLabel("Jumlah"));
        tambah.add(spJumlah);
        tambah.add(btnTambah);
        tambah.add(btnHapusItem);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);

        JButton btnSimpan = new JButton("Simpan Peminjaman");
        JButton btnBatal = new JButton("Kosongkan Daftar");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnBatal);
        bawah.add(btnSimpan);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(atas, BorderLayout.NORTH);
        tabelKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        cbAnggota.addActionListener(e -> tampilkanInfoAnggota());
        btnTambah.addActionListener(e -> tambahItem());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnBatal.addActionListener(e -> kosongkanKeranjang());
        btnSimpan.addActionListener(e -> simpanPinjam());
        return p;
    }

    private void muatMaster() {
        try {
            cbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cbAnggota.addItem(a);
            }
            cbAlat.removeAllItems();
            for (Alat a : alatDao.cariSemua()) {
                cbAlat.addItem(a);
            }
            cbAlat.setRenderer((list, v, i, sel, foc) -> {
                JLabel l = new JLabel(v == null ? "" : v.getKode() + " - " + v.getNama() + " (stok " + v.getStok() + ")");
                l.setOpaque(true);
                l.setBackground(sel ? list.getSelectionBackground() : list.getBackground());
                l.setForeground(sel ? list.getSelectionForeground() : list.getForeground());
                return l;
            });
            tampilkanInfoAnggota();
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private void tampilkanInfoAnggota() {
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        lbInfo.setText(a == null ? " " : "Batas " + a.getBatasPinjam() + " alat, lama " + a.getLamaPinjam() + " hari");
    }

    private void tambahItem() {
        Alat alat = (Alat) cbAlat.getSelectedItem();
        if (alat == null) {
            Ui.info(this, "Belum ada data alat.");
            return;
        }
        int jumlah = (Integer) spJumlah.getValue();
        try {
            for (DetailPeminjaman d : keranjang) {
                if (d.getAlat().getKode().equals(alat.getKode())) {
                    d.setJumlah(d.getJumlah() + jumlah);
                    isiKeranjang();
                    return;
                }
            }
            keranjang.add(new DetailPeminjaman(alat, jumlah));
            isiKeranjang();
        } catch (IllegalArgumentException e) {
            Ui.error(this, e);
        }
    }

    private void hapusItem() {
        int r = tabelKeranjang.getSelectedRow();
        if (r < 0) {
            Ui.info(this, "Pilih item pada daftar terlebih dahulu.");
            return;
        }
        keranjang.remove(r);
        isiKeranjang();
    }

    private void kosongkanKeranjang() {
        keranjang.clear();
        isiKeranjang();
    }

    private void isiKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPeminjaman d : keranjang) {
            modelKeranjang.addRow(new Object[] {d.getAlat().getKode(), d.getAlat().getNama(),
                    d.getAlat().getJenis(), d.getJumlah()});
        }
    }

    private void simpanPinjam() {
        try {
            Anggota anggota = (Anggota) cbAnggota.getSelectedItem();
            LocalDate tgl = Validasi.tanggal(tfTanggal.getText(), "Tanggal pinjam");
            Peminjaman p = service.pinjam(anggota, Sesi.getPetugas(), tgl, keranjang);
            kosongkanKeranjang();
            muatMaster();
            muatDaftar();
            int lihat = JOptionPane.showConfirmDialog(this,
                    "Peminjaman " + p.getNo() + " tersimpan.\nJatuh tempo: " + p.getJatuhTempo()
                    + "\nTampilkan bukti peminjaman?", "Berhasil", JOptionPane.YES_NO_OPTION);
            if (lihat == JOptionPane.YES_OPTION) {
                new PreviewLaporan(LaporanService.susunBukti(peminjamanDao.cariByNo(p.getNo())),
                        "bukti-" + p.getNo() + ".pdf").setVisible(true);
            }
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }

    // ------------------------------------------------------------------ tab 2: daftar & pengembalian

    private JPanel panelDaftar() {
        JButton btnMuat = new JButton("Tampilkan");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.add(new JLabel("Status"));
        filter.add(cbStatus);
        filter.add(btnMuat);

        JButton btnKembali = new JButton("Proses Pengembalian");
        JButton btnBukti = new JButton("Lihat Bukti");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        aksi.add(new JLabel("Tanggal kembali"));
        aksi.add(tfTglKembali);
        aksi.add(btnKembali);
        aksi.add(btnBukti);

        tabelDaftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabelDaftar), new JScrollPane(tabelDetail));
        split.setResizeWeight(0.6);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(filter, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        p.add(aksi, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muatDaftar());
        cbStatus.addActionListener(e -> muatDaftar());
        btnKembali.addActionListener(e -> kembalikan());
        btnBukti.addActionListener(e -> lihatBukti());
        tabelDaftar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
        return p;
    }

    private void muatDaftar() {
        try {
            daftar = peminjamanDao.cariDaftar((String) cbStatus.getSelectedItem());
            modelDaftar.setRowCount(0);
            modelDetail.setRowCount(0);
            for (Peminjaman p : daftar) {
                modelDaftar.addRow(new Object[] {p.getNo(), p.getTanggal(), p.getAnggota().getNama(),
                        p.getAnggota().getJenis(), p.getJatuhTempo(), p.getJumlahUnit(), p.getStatus(),
                        Rupiah.format(p.getTotalDenda())});
            }
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private Peminjaman terpilih() {
        int r = tabelDaftar.getSelectedRow();
        return (r < 0 || r >= daftar.size()) ? null : daftar.get(r);
    }

    private void tampilkanDetail() {
        modelDetail.setRowCount(0);
        Peminjaman p = terpilih();
        if (p == null) {
            return;
        }
        for (DetailPeminjaman d : p.getDetail()) {
            modelDetail.addRow(new Object[] {d.getAlat().getKode(), d.getAlat().getNama(), d.getJumlah(),
                    d.getTglKembali() == null ? "-" : d.getTglKembali(), Rupiah.format(d.getDenda())});
        }
    }

    private void kembalikan() {
        Peminjaman p = terpilih();
        if (p == null) {
            Ui.info(this, "Pilih transaksi pada tabel terlebih dahulu.");
            return;
        }
        try {
            LocalDate tgl = Validasi.tanggal(tfTglKembali.getText(), "Tanggal kembali");
            Peminjaman hasil = service.kembalikan(p.getNo(), tgl);
            Ui.info(this, PeminjamanService.ringkasanDenda(hasil));
            muatMaster();
            muatDaftar();
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            Ui.error(this, e);
        }
    }

    private void lihatBukti() {
        Peminjaman p = terpilih();
        if (p == null) {
            Ui.info(this, "Pilih transaksi pada tabel terlebih dahulu.");
            return;
        }
        try {
            new PreviewLaporan(laporanService.buktiPeminjaman(p.getNo()), "bukti-" + p.getNo() + ".pdf")
                    .setVisible(true);
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }
}

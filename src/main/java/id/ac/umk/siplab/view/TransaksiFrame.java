package id.ac.umk.siplab.view;

import id.ac.umk.siplab.dao.PeminjamanDao;
import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.service.PeminjamanService;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TransaksiFrame extends JDialog {
    private final PeminjamanService service=new PeminjamanService();
    private final Petugas petugas;
    private final JTextField no=new JTextField(15), tanggal=new JTextField(12), jumlah=new JTextField("1",6);
    private final JTextField cari=new JTextField(16), tglKembali=new JTextField(LocalDate.now().toString(),12);
    private final JComboBox<Anggota> anggota=new JComboBox<>();
    private final JComboBox<Alat> alat=new JComboBox<>();
    private final JComboBox<String> filter=new JComboBox<>(new String[]{"SEMUA","DIPINJAM","KEMBALI"});
    private final JLabel aturan=new JLabel("Pilih anggota"), stok=new JLabel(" "), status=new JLabel("Memuat data...");
    private final JButton tambah=new JButton("Tambah alat"), hapus=new JButton("Hapus item"), simpan=new JButton("Simpan pinjam"),
            reset=new JButton("Reset"), refresh=new JButton("Muat ulang"), tombolCari=new JButton("Cari"),
            kembali=new JButton("Kembalikan semua alat");
    private final DefaultTableModel draftModel=model("Kode","Nama alat","Jenis","Jumlah");
    private final DefaultTableModel daftarModel=model("No. transaksi","Tanggal","Anggota","Jatuh tempo","Status","Jumlah","Denda (Rp)");
    private final DefaultTableModel detailModel=model("Kode","Nama alat","Jenis","Jumlah","Tgl kembali","Denda (Rp)");
    private final JTable draftTable=tabel(draftModel), daftarTable=tabel(daftarModel), detailTable=tabel(detailModel);
    private final Map<String,PeminjamanService.Item> draft=new TreeMap<>();
    private final Map<String,Alat> dataAlat=new HashMap<>();
    private List<PeminjamanDao.Ringkas> daftar=List.of();
    private final JTabbedPane tabs=new JTabbedPane();
    private boolean sibuk,memuat;
    private PeminjamanDao.Ringkas pilihan;

    public TransaksiFrame(JFrame owner,Petugas petugas) {
        super(owner,"SIPLab — Transaksi",true);this.petugas=petugas;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(Tampilan.judul("Transaksi Peminjaman","Petugas: "+petugas.getNama()),BorderLayout.NORTH);
        tabs.addTab("Peminjaman baru",panelPinjam());
        tabs.addTab("Daftar & pengembalian",panelDaftar());
        JPanel isi=new JPanel(new BorderLayout(8,8));isi.setBorder(new EmptyBorder(12,17,12,17));
        isi.add(tabs,BorderLayout.CENTER);
        JPanel bawah=new JPanel(new BorderLayout()); bawah.add(status,BorderLayout.WEST);
        JButton tutup=new JButton("Tutup");tutup.addActionListener(e->dispose());bawah.add(tutup,BorderLayout.EAST);
        isi.add(bawah,BorderLayout.SOUTH);add(isi);
        anggota.addActionListener(e->info());alat.addActionListener(e->info());
        tambah.addActionListener(e->tambahItem());
        hapus.addActionListener(e->{int i=draftTable.getSelectedRow();if(i>=0){draft.remove((String)draftModel.getValueAt(draftTable.convertRowIndexToModel(i),0));tampilDraft();}});
        simpan.addActionListener(e->simpanPinjam());
        reset.addActionListener(e->resetForm());
        refresh.addActionListener(e->muatSemua(false));
        tombolCari.addActionListener(e->muatDaftar());cari.addActionListener(e->muatDaftar());
        filter.addActionListener(e->{if(!memuat)muatDaftar();});
        daftarTable.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&!sibuk&&!memuat)pilihTransaksi();});
        kembali.addActionListener(e->simpanKembali());
        resetForm();setSize(1050,700);setMinimumSize(new Dimension(800,600));setLocationRelativeTo(owner);
        muatSemua(false);
    }
    private static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};
    }
    private static JTable tabel(DefaultTableModel m) {
        JTable t=new JTable(m);t.setRowHeight(23);t.setFillsViewportHeight(true);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);return t;
    }
    private void field(JPanel p,int row,int col,String label,JComponent input) {
        GridBagConstraints g=new GridBagConstraints();g.gridy=row;g.gridx=col;g.insets=new Insets(4,6,4,6);g.anchor=GridBagConstraints.WEST;
        p.add(new JLabel(label),g);g.gridx++;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;p.add(input,g);
    }
    private JPanel panelPinjam() {
        JPanel all=new JPanel(new BorderLayout(8,8));all.setBorder(new EmptyBorder(10,10,10,10));
        JPanel form=new JPanel(new GridBagLayout());
        field(form,0,0,"No. transaksi",no);field(form,0,2,"Tanggal (YYYY-MM-DD)",tanggal);
        field(form,1,0,"Anggota",anggota);field(form,1,2,"Aturan",aturan);
        field(form,2,0,"Alat",alat);field(form,2,2,"Stok tersedia",stok);
        field(form,3,0,"Jumlah",jumlah);
        JPanel btn=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));btn.add(tambah);btn.add(hapus);
        field(form,3,2," ",btn);all.add(form,BorderLayout.NORTH);
        all.add(new JScrollPane(draftTable),BorderLayout.CENTER);
        JPanel b=new JPanel(new FlowLayout(FlowLayout.RIGHT));b.add(refresh);b.add(reset);b.add(simpan);
        all.add(b,BorderLayout.SOUTH);return all;
    }
    private JPanel panelDaftar() {
        JPanel all=new JPanel(new BorderLayout(8,8));all.setBorder(new EmptyBorder(10,10,10,10));
        JPanel atas=new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari no/nama:"));atas.add(cari);atas.add(new JLabel("Status:"));atas.add(filter);atas.add(tombolCari);
        all.add(atas,BorderLayout.NORTH);
        JPanel a=new JPanel(new BorderLayout());a.add(new JLabel("Daftar transaksi"),BorderLayout.NORTH);a.add(new JScrollPane(daftarTable));
        JPanel b=new JPanel(new BorderLayout());b.add(new JLabel("Detail alat transaksi terpilih"),BorderLayout.NORTH);b.add(new JScrollPane(detailTable));
        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,a,b);split.setResizeWeight(0.56);all.add(split,BorderLayout.CENTER);
        JPanel bawah=new JPanel(new FlowLayout(FlowLayout.RIGHT));bawah.add(new JLabel("Tanggal kembali (YYYY-MM-DD):"));bawah.add(tglKembali);bawah.add(kembali);
        all.add(bawah,BorderLayout.SOUTH);return all;
    }
    private void info() {
        Anggota a=(Anggota)anggota.getSelectedItem();Alat b=(Alat)alat.getSelectedItem();
        aturan.setText(a==null?"Pilih anggota":a.getBatasPinjam()+" unit / "+a.getLamaPinjam()+" hari");
        stok.setText(b==null?"—":Integer.toString(b.getStok()));
    }
    private void resetForm() {
        no.setText("");tanggal.setText(LocalDate.now().toString());jumlah.setText("1");draft.clear();tampilDraft();no.requestFocusInWindow();
    }
    private void tampilDraft() {
        draftModel.setRowCount(0);
        for(var item:draft.values()) {
            Alat a=dataAlat.get(item.kode());
            if(a!=null)draftModel.addRow(new Object[]{a.getKode(),a.getNama(),a instanceof AlatElektronik?"ELEKTRONIK":"NON_ELEKTRONIK",item.jumlah()});
            else draftModel.addRow(new Object[]{item.kode(),"(tidak tersedia)","—",item.jumlah()});
        }
        status.setText(draft.size()+" jenis alat; "+draft.values().stream().mapToLong(PeminjamanService.Item::jumlah).sum()+" unit.");
    }
    private void tambahItem() {
        try {
            Alat a=(Alat)alat.getSelectedItem();if(a==null)throw new IllegalArgumentException("Pilih alat.");
            int n=Integer.parseInt(jumlah.getText().trim());if(n<=0)throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
            int lama=draft.containsKey(a.getKode())?draft.get(a.getKode()).jumlah():0;
            draft.put(a.getKode(),new PeminjamanService.Item(a.getKode(),Math.addExact(lama,n)));
            tampilDraft();jumlah.setText("1");
        } catch(NumberFormatException|ArithmeticException e){Tampilan.pesanError(this,new IllegalArgumentException("Jumlah harus bilangan bulat yang valid."));}
        catch(IllegalArgumentException e){Tampilan.pesanError(this,e);}
    }
    private LocalDate bacaTanggal(JTextField input) {
        try {return LocalDate.parse(input.getText().trim());}
        catch(DateTimeParseException e){throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");}
    }
    private record Data(List<Anggota> anggota,List<Alat> alat,List<PeminjamanDao.Ringkas> daftar) {}
    private void muatSemua(boolean bukaDaftar) {
        String kata=cari.getText(), f=(String)filter.getSelectedItem();
        kerja(()->new Data(service.anggota(),service.alat(),service.cari(kata,f)),d->{
            memuat=true;
            anggota.removeAllItems();for(Anggota a:d.anggota())anggota.addItem(a);
            alat.removeAllItems();dataAlat.clear();for(Alat a:d.alat()){alat.addItem(a);dataAlat.put(a.getKode(),a);}
            tampilDraft();tampilDaftar(d.daftar());memuat=false;info();
            if(bukaDaftar)tabs.setSelectedIndex(1);
            status.setText("Data diperbarui. "+daftar.size()+" transaksi.");
        });
    }
    private void muatDaftar() {
        if(sibuk)return;
        String k=cari.getText(),f=(String)filter.getSelectedItem();
        kerja(()->service.cari(k,f),this::tampilDaftar);
    }
    private void tampilDaftar(List<PeminjamanDao.Ringkas> data) {
        memuat=true;pilihan=null;daftarTable.clearSelection();daftarModel.setRowCount(0);detailModel.setRowCount(0);
        daftar=data;
        for(var x:data)daftarModel.addRow(new Object[]{x.no(),x.tanggal(),x.anggota()+" - "+x.namaAnggota(),x.jatuhTempo(),x.status(),x.jumlah(),x.denda()});
        memuat=false;atur();status.setText(data.size()+" transaksi ditampilkan.");
    }
    private void pilihTransaksi() {
        int i=daftarTable.getSelectedRow();pilihan=i<0?null:daftar.get(daftarTable.convertRowIndexToModel(i));
        detailModel.setRowCount(0);atur();
        if(pilihan==null)return;
        String nomor=pilihan.no();
        kerja(()->service.detail(nomor),hasil->{
            for(var x:hasil)detailModel.addRow(new Object[]{x.kode(),x.nama(),x.jenis(),x.jumlah(),x.kembali()==null?"—":x.kembali(),x.denda()});
            status.setText("Detail transaksi "+nomor);
        });
    }
    private void simpanPinjam() {
        try {
            String nomor=no.getText();LocalDate t=bacaTanggal(tanggal);
            Anggota a=(Anggota)anggota.getSelectedItem();if(a==null)throw new IllegalArgumentException("Pilih anggota.");
            List<PeminjamanService.Item> snapshot=List.copyOf(draft.values());
            kerja(()->{service.pinjam(nomor,t,a.getId(),petugas,snapshot);return null;},unused->{
                JOptionPane.showMessageDialog(this,"Peminjaman berhasil disimpan. Stok berkurang.");
                resetForm();cari.setText("");memuat=true;filter.setSelectedItem("SEMUA");memuat=false;muatSemua(true);
            });
        }catch(IllegalArgumentException e){Tampilan.pesanError(this,e);}
    }
    private void simpanKembali() {
        if(pilihan==null)return;
        try {
            String nomor=pilihan.no();LocalDate t=bacaTanggal(tglKembali);
            if(JOptionPane.showConfirmDialog(this,"Kembalikan seluruh alat transaksi "+nomor+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            kerja(()->service.kembali(nomor,t,petugas),denda->{
                JOptionPane.showMessageDialog(this,"Pengembalian berhasil. Stok bertambah. Total denda Rp"+denda);
                cari.setText("");memuat=true;filter.setSelectedItem("SEMUA");memuat=false;muatSemua(true);
            });
        }catch(IllegalArgumentException e){Tampilan.pesanError(this,e);}
    }
    private void atur() {
        for(JComponent c:new JComponent[]{no,tanggal,jumlah,anggota,alat,cari,tglKembali,filter,tambah,hapus,simpan,reset,refresh,tombolCari,draftTable,daftarTable})c.setEnabled(!sibuk);
        kembali.setEnabled(!sibuk&&pilihan!=null&&Peminjaman.DIPINJAM.equals(pilihan.status()));
    }
    private <T> void kerja(Callable<T> task,Consumer<T> onDone) {
        if(sibuk)return;sibuk=true;atur();status.setText("Memproses...");
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception{return task.call();}
            @Override protected void done() {
                sibuk=false;atur();
                try {onDone.accept(get());}
                catch(Exception e){status.setText("Operasi gagal.");Throwable sebab=e.getCause();Tampilan.pesanError(TransaksiFrame.this,sebab instanceof Exception ex?ex:e);}
            }
        }.execute();
    }
}

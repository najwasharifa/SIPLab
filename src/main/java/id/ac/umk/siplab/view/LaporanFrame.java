package id.ac.umk.siplab.view;

import id.ac.umk.siplab.report.*;
import id.ac.umk.siplab.service.LaporanService;
import java.awt.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public final class LaporanFrame extends JDialog {
    private final LaporanService service=new LaporanService();
    public LaporanFrame(JFrame parent) {
        super(parent,"SIPLab — Laporan",false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(Tampilan.judul("Laporan SIPLab","L1 Bukti Peminjaman  |  L2 Rekap per Periode"),BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();
        tabs.addTab("L1 - Bukti peminjaman",new ReportPanel(false));
        tabs.addTab("L2 - Rekap per periode",new ReportPanel(true));
        add(tabs,BorderLayout.CENTER);
        JButton tutup=new JButton("Tutup");tutup.addActionListener(e->dispose());
        JPanel footer=new JPanel(new FlowLayout(FlowLayout.RIGHT));footer.add(tutup);add(footer,BorderLayout.SOUTH);
        setSize(1050,670);setMinimumSize(new Dimension(760,500));setLocationRelativeTo(parent);
    }
    private final class ReportPanel extends JPanel {
        private final boolean rekap;
        private final JTextField nomor=new JTextField(18);
        private final JTextField awal=new JTextField(LocalDate.now().withDayOfMonth(1).toString(),12);
        private final JTextField akhir=new JTextField(LocalDate.now().toString(),12);
        private final JButton preview=new JButton("Preview"),pdf=new JButton("Ekspor PDF");
        private final JLabel status=new JLabel("Isi parameter, lalu klik Preview.");
        private final JTextArea info=new JTextArea(5,30);
        private final JLabel ringkas=new JLabel(" ");
        private final DefaultTableModel model=new DefaultTableModel(){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        private final JTable tabel=new JTable(model);
        private DataLaporan snapshot;
        private String namaPdf;
        private boolean sibuk;
        ReportPanel(boolean rekap) {
            super(new BorderLayout(10,10));this.rekap=rekap;
            setBorder(new EmptyBorder(12,14,8,14));
            JPanel parameter=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4));
            if(rekap) {
                parameter.add(new JLabel("Tanggal awal (YYYY-MM-DD)"));parameter.add(awal);
                parameter.add(new JLabel("Tanggal akhir"));parameter.add(akhir);
            } else {parameter.add(new JLabel("No. transaksi"));parameter.add(nomor);}
            parameter.add(preview);parameter.add(pdf);add(parameter,BorderLayout.NORTH);
            JPanel hasil=new JPanel(new BorderLayout(0,8));
            info.setEditable(false);info.setLineWrap(true);info.setWrapStyleWord(true);
            info.setFont(info.getFont().deriveFont(14f));info.setBackground(Tampilan.PUTIH);
            info.setBorder(new EmptyBorder(7,7,7,7));
            hasil.add(new JScrollPane(info),BorderLayout.NORTH);
            tabel.setRowHeight(26);tabel.setFillsViewportHeight(true);
            tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            hasil.add(new JScrollPane(tabel),BorderLayout.CENTER);
            ringkas.setFont(ringkas.getFont().deriveFont(Font.BOLD));hasil.add(ringkas,BorderLayout.SOUTH);
            add(hasil,BorderLayout.CENTER);add(status,BorderLayout.SOUTH);
            preview.addActionListener(e->muat());pdf.addActionListener(e->ekspor());
            DocumentListener l=new DocumentListener(){
                public void insertUpdate(DocumentEvent e){invalidasi();}
                public void removeUpdate(DocumentEvent e){invalidasi();}
                public void changedUpdate(DocumentEvent e){invalidasi();}
            };
            nomor.getDocument().addDocumentListener(l);awal.getDocument().addDocumentListener(l);akhir.getDocument().addDocumentListener(l);
            atur();
        }
        private void invalidasi(){
            snapshot=null;namaPdf=null;model.setRowCount(0);model.setColumnCount(0);
            info.setText("");ringkas.setText(" ");status.setText("Parameter berubah. Klik Preview.");atur();
        }
        private void atur(){
            nomor.setEnabled(!sibuk);awal.setEnabled(!sibuk);akhir.setEnabled(!sibuk);
            preview.setEnabled(!sibuk);pdf.setEnabled(!sibuk&&snapshot!=null);
        }
        private void muat(){
            invalidasi();
            String n=nomor.getText().trim(),a=awal.getText().trim(),b=akhir.getText().trim();
            kerja(()->rekap?service.rekap(a,b):service.bukti(n),data->{
                snapshot=data;namaPdf=rekap?"L2_Recap_"+a+"_"+b+".pdf":"L1_"+n.replaceAll("[^A-Za-z0-9_-]","_")+".pdf";
                info.setText(data.judul()+"\n"+String.join("\n",data.info()));
                info.setCaretPosition(0);model.setColumnIdentifiers(data.kolom().toArray());
                for(var r:data.baris())model.addRow(r.toArray());
                ringkas.setText(data.ringkasan());
                status.setText(data.baris().isEmpty()?"Tidak ada transaksi pada periode ini. PDF kosong dapat diekspor.":data.baris().size()+" baris ditampilkan.");
            });
        }
        private void ekspor(){
            if(snapshot==null)return;
            JFileChooser fc=new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF","pdf"));fc.setSelectedFile(new java.io.File(namaPdf));
            if(fc.showSaveDialog(LaporanFrame.this)!=JFileChooser.APPROVE_OPTION)return;
            Path file=fc.getSelectedFile().toPath();
            if(!file.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))file=Path.of(file+".pdf");
            if(Files.exists(file)&&JOptionPane.showConfirmDialog(LaporanFrame.this,"File sudah ada. Timpa?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            final Path tujuan=file;final DataLaporan data=snapshot;
            kerja(()->{EksporPdf.simpan(data,tujuan);return tujuan;},hasil->{
                status.setText("PDF berhasil disimpan: "+hasil.getFileName());
                JOptionPane.showMessageDialog(LaporanFrame.this,"PDF berhasil disimpan:\n"+hasil.toAbsolutePath());
            });
        }
        private <T> void kerja(Callable<T> task,Consumer<T> selesai){
            if(sibuk)return;sibuk=true;status.setText("Memproses...");atur();
            new SwingWorker<T,Void>(){
                @Override protected T doInBackground()throws Exception{return task.call();}
                @Override protected void done(){
                    try{selesai.accept(get());}
                    catch(Exception e){status.setText("Operasi gagal.");Tampilan.pesanError(LaporanFrame.this,Tampilan.penyebab(e));}
                    finally{sibuk=false;atur();}
                }
            }.execute();
        }
    }
}

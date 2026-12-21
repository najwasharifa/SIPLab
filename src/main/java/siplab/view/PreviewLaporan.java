package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import siplab.util.Dokumen;
import siplab.util.DokumenHtml;
import siplab.util.PdfExporter;

/** Preview laporan + tombol Cetak (printer) dan Ekspor PDF. */
public class PreviewLaporan extends JFrame {

    private final Dokumen dokumen;
    private final JEditorPane isi = new JEditorPane();

    public PreviewLaporan(Dokumen dokumen, String namaFileDefault) {
        super("Preview - " + dokumen.judul);
        this.dokumen = dokumen;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        isi.setContentType("text/html");
        isi.setEditable(false);
        isi.setText(DokumenHtml.buat(dokumen));
        isi.setCaretPosition(0);

        JButton btnCetak = new JButton("Cetak");
        JButton btnPdf = new JButton("Ekspor PDF");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(btnCetak);
        atas.add(btnPdf);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(isi), BorderLayout.CENTER);

        btnCetak.addActionListener(e -> cetak());
        btnPdf.addActionListener(e -> eksporPdf(namaFileDefault));

        setSize(760, 560);
        setLocationRelativeTo(null);
    }

    private void cetak() {
        try {
            isi.print();
        } catch (PrinterException e) {
            Ui.error(this, e);
        }
    }

    private void eksporPdf(String namaFileDefault) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF", "pdf"));
        fc.setSelectedFile(new java.io.File(namaFileDefault));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path tujuan = fc.getSelectedFile().toPath();
        if (!tujuan.getFileName().toString().toLowerCase().endsWith(".pdf")) {
            tujuan = tujuan.resolveSibling(tujuan.getFileName() + ".pdf");
        }
        try {
            PdfExporter.simpan(dokumen, tujuan);
            Ui.info(this, "PDF tersimpan di:\n" + tujuan.toAbsolutePath());
        } catch (IOException e) {
            Ui.error(this, e);
        }
    }
}

package siplab.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Penulis PDF minimal (tanpa library eksternal): A4, font Helvetica, tabel dengan garis.
 * Cukup untuk laporan teks/tabel L1 dan L2.
 */
public final class PdfExporter {

    private static final double HAL_W = 595.28;
    private static final double HAL_H = 841.89;
    private static final double MARGIN = 50;
    private static final double TINGGI_BARIS = 18;

    private PdfExporter() {
    }

    public static void simpan(Dokumen d, Path file) throws IOException {
        Files.write(file, buat(d));
    }

    public static byte[] buat(Dokumen d) {
        List<StringBuilder> halaman = new ArrayList<>();
        StringBuilder cur = baru(halaman);
        double y = HAL_H - MARGIN;

        // judul
        teks(cur, tengah("Laboratorium - SIPLab", 9, false), y, 9, false, "Laboratorium - SIPLab");
        y -= 20;
        teks(cur, tengah(d.judul, 15, true), y, 15, true, d.judul);
        y -= 12;
        garis(cur, MARGIN, y, HAL_W - MARGIN, y, 1.2);
        y -= 20;

        for (String[] i : d.info) {
            teks(cur, MARGIN, y, 10, true, i[0]);
            teks(cur, MARGIN + 110, y, 10, false, ": " + i[1]);
            y -= 15;
        }
        y -= 8;

        double lebarTabel = HAL_W - 2 * MARGIN;
        double jumlah = 0;
        for (double l : d.lebar) {
            jumlah += l;
        }
        double[] x = new double[d.kolom.length + 1];
        x[0] = MARGIN;
        for (int i = 0; i < d.kolom.length; i++) {
            x[i + 1] = x[i] + lebarTabel * d.lebar[i] / jumlah;
        }

        y = headerTabel(cur, d, x, y);
        for (String[] b : d.baris) {
            if (y - TINGGI_BARIS < MARGIN + 40) {
                cur = baru(halaman);
                y = headerTabel(cur, d, x, HAL_H - MARGIN);
            }
            baris(cur, d, x, y, b, false);
            y -= TINGGI_BARIS;
        }
        y -= 14;

        if (y - 15.0 * d.ringkasan.size() < MARGIN + 30) {
            cur = baru(halaman);
            y = HAL_H - MARGIN;
        }
        for (String[] r : d.ringkasan) {
            teks(cur, MARGIN, y, 10, true, r[0]);
            teks(cur, MARGIN + 110, y, 10, false, ": " + r[1]);
            y -= 15;
        }

        // footer
        String cetak = "Dicetak: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        for (int i = 0; i < halaman.size(); i++) {
            StringBuilder h = halaman.get(i);
            teks(h, MARGIN, 30, 8, false, cetak);
            String no = "Halaman " + (i + 1) + " dari " + halaman.size();
            teks(h, HAL_W - MARGIN - lebar(no, 8, false), 30, 8, false, no);
        }
        return rakit(halaman);
    }

    // ------------------------------------------------------------------ tabel

    private static double headerTabel(StringBuilder s, Dokumen d, double[] x, double y) {
        s.append("0.85 g ").append(f(x[0])).append(' ').append(f(y - TINGGI_BARIS + 4)).append(' ')
         .append(f(x[x.length - 1] - x[0])).append(' ').append(f(TINGGI_BARIS)).append(" re f 0 g\n");
        baris(s, d, x, y, d.kolom, true);
        return y - TINGGI_BARIS;
    }

    private static void baris(StringBuilder s, Dokumen d, double[] x, double y, String[] sel, boolean header) {
        double atas = y + 4;
        double bawah = y - TINGGI_BARIS + 4;
        garis(s, x[0], atas, x[x.length - 1], atas, 0.5);
        garis(s, x[0], bawah, x[x.length - 1], bawah, 0.5);
        for (int i = 0; i < x.length; i++) {
            garis(s, x[i], atas, x[i], bawah, 0.5);
        }
        for (int i = 0; i < sel.length; i++) {
            double lebarSel = x[i + 1] - x[i] - 8;
            String t = potong(sel[i], 9, header, lebarSel);
            double px = (!header && d.rataKanan[i]) ? x[i + 1] - 4 - lebar(t, 9, false) : x[i] + 4;
            teks(s, px, y - 8 + 4, 9, header, t);
        }
    }

    // ------------------------------------------------------------------ primitif

    private static StringBuilder baru(List<StringBuilder> halaman) {
        StringBuilder sb = new StringBuilder();
        halaman.add(sb);
        return sb;
    }

    private static void teks(StringBuilder s, double x, double y, int ukuran, boolean tebal, String t) {
        s.append("BT /").append(tebal ? "F2" : "F1").append(' ').append(ukuran).append(" Tf ")
         .append(f(x)).append(' ').append(f(y)).append(" Td (").append(escape(t)).append(") Tj ET\n");
    }

    private static double tengah(String t, int ukuran, boolean tebal) {
        return (HAL_W - lebar(t, ukuran, tebal)) / 2;
    }

    private static void garis(StringBuilder s, double x1, double y1, double x2, double y2, double tebal) {
        s.append(f(tebal)).append(" w ").append(f(x1)).append(' ').append(f(y1)).append(" m ")
         .append(f(x2)).append(' ').append(f(y2)).append(" l S\n");
    }

    private static String f(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    /** Perkiraan lebar teks Helvetica (satuan poin). */
    static double lebar(String t, int ukuran, boolean tebal) {
        double total = 0;
        for (char c : t.toCharArray()) {
            double w;
            if (c >= '0' && c <= '9') {
                w = 0.556;
            } else if (c == ' ' || c == '.' || c == ',' || c == ':' || c == ';' || c == '\'' || c == 'i'
                    || c == 'l' || c == 'j' || c == '|' || c == '!') {
                w = 0.278;
            } else if (c == 'm' || c == 'w' || c == 'M' || c == 'W') {
                w = 0.85;
            } else if (Character.isUpperCase(c)) {
                w = 0.68;
            } else if (c == 'f' || c == 't' || c == 'r' || c == '-' || c == '(' || c == ')') {
                w = 0.34;
            } else {
                w = 0.54;
            }
            total += w * (tebal ? 1.05 : 1.0);
        }
        return total * ukuran;
    }

    private static String potong(String t, int ukuran, boolean tebal, double maks) {
        if (lebar(t, ukuran, tebal) <= maks) {
            return t;
        }
        String s = t;
        while (s.length() > 1 && lebar(s + "..", ukuran, tebal) > maks) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "..";
    }

    private static String escape(String t) {
        StringBuilder sb = new StringBuilder();
        for (char c : t.toCharArray()) {
            if (c > 255) {
                c = '?';
            }
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ struktur file PDF

    private static byte[] rakit(List<StringBuilder> halaman) {
        int n = halaman.size();
        List<String> obj = new ArrayList<>();
        obj.add("<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        obj.add("<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>");
        obj.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        obj.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
        for (int i = 0; i < n; i++) {
            obj.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + f(HAL_W) + " " + f(HAL_H) + "] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (6 + 2 * i) + " 0 R >>");
            String isi = halaman.get(i).toString();
            int panjang = isi.getBytes(StandardCharsets.ISO_8859_1).length;
            obj.add("<< /Length " + panjang + " >>\nstream\n" + isi + "endstream");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        long[] pos = new long[obj.size() + 1];
        tulis(out, "%PDF-1.4\n");
        for (int i = 0; i < obj.size(); i++) {
            pos[i + 1] = out.size();
            tulis(out, (i + 1) + " 0 obj\n" + obj.get(i) + "\nendobj\n");
        }
        long xref = out.size();
        StringBuilder x = new StringBuilder("xref\n0 " + (obj.size() + 1) + "\n0000000000 65535 f \n");
        for (int i = 1; i <= obj.size(); i++) {
            x.append(String.format("%010d 00000 n \n", pos[i]));
        }
        x.append("trailer\n<< /Size ").append(obj.size() + 1).append(" /Root 1 0 R >>\nstartxref\n")
         .append(xref).append("\n%%EOF\n");
        tulis(out, x.toString());
        return out.toByteArray();
    }

    private static void tulis(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
        out.write(b, 0, b.length);
    }
}

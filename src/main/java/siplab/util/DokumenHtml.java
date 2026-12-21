package siplab.util;

/** Mengubah Dokumen menjadi HTML sederhana untuk preview/cetak di Swing. */
public final class DokumenHtml {
    private DokumenHtml() {
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String buat(Dokumen d) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:sans-serif;font-size:11pt'>");
        sb.append("<h2 align='center'>").append(esc(d.judul)).append("</h2>");
        sb.append("<table>");
        for (String[] i : d.info) {
            sb.append("<tr><td><b>").append(esc(i[0])).append("</b></td><td>: ")
              .append(esc(i[1])).append("</td></tr>");
        }
        sb.append("</table><br>");
        sb.append("<table border='1' cellpadding='4' cellspacing='0' width='100%'><tr bgcolor='#dddddd'>");
        for (String k : d.kolom) {
            sb.append("<th>").append(esc(k)).append("</th>");
        }
        sb.append("</tr>");
        for (String[] b : d.baris) {
            sb.append("<tr>");
            for (int i = 0; i < b.length; i++) {
                sb.append("<td align='").append(d.rataKanan[i] ? "right" : "left").append("'>")
                  .append(esc(b[i])).append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</table><br><table>");
        for (String[] r : d.ringkasan) {
            sb.append("<tr><td><b>").append(esc(r[0])).append("</b></td><td>: ")
              .append(esc(r[1])).append("</td></tr>");
        }
        sb.append("</table></body></html>");
        return sb.toString();
    }
}

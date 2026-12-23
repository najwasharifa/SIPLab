package id.ac.umk.siplab.report;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** PDF A4 bergambar resolusi tinggi; tidak memerlukan library tambahan. */
public final class EksporPdf {
    private EksporPdf() {}
    private static final int W=1240,H=1754,M=72,CONTENT=W-2*M;
    private static final Color NAVY=new Color(25,50,77), LIGHT=new Color(234,240,246);
    private static final Font BODY=new Font(Font.SANS_SERIF,Font.PLAIN,23), BOLD=BODY.deriveFont(Font.BOLD);
    private static final int[] WIDTHS_L1={150,245,225,125,175,176};
    private static final int[] WIDTHS_L2={145,255,200,160,125,211}; // total = 1096
    private static void setup(Graphics2D g) {
        g.setColor(Color.WHITE);g.fillRect(0,0,W,H);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(BODY);
    }
    private static List<String> wrap(String s,FontMetrics f,int width) {
        List<String> lines=new ArrayList<>();
        String current="";
        for(String word:s.split("\\s+")) {
            if(!current.isEmpty()&&f.stringWidth(current+" "+word)>width){lines.add(current);current="";}
            if(f.stringWidth(word)>width) {
                for(int i=0;i<word.length();i++){
                    String next=current+word.charAt(i);
                    if(f.stringWidth(next)>width&&!current.isEmpty()){lines.add(current);current="";}
                    current+=word.charAt(i);
                }
            } else current=current.isEmpty()?word:current+" "+word;
        }
        if(!current.isEmpty()||lines.isEmpty()) lines.add(current);
        return lines;
    }
    private static int paintLine(Graphics2D g,String text,int x,int y,int width,Font font) {
        g.setFont(font);for(String line:wrap(text,g.getFontMetrics(),width)){g.drawString(line,x,y);y+=31;}return y;
    }
    private static int header(Graphics2D g,DataLaporan data,int page) {
        setup(g);g.setColor(NAVY);g.fillRect(0,0,W,140);
        g.setColor(Color.WHITE);g.setFont(BOLD.deriveFont(36f));g.drawString("SIPLab  |  LAPORAN LABORATORIUM",M,86);
        g.setColor(NAVY);g.setFont(BOLD.deriveFont(32f));g.drawString(data.judul(),M,205);
        g.setColor(Color.DARK_GRAY);int y=260;
        for(String info:data.info()) y=paintLine(g,info,M,y,CONTENT,BODY);
        g.setColor(Color.GRAY);g.setFont(BODY);g.drawString("SIPLab   •   Halaman "+page,M,H-60);
        return y+20;
    }
    private static int[] widths(DataLaporan data) {
        int n=data.kolom().size();
        if(n==6)return data.kolom().contains("Transaksi")?WIDTHS_L2:WIDTHS_L1;
        int[] result=new int[n];Arrays.fill(result,CONTENT/n);result[n-1]+=CONTENT%n;return result;
    }
    private static List<List<String>> cellLines(Graphics2D g,List<String> row,int[] widths,Font font) {
        g.setFont(font); List<List<String>> lines=new ArrayList<>();
        for(int i=0;i<row.size();i++) lines.add(wrap(row.get(i),g.getFontMetrics(),widths[i]-18));
        return lines;
    }
    private static int height(List<List<String>> lines) {
        return 20+30*lines.stream().mapToInt(List::size).max().orElse(1);
    }
    private static void tableRow(Graphics2D g,List<List<String>> lines,int[] widths,int y,int height,boolean heading,boolean alt) {
        g.setColor(heading?NAVY:(alt?LIGHT:Color.WHITE));g.fillRect(M,y,CONTENT,height);
        g.setColor(heading?Color.WHITE:Color.DARK_GRAY);g.setFont(heading?BOLD:BODY);
        int x=M;
        for(int i=0;i<widths.length;i++){
            int baseline=y+30;
            for(String line:lines.get(i)){g.drawString(line,x+9,baseline);baseline+=30;}
            x+=widths[i];
        }
        g.setColor(new Color(201,211,222));g.drawLine(M,y+height,M+CONTENT,y+height);
    }
    public static List<BufferedImage> render(DataLaporan data) {
        if(data.kolom().size()>8)throw new IllegalArgumentException("Terlalu banyak kolom PDF.");
        List<BufferedImage> pages=new ArrayList<>();
        int[] widths=widths(data); int row=0,page=1;
        do {
            BufferedImage img=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=img.createGraphics();
            try {
                int y=header(g,data,page++);
                var title=cellLines(g,data.kolom(),widths,BOLD);
                int th=height(title);tableRow(g,title,widths,y,th,true,false);y+=th;
                int first=row;
                while(row<data.baris().size()) {
                    var lines=cellLines(g,data.baris().get(row),widths,BODY);
                    int rh=height(lines);
                    if(y+rh>H-165) {
                        if(row==first) throw new IllegalArgumentException("Isi baris laporan terlalu panjang untuk PDF.");
                        break;
                    }
                    tableRow(g,lines,widths,y,rh,false,row%2==0);y+=rh;row++;
                }
                if(data.baris().isEmpty()){g.setColor(Color.DARK_GRAY);y=paintLine(g,"Tidak ada transaksi pada periode ini.",M,y+40,CONTENT,BODY);}
                if(row==data.baris().size()){
                    g.setColor(NAVY);paintLine(g,data.ringkasan(),M,y+48,CONTENT,BOLD);
                }
            }finally{g.dispose();}
            pages.add(img);
        }while(row<data.baris().size());
        return pages;
    }
    private static void ascii(OutputStream out,String s)throws IOException {out.write(s.getBytes(StandardCharsets.US_ASCII));}
    private static void object(ByteArrayOutputStream out,List<Integer> offs,int id,String body)throws IOException {
        if(id!=offs.size())throw new IllegalStateException("Urutan objek PDF salah.");
        offs.add(out.size());ascii(out,id+" 0 obj\n"+body+"\nendobj\n");
    }
    private static void stream(ByteArrayOutputStream out,List<Integer> offs,int id,String dict,byte[] bytes)throws IOException {
        if(id!=offs.size())throw new IllegalStateException("Urutan objek PDF salah.");
        offs.add(out.size());ascii(out,id+" 0 obj\n<< "+dict+" /Length "+bytes.length+" >>\nstream\n");
        out.write(bytes);ascii(out,"\nendstream\nendobj\n");
    }
    public static void simpan(DataLaporan data,Path tujuan)throws IOException {
        List<BufferedImage> pages=render(data);
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        List<Integer> offs=new ArrayList<>();offs.add(0);ascii(out,"%PDF-1.4\n");
        object(out,offs,1,"<< /Type /Catalog /Pages 2 0 R >>");
        StringBuilder kids=new StringBuilder();for(int i=0;i<pages.size();i++) kids.append(3+3*i).append(" 0 R ");
        object(out,offs,2,"<< /Type /Pages /Count "+pages.size()+" /Kids ["+kids+"] >>");
        for(int i=0;i<pages.size();i++){
            int page=3+3*i,im=page+1,content=page+2;
            object(out,offs,page,"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /XObject << /Im0 "+im+" 0 R >> >> /Contents "+content+" 0 R >>");
            ByteArrayOutputStream jpeg=new ByteArrayOutputStream();ImageIO.write(pages.get(i),"jpg",jpeg);
            stream(out,offs,im,"/Type /XObject /Subtype /Image /Width "+W+" /Height "+H+" /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode",jpeg.toByteArray());
            stream(out,offs,content,"","q 595 0 0 842 0 0 cm /Im0 Do Q\n".getBytes(StandardCharsets.US_ASCII));
        }
        int xref=out.size();ascii(out,"xref\n0 "+offs.size()+"\n0000000000 65535 f \n");
        for(int j=1;j<offs.size();j++) ascii(out,String.format(Locale.ROOT,"%010d 00000 n \n",offs.get(j)));
        ascii(out,"trailer\n<< /Size "+offs.size()+" /Root 1 0 R >>\nstartxref\n"+xref+"\n%%EOF\n");
        Files.write(tujuan,out.toByteArray());
    }
}

package id.ac.umk.siplab.report;

import java.util.*;

/** Snapshot data yang sama dipakai oleh preview dan PDF. */
public record DataLaporan(String judul,List<String> info,List<String> kolom,
                          List<List<String>> baris,String ringkasan) {
    public DataLaporan {
        info=List.copyOf(info); kolom=List.copyOf(kolom);
        if(kolom.isEmpty()) throw new IllegalArgumentException("Kolom laporan kosong.");
        List<List<String>> salin=new ArrayList<>();
        for(List<String> b:baris) {
            if(b.size()!=kolom.size()) throw new IllegalArgumentException("Jumlah kolom tidak cocok.");
            salin.add(List.copyOf(b));
        }
        baris=List.copyOf(salin);
    }
}

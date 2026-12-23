package id.ac.umk.siplab.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Parser tanggal bersama untuk form transaksi dan parameter laporan. */
public final class TanggalInput {
    private TanggalInput() {}
    public static LocalDate baca(String teks) {
        try {
            LocalDate d=LocalDate.parse(teks.trim());
            if(d.getYear()<1000||d.getYear()>9999)
                throw new IllegalArgumentException("Tahun tanggal harus 1000–9999.");
            return d;
        } catch(DateTimeParseException|NullPointerException e){
            throw new IllegalArgumentException("Tanggal harus valid dengan format YYYY-MM-DD.");
        }
    }
}

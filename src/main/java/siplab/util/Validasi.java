package siplab.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Helper validasi input form (menghasilkan IllegalArgumentException berpesan ramah). */
public final class Validasi {
    private Validasi() {
    }

    public static String wajibIsi(String nilai, String label) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    public static int angka(String nilai, String label) {
        String s = wajibIsi(nilai, label);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka bulat.");
        }
    }

    public static LocalDate tanggal(String nilai, String label) {
        String s = wajibIsi(nilai, label);
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " harus berformat yyyy-MM-dd (contoh 2026-12-18).");
        }
    }
}

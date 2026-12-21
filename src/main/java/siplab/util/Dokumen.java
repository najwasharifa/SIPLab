package siplab.util;

import java.util.ArrayList;
import java.util.List;

/** Model laporan netral (judul, info, tabel, ringkasan) yang dipakai preview HTML dan ekspor PDF. */
public class Dokumen {
    public final String judul;
    public final List<String[]> info = new ArrayList<>();
    public final String[] kolom;
    public final double[] lebar;      // proporsi lebar kolom (jumlah bebas, dinormalisasi)
    public final boolean[] rataKanan;
    public final List<String[]> baris = new ArrayList<>();
    public final List<String[]> ringkasan = new ArrayList<>();

    public Dokumen(String judul, String[] kolom, double[] lebar, boolean[] rataKanan) {
        this.judul = judul;
        this.kolom = kolom;
        this.lebar = lebar;
        this.rataKanan = rataKanan;
    }

    public Dokumen tambahInfo(String label, String nilai) {
        info.add(new String[] {label, nilai});
        return this;
    }

    public Dokumen tambahBaris(String... sel) {
        baris.add(sel);
        return this;
    }

    public Dokumen tambahRingkasan(String label, String nilai) {
        ringkasan.add(new String[] {label, nilai});
        return this;
    }
}

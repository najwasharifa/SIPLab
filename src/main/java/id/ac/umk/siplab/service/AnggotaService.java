package id.ac.umk.siplab.service;

import id.ac.umk.siplab.dao.AnggotaDao;
import id.ac.umk.siplab.model.*;
import java.sql.SQLException;
import java.util.List;

public class AnggotaService {
    private final AnggotaDao dao = new AnggotaDao();

    public Anggota buat(String id, String nama, String hp, String jenis, String nomor, String jurusan) {
        panjang(id, 20, "ID"); panjang(nama, 100, "Nama"); panjang(hp, 20, "Nomor HP");
        panjang(nomor, 30, "NIM/NIDN"); panjang(jurusan, 100, "Prodi/Unit");
        return switch (jenis) {
            case "MAHASISWA" -> new Mahasiswa(id, nama, hp, nomor, jurusan);
            case "DOSEN" -> new Dosen(id, nama, hp, nomor, jurusan);
            default -> throw new IllegalArgumentException("Jenis anggota tidak valid.");
        };
    }
    private void panjang(String v, int max, String label) {
        if (v == null || v.isBlank()) throw new IllegalArgumentException(label + " wajib diisi.");
        if (v.trim().length() > max) throw new IllegalArgumentException(label + " maksimal " + max + " karakter.");
    }
    public void simpan(Anggota a) throws SQLException { dao.simpan(a); }
    public void ubah(Anggota a) throws SQLException { dao.ubah(a); }
    public void hapus(String id) throws SQLException { dao.hapus(id); }
    public List<Anggota> cari(String kata) throws SQLException { return dao.cari(kata); }
}

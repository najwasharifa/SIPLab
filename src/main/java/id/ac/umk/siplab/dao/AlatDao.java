package id.ac.umk.siplab.dao;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.util.Koneksi;
import id.ac.umk.siplab.util.TransaksiJdbc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD master alat. Kolom jenis menentukan subclass yang dibentuk. */
public class AlatDao implements Dao<Alat> {
    @Override
    public void simpan(Alat a) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            try (PreparedStatement cek = c.prepareStatement("SELECT kode FROM alat WHERE kode=?")) {
                cek.setString(1, a.getKode());
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new IllegalArgumentException("Kode alat sudah digunakan.");
                }
            }
            // PRIMARY KEY tetap melindungi dari duplikat jika dua penyimpanan bersamaan.
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO alat (kode,nama,jenis,stok) VALUES (?,?,?,?)")) {
                ps.setString(1, a.getKode());
                ps.setString(2, a.getNama());
                ps.setString(3, jenis(a));
                ps.setInt(4, a.getStok());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void ubah(Alat a) throws SQLException {
        TransaksiJdbc.jalankan(Koneksi.buka(), c -> {
            Alat lama = new PeminjamanDao().kunciAlat(c, a.getKode());
            if (!jenis(lama).equals(jenis(a))) {
                try (PreparedStatement ps = c.prepareStatement("SELECT kode_alat FROM detail_peminjaman WHERE kode_alat=? LIMIT 1")) {
                    ps.setString(1, a.getKode());
                    try (ResultSet r = ps.executeQuery()) {
                        if (r.next()) throw new IllegalArgumentException("Jenis alat tidak dapat diubah setelah digunakan dalam transaksi.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE alat SET nama=?,jenis=?,stok=? WHERE kode=?")) {
                ps.setString(1,a.getNama()); ps.setString(2,jenis(a)); ps.setInt(3,a.getStok());
                ps.setString(4,a.getKode()); ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void hapus(String kode) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM alat WHERE kode=?")) {
            ps.setString(1, kode);
            if (ps.executeUpdate() == 0) throw new SQLException("Alat tidak ditemukan.");
        }
    }

    @Override
    public List<Alat> cariSemua() throws SQLException { return cari(""); }

    public List<Alat> cari(String kata) throws SQLException {
        List<Alat> data = new ArrayList<>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT kode,nama,jenis,stok FROM alat WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode")) {
            String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kode = rs.getString("kode"), nama = rs.getString("nama");
                    int stok = rs.getInt("stok");
                    data.add(switch (rs.getString("jenis")) {
                        case "ELEKTRONIK" -> new AlatElektronik(kode, nama, stok);
                        case "NON_ELEKTRONIK" -> new AlatNonElektronik(kode, nama, stok);
                        default -> throw new SQLException("Jenis alat tidak dikenali.");
                    });
                }
            }
        }
        return data;
    }

    private String jenis(Alat a) {
        if (a instanceof AlatElektronik) return "ELEKTRONIK";
        if (a instanceof AlatNonElektronik) return "NON_ELEKTRONIK";
        throw new IllegalArgumentException("Jenis alat tidak didukung.");
    }
}

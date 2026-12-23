package id.ac.umk.siplab.dao;

import id.ac.umk.siplab.model.*;
import id.ac.umk.siplab.util.Koneksi;
import id.ac.umk.siplab.util.TransaksiJdbc;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDao implements Dao<Anggota> {
    private static final String KOLOM = "id,nama,no_hp,jenis,nim,prodi,nidn,unit";

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (" + KOLOM + ") VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.buka()) {
            try (PreparedStatement cek = c.prepareStatement("SELECT id FROM anggota WHERE id=?")) {
                cek.setString(1, a.getId());
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) throw new IllegalArgumentException("ID anggota sudah digunakan.");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, a.getId());
                isiData(ps, 2, a);
                ps.executeUpdate();
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        TransaksiJdbc.jalankan(Koneksi.buka(), c -> {
            Anggota lama = new PeminjamanDao().kunciAnggota(c, a.getId());
            if (lama.getClass() != a.getClass()) {
                try (PreparedStatement ps = c.prepareStatement("SELECT no FROM peminjaman WHERE anggota_id=? LIMIT 1")) {
                    ps.setString(1,a.getId());
                    try (ResultSet r=ps.executeQuery()) {
                        if(r.next()) throw new IllegalArgumentException("Jenis anggota tidak dapat diubah setelah memiliki transaksi.");
                    }
                }
            }
            try (PreparedStatement ps=c.prepareStatement("UPDATE anggota SET nama=?,no_hp=?,jenis=?,nim=?,prodi=?,nidn=?,unit=? WHERE id=?")) {
                isiData(ps,1,a);ps.setString(8,a.getId());ps.executeUpdate();
            }
            return null;
        });
    }

    @Override
    public void hapus(String id) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id=?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Anggota tidak ditemukan.");
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    public List<Anggota> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE id LIKE ? OR nama LIKE ? ORDER BY id";
        List<Anggota> data = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + (kata == null ? "" : kata.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) data.add(baca(rs));
            }
        }
        return data;
    }

    private void isiData(PreparedStatement ps, int mulai, Anggota a) throws SQLException {
        ps.setString(mulai, a.getNama());
        ps.setString(mulai + 1, a.getNoHp());
        if (a instanceof Mahasiswa m) {
            ps.setString(mulai + 2, "MAHASISWA");
            ps.setString(mulai + 3, m.getNim());
            ps.setString(mulai + 4, m.getProdi());
            ps.setNull(mulai + 5, Types.VARCHAR);
            ps.setNull(mulai + 6, Types.VARCHAR);
        } else if (a instanceof Dosen dosen) {
            ps.setString(mulai + 2, "DOSEN");
            ps.setNull(mulai + 3, Types.VARCHAR);
            ps.setNull(mulai + 4, Types.VARCHAR);
            ps.setString(mulai + 5, dosen.getNidn());
            ps.setString(mulai + 6, dosen.getUnit());
        } else throw new IllegalArgumentException("Jenis anggota tidak didukung.");
    }

    private Anggota baca(ResultSet rs) throws SQLException {
        String id = rs.getString("id"), nama = rs.getString("nama"), hp = rs.getString("no_hp");
        return switch (rs.getString("jenis")) {
            case "MAHASISWA" -> new Mahasiswa(id, nama, hp, rs.getString("nim"), rs.getString("prodi"));
            case "DOSEN" -> new Dosen(id, nama, hp, rs.getString("nidn"), rs.getString("unit"));
            default -> throw new SQLException("Jenis anggota tidak dikenali.");
        };
    }
}

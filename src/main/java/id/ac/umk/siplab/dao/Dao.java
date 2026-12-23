package id.ac.umk.siplab.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD; DAO Alat akan memakai interface yang sama pada Day 3. */
public interface Dao<T> {
    void simpan(T data) throws SQLException;
    void ubah(T data) throws SQLException;
    void hapus(String id) throws SQLException;
    List<T> cariSemua() throws SQLException;
}

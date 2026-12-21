package siplab.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD generik yang dipakai ulang oleh AnggotaDao dan AlatDao (F5). */
public interface Dao<T> {
    void simpan(T obj) throws SQLException;

    void ubah(T obj) throws SQLException;

    void hapus(T obj) throws SQLException;

    List<T> cariSemua() throws SQLException;
}

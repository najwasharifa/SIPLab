package id.ac.umk.siplab.service;

import id.ac.umk.siplab.dao.PetugasDao;
import id.ac.umk.siplab.model.Petugas;
import java.sql.SQLException;

public class LoginService {
    private final PetugasDao dao = new PetugasDao();
    public Petugas login(String username, char[] password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.length == 0)
            throw new IllegalArgumentException("Username dan password wajib diisi.");
        return dao.login(username.trim(), password);
    }
}

package id.ac.umk.siplab.model;


public class Petugas {
    private int id;
    private String username;
    private String password;
    private String nama;

    public Petugas() {}
    public Petugas(int id, String username, String password, String nama) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setNama(nama);
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNama() { return nama; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID petugas tidak valid.");
        this.id = id;
    }
    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username wajib diisi.");
        this.username = username.trim();
    }
    public void setPassword(String password) {
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password wajib diisi.");
        this.password = password;
    }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama petugas wajib diisi.");
        this.nama = nama.trim();
    }
}

package id.ac.telkom.kostku.model;

public abstract class User {
    private String idUser;
    private String nama;
    private String email;
    private String password;
    private String noHp;
    private String roleUser;
    private String fotoUser;

    protected User(String idUser, String nama, String email, String password, String noHp, String roleUser, String fotoUser) {
        this.idUser = idUser;
        setNama(nama);
        setEmail(email);
        setPassword(password);
        this.noHp = noHp;
        setRoleUser(roleUser);
        this.fotoUser = fotoUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException(
                "Format email tidak valid"
            );
        }
        this.email = email;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Password tidak boleh kosong"
            );
        }
        this.password = password;
    }

    protected void setRoleUser(String roleUser) {
        if (!"PEMILIK".equals(roleUser) && !"PENYEWA".equals(roleUser)) {
            throw new IllegalArgumentException(
                "Role harus PEMILIK atau PENYEWA"
            );
        }
        this.roleUser = roleUser;
    }

    public void setFotoUser(String fotoUser) {
        this.fotoUser = fotoUser;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public abstract void tampilkanDashboard();

    public String getIdUser() {
        return idUser;
    }

    public String getPassword() {
        return password;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getRoleUser() {
        return roleUser;
    }

    public String getFotoUser() {
        return fotoUser;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public void updateProfile(String nama, String email, String noHp, String fotoUser) {
        setNama(nama);
        setEmail(email);
        setNoHp(noHp);
        setFotoUser(fotoUser);
    }
}
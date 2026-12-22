package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.util.PasswordUtil;

public abstract class User {
    public static final String ROLE_PEMILIK = "PEMILIK";
    public static final String ROLE_PENYEWA = "PENYEWA";

    private String idUser;
    private String nama;
    private String email;
    private String password;
    private String noHp;
    private String roleUser;
    private String fotoUser;

    protected User(String idUser, String nama, String email, String password,
            String noHp, String roleUser, String fotoUser) {
        this.idUser = idUser;
        setNama(nama);
        setEmail(email);
        setPassword(password);
        setNoHp(noHp);
        setRoleUser(roleUser);
        setFotoUser(fotoUser);
    }

    // status sesi, bukan kolom database
    private boolean sedangLogin;

    public abstract void tampilkanDashboard();

    public boolean login(String email, String passwordAsli) {
        sedangLogin = email != null && this.email.equalsIgnoreCase(email.trim())
                && PasswordUtil.cocok(passwordAsli, password);
        return sedangLogin;
    }

    public void logout() {
        sedangLogin = false;
    }

    public boolean isSedangLogin() {
        return sedangLogin;
    }

    public void ubahProfil(String nama, String email, String noHp, String fotoUser) {
        setEmail(email); // divalidasi dulu agar data tidak berubah sebagian
        setNama(nama);
        setNoHp(noHp);
        setFotoUser(fotoUser);
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email tidak boleh kosong");
        }
        String bersih = email.trim().toLowerCase();
        int posisiAt = bersih.indexOf('@');
        int posisiTitik = bersih.lastIndexOf('.');
        if (bersih.contains(" ") || posisiAt <= 0 || posisiTitik <= posisiAt + 1
                || posisiTitik == bersih.length() - 1) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@email.com)");
        }
        this.email = bersih;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        this.password = password;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.trim().isEmpty()) {
            this.noHp = null;
        } else {
            this.noHp = noHp.trim();
        }
    }

    public String getRoleUser() {
        return roleUser;
    }

    protected void setRoleUser(String roleUser) {
        if (!ROLE_PEMILIK.equals(roleUser) && !ROLE_PENYEWA.equals(roleUser)) {
            throw new IllegalArgumentException("Role harus PEMILIK atau PENYEWA");
        }
        this.roleUser = roleUser;
    }

    public String getFotoUser() {
        return fotoUser;
    }

    public void setFotoUser(String fotoUser) {
        if (fotoUser == null || fotoUser.trim().isEmpty()) {
            this.fotoUser = null;
        } else {
            this.fotoUser = fotoUser.trim();
        }
    }
}

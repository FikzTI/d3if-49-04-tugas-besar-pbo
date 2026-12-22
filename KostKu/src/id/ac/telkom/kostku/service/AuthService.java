package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.AuthDAO;
import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.model.PemilikKost;
import id.ac.telkom.kostku.model.Penyewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;

public class AuthService {
    private final AuthDAO authDAO;
    private final SewaDAO sewaDAO;

    public AuthService(AuthDAO authDAO, SewaDAO sewaDAO) {
        if (authDAO == null || sewaDAO == null) {
            throw new IllegalArgumentException("DAO autentikasi tidak boleh null");
        }
        this.authDAO = authDAO;
        this.sewaDAO = sewaDAO;
    }

    public static void wajibPemilik(User aktor) {
        if (aktor == null || !User.ROLE_PEMILIK.equals(aktor.getRoleUser())) {
            throw new SecurityException("Akses ditolak: fitur ini hanya untuk Pemilik Kost.");
        }
    }

    public static void wajibPenyewa(User aktor) {
        if (aktor == null || !User.ROLE_PENYEWA.equals(aktor.getRoleUser())) {
            throw new SecurityException("Akses ditolak: fitur ini hanya untuk Penyewa.");
        }
    }

    public User registrasi(String nama, String email, String passwordAsli,
            String noHp, String roleUser, String fotoUser) throws SQLException {
        if (passwordAsli == null || passwordAsli.trim().length() < 4) {
            throw new IllegalArgumentException("Password minimal 4 karakter");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email tidak boleh kosong");
        }

        String emailBersih = email.trim().toLowerCase();
        if (authDAO.cekEmailSudahAda(emailBersih)) {
            throw new IllegalArgumentException("Email sudah digunakan oleh akun lain");
        }

        String hash = PasswordUtil.hashPassword(passwordAsli);
        User userBaru;
        if (User.ROLE_PEMILIK.equals(roleUser)) {
            userBaru = new PemilikKost(null, nama, emailBersih, hash, noHp, fotoUser);
        } else if (User.ROLE_PENYEWA.equals(roleUser)) {
            userBaru = new Penyewa(null, nama, emailBersih, hash, noHp, fotoUser);
        } else {
            throw new IllegalArgumentException("Role harus PEMILIK atau PENYEWA");
        }

        if (!authDAO.tambahUser(userBaru)) {
            throw new SQLException("Gagal menyimpan data registrasi pengguna");
        }
        return userBaru;
    }

    public User login(String email, String passwordAsli) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email tidak boleh kosong");
        }
        if (passwordAsli == null || passwordAsli.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }

        User user = authDAO.cariByEmail(email.trim().toLowerCase());
        if (user == null) {
            return null;
        }
        if (!user.login(email, passwordAsli)) {
            return null;
        }
        return user;
    }

    public User cariById(String idUser) throws SQLException {
        return authDAO.cariById(idUser);
    }

    public void updateProfil(User aktor, String nama, String email, String noHp, String fotoUser)
            throws SQLException {
        if (aktor == null) {
            throw new IllegalArgumentException("Pengguna belum login");
        }
        String emailBersih = email == null ? "" : email.trim().toLowerCase();
        if (authDAO.cekEmailDipakaiUserLain(emailBersih, aktor.getIdUser())) {
            throw new IllegalArgumentException("Email sudah digunakan oleh pengguna lain");
        }

        aktor.ubahProfil(nama, emailBersih, noHp, fotoUser);
        if (!authDAO.ubahProfil(aktor)) {
            throw new SQLException("Gagal memperbarui profil");
        }
    }

    public void gantiPassword(User aktor, String passwordLama, String passwordBaru)
            throws SQLException {
        if (aktor == null) {
            throw new IllegalArgumentException("Pengguna belum login");
        }
        if (!PasswordUtil.cocok(passwordLama, aktor.getPassword())) {
            throw new IllegalArgumentException("Password lama tidak sesuai");
        }
        if (passwordBaru == null || passwordBaru.trim().length() < 4) {
            throw new IllegalArgumentException("Password baru minimal 4 karakter");
        }
        String hashBaru = PasswordUtil.hashPassword(passwordBaru);
        if (!authDAO.ubahPassword(aktor.getIdUser(), hashBaru)) {
            throw new SQLException("Gagal memperbarui password");
        }
        aktor.setPassword(hashBaru);
    }

    public List<Penyewa> cariSemuaPenyewa(User pemilik) throws SQLException {
        wajibPemilik(pemilik);
        return authDAO.cariSemuaPenyewa();
    }

    public Penyewa cariPenyewaById(User pemilik, String idPenyewa) throws SQLException {
        wajibPemilik(pemilik);
        User user = authDAO.cariById(idPenyewa);
        if (user instanceof Penyewa) {
            return (Penyewa) user;
        }
        return null;
    }

    public void ubahDataPenyewa(User pemilik, Penyewa penyewa, String nama,
            String email, String noHp, String fotoUser) throws SQLException {
        wajibPemilik(pemilik);
        if (penyewa == null) {
            throw new IllegalArgumentException("Data penyewa tidak ditemukan");
        }
        String emailBersih = email == null ? "" : email.trim().toLowerCase();
        if (authDAO.cekEmailDipakaiUserLain(emailBersih, penyewa.getIdUser())) {
            throw new IllegalArgumentException("Email sudah digunakan oleh pengguna lain");
        }
        penyewa.ubahProfil(nama, emailBersih, noHp, fotoUser);
        if (!authDAO.ubahProfil(penyewa)) {
            throw new SQLException("Gagal mengubah data penyewa");
        }
    }

    public void hapusPenyewa(User pemilik, String idPenyewa) throws SQLException {
        wajibPemilik(pemilik);
        User target = authDAO.cariById(idPenyewa);
        if (!(target instanceof Penyewa)) {
            throw new IllegalArgumentException("Data penyewa tidak ditemukan");
        }
        if (sewaDAO.penyewaPunyaRiwayatSewa(idPenyewa)) {
            throw new IllegalStateException("Penyewa tidak dapat dihapus karena sudah memiliki riwayat sewa");
        }
        if (!authDAO.hapusPenyewa(idPenyewa)) {
            throw new SQLException("Gagal menghapus data penyewa");
        }
    }
}

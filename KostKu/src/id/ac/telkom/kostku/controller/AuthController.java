package id.ac.telkom.kostku.controller;

import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.service.AuthService;
import java.sql.SQLException;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public User login(String email, String password) throws SQLException {
        return authService.login(email, password);
    }

    public User registrasi(String nama, String email, String password,
            String noHp, String roleUser, String fotoUser) throws SQLException {
        return authService.registrasi(nama, email, password, noHp, roleUser, fotoUser);
    }

    public void updateProfil(User user, String nama, String email,
            String noHp, String fotoUser) throws SQLException {
        authService.updateProfil(user, nama, email, noHp, fotoUser);
    }

    public void gantiPassword(User user, String passwordLama, String passwordBaru)
            throws SQLException {
        authService.gantiPassword(user, passwordLama, passwordBaru);
    }
}

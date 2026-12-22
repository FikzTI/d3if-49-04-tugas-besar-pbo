package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AuthController;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.InputUtil;

public class LoginCLI {
    private final AuthController authController;
    private final InputUtil input;

    public LoginCLI(AuthController authController, InputUtil input) {
        this.authController = authController;
        this.input = input;
    }

    public User tampilkan() {
        ConsoleUI.cetakJudul("LOGIN PENGGUNA KOSTKU");
        String email = input.bacaTeksWajib("Email    : ");
        String password = input.bacaTeksWajib("Password : ");

        try {
            User user = authController.login(email, password);
            if (user == null) {
                ConsoleUI.tampilkanError("Email atau password salah. Silakan coba lagi.");
                input.tekanEnter();
                return null;
            }
            ConsoleUI.tampilkanSukses("Login berhasil. Selamat datang, " + user.getNama() + "!");
            return user;
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Gagal melakukan login: " + e.getMessage());
            input.tekanEnter();
            return null;
        }
    }
}

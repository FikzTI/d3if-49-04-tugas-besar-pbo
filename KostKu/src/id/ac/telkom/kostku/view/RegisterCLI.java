package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AuthController;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.InputUtil;

public class RegisterCLI {
    private final AuthController authController;
    private final InputUtil input;

    public RegisterCLI(AuthController authController, InputUtil input) {
        this.authController = authController;
        this.input = input;
    }

    public void tampilkan() {
        ConsoleUI.cetakJudul("REGISTRASI AKUN BARU");
        String nama = input.bacaTeksWajib("Nama Lengkap       : ");
        String email = input.bacaTeksWajib("Email              : ");
        String password = input.bacaTeksWajib("Password (min 4)   : ");
        String noHp = input.bacaTeksOpsional("No. HP (opsional)  : ");

        System.out.println("Pilih Role Akun:");
        System.out.println("  1. PENYEWA");
        System.out.println("  2. PEMILIK KOST");
        int pilihRole = input.bacaPilihan("Pilihan role [1-2] : ", 1, 2);
        String role = (pilihRole == 2) ? User.ROLE_PEMILIK : User.ROLE_PENYEWA;

        String foto = input.bacaTeksOpsional("Path Foto Profil (opsional, Enter untuk lewati): ");

        try {
            User baru = authController.registrasi(nama, email, password, noHp, role, foto);
            ConsoleUI.tampilkanSukses("Registrasi berhasil! ID Akun Anda: " + baru.getIdUser()
                    + " (" + baru.getRoleUser() + "). Silakan login.");
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Registrasi gagal: " + e.getMessage());
        }
        input.tekanEnter();
    }
}

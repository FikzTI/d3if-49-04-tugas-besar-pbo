package id.ac.telkom.kostku.controller;

import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import id.ac.telkom.kostku.view.DashboardPemilikCLI;
import id.ac.telkom.kostku.view.DashboardPenyewaCLI;

public class AppController {
    private final AppContext context;
    private final InputUtil input;
    private final AuthController authController;

    public AppController(AppContext context, InputUtil input) {
        this.context = context;
        this.input = input;
        this.authController = new AuthController(context.getAuthService());
    }

    public AuthController getAuthController() {
        return authController;
    }

    public void bukaDashboardSesuaiRole(User user) {
        if (User.ROLE_PEMILIK.equals(user.getRoleUser())) {
            new DashboardPemilikCLI(context, this, input, user).tampilkan();
        } else {
            new DashboardPenyewaCLI(context, this, input, user).tampilkan();
        }
    }

    public void menuProfilSaya(User user) {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("PROFIL AKUN SAYA");
            System.out.println("+--------------------------------------------------------------+");
            System.out.printf("| %-14s : %-43s |%n", "ID User", user.getIdUser());
            System.out.printf("| %-14s : %-43s |%n", "Nama", FormatUtil.potong(user.getNama(), 43));
            System.out.printf("| %-14s : %-43s |%n", "Email", FormatUtil.potong(user.getEmail(), 43));
            System.out.printf("| %-14s : %-43s |%n", "No. HP", user.getNoHp() == null ? "-" : user.getNoHp());
            System.out.printf("| %-14s : %-43s |%n", "Role", user.getRoleUser());
            System.out.printf("| %-14s : %-43s |%n", "Foto Profil", FormatUtil.potong(user.getFotoUser(), 43));
            System.out.println("+--------------------------------------------------------------+");
            System.out.println("1. Ubah Data Profil");
            System.out.println("2. Ganti Password");
            System.out.println("0. Kembali");

            int pilih = input.bacaPilihan("Pilih menu [0-2]: ", 0, 2);
            if (pilih == 1) {
                try {
                    ConsoleUI.cetakSubJudul("Ubah Data Profil (kosongkan untuk tetap pakai data lama)");
                    String nama = input.bacaTeksDenganDefault("Nama lengkap", user.getNama());
                    String email = input.bacaTeksDenganDefault("Email", user.getEmail());
                    String noHp = input.bacaTeksDenganDefault("No. HP", user.getNoHp());
                    String foto = input.bacaTeksDenganDefault("Path Foto Profil", user.getFotoUser());

                    authController.updateProfil(user, nama, email, noHp, foto);
                    ConsoleUI.tampilkanSukses("Profil berhasil diperbarui.");
                } catch (Exception e) {
                    ConsoleUI.tampilkanError(e.getMessage());
                }
                input.tekanEnter();
            } else if (pilih == 2) {
                try {
                    ConsoleUI.cetakSubJudul("Ganti Password");
                    String lama = input.bacaTeksWajib("Password lama: ");
                    String baru = input.bacaTeksWajib("Password baru (min 4 karakter): ");
                    authController.gantiPassword(user, lama, baru);
                    ConsoleUI.tampilkanSukses("Password berhasil diubah.");
                } catch (Exception e) {
                    ConsoleUI.tampilkanError(e.getMessage());
                }
                input.tekanEnter();
            } else {
                kembali = true;
            }
        }
    }
}

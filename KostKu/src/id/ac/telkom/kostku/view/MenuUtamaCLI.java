package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.controller.AppController;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.InputUtil;

public class MenuUtamaCLI {
    private final AppContext context;
    private final AppController appController;
    private final InputUtil input;

    public MenuUtamaCLI(AppContext context, InputUtil input) {
        this.context = context;
        this.input = input;
        this.appController = new AppController(context, input);
    }

    public void mulai() {
        boolean keluar = false;
        while (!keluar) {
            ConsoleUI.cetakJudul("KOSTKU - SISTEM MANAJEMEN KOST (CLI)");
            System.out.println("Selamat datang di aplikasi KostKu.");
            System.out.println("Silakan pilih menu di bawah ini:");
            System.out.println();
            System.out.println("  1. Login ke Akun");
            System.out.println("  2. Registrasi Akun Baru");
            System.out.println("  0. Keluar Aplikasi");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilihan = input.bacaPilihan("Pilih menu [0-2]: ", 0, 2);
            if (pilihan == 1) {
                User user = new LoginCLI(appController.getAuthController(), input).tampilkan();
                if (user != null) {
                    appController.bukaDashboardSesuaiRole(user);
                }
            } else if (pilihan == 2) {
                new RegisterCLI(appController.getAuthController(), input).tampilkan();
            } else {
                keluar = true;
                System.out.println();
                ConsoleUI.tampilkanInfo("Terima kasih telah menggunakan aplikasi KostKu.");
            }
        }
    }
}

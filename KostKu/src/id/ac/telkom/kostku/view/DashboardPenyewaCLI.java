package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.controller.AppController;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.InputUtil;
import java.util.List;

public class DashboardPenyewaCLI {
    private final AppContext context;
    private final AppController appController;
    private final InputUtil input;
    private final User penyewa;

    public DashboardPenyewaCLI(AppContext context, AppController appController,
            InputUtil input, User penyewa) {
        this.context = context;
        this.appController = appController;
        this.input = input;
        this.penyewa = penyewa;
    }

    public void tampilkan() {
        boolean logout = false;
        while (!logout) {
            System.out.println();
            penyewa.tampilkanDashboard();
            tampilkanRingkasan();

            System.out.println("Menu Penyewa:");
            System.out.println("  1. Lihat Daftar Kamar & Fasilitas");
            System.out.println("  2. Ajukan Sewa Kamar Baru");
            System.out.println("  3. Riwayat Sewa Saya");
            System.out.println("  4. Jadwal & Unggah Bukti Pembayaran");
            System.out.println("  5. Profil Akun Saya");
            System.out.println("  0. Logout");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-5]: ", 0, 5);
            if (pilih == 1) {
                new KamarCLI(context, input, penyewa).menuPenyewa();
            } else if (pilih == 2) {
                new SewaCLI(context, input, penyewa).menuAjukanSewa();
            } else if (pilih == 3) {
                new SewaCLI(context, input, penyewa).menuRiwayatPenyewa();
            } else if (pilih == 4) {
                new PembayaranCLI(context, input, penyewa).menuPenyewa();
            } else if (pilih == 5) {
                appController.menuProfilSaya(penyewa);
            } else {
                logout = true;
                penyewa.logout();
                ConsoleUI.tampilkanInfo("Anda telah logout dari akun Penyewa.");
            }
        }
    }

    private void tampilkanRingkasan() {
        try {
            List<Sewa> daftarSewa = context.getSewaService().cariSewaByIdPenyewa(penyewa.getIdUser());
            List<Pembayaran> daftarBayar = context.getPembayaranService()
                    .cariByIdPenyewa(penyewa.getIdUser());

            int belumBayar = 0;
            int pending = 0;
            int ditolak = 0;
            for (int i = 0; i < daftarBayar.size(); i++) {
                String st = daftarBayar.get(i).getStatusVerifikasi();
                if (Pembayaran.BELUM_DIBAYAR.equals(st)) {
                    belumBayar++;
                } else if (Pembayaran.PENDING.equals(st)) {
                    pending++;
                } else if (Pembayaran.DITOLAK.equals(st)) {
                    ditolak++;
                }
            }

            System.out.println("+--------------------------------------------------------------+");
            System.out.printf("| Transaksi Sewa: %2d | Belum Bayar: %2d | Pending: %2d | Ditolak: %1d |%n",
                    daftarSewa.size(), belumBayar, pending, ditolak);
            System.out.println("+--------------------------------------------------------------+");
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Tidak dapat memuat ringkasan penyewa: " + e.getMessage());
        }
    }
}

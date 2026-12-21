package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.controller.AppController;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import java.math.BigDecimal;
import java.util.List;

public class DashboardPemilikCLI {
    private final AppContext context;
    private final AppController appController;
    private final InputUtil input;
    private final User pemilik;

    public DashboardPemilikCLI(AppContext context, AppController appController,
            InputUtil input, User pemilik) {
        this.context = context;
        this.appController = appController;
        this.input = input;
        this.pemilik = pemilik;
    }

    public void tampilkan() {
        boolean logout = false;
        while (!logout) {
            System.out.println();
            pemilik.tampilkanDashboard();
            tampilkanRingkasan();

            System.out.println("Menu Pemilik Kost:");
            System.out.println("  1. Manajemen Kamar & Fasilitas Kamar");
            System.out.println("  2. Manajemen Master Fasilitas");
            System.out.println("  3. Manajemen Data Penyewa");
            System.out.println("  4. Manajemen Transaksi Sewa");
            System.out.println("  5. Verifikasi & Riwayat Pembayaran");
            System.out.println("  6. Laporan Keuangan (Pemasukan Valid)");
            System.out.println("  7. Profil Akun Saya");
            System.out.println("  0. Logout");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-7]: ", 0, 7);
            if (pilih == 1) {
                new KamarCLI(context, input, pemilik).menuPemilik();
            } else if (pilih == 2) {
                new FasilitasCLI(context, input, pemilik).menuPemilik();
            } else if (pilih == 3) {
                new PenyewaCLI(context, input, pemilik).menuPemilik();
            } else if (pilih == 4) {
                new SewaCLI(context, input, pemilik).menuPemilik();
            } else if (pilih == 5) {
                new PembayaranCLI(context, input, pemilik).menuPemilik();
            } else if (pilih == 6) {
                new LaporanCLI(context, input, pemilik).tampilkan();
            } else if (pilih == 7) {
                appController.menuProfilSaya(pemilik);
            } else {
                logout = true;
                pemilik.logout();
                ConsoleUI.tampilkanInfo("Anda telah logout dari akun Pemilik Kost.");
            }
        }
    }

    private void tampilkanRingkasan() {
        try {
            List<Kamar> semuaKamar = context.getKamarService().cariSemuaKamar(false);
            int totalKamar = semuaKamar.size();
            int terisi = 0;
            int kosong = 0;
            for (int i = 0; i < semuaKamar.size(); i++) {
                if (Kamar.STATUS_TERISI.equals(semuaKamar.get(i).getStatusKamar())) {
                    terisi++;
                } else {
                    kosong++;
                }
            }
            int jumlahPending = context.getPembayaranService()
                    .cariMenungguVerifikasi(pemilik).size();
            BigDecimal totalPemasukan = context.getLaporanService()
                    .hitungTotalPemasukanValid(pemilik);

            System.out.println("+--------------------------------------------------------------+");
            System.out.printf("| Kamar: %2d Total (%2d Terisi, %2d Kosong) | Pending Verif: %-3d  |%n",
                    totalKamar, terisi, kosong, jumlahPending);
            System.out.printf("| Total Pemasukan VALID : %-36s |%n",
                    FormatUtil.rupiah(totalPemasukan));
            System.out.println("+--------------------------------------------------------------+");
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Tidak dapat memuat ringkasan dashboard: " + e.getMessage());
        }
    }
}

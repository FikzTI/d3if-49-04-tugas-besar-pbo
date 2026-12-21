package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.FormatUtil;
import id.ac.telkom.kostku.util.InputUtil;
import java.math.BigDecimal;
import java.util.List;

public class LaporanCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User pemilik;

    public LaporanCLI(AppContext context, InputUtil input, User pemilik) {
        this.context = context;
        this.input = input;
        this.pemilik = pemilik;
    }

    public void tampilkan() {
        ConsoleUI.cetakJudul("LAPORAN KEUANGAN KOSTKU (PEMASUKAN VALID)");
        try {
            List<Pembayaran> daftarValid = context.getLaporanService().ambilPembayaranValid(pemilik);
            BigDecimal totalPemasukan = context.getLaporanService().hitungTotalPemasukanValid(pemilik);

            if (daftarValid.isEmpty()) {
                ConsoleUI.tampilkanInfo("Belum ada pembayaran berstatus VALID.");
            } else {
                String garis = "+------+------+---------+------------------+-----------+------------------+----------------+";
                System.out.println(garis);
                System.out.printf("| %-4s | %-4s | %-7s | %-16s | %-9s | %-16s | %-14s |%n",
                        "ID", "Sewa", "Kamar", "Penyewa", "Termin", "Tanggal Bayar", "Nominal");
                System.out.println(garis);
                for (int i = 0; i < daftarValid.size(); i++) {
                    Pembayaran p = daftarValid.get(i);
                    Sewa s = context.getSewaService().cariSewaById(p.getIdSewa());
                    Kamar k = (s == null) ? null : context.getKamarService().cariKamarById(s.getIdKamar());
                    User u = (s == null) ? null : context.getAuthService().cariById(s.getIdUserPenyewa());

                    String nomorKamar = (k == null) ? "-" : k.getNomorKamar();
                    String namaPenyewa = (u == null) ? "-" : u.getNama();
                    String infoTermin = "Ke-" + p.getTerminKe() + " (" + p.getJumlahBulanDibayar() + "b)";

                    System.out.printf("| %-4s | %-4s | %-7s | %-16s | %-9s | %-16s | %-14s |%n",
                            FormatUtil.potong(p.getIdBayar(), 4),
                            FormatUtil.potong(p.getIdSewa(), 4),
                            FormatUtil.potong(nomorKamar, 7),
                            FormatUtil.potong(namaPenyewa, 16),
                            FormatUtil.potong(infoTermin, 9),
                            FormatUtil.waktu(p.getTanggalBayar()),
                            FormatUtil.potong(FormatUtil.rupiah(p.getNominal()), 14));
                }
                System.out.println(garis);
            }

            int jmlPending = context.getLaporanService().hitungJumlahByStatus(pemilik, Pembayaran.PENDING);
            int jmlBelum = context.getLaporanService().hitungJumlahByStatus(pemilik, Pembayaran.BELUM_DIBAYAR);
            int jmlDitolak = context.getLaporanService().hitungJumlahByStatus(pemilik, Pembayaran.DITOLAK);

            System.out.println();
            System.out.println("+----------------------------------------------------------------------+");
            System.out.printf("| Jumlah Transaksi VALID          : %-34d |%n", daftarValid.size());
            System.out.printf("| TOTAL PEMASUKAN VALID           : %-34s |%n", FormatUtil.rupiah(totalPemasukan));
            System.out.println("+----------------------------------------------------------------------+");
            System.out.printf("| Catatan Status Lain (tidak masuk total pemasukan):                   |%n");
            System.out.printf("| PENDING: %-4d | BELUM_DIBAYAR: %-4d | DITOLAK: %-21d |%n",
                    jmlPending, jmlBelum, jmlDitolak);
            System.out.println("+----------------------------------------------------------------------+");
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Gagal memuat laporan keuangan: " + e.getMessage());
        }
        input.tekanEnter();
    }
}

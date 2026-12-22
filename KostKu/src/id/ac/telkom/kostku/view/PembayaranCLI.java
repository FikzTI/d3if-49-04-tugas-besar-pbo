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

public class PembayaranCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User aktor;

    public PembayaranCLI(AppContext context, InputUtil input, User aktor) {
        this.context = context;
        this.input = input;
        this.aktor = aktor;
    }

    public void menuPenyewa() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("JADWAL & UNGGAH BUKTI PEMBAYARAN");
            try {
                cetakTabelPembayaran(context.getPembayaranService().cariByIdPenyewa(aktor.getIdUser()));
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
            }

            System.out.println();
            System.out.println("  1. Unggah / Kirim Bukti Pembayaran Termin");
            System.out.println("  2. Lihat Detail Pembayaran");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-2]: ", 0, 2);
            try {
                if (pilih == 1) {
                    unggahBukti();
                } else if (pilih == 2) {
                    lihatDetailPembayaran();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    public void menuPemilik() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("VERIFIKASI & RIWAYAT PEMBAYARAN");
            System.out.println("  1. Tampilkan Pembayaran Menunggu Verifikasi (PENDING)");
            System.out.println("  2. Verifikasi Pembayaran (VALID / DITOLAK)");
            System.out.println("  3. Tampilkan Seluruh Riwayat Pembayaran");
            System.out.println("  4. Lihat Detail Pembayaran");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-4]: ", 0, 4);
            try {
                if (pilih == 1) {
                    ConsoleUI.cetakSubJudul("Daftar Pembayaran PENDING");
                    cetakTabelPembayaran(context.getPembayaranService().cariMenungguVerifikasi(aktor));
                    input.tekanEnter();
                } else if (pilih == 2) {
                    verifikasiPembayaran();
                } else if (pilih == 3) {
                    ConsoleUI.cetakSubJudul("Seluruh Data Pembayaran");
                    cetakTabelPembayaran(context.getPembayaranService().cariSemua());
                    input.tekanEnter();
                } else if (pilih == 4) {
                    lihatDetailPembayaran();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    private void unggahBukti() throws Exception {
        ConsoleUI.cetakSubJudul("Unggah Bukti Pembayaran Termin");
        String idBayar = input.bacaTeksWajib("Masukkan ID Pembayaran (kolom ID): ");
        Pembayaran p = context.getPembayaranService().cariById(idBayar);
        if (p == null) {
            ConsoleUI.tampilkanError("Data pembayaran tidak ditemukan.");
            input.tekanEnter();
            return;
        }

        System.out.println("  Tagihan Termin ke-" + p.getTerminKe()
                + " (" + p.getJumlahBulanDibayar() + " bulan): "
                + FormatUtil.rupiah(p.getNominal()));
        System.out.println("  Status saat ini : " + p.getStatusVerifikasi());

        BigDecimal nominalDibayar = input.bacaNominalPositif("Masukkan Nominal yang Dibayar (Rp): ");
        String pathBukti = input.bacaTeksWajib("Masukkan Path / Nama File Bukti (contoh: bukti_trf.jpg): ");

        context.getPembayaranService().unggahBuktiPembayaran(aktor, idBayar, pathBukti, nominalDibayar);
        ConsoleUI.tampilkanSukses("Bukti pembayaran berhasil dikirim. Status termin menjadi PENDING menunggu verifikasi pemilik.");
        input.tekanEnter();
    }

    private void verifikasiPembayaran() throws Exception {
        ConsoleUI.cetakSubJudul("Verifikasi Pembayaran PENDING");
        List<Pembayaran> daftarPending = context.getPembayaranService().cariMenungguVerifikasi(aktor);
        cetakTabelPembayaran(daftarPending);
        if (daftarPending.isEmpty()) {
            input.tekanEnter();
            return;
        }

        String idBayar = input.bacaTeksWajib("Masukkan ID Pembayaran yang akan diverifikasi: ");
        Pembayaran p = context.getPembayaranService().cariById(idBayar);
        if (p == null) {
            ConsoleUI.tampilkanError("Data pembayaran tidak ditemukan.");
            input.tekanEnter();
            return;
        }

        tampilkanDetailLengkap(p);

        System.out.println("Keputusan Verifikasi:");
        System.out.println("  1. VALID (Terima pembayaran)");
        System.out.println("  2. DITOLAK (Tolak bukti pembayaran)");
        System.out.println("  0. Batal");
        int keputusan = input.bacaPilihan("Pilih keputusan [0-2]: ", 0, 2);
        if (keputusan == 0) {
            ConsoleUI.tampilkanInfo("Verifikasi dibatalkan.");
            input.tekanEnter();
            return;
        }

        boolean diterima = (keputusan == 1);
        String keterangan = input.bacaTeksOpsional("Catatan / Keterangan (opsional): ");
        if (keterangan == null) {
            keterangan = diterima ? "Pembayaran valid" : "Bukti pembayaran ditolak";
        }

        context.getPembayaranService().verifikasiPembayaran(aktor, idBayar, diterima, keterangan);
        ConsoleUI.tampilkanSukses("Status pembayaran ID " + idBayar + " berhasil diubah menjadi "
                + (diterima ? "VALID" : "DITOLAK") + ".");
        input.tekanEnter();
    }

    private void lihatDetailPembayaran() throws Exception {
        String idBayar = input.bacaTeksWajib("Masukkan ID Pembayaran: ");
        Pembayaran p = context.getPembayaranService().cariById(idBayar);
        if (p == null) {
            ConsoleUI.tampilkanError("Data pembayaran tidak ditemukan.");
            input.tekanEnter();
            return;
        }
        if (User.ROLE_PENYEWA.equals(aktor.getRoleUser())) {
            Sewa s = context.getSewaService().cariSewaById(p.getIdSewa());
            if (s == null || !s.getIdUserPenyewa().equals(aktor.getIdUser())) {
                ConsoleUI.tampilkanError("Anda tidak berhak melihat detail pembayaran ini.");
                input.tekanEnter();
                return;
            }
        }
        tampilkanDetailLengkap(p);
        input.tekanEnter();
    }

    private void tampilkanDetailLengkap(Pembayaran p) throws Exception {
        Sewa sewa = context.getSewaService().cariSewaById(p.getIdSewa());
        Kamar kamar = (sewa == null) ? null : context.getKamarService().cariKamarById(sewa.getIdKamar());
        User penyewa = (sewa == null) ? null : context.getAuthService().cariById(sewa.getIdUserPenyewa());

        ConsoleUI.cetakSubJudul("Detail Pembayaran ID " + p.getIdBayar());
        System.out.println("  ID Sewa            : " + p.getIdSewa());
        System.out.println("  Kamar              : " + (kamar == null ? "-" : kamar.getNomorKamar()));
        System.out.println("  Penyewa            : " + (penyewa == null ? "-" : penyewa.getNama()));
        System.out.println("  Termin Ke          : " + p.getTerminKe()
                + " (" + p.getJumlahBulanDibayar() + " bulan)");
        System.out.println("  Nominal            : " + FormatUtil.rupiah(p.getNominal()));
        System.out.println("  Jatuh Tempo        : " + FormatUtil.tanggal(p.getTanggalJatuhTempo()));
        System.out.println("  Tanggal Bayar      : " + FormatUtil.waktu(p.getTanggalBayar()));
        System.out.println("  Lokasi File Bukti  : " + (p.getBuktiBayar() == null ? "-" : p.getBuktiBayar()));
        System.out.println("  Status Verifikasi  : " + p.getStatusVerifikasi());
        System.out.println("  Keterangan         : " + (p.getKeterangan() == null ? "-" : p.getKeterangan()));
    }

    public static void cetakTabelPembayaran(List<Pembayaran> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            ConsoleUI.tampilkanInfo("Belum ada data jadwal atau transaksi pembayaran.");
            return;
        }
        String garis = "+------+------+-----+-----+---------------+------------+---------------+--------------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-4s | %-3s | %-3s | %-13s | %-10s | %-13s | %-18s |%n",
                "ID", "Sewa", "Trm", "Bln", "Nominal", "JatuhTempo", "Status", "Keterangan");
        System.out.println(garis);
        for (int i = 0; i < daftar.size(); i++) {
            Pembayaran p = daftar.get(i);
            System.out.printf("| %-4s | %-4s | %-3d | %-3d | %-13s | %-10s | %-13s | %-18s |%n",
                    FormatUtil.potong(p.getIdBayar(), 4),
                    FormatUtil.potong(p.getIdSewa(), 4),
                    p.getTerminKe(),
                    p.getJumlahBulanDibayar(),
                    FormatUtil.potong(FormatUtil.rupiah(p.getNominal()), 13),
                    FormatUtil.tanggal(p.getTanggalJatuhTempo()),
                    FormatUtil.potong(p.getStatusVerifikasi(), 13),
                    FormatUtil.potong(p.getKeterangan(), 18));
        }
        System.out.println(garis);
    }
}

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
import java.time.LocalDate;
import java.util.List;

public class SewaCLI {
    private final AppContext context;
    private final InputUtil input;
    private final User aktor;

    public SewaCLI(AppContext context, InputUtil input, User aktor) {
        this.context = context;
        this.input = input;
        this.aktor = aktor;
    }

    public void menuAjukanSewa() {
        ConsoleUI.cetakJudul("PENGAJUAN SEWA KAMAR BARU");
        try {
            List<Kamar> tersedia = context.getKamarService().cariKamarTersedia(true);
            KamarCLI.cetakTabelKamar(tersedia);
            if (tersedia.isEmpty()) {
                ConsoleUI.tampilkanInfo("Saat ini tidak ada kamar kosong yang tersedia untuk disewa.");
                input.tekanEnter();
                return;
            }

            String idKamar = input.bacaTeksWajib("Masukkan ID Kamar yang ingin disewa: ");
            Kamar kamar = context.getKamarService().cariKamarById(idKamar);
            if (kamar == null) {
                ConsoleUI.tampilkanError("Kamar tidak ditemukan.");
                input.tekanEnter();
                return;
            }
            if (!kamar.isTersediaUntukSewa()) {
                ConsoleUI.tampilkanError("Kamar " + kamar.getNomorKamar() + " tidak tersedia untuk disewa.");
                input.tekanEnter();
                return;
            }

            LocalDate tanggalSewa = input.bacaTanggal("Tanggal Mulai Sewa");
            System.out.println("Pilihan Durasi Kontrak:");
            System.out.println("  1. 1 Bulan  (1 Termin Lunas)");
            System.out.println("  2. 12 Bulan (2 Termin @ 6 Bulan)");
            int pilihDurasi = input.bacaPilihan("Pilih durasi [1-2]: ", 1, 2);
            int durasi = (pilihDurasi == 1) ? 1 : 12;

            BigDecimal totalBiaya = context.getSewaService().hitungTotalBiaya(kamar.getHargaPerBulan(), durasi);
            ConsoleUI.cetakSubJudul("Ringkasan Biaya & Jadwal Termin");
            System.out.println("  Kamar         : " + kamar.getNomorKamar()
                    + " (" + FormatUtil.rupiah(kamar.getHargaPerBulan()) + "/bulan)");
            System.out.println("  Periode       : " + FormatUtil.tanggal(tanggalSewa)
                    + " s.d. " + FormatUtil.tanggal(tanggalSewa.plusMonths(durasi)));
            System.out.println("  Durasi        : " + durasi + " bulan");
            System.out.println("  Total Biaya   : " + FormatUtil.rupiah(totalBiaya));
            if (durasi == 1) {
                System.out.println("  Termin 1 (1 bln) : " + FormatUtil.rupiah(totalBiaya)
                        + " | Jatuh tempo: " + FormatUtil.tanggal(tanggalSewa));
            } else {
                BigDecimal perTermin = kamar.getHargaPerBulan().multiply(BigDecimal.valueOf(6));
                System.out.println("  Termin 1 (Bln 1-6)  : " + FormatUtil.rupiah(perTermin)
                        + " | Jatuh tempo: " + FormatUtil.tanggal(tanggalSewa));
                System.out.println("  Termin 2 (Bln 7-12) : " + FormatUtil.rupiah(perTermin)
                        + " | Jatuh tempo: " + FormatUtil.tanggal(tanggalSewa.plusMonths(6)));
            }

            if (!input.bacaKonfirmasi("Ajukan sewa kamar ini sekarang?")) {
                ConsoleUI.tampilkanInfo("Pengajuan sewa dibatalkan.");
                input.tekanEnter();
                return;
            }

            Sewa hasil = context.getSewaService().ajukanSewa(aktor, idKamar, tanggalSewa, durasi);
            ConsoleUI.tampilkanSukses("Pengajuan sewa berhasil dibuat dengan ID Sewa: " + hasil.getIdSewa());
            List<Pembayaran> jadwal = context.getPembayaranService().cariByIdSewa(hasil.getIdSewa());
            PembayaranCLI.cetakTabelPembayaran(jadwal);
            ConsoleUI.tampilkanInfo("Silakan unggah bukti pembayaran melalui menu Jadwal & Unggah Bukti Pembayaran.");
        } catch (Exception e) {
            ConsoleUI.tampilkanError("Pengajuan sewa gagal: " + e.getMessage());
        }
        input.tekanEnter();
    }

    public void menuRiwayatPenyewa() {
        ConsoleUI.cetakJudul("RIWAYAT SEWA SAYA");
        try {
            List<Sewa> daftar = context.getSewaService().cariSewaByIdPenyewa(aktor.getIdUser());
            cetakTabelSewa(daftar);
            if (!daftar.isEmpty()) {
                if (input.bacaKonfirmasi("Lihat detail termin pembayaran untuk salah satu sewa?")) {
                    String idSewa = input.bacaTeksWajib("Masukkan ID Sewa: ");
                    Sewa sewa = context.getSewaService().cariSewaById(idSewa);
                    if (sewa == null || !sewa.getIdUserPenyewa().equals(aktor.getIdUser())) {
                        ConsoleUI.tampilkanError("Data sewa tidak ditemukan untuk akun Anda.");
                    } else {
                        PembayaranCLI.cetakTabelPembayaran(
                                context.getPembayaranService().cariByIdSewa(idSewa));
                    }
                }
            }
        } catch (Exception e) {
            ConsoleUI.tampilkanError(e.getMessage());
        }
        input.tekanEnter();
    }

    public void menuPemilik() {
        boolean kembali = false;
        while (!kembali) {
            ConsoleUI.cetakJudul("MANAJEMEN TRANSAKSI SEWA");
            try {
                cetakTabelSewa(context.getSewaService().cariSemuaSewaTerurutTanggal());
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
            }

            System.out.println();
            System.out.println("  1. Lihat Detail Termin Sewa");
            System.out.println("  2. Selesaikan Masa Sewa (Kamar Kembali KOSONG)");
            System.out.println("  3. Batalkan Pengajuan Sewa (Belum Ada Pembayaran VALID)");
            System.out.println("  0. Kembali");
            ConsoleUI.cetakGaris('-', ConsoleUI.LEBAR_LAYAR);

            int pilih = input.bacaPilihan("Pilih menu [0-3]: ", 0, 3);
            try {
                if (pilih == 1) {
                    String idSewa = input.bacaTeksWajib("Masukkan ID Sewa: ");
                    PembayaranCLI.cetakTabelPembayaran(
                            context.getPembayaranService().cariByIdSewa(idSewa));
                    input.tekanEnter();
                } else if (pilih == 2) {
                    String idSewa = input.bacaTeksWajib("Masukkan ID Sewa yang masa kontraknya selesai: ");
                    if (input.bacaKonfirmasi("Tandai sewa ID " + idSewa + " SELESAI dan kamar KOSONG?")) {
                        context.getSewaService().selesaikanSewa(aktor, idSewa);
                        ConsoleUI.tampilkanSukses("Masa sewa selesai. Status kamar kembali KOSONG.");
                    }
                    input.tekanEnter();
                } else if (pilih == 3) {
                    String idSewa = input.bacaTeksWajib("Masukkan ID Sewa yang akan dibatalkan: ");
                    if (input.bacaKonfirmasi("Yakin membatalkan dan menghapus pengajuan sewa ID " + idSewa + "?")) {
                        context.getSewaService().batalkanSewa(aktor, idSewa);
                        ConsoleUI.tampilkanSukses("Pengajuan sewa dibatalkan dan kamar kembali tersedia.");
                    }
                    input.tekanEnter();
                } else {
                    kembali = true;
                }
            } catch (Exception e) {
                ConsoleUI.tampilkanError(e.getMessage());
                input.tekanEnter();
            }
        }
    }

    private void cetakTabelSewa(List<Sewa> daftar) throws Exception {
        if (daftar == null || daftar.isEmpty()) {
            ConsoleUI.tampilkanInfo("Belum ada transaksi sewa.");
            return;
        }
        String garis = "+------+------------------+---------+------------+-------------+----------+---------------+---------------------+";
        System.out.println(garis);
        System.out.printf("| %-4s | %-16s | %-7s | %-10s | %-11s | %-8s | %-13s | %-19s |%n",
                "ID", "Penyewa", "Kamar", "Tgl Mulai", "Tgl Selesai", "Durasi", "Total Biaya", "Status Sewa Kamar");
        System.out.println(garis);
        for (int i = 0; i < daftar.size(); i++) {
            Sewa s = daftar.get(i);
            User u = context.getAuthService().cariById(s.getIdUserPenyewa());
            Kamar k = context.getKamarService().cariKamarById(s.getIdKamar());
            String namaPenyewa = (u == null) ? ("User#" + s.getIdUserPenyewa()) : u.getNama();
            String nomorKamar = (k == null) ? ("Kmr#" + s.getIdKamar()) : k.getNomorKamar();
            String statusSewaKamar = (k == null) ? "-" : k.getStatusSewa();
            // dari jadwal termin, agar tidak berubah saat harga kamar diubah
            BigDecimal total = BigDecimal.ZERO;
            for (Pembayaran p : context.getPembayaranService().cariByIdSewa(s.getIdSewa())) {
                total = total.add(p.getNominal());
            }

            System.out.printf("| %-4s | %-16s | %-7s | %-10s | %-11s | %-8s | %-13s | %-19s |%n",
                    FormatUtil.potong(s.getIdSewa(), 4),
                    FormatUtil.potong(namaPenyewa, 16),
                    FormatUtil.potong(nomorKamar, 7),
                    FormatUtil.tanggal(s.getTanggalSewa()),
                    FormatUtil.tanggal(s.getTanggalSelesai()),
                    s.getDurasiSewa() + " bln",
                    FormatUtil.potong(FormatUtil.rupiah(total), 13),
                    FormatUtil.potong(statusSewaKamar, 19));
        }
        System.out.println(garis);
    }
}

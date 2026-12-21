package id.ac.telkom.kostku;

import id.ac.telkom.kostku.model.PembayaranTahunan;
import id.ac.telkom.kostku.config.DBConnection;
import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.PemilikKost;
import id.ac.telkom.kostku.model.Penyewa;
import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.model.User;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TestSRS {
    private static int lulus = 0;
    private static int gagal = 0;

    private static void cek(String idUji, String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.printf("[PASS] %-6s - %s%n", idUji, nama);
        } else {
            gagal++;
            System.out.printf("[FAIL] %-6s - %s%n", idUji, nama);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== PENGUJIAN SKENARIO SRS KOSTKU (TC-01 s.d. TC-15) ===");

        try (Connection conn = DBConnection.getConnection()) {
            AppContext ctx = new AppContext(conn);

            // Ambil akun seed
            User pemilik = ctx.getAuthService().login("silvi@kostku.id", "pemilik123");
            User penyewa = ctx.getAuthService().login("fikrii@kostku.id", "penyewa123");
            cek("LOGIN", "Login pemilik & penyewa seed berhasil (hash cocok)",
                    pemilik instanceof PemilikKost && penyewa instanceof Penyewa);

            // TC-01: Registrasi email duplikat ditolak
            boolean tc01 = false;
            try {
                ctx.getAuthService().registrasi("Duplikat", "silvi@kostku.id", "abc123", "0811", "PENYEWA", null);
            } catch (IllegalArgumentException e) {
                tc01 = e.getMessage().contains("sudah digunakan");
            }
            cek("TC-01", "Registrasi dengan email terdaftar ditolak", tc01);

            // TC-02: Login kredensial salah ditolak
            User tc02User = ctx.getAuthService().login("silvi@kostku.id", "salahpassword");
            cek("TC-02", "Login dengan password salah ditolak", tc02User == null);

            // TC-03: Penyewa mencoba operasi pemilik ditolak
            boolean tc03 = false;
            try {
                ctx.getKamarService().tambahKamar(penyewa, "Z-99", new BigDecimal("500000"), "Tes");
            } catch (SecurityException e) {
                tc03 = true;
            }
            cek("TC-03", "Penyewa mengakses fitur pemilik ditolak (NFR-05)", tc03);

            // TC-04: Tambah kamar harga nol/negatif ditolak
            boolean tc04 = false;
            try {
                ctx.getKamarService().tambahKamar(pemilik, "Z-98", BigDecimal.ZERO, "Tes");
            } catch (IllegalArgumentException e) {
                tc04 = true;
            }
            cek("TC-04", "Tambah kamar dengan harga nol/negatif ditolak", tc04);

            // TC-05: Duplikasi KAMAR_FASILITAS dicegah
            Kamar kamarTest = ctx.getKamarService().tambahKamar(pemilik, "T-101", new BigDecimal("800000"), "Kamar uji");
            Fasilitas fasTest = ctx.getFasilitasService().tambahFasilitas(pemilik, "Fasilitas Uji T101", "Keterangan");
            ctx.getKamarFasilitasService().hubungkanFasilitas(pemilik, kamarTest.getIdKamar(), fasTest.getIdFasilitas());
            boolean tc05 = false;
            try {
                ctx.getKamarFasilitasService().hubungkanFasilitas(pemilik, kamarTest.getIdKamar(), fasTest.getIdFasilitas());
            } catch (IllegalStateException e) {
                tc05 = true;
            }
            cek("TC-05", "Duplikasi relasi kamar-fasilitas ditolak", tc05);

            // TC-07 & TC-09: Kontrak 12 bulan Rp800.000 -> total Rp9.600.000, 2 termin @ Rp4.800.000
            BigDecimal total12 = ctx.getSewaService().hitungTotalBiaya(new BigDecimal("800000"), 12);
            Sewa sewa12 = ctx.getSewaService().ajukanSewa(penyewa, kamarTest.getIdKamar(), LocalDate.of(2026, 12, 20), 12);
            List<Pembayaran> termin12 = ctx.getPembayaranService().cariByIdSewa(sewa12.getIdSewa());
            boolean tc07 = total12.compareTo(new BigDecimal("9600000")) == 0;
            boolean tc09 = termin12.size() == 2
                    && termin12.get(0).getNominal().compareTo(new BigDecimal("4800000")) == 0
                    && termin12.get(1).getNominal().compareTo(new BigDecimal("4800000")) == 0
                    && termin12.get(0).getJumlahBulanDibayar() == 6
                    && termin12.get(1).getJumlahBulanDibayar() == 6;
            cek("TC-07", "Perhitungan kontrak 12 bulan = Rp9.600.000", tc07);
            cek("TC-09", "Jadwal kontrak 12 bulan menghasilkan 2 termin @ Rp4.800.000", tc09);

            // TC-06: Penyewa lain mengajukan sewa kamar yang sedang proses/terisi ditolak
            boolean tc06 = false;
            try {
                ctx.getSewaService().ajukanSewa(penyewa, kamarTest.getIdKamar(), LocalDate.of(2026, 12, 21), 1);
            } catch (IllegalStateException e) {
                tc06 = true;
            }
            cek("TC-06", "Pengajuan sewa pada kamar yang tidak tersedia ditolak", tc06);

            // TC-08: Kontrak 1 bulan menghasilkan 1 termin 1 bulan
            Kamar kamar1Bln = ctx.getKamarService().tambahKamar(pemilik, "T-102", new BigDecimal("750000"), "Kamar uji 1 bln");
            Sewa sewa1 = ctx.getSewaService().ajukanSewa(penyewa, kamar1Bln.getIdKamar(), LocalDate.of(2026, 12, 20), 1);
            List<Pembayaran> termin1 = ctx.getPembayaranService().cariByIdSewa(sewa1.getIdSewa());
            cek("TC-08", "Jadwal kontrak 1 bulan menghasilkan 1 termin 1 bulan",
                    termin1.size() == 1
                            && termin1.get(0).getJumlahBulanDibayar() == 1
                            && termin1.get(0).getNominal().compareTo(new BigDecimal("750000")) == 0);

            // TC-10: Nominal lebih kecil dari termin ditolak
            boolean tc10 = false;
            try {
                ctx.getPembayaranService().unggahBuktiPembayaran(
                        penyewa, termin12.get(0).getIdBayar(), "bukti_kurang.jpg", new BigDecimal("1000000"));
            } catch (IllegalArgumentException e) {
                tc10 = true;
            }
            cek("TC-10", "Nominal pembayaran tidak sesuai termin ditolak", tc10);

            // TC-11: Constraint UNIQUE(idSewa, terminKe) mencegah duplikasi termin
            boolean tc11 = false;
            try {
                PembayaranDAO pdao = new PembayaranDAO(conn);
                Pembayaran duplikat = new PembayaranTahunan(null, sewa12.getIdSewa(), 1,
                        LocalDate.of(2026, 12, 20), new BigDecimal("4800000"));
                pdao.tambah(duplikat);
            } catch (SQLException e) {
                tc11 = true;
            }
            cek("TC-11", "Constraint UNIQUE(idSewa, terminKe) mencegah duplikasi termin", tc11);

            // TC-13 & TC-14: Pemilik menolak -> DITOLAK (termin 2 tetap BELUM_DIBAYAR), lalu penyewa upload ulang -> PENDING
            ctx.getPembayaranService().unggahBuktiPembayaran(
                    penyewa, termin12.get(0).getIdBayar(), "bukti_salah.jpg", new BigDecimal("4800000"));
            ctx.getPembayaranService().verifikasiPembayaran(
                    pemilik, termin12.get(0).getIdBayar(), false, "Bukti buram");
            Pembayaran t1AfterReject = ctx.getPembayaranService().cariById(termin12.get(0).getIdBayar());
            Pembayaran t2AfterReject = ctx.getPembayaranService().cariById(termin12.get(1).getIdBayar());
            cek("TC-13", "Pemilik menolak termin 1 -> DITOLAK, termin 2 tetap BELUM_DIBAYAR",
                    Pembayaran.DITOLAK.equals(t1AfterReject.getStatusVerifikasi())
                            && Pembayaran.BELUM_DIBAYAR.equals(t2AfterReject.getStatusVerifikasi()));

            ctx.getPembayaranService().unggahBuktiPembayaran(
                    penyewa, termin12.get(0).getIdBayar(), "bukti_jelas.jpg", new BigDecimal("4800000"));
            Pembayaran t1Reupload = ctx.getPembayaranService().cariById(termin12.get(0).getIdBayar());
            cek("TC-14", "Penyewa unggah ulang bukti setelah ditolak -> PENDING",
                    Pembayaran.PENDING.equals(t1Reupload.getStatusVerifikasi()));

            // TC-12: Pemilik verifikasi VALID -> termin VALID, kamar TERISI & AKTIF
            BigDecimal pemasukanSebelum = ctx.getLaporanService().hitungTotalPemasukanValid(pemilik);
            ctx.getPembayaranService().verifikasiPembayaran(
                    pemilik, termin12.get(0).getIdBayar(), true, "Lunas termin 1");
            Kamar kamarSetelahValid = ctx.getKamarService().cariKamarById(kamarTest.getIdKamar());
            Pembayaran t1Valid = ctx.getPembayaranService().cariById(termin12.get(0).getIdBayar());
            cek("TC-12", "Verifikasi VALID mengubah kamar menjadi TERISI dan statusSewa AKTIF",
                    Pembayaran.VALID.equals(t1Valid.getStatusVerifikasi())
                            && Kamar.STATUS_TERISI.equals(kamarSetelahValid.getStatusKamar())
                            && Kamar.SEWA_AKTIF.equals(kamarSetelahValid.getStatusSewa()));

            // TC-15: Laporan hanya menghitung pembayaran VALID (termin 1 valid +4.800.000, termin 2 belum dibayar tidak masuk)
            BigDecimal pemasukanSesudah = ctx.getLaporanService().hitungTotalPemasukanValid(pemilik);
            cek("TC-15", "Laporan hanya menjumlahkan termin VALID (+Rp4.800.000)",
                    pemasukanSesudah.subtract(pemasukanSebelum).compareTo(new BigDecimal("4800000")) == 0);

            // Bersihkan data uji agar database tetap bersih sesuai seed awal
            conn.createStatement().executeUpdate("DELETE FROM PEMBAYARAN WHERE idSewa IN ("
                    + sewa12.getIdSewa() + ", " + sewa1.getIdSewa() + ")");
            conn.createStatement().executeUpdate("DELETE FROM SEWA WHERE idSewa IN ("
                    + sewa12.getIdSewa() + ", " + sewa1.getIdSewa() + ")");
            conn.createStatement().executeUpdate("DELETE FROM KAMAR_FASILITAS WHERE idKamar = "
                    + kamarTest.getIdKamar());
            conn.createStatement().executeUpdate("DELETE FROM KAMAR WHERE idKamar IN ("
                    + kamarTest.getIdKamar() + ", " + kamar1Bln.getIdKamar() + ")");
            conn.createStatement().executeUpdate("DELETE FROM FASILITAS WHERE idFasilitas = "
                    + fasTest.getIdFasilitas());
        }

        System.out.println("===================================================");
        System.out.println("RINGKASAN UJI SRS: " + lulus + " LULUS, " + gagal + " GAGAL.");
        if (gagal > 0) {
            System.exit(1);
        }
    }
}

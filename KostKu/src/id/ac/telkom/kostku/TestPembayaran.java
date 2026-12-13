package id.ac.telkom.kostku;

import id.ac.telkom.kostku.model.Pembayaran;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TestPembayaran {

        public static void main(String[] args) {

                BigDecimal hargaPerBulan = new BigDecimal("800000");

                // =================================
                // TEST 1: KONTRAK 1 BULAN
                // =================================

                System.out.println("=== TEST KONTRAK 1 BULAN ===");

                Pembayaran pembayaran1 = new Pembayaran(
                        "BYR001",
                        "SWA001",
                        1,
                        1,
                        LocalDate.of(2026, 12, 13),
                        new BigDecimal("800000"));

                BigDecimal nominal1 = pembayaran1.hitungNominal(
                        hargaPerBulan, 1);

                System.out.println("Nominal tagihan: Rp" + nominal1);

                System.out.println(
                        "Validasi nominal: "
                                + pembayaran1.validasiNominal(
                                        nominal1, pembayaran1.getNominal()));

                pembayaran1.unggahBuktiPembayaran(
                        "bukti/termin-1.jpg",
                        LocalDateTime.now(),
                        nominal1);

                System.out.println(
                        "Status setelah upload: "
                                + pembayaran1.getStatusVerifikasi());

                pembayaran1.verifikasiPembayaran(
                        true, "Pembayaran diterima");

                System.out.println(
                        "Status akhir: "
                                + pembayaran1.getStatusVerifikasi());

                // =================================
                // TEST 2: KONTRAK 12 BULAN
                // =================================

                System.out.println("\n=== TEST KONTRAK 12 BULAN ===");

                // Termin pertama
                Pembayaran termin1 = new Pembayaran(
                        "BYR002",
                        "SWA002",
                        1,
                        6,
                        LocalDate.of(2026, 12, 13),
                        new BigDecimal("4800000"));

                // Termin kedua
                Pembayaran termin2 = new Pembayaran(
                        "BYR003",
                        "SWA002",
                        2,
                        6,
                        LocalDate.of(2027, 6, 13),
                        new BigDecimal("4800000"));

                BigDecimal nominalTermin1 = termin1.hitungNominal(
                        hargaPerBulan, 6);

                BigDecimal nominalTermin2 = termin2.hitungNominal(
                        hargaPerBulan, 6);

                System.out.println(
                        "Nominal termin 1: Rp" + nominalTermin1);

                System.out.println(
                        "Nominal termin 2: Rp" + nominalTermin2);

                System.out.println(
                        "Total kontrak: Rp"
                                + nominalTermin1.add(nominalTermin2));

                // Verifikasi termin pertama
                termin1.unggahBuktiPembayaran(
                        "bukti/termin-1-12bulan.jpg",
                        LocalDateTime.now(),
                        nominalTermin1);

                termin1.verifikasiPembayaran(
                        true, "Termin pertama valid");

                System.out.println(
                        "Status termin 1: "
                                + termin1.getStatusVerifikasi());

                // Termin kedua belum dibayar
                System.out.println(
                        "Status termin 2: "
                                + termin2.getStatusVerifikasi());

                System.out.println("\n=== PENGUJIAN SELESAI ===");
        }
}

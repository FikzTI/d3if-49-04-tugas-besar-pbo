package id.ac.telkom.kostku.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Tagihan kontrak 1 bulan
public class PembayaranBulanan extends Pembayaran {
    public static final int BULAN = 1;

    public PembayaranBulanan() {
        setJumlahBulanDibayar(BULAN);
    }

    public PembayaranBulanan(String idBayar, String idSewa, LocalDate jatuhTempo, BigDecimal nominal) {
        super(idBayar, idSewa, 1, BULAN, jatuhTempo, nominal);
    }

    @Override
    public BigDecimal hitungNominal(BigDecimal hargaPerBulan, int jumlahBulan) {
        if (jumlahBulan != BULAN) {
            throw new IllegalArgumentException("Jumlah bulan harus " + BULAN);
        }
        return super.hitungNominal(hargaPerBulan, jumlahBulan);
    }
}

package id.ac.telkom.kostku.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Termin (6 bulan) dari kontrak 12 bulan
public class PembayaranTahunan extends Pembayaran {
    public static final int BULAN = 6;

    public PembayaranTahunan() {
        setJumlahBulanDibayar(BULAN);
    }

    public PembayaranTahunan(String idBayar, String idSewa, int terminKe,
            LocalDate jatuhTempo, BigDecimal nominal) {
        super(idBayar, idSewa, terminKe, BULAN, jatuhTempo, nominal);
    }

    @Override
    public BigDecimal hitungNominal(BigDecimal hargaPerBulan, int jumlahBulan) {
        if (jumlahBulan != BULAN) {
            throw new IllegalArgumentException("Jumlah bulan harus " + BULAN);
        }
        return super.hitungNominal(hargaPerBulan, jumlahBulan);
    }
}

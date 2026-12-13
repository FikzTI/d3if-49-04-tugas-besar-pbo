package id.ac.telkom.kostku.interfaces;

import java.math.BigDecimal;

public interface TransaksiKeuangan {
    BigDecimal hitungNominal (BigDecimal hargaPerBulan, int jumlahBulanBayar);

    boolean validasiNominal(BigDecimal nominalDibayar, BigDecimal nominalTagihan);
}
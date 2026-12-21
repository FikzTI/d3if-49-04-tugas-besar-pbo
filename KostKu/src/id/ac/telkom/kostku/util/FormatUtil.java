package id.ac.telkom.kostku.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtil {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private FormatUtil() {
    }

    public static String rupiah(BigDecimal nilai) {
        if (nilai == null) {
            return "Rp0";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(LOCALE_ID);
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
        return "Rp" + nf.format(nilai);
    }

    public static String tanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(FORMAT_TANGGAL);
    }

    public static String waktu(LocalDateTime waktu) {
        if (waktu == null) {
            return "-";
        }
        return waktu.format(FORMAT_WAKTU);
    }

    public static String potong(String teks, int maxPanjang) {
        if (teks == null || teks.trim().isEmpty()) {
            return "-";
        }
        String bersih = teks.trim().replace("\r", " ").replace("\n", " ");
        if (bersih.length() <= maxPanjang) {
            return bersih;
        }
        if (maxPanjang <= 3) {
            return bersih.substring(0, maxPanjang);
        }
        return bersih.substring(0, maxPanjang - 3) + "...";
    }
}

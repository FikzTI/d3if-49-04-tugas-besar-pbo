
package id.ac.telkom.kostku.util;

import java.util.Comparator;
import java.time.LocalDate;

import id.ac.telkom.kostku.model.Sewa;

public class SewaTanggalComparator implements Comparator<Sewa> {

    @Override
    public int compare(Sewa sewa1, Sewa sewa2) {

        if (sewa1 == null && sewa2 == null) {
            return 0;
        }

        if (sewa1 == null) {
            return 1;
        }

        if (sewa2 == null) {
            return -1;
        }

        LocalDate tanggal1 = sewa1.getTanggalSewa();
        LocalDate tanggal2 = sewa2.getTanggalSewa();

        if (tanggal1 == null && tanggal2 == null) {
            return 0;
        }

        if (tanggal1 == null) {
            return 1;
        }

        if (tanggal2 == null) {
            return -1;
        }

        // Membandingkan hasil dari tanggal 1 dengan tanggal 2 dan diurutkan sesuai tanggal pertama
        return tanggal1.compareTo(tanggal2);
    }
}

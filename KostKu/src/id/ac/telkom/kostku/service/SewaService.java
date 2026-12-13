
package id.ac.telkom.kostku.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.model.Sewa;

public class SewaService {

    private final SewaDAO sewaDAO;

    public SewaService(SewaDAO sewaDAO) {

        if (sewaDAO == null) {
            throw new IllegalArgumentException(
                    "SewaDAO tidak boleh kosong");
        }

        this.sewaDAO = sewaDAO;
    }

    private void validasiDurasi(int durasi) {

        if (durasi != 1 && durasi != 12) {
            throw new IllegalArgumentException(
                    "Durasi kontrak hanya tersedia 1 atau 12 bulan");
        }
    }

    public BigDecimal hitungTotalBiaya(
            BigDecimal hargaPerBulan,
            int durasi) {

        if (hargaPerBulan == null
                || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Harga kamar harus lebih dari 0");
        }

        validasiDurasi(durasi);

        return hargaPerBulan.multiply(
                BigDecimal.valueOf(durasi));
    }

    private void validasiSewa(Sewa sewa) {

        if (sewa == null) {
            throw new IllegalArgumentException(
                    "Data sewa tidak boleh kosong");
        }

        if (sewa.getIdUserPenyewa() == null
                || sewa.getIdUserPenyewa().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "ID penyewa tidak boleh kosong");
        }

        if (sewa.getIdKamar() == null
                || sewa.getIdKamar().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "ID kamar tidak boleh kosong");
        }

        if (sewa.getTanggalSewa() == null) {
            throw new IllegalArgumentException(
                    "Tanggal sewa tidak boleh kosong");
        }

        validasiDurasi(sewa.getDurasiSewa());
    }

    public boolean tambahSewa(Sewa sewa)
            throws SQLException {

        validasiSewa(sewa);

        return sewaDAO.tambah(sewa);
    }

    public List<Sewa> cariSemuaSewa()
            throws SQLException {

        return sewaDAO.cariSemua();
    }

    public Sewa cariSewaById(String idSewa)
            throws SQLException {

        if (idSewa == null || idSewa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID sewa tidak boleh kosong");
        }

        return sewaDAO.cariById(idSewa);
    }

    public boolean ubahSewa(Sewa sewa)
            throws SQLException {

        validasiSewa(sewa);

        if (sewa.getIdSewa() == null
                || sewa.getIdSewa().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "ID sewa diperlukan untuk perubahan data");
        }

        return sewaDAO.ubah(sewa);
    }

    public boolean hapusSewa(String idSewa)
            throws SQLException {

        if (idSewa == null || idSewa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID sewa tidak boleh kosong");
        }

        return sewaDAO.hapus(idSewa);
    }
}

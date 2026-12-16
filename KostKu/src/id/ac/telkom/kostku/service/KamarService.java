package id.ac.telkom.kostku.service;

import java.sql.SQLException;
import java.util.List;

import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.model.Kamar;

public class KamarService {

    private final KamarDAO kamarDAO;

    public KamarService(KamarDAO kamarDAO) {

        if (kamarDAO == null) {
            throw new IllegalArgumentException(
                    "KamarDAO tidak boleh kosong");
        }

        this.kamarDAO = kamarDAO;
    }

    private void validasiKamar(Kamar kamar) {

        if (kamar == null) {
            throw new IllegalArgumentException(
                    "Data kamar tidak boleh kosong");
        }

        if (kamar.getNomorKamar() == null
                || kamar.getNomorKamar().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nomor kamar tidak boleh kosong");
        }

        if (kamar.getHargaPerBulan() == null
                || kamar.getHargaPerBulan().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Harga kamar harus lebih dari 0");
        }

        if (kamar.getStatusKamar() == null
                || kamar.getStatusKamar().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Status kamar tidak boleh kosong");
        }

        if (kamar.getIdUserPemilik() == null
                || kamar.getIdUserPemilik().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID pemilik tidak boleh kosong");
        }
    }

    public boolean tambahKamar(Kamar kamar)
            throws SQLException {

        validasiKamar(kamar);

        return kamarDAO.tambah(kamar);
    }

    public List<Kamar> cariSemuaKamar()
            throws SQLException {

        return kamarDAO.cariSemua();
    }

    public Kamar cariKamarById(String idKamar)
            throws SQLException {

        if (idKamar == null || idKamar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID kamar tidak boleh kosong");
        }

        return kamarDAO.cariById(idKamar);
    }

    public boolean ubahKamar(Kamar kamar)
            throws SQLException {

        validasiKamar(kamar);

        if (kamar.getIdKamar() == null
                || kamar.getIdKamar().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID kamar diperlukan untuk perubahan data");
        }

        return kamarDAO.ubah(kamar);
    }

    public boolean hapusKamar(String idKamar)
            throws SQLException {

        if (idKamar == null || idKamar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID kamar tidak boleh kosong");
        }

        return kamarDAO.hapus(idKamar);
    }
}

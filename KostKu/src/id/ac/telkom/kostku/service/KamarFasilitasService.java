package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.KamarFasilitasDAO;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.model.User;
import java.sql.SQLException;
import java.util.List;

public class KamarFasilitasService {
    private final KamarFasilitasDAO kamarFasilitasDAO;
    private final KamarDAO kamarDAO;
    private final FasilitasDAO fasilitasDAO;

    public KamarFasilitasService(KamarFasilitasDAO kamarFasilitasDAO,
            KamarDAO kamarDAO, FasilitasDAO fasilitasDAO) {
        if (kamarFasilitasDAO == null || kamarDAO == null || fasilitasDAO == null) {
            throw new IllegalArgumentException("DAO relasi kamar-fasilitas tidak boleh null");
        }
        this.kamarFasilitasDAO = kamarFasilitasDAO;
        this.kamarDAO = kamarDAO;
        this.fasilitasDAO = fasilitasDAO;
    }

    public List<Fasilitas> cariFasilitasKamar(String idKamar) throws SQLException {
        return kamarFasilitasDAO.cariFasilitasByKamar(idKamar);
    }

    public void hubungkanFasilitas(User pemilik, String idKamar, String idFasilitas)
            throws SQLException {
        AuthService.wajibPemilik(pemilik);

        if (kamarDAO.cariById(idKamar) == null) {
            throw new IllegalArgumentException("Kamar tidak ditemukan");
        }
        if (fasilitasDAO.cariById(idFasilitas) == null) {
            throw new IllegalArgumentException("Fasilitas tidak ditemukan");
        }
        if (kamarFasilitasDAO.sudahTerhubung(idKamar, idFasilitas)) {
            throw new IllegalStateException("Fasilitas tersebut sudah terhubung ke kamar ini");
        }
        if (!kamarFasilitasDAO.tambah(idKamar, idFasilitas)) {
            throw new SQLException("Gagal menghubungkan fasilitas ke kamar");
        }
    }

    public void lepaskanFasilitas(User pemilik, String idKamar, String idFasilitas)
            throws SQLException {
        AuthService.wajibPemilik(pemilik);

        if (!kamarFasilitasDAO.sudahTerhubung(idKamar, idFasilitas)) {
            throw new IllegalArgumentException("Fasilitas tersebut belum terhubung ke kamar ini");
        }
        if (!kamarFasilitasDAO.hapus(idKamar, idFasilitas)) {
            throw new SQLException("Gagal melepaskan fasilitas dari kamar");
        }
    }
}

package id.ac.telkom.kostku.service;

import java.sql.SQLException;
import java.util.List;

import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.model.Fasilitas;

public class FasilitasService {

    private final FasilitasDAO fasilitasDAO;

    public FasilitasService(FasilitasDAO fasilitasDAO) {

        if (fasilitasDAO == null) {
            throw new IllegalArgumentException(
                    "FasilitasDAO tidak boleh kosong");
        }

        this.fasilitasDAO = fasilitasDAO;
    }

    private void validasiFasilitas(Fasilitas fasilitas) {

        if (fasilitas == null) {
            throw new IllegalArgumentException(
                    "Data fasilitas tidak boleh kosong");
        }

        if (fasilitas.getNamaFasilitas() == null
                || fasilitas.getNamaFasilitas().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama fasilitas tidak boleh kosong");
        }
    }

    public boolean tambahFasilitas(Fasilitas fasilitas)
            throws SQLException {

        validasiFasilitas(fasilitas);

        return fasilitasDAO.tambah(fasilitas);
    }

    public List<Fasilitas> cariSemuaFasilitas()
            throws SQLException {

        return fasilitasDAO.cariSemua();
    }

    public Fasilitas cariFasilitasById(String idFasilitas)
            throws SQLException {

        if (idFasilitas == null || idFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID fasilitas tidak boleh kosong");
        }

        return fasilitasDAO.cariById(idFasilitas);
    }

    public boolean ubahFasilitas(Fasilitas fasilitas)
            throws SQLException {

        validasiFasilitas(fasilitas);

        if (fasilitas.getIdFasilitas() == null
                || fasilitas.getIdFasilitas().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID fasilitas diperlukan untuk perubahan data");
        }

        return fasilitasDAO.ubah(fasilitas);
    }

    public boolean hapusFasilitas(String idFasilitas)
            throws SQLException {

        if (idFasilitas == null || idFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID fasilitas tidak boleh kosong");
        }

        return fasilitasDAO.hapus(idFasilitas);
    }
}

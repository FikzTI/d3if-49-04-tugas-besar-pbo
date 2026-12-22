package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.FasilitasDAO;
import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.model.User;
import java.sql.SQLException;
import java.util.List;

public class FasilitasService {
    private final FasilitasDAO fasilitasDAO;

    public FasilitasService(FasilitasDAO fasilitasDAO) {
        if (fasilitasDAO == null) {
            throw new IllegalArgumentException("FasilitasDAO tidak boleh null");
        }
        this.fasilitasDAO = fasilitasDAO;
    }

    public List<Fasilitas> cariSemua() throws SQLException {
        return fasilitasDAO.cariSemua();
    }

    public Fasilitas cariById(String idFasilitas) throws SQLException {
        return fasilitasDAO.cariById(idFasilitas);
    }

    public Fasilitas tambahFasilitas(User pemilik, String namaFasilitas, String keterangan)
            throws SQLException {
        AuthService.wajibPemilik(pemilik);

        if (fasilitasDAO.cariByNama(namaFasilitas) != null) {
            throw new IllegalArgumentException("Fasilitas '" + namaFasilitas + "' sudah ada");
        }

        Fasilitas fasilitas = new Fasilitas(null, namaFasilitas, keterangan);
        if (!fasilitasDAO.tambah(fasilitas)) {
            throw new SQLException("Gagal menambahkan fasilitas");
        }
        return fasilitas;
    }

    public void ubahFasilitas(User pemilik, String idFasilitas, String namaFasilitas, String keterangan)
            throws SQLException {
        AuthService.wajibPemilik(pemilik);

        Fasilitas fasilitas = fasilitasDAO.cariById(idFasilitas);
        if (fasilitas == null) {
            throw new IllegalArgumentException("Data fasilitas tidak ditemukan");
        }

        Fasilitas duplikat = fasilitasDAO.cariByNama(namaFasilitas);
        if (duplikat != null && !duplikat.getIdFasilitas().equals(fasilitas.getIdFasilitas())) {
            throw new IllegalArgumentException("Nama fasilitas '" + namaFasilitas + "' sudah digunakan");
        }

        fasilitas.setNamaFasilitas(namaFasilitas);
        fasilitas.setKeterangan(keterangan);
        if (!fasilitasDAO.ubah(fasilitas)) {
            throw new SQLException("Gagal mengubah data fasilitas");
        }
    }

    public void hapusFasilitas(User pemilik, String idFasilitas) throws SQLException {
        AuthService.wajibPemilik(pemilik);

        Fasilitas fasilitas = fasilitasDAO.cariById(idFasilitas);
        if (fasilitas == null) {
            throw new IllegalArgumentException("Data fasilitas tidak ditemukan");
        }

        if (!fasilitasDAO.hapus(idFasilitas)) {
            throw new SQLException("Gagal menghapus fasilitas");
        }
    }
}

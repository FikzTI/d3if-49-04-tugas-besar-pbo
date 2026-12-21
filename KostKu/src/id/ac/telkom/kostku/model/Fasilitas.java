package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.service.FasilitasService;
import java.sql.SQLException;

public class Fasilitas {
    private String idFasilitas;
    private String namaFasilitas;
    private String keterangan;

    public Fasilitas() {
    }

    public Fasilitas(String idFasilitas, String namaFasilitas, String keterangan) {
        this.idFasilitas = idFasilitas;
        setNamaFasilitas(namaFasilitas);
        this.keterangan = keterangan;
    }

    public String getIdFasilitas() {
        return idFasilitas;
    }

    public void setIdFasilitas(String idFasilitas) {
        this.idFasilitas = idFasilitas;
    }

    public String getNamaFasilitas() {
        return namaFasilitas;
    }

    public void setNamaFasilitas(String namaFasilitas) {
        if (namaFasilitas == null || namaFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama fasilitas tidak boleh kosong");
        }
        this.namaFasilitas = namaFasilitas.trim();
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public void tambahFasilitas(User pemilik, FasilitasService service) throws SQLException {
        idFasilitas = service.tambahFasilitas(pemilik, namaFasilitas, keterangan).getIdFasilitas();
    }

    public void ubahFasilitas(User pemilik, FasilitasService service) throws SQLException {
        service.ubahFasilitas(pemilik, idFasilitas, namaFasilitas, keterangan);
    }

    public void hapusFasilitas(User pemilik, FasilitasService service) throws SQLException {
        service.hapusFasilitas(pemilik, idFasilitas);
    }

    public String lihatFasilitas() {
        return namaFasilitas + (keterangan == null ? "" : " (" + keterangan + ")");
    }
}

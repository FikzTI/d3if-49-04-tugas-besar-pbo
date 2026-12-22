package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.service.SewaService;
import java.sql.SQLException;
import java.time.LocalDate;

public class Sewa {
    private String idSewa;
    private String idUserPenyewa;
    private String idKamar;
    private LocalDate tanggalSewa;
    private int durasiSewa;

    public Sewa() {
    }

    public Sewa(String idSewa, String idUserPenyewa, String idKamar,
            LocalDate tanggalSewa, int durasiSewa) {
        this.idSewa = idSewa;
        setIdUserPenyewa(idUserPenyewa);
        setIdKamar(idKamar);
        setTanggalSewa(tanggalSewa);
        setDurasiSewa(durasiSewa);
    }

    public LocalDate getTanggalSelesai() {
        if (tanggalSewa == null || durasiSewa <= 0) {
            return null;
        }
        return tanggalSewa.plusMonths(durasiSewa);
    }

    public String getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(String idSewa) {
        this.idSewa = idSewa;
    }

    public String getIdUserPenyewa() {
        return idUserPenyewa;
    }

    public void setIdUserPenyewa(String idUserPenyewa) {
        if (idUserPenyewa == null || idUserPenyewa.trim().isEmpty()) {
            throw new IllegalArgumentException("ID penyewa tidak boleh kosong");
        }
        this.idUserPenyewa = idUserPenyewa.trim();
    }

    public String getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(String idKamar) {
        if (idKamar == null || idKamar.trim().isEmpty()) {
            throw new IllegalArgumentException("ID kamar tidak boleh kosong");
        }
        this.idKamar = idKamar.trim();
    }

    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public void setTanggalSewa(LocalDate tanggalSewa) {
        if (tanggalSewa == null) {
            throw new IllegalArgumentException("Tanggal sewa tidak boleh kosong");
        }
        this.tanggalSewa = tanggalSewa;
    }

    public int getDurasiSewa() {
        return durasiSewa;
    }

    public void setDurasiSewa(int durasiSewa) {
        if (durasiSewa <= 0) {
            throw new IllegalArgumentException("Durasi sewa harus lebih dari 0 bulan");
        }
        this.durasiSewa = durasiSewa;
    }

    public void ajukanSewa(User penyewa, SewaService service) throws SQLException {
        Sewa tersimpan = service.ajukanSewa(penyewa, idKamar, tanggalSewa, durasiSewa);
        idSewa = tersimpan.getIdSewa();
        idUserPenyewa = tersimpan.getIdUserPenyewa();
    }

    public void ubahSewa(User pemilik, SewaService service) throws SQLException {
        service.ubahSewa(pemilik, this);
    }

    public void batalkanSewa(User pemilik, SewaService service) throws SQLException {
        service.batalkanSewa(pemilik, idSewa);
    }
}

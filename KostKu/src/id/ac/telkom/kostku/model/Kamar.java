package id.ac.telkom.kostku.model;

import java.math.BigDecimal;

public class Kamar {

    private String idKamar;
    private String nomorKamar;
    private BigDecimal hargaPerBulan;
    private String deskripsi;
    private String statusKamar;
    private String statusSewa;
    private String idUserPemilik;

    // Constructor kosong
    public Kamar() {
    }

    // Constructor lengkap
    public Kamar(
            String idKamar,
            String nomorKamar,
            BigDecimal hargaPerBulan,
            String deskripsi,
            String statusKamar,
            String statusSewa,
            String idUserPemilik) {

        this.idKamar = idKamar;
        setNomorKamar(nomorKamar);
        setHargaPerBulan(hargaPerBulan);
        setDeskripsi(deskripsi);
        setStatusKamar(statusKamar);
        setStatusSewa(statusSewa);
        setIdUserPemilik(idUserPemilik);
    }

    // Getter dan Setter ID Kamar
    public String getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(String idKamar) {
        this.idKamar = idKamar;
    }

    // Getter dan Setter Nomor Kamar
    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nomor kamar tidak boleh kosong");
        }

        this.nomorKamar = nomorKamar;
    }

    // Getter dan Setter Harga Per Bulan
    public BigDecimal getHargaPerBulan() {
        return hargaPerBulan;
    }

    public void setHargaPerBulan(BigDecimal hargaPerBulan) {
        if (hargaPerBulan == null
                || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Harga kamar harus lebih dari 0");
        }

        this.hargaPerBulan = hargaPerBulan;
    }

    // Getter dan Setter Deskripsi
    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    // Getter dan Setter Status Kamar
    public String getStatusKamar() {
        return statusKamar;
    }

    public void setStatusKamar(String statusKamar) {
        if (statusKamar == null || statusKamar.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Status kamar tidak boleh kosong");
        }

        this.statusKamar = statusKamar;
    }

    // Getter dan Setter Status Sewa
    public String getStatusSewa() {
        return statusSewa;
    }

    public void setStatusSewa(String statusSewa) {
        this.statusSewa = statusSewa;
    }

    // Getter dan Setter ID Pemilik
    public String getIdUserPemilik() {
        return idUserPemilik;
    }

    public void setIdUserPemilik(String idUserPemilik) {
        if (idUserPemilik == null || idUserPemilik.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID pemilik tidak boleh kosong");
        }

        this.idUserPemilik = idUserPemilik;
    }
}

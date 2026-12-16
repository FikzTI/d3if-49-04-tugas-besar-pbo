package id.ac.telkom.kostku.model;

public class Fasilitas {

    private String idFasilitas;
    private String namaFasilitas;
    private String keterangan;

    // Constructor kosong
    public Fasilitas() {
    }

    // Constructor lengkap
    public Fasilitas(
            String idFasilitas,
            String namaFasilitas,
            String keterangan) {

        this.idFasilitas = idFasilitas;
        setNamaFasilitas(namaFasilitas);
        setKeterangan(keterangan);
    }

    // Getter dan Setter ID Fasilitas
    public String getIdFasilitas() {
        return idFasilitas;
    }

    public void setIdFasilitas(String idFasilitas) {
        this.idFasilitas = idFasilitas;
    }

    // Getter dan Setter Nama Fasilitas
    public String getNamaFasilitas() {
        return namaFasilitas;
    }

    public void setNamaFasilitas(String namaFasilitas) {
        if (namaFasilitas == null || namaFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama fasilitas tidak boleh kosong");
        }

        this.namaFasilitas = namaFasilitas;
    }

    // Getter dan Setter Keterangan
    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}

package id.ac.telkom.kostku.model;

public class KamarFasilitas {
    private String idKamar;
    private String idFasilitas;

    public KamarFasilitas() {
    }

    public KamarFasilitas(String idKamar, String idFasilitas) {
        setIdKamar(idKamar);
        setIdFasilitas(idFasilitas);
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

    public String getIdFasilitas() {
        return idFasilitas;
    }

    public void setIdFasilitas(String idFasilitas) {
        if (idFasilitas == null || idFasilitas.trim().isEmpty()) {
            throw new IllegalArgumentException("ID fasilitas tidak boleh kosong");
        }
        this.idFasilitas = idFasilitas.trim();
    }
}

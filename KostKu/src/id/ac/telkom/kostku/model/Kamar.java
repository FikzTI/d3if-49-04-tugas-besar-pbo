package id.ac.telkom.kostku.model;

import id.ac.telkom.kostku.service.KamarService;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Kamar implements Comparable<Kamar> {
    public static final String STATUS_KOSONG = "KOSONG";
    public static final String STATUS_TERISI = "TERISI";

    public static final String SEWA_TERSEDIA = "TERSEDIA";
    public static final String SEWA_MENUNGGU_PEMBAYARAN = "MENUNGGU_PEMBAYARAN";
    public static final String SEWA_MENUNGGU_VERIFIKASI = "MENUNGGU_VERIFIKASI";
    public static final String SEWA_AKTIF = "AKTIF";
    public static final String SEWA_SELESAI = "SELESAI";
    public static final String SEWA_DITOLAK = "DITOLAK";

    private String idKamar;
    private String nomorKamar;
    private BigDecimal hargaPerBulan;
    private String deskripsi;
    private String statusKamar;
    private String statusSewa;
    private String idUserPemilik;
    private List<Fasilitas> daftarFasilitas;

    public Kamar() {
        this.statusKamar = STATUS_KOSONG;
        this.statusSewa = SEWA_TERSEDIA;
        this.daftarFasilitas = new ArrayList<>();
    }

    public Kamar(String idKamar, String nomorKamar, BigDecimal hargaPerBulan,
            String deskripsi, String statusKamar, String statusSewa, String idUserPemilik) {
        this.idKamar = idKamar;
        setNomorKamar(nomorKamar);
        setHargaPerBulan(hargaPerBulan);
        setDeskripsi(deskripsi);
        setStatusKamar(statusKamar);
        setStatusSewa(statusSewa);
        setIdUserPemilik(idUserPemilik);
        this.daftarFasilitas = new ArrayList<>();
    }

    public boolean isTersediaUntukSewa() {
        return STATUS_KOSONG.equals(statusKamar)
                && (SEWA_TERSEDIA.equals(statusSewa) || SEWA_SELESAI.equals(statusSewa));
    }

    @Override
    public int compareTo(Kamar lain) {
        if (lain == null) {
            return -1;
        }
        if (this.hargaPerBulan == null && lain.hargaPerBulan == null) {
            return 0;
        }
        if (this.hargaPerBulan == null) {
            return 1;
        }
        if (lain.hargaPerBulan == null) {
            return -1;
        }
        int hasilHarga = this.hargaPerBulan.compareTo(lain.hargaPerBulan);
        if (hasilHarga != 0) {
            return hasilHarga;
        }
        if (this.nomorKamar == null && lain.nomorKamar == null) {
            return 0;
        }
        if (this.nomorKamar == null) {
            return 1;
        }
        return this.nomorKamar.compareToIgnoreCase(lain.nomorKamar);
    }

    public void tambahFasilitas(Fasilitas fasilitas) {
        if (fasilitas != null) {
            daftarFasilitas.add(fasilitas);
        }
    }

    public String getRingkasanFasilitas() {
        if (daftarFasilitas == null || daftarFasilitas.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarFasilitas.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(daftarFasilitas.get(i).getNamaFasilitas());
        }
        return sb.toString();
    }

    public String getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(String idKamar) {
        this.idKamar = idKamar;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor kamar tidak boleh kosong");
        }
        this.nomorKamar = nomorKamar.trim();
    }

    public BigDecimal getHargaPerBulan() {
        return hargaPerBulan;
    }

    public void setHargaPerBulan(BigDecimal hargaPerBulan) {
        if (hargaPerBulan == null || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga per bulan harus lebih dari 0");
        }
        this.hargaPerBulan = hargaPerBulan;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getStatusKamar() {
        return statusKamar;
    }

    public void setStatusKamar(String statusKamar) {
        if (!STATUS_KOSONG.equals(statusKamar) && !STATUS_TERISI.equals(statusKamar)) {
            throw new IllegalArgumentException("Status kamar harus KOSONG atau TERISI");
        }
        this.statusKamar = statusKamar;
    }

    public String getStatusSewa() {
        return statusSewa;
    }

    public void setStatusSewa(String statusSewa) {
        if (!SEWA_TERSEDIA.equals(statusSewa)
                && !SEWA_MENUNGGU_PEMBAYARAN.equals(statusSewa)
                && !SEWA_MENUNGGU_VERIFIKASI.equals(statusSewa)
                && !SEWA_AKTIF.equals(statusSewa)
                && !SEWA_SELESAI.equals(statusSewa)
                && !SEWA_DITOLAK.equals(statusSewa)) {
            throw new IllegalArgumentException("Status sewa kamar tidak valid");
        }
        this.statusSewa = statusSewa;
    }

    public String getIdUserPemilik() {
        return idUserPemilik;
    }

    public void setIdUserPemilik(String idUserPemilik) {
        if (idUserPemilik == null || idUserPemilik.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pemilik kamar tidak boleh kosong");
        }
        this.idUserPemilik = idUserPemilik.trim();
    }

    public List<Fasilitas> getDaftarFasilitas() {
        return daftarFasilitas;
    }

    public void setDaftarFasilitas(List<Fasilitas> daftarFasilitas) {
        if (daftarFasilitas == null) {
            this.daftarFasilitas = new ArrayList<>();
        } else {
            this.daftarFasilitas = daftarFasilitas;
        }
    }

    public void tambahKamar(User pemilik, KamarService service) throws SQLException {
        Kamar tersimpan = service.tambahKamar(pemilik, nomorKamar, hargaPerBulan, deskripsi);
        idKamar = tersimpan.getIdKamar();
        idUserPemilik = tersimpan.getIdUserPemilik();
    }

    public void ubahKamar(User pemilik, KamarService service) throws SQLException {
        service.ubahKamar(pemilik, idKamar, nomorKamar, hargaPerBulan, deskripsi);
    }

    public void hapusKamar(User pemilik, KamarService service) throws SQLException {
        service.hapusKamar(pemilik, idKamar);
    }

    public String lihatKamar() {
        return "Kamar " + nomorKamar + " | " + hargaPerBulan + "/bulan | " + statusKamar
                + " | " + statusSewa + " | Fasilitas: " + getRingkasanFasilitas();
    }
}

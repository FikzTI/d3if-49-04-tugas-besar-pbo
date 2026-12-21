package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.KamarFasilitasDAO;
import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.User;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class KamarService {
    private final KamarDAO kamarDAO;
    private final KamarFasilitasDAO kamarFasilitasDAO;
    private final SewaDAO sewaDAO;

    public KamarService(KamarDAO kamarDAO, KamarFasilitasDAO kamarFasilitasDAO, SewaDAO sewaDAO) {
        if (kamarDAO == null || kamarFasilitasDAO == null || sewaDAO == null) {
            throw new IllegalArgumentException("DAO kamar tidak boleh null");
        }
        this.kamarDAO = kamarDAO;
        this.kamarFasilitasDAO = kamarFasilitasDAO;
        this.sewaDAO = sewaDAO;
    }

    private void muatFasilitas(List<Kamar> daftarKamar) throws SQLException {
        for (int i = 0; i < daftarKamar.size(); i++) {
            Kamar k = daftarKamar.get(i);
            k.setDaftarFasilitas(kamarFasilitasDAO.cariFasilitasByKamar(k.getIdKamar()));
        }
    }

    public List<Kamar> cariSemuaKamar(boolean urutkanHarga) throws SQLException {
        List<Kamar> daftar = kamarDAO.cariSemua();
        muatFasilitas(daftar);
        if (urutkanHarga) {
            Collections.sort(daftar);
        }
        return daftar;
    }

    public List<Kamar> cariKamarTersedia(boolean urutkanHarga) throws SQLException {
        List<Kamar> daftar = kamarDAO.cariTersedia();
        muatFasilitas(daftar);
        if (urutkanHarga) {
            Collections.sort(daftar);
        }
        return daftar;
    }

    public Kamar cariKamarById(String idKamar) throws SQLException {
        Kamar kamar = kamarDAO.cariById(idKamar);
        if (kamar != null) {
            kamar.setDaftarFasilitas(kamarFasilitasDAO.cariFasilitasByKamar(kamar.getIdKamar()));
        }
        return kamar;
    }

    public Kamar tambahKamar(User pemilik, String nomorKamar, BigDecimal hargaPerBulan,
            String deskripsi) throws SQLException {
        AuthService.wajibPemilik(pemilik);

        if (kamarDAO.cariByNomorKamar(nomorKamar) != null) {
            throw new IllegalArgumentException("Nomor kamar '" + nomorKamar + "' sudah terdaftar");
        }

        Kamar kamar = new Kamar(
                null,
                nomorKamar,
                hargaPerBulan,
                deskripsi,
                Kamar.STATUS_KOSONG,
                Kamar.SEWA_TERSEDIA,
                pemilik.getIdUser());

        if (!kamarDAO.tambah(kamar)) {
            throw new SQLException("Gagal menambahkan data kamar");
        }
        return kamar;
    }

    public void ubahKamar(User pemilik, String idKamar, String nomorKamar,
            BigDecimal hargaPerBulan, String deskripsi) throws SQLException {
        AuthService.wajibPemilik(pemilik);

        Kamar kamar = kamarDAO.cariById(idKamar);
        if (kamar == null) {
            throw new IllegalArgumentException("Data kamar tidak ditemukan");
        }

        Kamar duplikat = kamarDAO.cariByNomorKamar(nomorKamar);
        if (duplikat != null && !duplikat.getIdKamar().equals(kamar.getIdKamar())) {
            throw new IllegalArgumentException("Nomor kamar '" + nomorKamar + "' sudah digunakan kamar lain");
        }

        kamar.setNomorKamar(nomorKamar);
        kamar.setHargaPerBulan(hargaPerBulan);
        kamar.setDeskripsi(deskripsi);

        if (!kamarDAO.ubah(kamar)) {
            throw new SQLException("Gagal mengubah data kamar");
        }
    }

    public void hapusKamar(User pemilik, String idKamar) throws SQLException {
        AuthService.wajibPemilik(pemilik);

        Kamar kamar = kamarDAO.cariById(idKamar);
        if (kamar == null) {
            throw new IllegalArgumentException("Data kamar tidak ditemukan");
        }
        if (Kamar.STATUS_TERISI.equals(kamar.getStatusKamar())) {
            throw new IllegalStateException("Kamar sedang terisi dan tidak dapat dihapus");
        }
        if (sewaDAO.kamarPunyaRiwayatSewa(idKamar)) {
            throw new IllegalStateException("Kamar tidak dapat dihapus karena sudah memiliki riwayat transaksi sewa");
        }

        if (!kamarDAO.hapus(idKamar)) {
            throw new SQLException("Gagal menghapus kamar");
        }
    }
}

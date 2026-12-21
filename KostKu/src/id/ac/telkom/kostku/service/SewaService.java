package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.SewaTanggalComparator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class SewaService {
    private final Connection connection;
    private final SewaDAO sewaDAO;
    private final KamarDAO kamarDAO;
    private final PembayaranDAO pembayaranDAO;
    private final PembayaranService pembayaranService;

    public SewaService(SewaDAO sewaDAO) {
        if (sewaDAO == null) {
            throw new IllegalArgumentException("SewaDAO tidak boleh kosong");
        }
        this.connection = null;
        this.sewaDAO = sewaDAO;
        this.kamarDAO = null;
        this.pembayaranDAO = null;
        this.pembayaranService = null;
    }

    public SewaService(Connection connection, SewaDAO sewaDAO, KamarDAO kamarDAO,
            PembayaranDAO pembayaranDAO, PembayaranService pembayaranService) {
        if (connection == null || sewaDAO == null || kamarDAO == null
                || pembayaranDAO == null || pembayaranService == null) {
            throw new IllegalArgumentException("Parameter SewaService tidak boleh null");
        }
        this.connection = connection;
        this.sewaDAO = sewaDAO;
        this.kamarDAO = kamarDAO;
        this.pembayaranDAO = pembayaranDAO;
        this.pembayaranService = pembayaranService;
    }

    private void validasiDurasi(int durasi) {
        if (durasi != 1 && durasi != 12) {
            throw new IllegalArgumentException("Durasi kontrak hanya tersedia 1 atau 12 bulan");
        }
    }

    public BigDecimal hitungTotalBiaya(BigDecimal hargaPerBulan, int durasi) {
        if (hargaPerBulan == null || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga kamar harus lebih dari 0");
        }
        validasiDurasi(durasi);
        return hargaPerBulan.multiply(BigDecimal.valueOf(durasi));
    }

    public Sewa ajukanSewa(User penyewa, String idKamar, LocalDate tanggalSewa, int durasiSewa)
            throws SQLException {
        AuthService.wajibPenyewa(penyewa);
        if (connection == null || kamarDAO == null || pembayaranService == null) {
            throw new IllegalStateException("Service sewa belum dikonfigurasi dengan koneksi lengkap");
        }
        validasiDurasi(durasiSewa);

        Kamar kamar = kamarDAO.cariById(idKamar);
        if (kamar == null) {
            throw new IllegalArgumentException("Kamar dengan ID " + idKamar + " tidak ditemukan");
        }
        if (!kamar.isTersediaUntukSewa()) {
            throw new IllegalStateException("Kamar " + kamar.getNomorKamar()
                    + " sedang tidak tersedia (Status: " + kamar.getStatusKamar()
                    + " / " + kamar.getStatusSewa() + ")");
        }

        Sewa sewaBaru = new Sewa(null, penyewa.getIdUser(), idKamar, tanggalSewa, durasiSewa);
        validasiSewa(sewaBaru);

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            if (!sewaDAO.tambah(sewaBaru)) {
                throw new SQLException("Gagal menyimpan transaksi sewa");
            }

            List<Pembayaran> jadwal = pembayaranService.buatJadwalPembayaran(sewaBaru, kamar.getHargaPerBulan());
            if (!pembayaranService.tambahJadwalPembayaran(jadwal)) {
                throw new SQLException("Gagal membentuk jadwal pembayaran termin");
            }

            kamarDAO.ubahStatus(kamar.getIdKamar(), Kamar.STATUS_KOSONG, Kamar.SEWA_MENUNGGU_PEMBAYARAN);

            connection.commit();
            return sewaBaru;
        } catch (Exception e) {
            connection.rollback();
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new SQLException(e.getMessage(), e);
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    public void selesaikanSewa(User pemilik, String idSewa) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        if (connection == null || kamarDAO == null || pembayaranDAO == null) {
            throw new IllegalStateException("Service sewa belum dikonfigurasi dengan koneksi lengkap");
        }

        Sewa sewa = cariSewaById(idSewa);
        if (sewa == null) {
            throw new IllegalArgumentException("Transaksi sewa tidak ditemukan");
        }

        Kamar kamar = kamarDAO.cariById(sewa.getIdKamar());
        if (kamar == null) {
            throw new IllegalArgumentException("Data kamar terkait tidak ditemukan");
        }

        // hanya sewa terbaru di kamar yang masih terisi (cegah sewa lama mengosongkan kamar)
        List<Sewa> riwayat = sewaDAO.cariByIdKamar(kamar.getIdKamar());
        if (!Kamar.STATUS_TERISI.equals(kamar.getStatusKamar()) || riwayat.isEmpty()
                || !riwayat.get(0).getIdSewa().equals(sewa.getIdSewa())) {
            throw new IllegalStateException("Sewa ini bukan sewa yang sedang berjalan");
        }

        List<Pembayaran> daftarBayar = pembayaranDAO.cariByIdSewa(idSewa);
        for (int i = 0; i < daftarBayar.size(); i++) {
            Pembayaran p = daftarBayar.get(i);
            if (!Pembayaran.VALID.equals(p.getStatusVerifikasi())) {
                throw new IllegalStateException(
                        "Masa sewa belum dapat diselesaikan karena termin ke-" + p.getTerminKe()
                                + " masih berstatus " + p.getStatusVerifikasi()
                                + ". Gunakan batalkan sewa jika transaksi dibatalkan.");
            }
        }

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            kamarDAO.ubahStatus(kamar.getIdKamar(), Kamar.STATUS_KOSONG, Kamar.SEWA_SELESAI);
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            throw new SQLException(e.getMessage(), e);
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    public void batalkanSewa(User pemilik, String idSewa) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        if (connection == null || kamarDAO == null || pembayaranDAO == null) {
            throw new IllegalStateException("Service sewa belum dikonfigurasi dengan koneksi lengkap");
        }

        Sewa sewa = cariSewaById(idSewa);
        if (sewa == null) {
            throw new IllegalArgumentException("Transaksi sewa tidak ditemukan");
        }

        List<Pembayaran> daftarBayar = pembayaranDAO.cariByIdSewa(idSewa);
        for (int i = 0; i < daftarBayar.size(); i++) {
            if (Pembayaran.VALID.equals(daftarBayar.get(i).getStatusVerifikasi())) {
                throw new IllegalStateException(
                        "Transaksi sewa yang sudah memiliki pembayaran VALID tidak dapat dibatalkan/dihapus.");
            }
        }

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            kamarDAO.ubahStatus(sewa.getIdKamar(), Kamar.STATUS_KOSONG, Kamar.SEWA_TERSEDIA);
            sewaDAO.hapus(idSewa);
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            throw new SQLException(e.getMessage(), e);
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    private void validasiSewa(Sewa sewa) {
        if (sewa == null) {
            throw new IllegalArgumentException("Data sewa tidak boleh kosong");
        }
        if (sewa.getIdUserPenyewa() == null || sewa.getIdUserPenyewa().trim().isEmpty()) {
            throw new IllegalArgumentException("ID penyewa tidak boleh kosong");
        }
        if (sewa.getIdKamar() == null || sewa.getIdKamar().trim().isEmpty()) {
            throw new IllegalArgumentException("ID kamar tidak boleh kosong");
        }
        if (sewa.getTanggalSewa() == null) {
            throw new IllegalArgumentException("Tanggal sewa tidak boleh kosong");
        }
        validasiDurasi(sewa.getDurasiSewa());
    }

    public boolean tambahSewa(Sewa sewa) throws SQLException {
        validasiSewa(sewa);
        return sewaDAO.tambah(sewa);
    }

    public List<Sewa> cariSemuaSewa() throws SQLException {
        return sewaDAO.cariSemua();
    }

    public List<Sewa> cariSemuaSewaTerurutTanggal() throws SQLException {
        List<Sewa> daftar = sewaDAO.cariSemua();
        Collections.sort(daftar, new SewaTanggalComparator());
        return daftar;
    }

    public List<Sewa> cariSewaByIdPenyewa(String idPenyewa) throws SQLException {
        List<Sewa> daftar = sewaDAO.cariByIdPenyewa(idPenyewa);
        Collections.sort(daftar, new SewaTanggalComparator());
        return daftar;
    }

    public Sewa cariSewaById(String idSewa) throws SQLException {
        if (idSewa == null || idSewa.trim().isEmpty()) {
            throw new IllegalArgumentException("ID sewa tidak boleh kosong");
        }
        return sewaDAO.cariById(idSewa);
    }

    // tanggal/durasi hanya boleh diubah sebelum ada pembayaran; jadwal termin dibuat ulang
    public void ubahSewa(User pemilik, Sewa sewa) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        validasiSewa(sewa);
        Sewa lama = cariSewaById(sewa.getIdSewa());
        if (lama == null || !lama.getIdKamar().equals(sewa.getIdKamar())
                || !lama.getIdUserPenyewa().equals(sewa.getIdUserPenyewa())) {
            throw new IllegalArgumentException("Sewa tidak ditemukan, atau kamar/penyewa diganti");
        }
        for (Pembayaran p : pembayaranDAO.cariByIdSewa(lama.getIdSewa())) {
            if (!Pembayaran.BELUM_DIBAYAR.equals(p.getStatusVerifikasi())) {
                throw new IllegalStateException("Sewa yang sudah ada pembayaran tidak dapat diubah");
            }
        }
        Kamar kamar = kamarDAO.cariById(lama.getIdKamar());

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            sewaDAO.ubah(sewa);
            pembayaranDAO.hapusByIdSewa(sewa.getIdSewa());
            pembayaranService.tambahJadwalPembayaran(
                    pembayaranService.buatJadwalPembayaran(sewa, kamar.getHargaPerBulan()));
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    public boolean hapusSewa(String idSewa) throws SQLException {
        if (idSewa == null || idSewa.trim().isEmpty()) {
            throw new IllegalArgumentException("ID sewa tidak boleh kosong");
        }
        return sewaDAO.hapus(idSewa);
    }
}

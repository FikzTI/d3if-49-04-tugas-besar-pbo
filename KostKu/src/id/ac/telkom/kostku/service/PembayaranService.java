package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.KamarDAO;
import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.dao.SewaDAO;
import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.model.User;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PembayaranService {
    private final Connection connection;
    private final PembayaranDAO pembayaranDAO;
    private final SewaDAO sewaDAO;
    private final KamarDAO kamarDAO;

    public PembayaranService(PembayaranDAO pembayaranDAO) {
        if (pembayaranDAO == null) {
            throw new IllegalArgumentException("PembayaranDAO tidak boleh null");
        }
        this.connection = null;
        this.pembayaranDAO = pembayaranDAO;
        this.sewaDAO = null;
        this.kamarDAO = null;
    }

    public PembayaranService(Connection connection, PembayaranDAO pembayaranDAO,
            SewaDAO sewaDAO, KamarDAO kamarDAO) {
        if (connection == null || pembayaranDAO == null || sewaDAO == null || kamarDAO == null) {
            throw new IllegalArgumentException("Parameter PembayaranService tidak boleh null");
        }
        this.connection = connection;
        this.pembayaranDAO = pembayaranDAO;
        this.sewaDAO = sewaDAO;
        this.kamarDAO = kamarDAO;
    }

    public List<Pembayaran> buatJadwalPembayaran(Sewa sewa, BigDecimal hargaPerBulan) {
        if (sewa == null) {
            throw new IllegalArgumentException("Data sewa tidak boleh kosong");
        }
        if (hargaPerBulan == null || hargaPerBulan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga per bulan harus lebih dari 0");
        }
        if (sewa.getIdSewa() == null || sewa.getIdSewa().trim().isEmpty()) {
            throw new IllegalArgumentException("Sewa harus disimpan terlebih dahulu agar memiliki ID");
        }
        if (sewa.getTanggalSewa() == null) {
            throw new IllegalArgumentException("Tanggal sewa tidak boleh kosong");
        }

        List<Pembayaran> jadwal = new ArrayList<>();
        LocalDate mulai = sewa.getTanggalSewa();

        if (sewa.getDurasiSewa() == 1) {
            jadwal.add(buatTermin(sewa.getIdSewa(), 1, 1, mulai, hargaPerBulan));
        } else if (sewa.getDurasiSewa() == 12) {
            jadwal.add(buatTermin(sewa.getIdSewa(), 1, 6, mulai, hargaPerBulan));
            jadwal.add(buatTermin(sewa.getIdSewa(), 2, 6, mulai.plusMonths(6), hargaPerBulan));
        } else {
            throw new IllegalArgumentException("Durasi kontrak yang tersedia hanya 1 atau 12 bulan");
        }
        return jadwal;
    }

    private Pembayaran buatTermin(String idSewa, int terminKe, int jumlahBulan,
            LocalDate jatuhTempo, BigDecimal hargaPerBulan) {
        Pembayaran tagihan = Pembayaran.untukJumlahBulan(jumlahBulan);
        tagihan.setIdSewa(idSewa);
        tagihan.setTerminKe(terminKe);
        tagihan.setTanggalJatuhTempo(jatuhTempo);
        tagihan.setNominal(tagihan.hitungNominal(hargaPerBulan, jumlahBulan));
        return tagihan;
    }

    public boolean tambahJadwalPembayaran(List<Pembayaran> jadwal) throws SQLException {
        if (jadwal == null || jadwal.isEmpty()) {
            throw new IllegalArgumentException("Jadwal pembayaran kosong");
        }
        for (int i = 0; i < jadwal.size(); i++) {
            if (!pembayaranDAO.tambah(jadwal.get(i))) {
                return false;
            }
        }
        return true;
    }

    public List<Pembayaran> cariByIdSewa(String idSewa) throws SQLException {
        validasiId(idSewa, "ID sewa");
        return pembayaranDAO.cariByIdSewa(idSewa);
    }

    public List<Pembayaran> cariByIdPenyewa(String idPenyewa) throws SQLException {
        validasiId(idPenyewa, "ID penyewa");
        return pembayaranDAO.cariByIdPenyewa(idPenyewa);
    }

    public List<Pembayaran> cariMenungguVerifikasi(User pemilik) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        return pembayaranDAO.cariByStatus(Pembayaran.PENDING);
    }

    public List<Pembayaran> cariSemua() throws SQLException {
        return pembayaranDAO.cariSemua();
    }

    public Pembayaran cariById(String idBayar) throws SQLException {
        validasiId(idBayar, "ID pembayaran");
        return pembayaranDAO.cariById(idBayar);
    }

    public String siapkanFileBukti(String idSewa, int terminKe, String inputPath) {
        if (inputPath == null || inputPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Path bukti pembayaran tidak boleh kosong");
        }
        String bersih = inputPath.trim().replace("\"", "");
        File fileSumber = new File(bersih);
        if (fileSumber.exists() && fileSumber.isFile()) {
            try {
                Path folderTujuan = Paths.get("uploads", "bukti");
                Files.createDirectories(folderTujuan);
                String namaAsli = fileSumber.getName();
                String ekstensi = "";
                int titik = namaAsli.lastIndexOf('.');
                if (titik >= 0) {
                    ekstensi = namaAsli.substring(titik);
                }
                String namaBaru = "sewa" + idSewa + "_termin" + terminKe + "_"
                        + System.currentTimeMillis() + ekstensi;
                Path tujuan = folderTujuan.resolve(namaBaru);
                Files.copy(fileSumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
                return "uploads/bukti/" + namaBaru;
            } catch (IOException e) {
                return bersih;
            }
        }
        return bersih;
    }

    public void unggahBuktiPembayaran(String idBayar, String pathBukti,
            BigDecimal nominalDibayar) throws SQLException {
        unggahBuktiPembayaranInternal(null, idBayar, pathBukti, nominalDibayar);
    }

    public void unggahBuktiPembayaran(User penyewa, String idBayar, String pathBukti,
            BigDecimal nominalDibayar) throws SQLException {
        AuthService.wajibPenyewa(penyewa);
        unggahBuktiPembayaranInternal(penyewa, idBayar, pathBukti, nominalDibayar);
    }

    private void unggahBuktiPembayaranInternal(User penyewa, String idBayar, String pathBukti,
            BigDecimal nominalDibayar) throws SQLException {
        Pembayaran pembayaran = cariById(idBayar);
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak ditemukan");
        }

        Sewa sewa = null;
        if (sewaDAO != null) {
            sewa = sewaDAO.cariById(pembayaran.getIdSewa());
            if (penyewa != null && (sewa == null || !sewa.getIdUserPenyewa().equals(penyewa.getIdUser()))) {
                throw new SecurityException("Anda tidak berhak mengunggah bukti untuk transaksi sewa ini.");
            }
        }

        // validasi dulu, baru salin berkas
        pembayaran.uploadBukti(pathBukti, LocalDateTime.now(), nominalDibayar);
        pembayaran.setBuktiBayar(
                siapkanFileBukti(pembayaran.getIdSewa(), pembayaran.getTerminKe(), pathBukti));

        if (connection == null || sewaDAO == null || kamarDAO == null) {
            if (!pembayaranDAO.ubah(pembayaran)) {
                throw new SQLException("Data bukti pembayaran gagal diperbarui");
            }
            return;
        }

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            if (!pembayaranDAO.ubah(pembayaran)) {
                throw new SQLException("Data bukti pembayaran gagal diperbarui");
            }

            if (sewa != null && pembayaran.getTerminKe() == 1) {
                Kamar kamar = kamarDAO.cariById(sewa.getIdKamar());
                if (kamar != null && !Kamar.STATUS_TERISI.equals(kamar.getStatusKamar())) {
                    kamarDAO.ubahStatus(kamar.getIdKamar(), Kamar.STATUS_KOSONG, Kamar.SEWA_MENUNGGU_VERIFIKASI);
                }
            }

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

    public void verifikasiPembayaran(String idBayar, boolean diterima,
            String keterangan) throws SQLException {
        verifikasiPembayaranInternal(idBayar, diterima, keterangan);
    }

    public void verifikasiPembayaran(User pemilik, String idBayar, boolean diterima,
            String keterangan) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        verifikasiPembayaranInternal(idBayar, diterima, keterangan);
    }

    private void verifikasiPembayaranInternal(String idBayar, boolean diterima,
            String keterangan) throws SQLException {
        Pembayaran pembayaran = cariById(idBayar);
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak ditemukan");
        }

        pembayaran.verifikasiPembayaran(diterima, keterangan);

        if (connection == null || sewaDAO == null || kamarDAO == null) {
            if (!pembayaranDAO.ubah(pembayaran)) {
                throw new SQLException("Status pembayaran gagal diperbarui");
            }
            return;
        }

        boolean autoCommitAwal = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            if (!pembayaranDAO.ubah(pembayaran)) {
                throw new SQLException("Status pembayaran gagal diperbarui");
            }

            Sewa sewa = sewaDAO.cariById(pembayaran.getIdSewa());
            if (sewa != null && pembayaran.getTerminKe() == 1) {
                if (diterima) {
                    kamarDAO.ubahStatus(sewa.getIdKamar(), Kamar.STATUS_TERISI, Kamar.SEWA_AKTIF);
                } else {
                    kamarDAO.ubahStatus(sewa.getIdKamar(), Kamar.STATUS_KOSONG, Kamar.SEWA_DITOLAK);
                }
            }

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

    public BigDecimal hitungTotalValidByIdSewa(String idSewa) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        List<Pembayaran> daftar = cariByIdSewa(idSewa);
        for (int i = 0; i < daftar.size(); i++) {
            Pembayaran p = daftar.get(i);
            if (Pembayaran.VALID.equals(p.getStatusVerifikasi())) {
                total = total.add(p.getNominal());
            }
        }
        return total;
    }

    public BigDecimal hitungTotalSeluruhPembayaranValid() throws SQLException {
        return pembayaranDAO.hitungTotalValid();
    }

    private void validasiId(String id, String nama) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(nama + " tidak boleh kosong");
        }
    }
}

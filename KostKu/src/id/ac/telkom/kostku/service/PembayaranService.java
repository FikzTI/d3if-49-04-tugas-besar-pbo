package id.ac.telkom.kostku.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.Sewa;

public class PembayaranService {
    private final PembayaranDAO pembayaranDAO;

    public PembayaranService(PembayaranDAO pembayaranDAO) {
        if (pembayaranDAO == null)
            throw new IllegalArgumentException("PembayaranDAO tidak boleh null");
        this.pembayaranDAO = pembayaranDAO;
    }

    public List<Pembayaran> buatJadwalPembayaran(Sewa sewa, BigDecimal hargaPerBulan) {
        if (sewa == null)
            throw new IllegalArgumentException("Data sewa tidak boleh kosong");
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
        BigDecimal nominal = hargaPerBulan.multiply(BigDecimal.valueOf(jumlahBulan));
        return new Pembayaran(null, idSewa, terminKe, jumlahBulan, jatuhTempo, nominal);
    }

    public boolean tambahJadwalPembayaran(List<Pembayaran> jadwal) throws SQLException {
        if (jadwal == null || jadwal.isEmpty())
            throw new IllegalArgumentException("Jadwal pembayaran kosong");
        for (Pembayaran pembayaran : jadwal) {
            if (!pembayaranDAO.tambah(pembayaran))
                return false;
        }
        return true;
    }

    public List<Pembayaran> cariByIdSewa(String idSewa) throws SQLException {
        validasiId(idSewa, "ID sewa");
        return pembayaranDAO.cariByIdSewa(idSewa);
    }

    public List<Pembayaran> cariSemua() throws SQLException {
        return pembayaranDAO.cariSemua();
    }

    public Pembayaran cariById(String idBayar) throws SQLException {
        validasiId(idBayar, "ID pembayaran");
        return pembayaranDAO.cariById(idBayar);
    }

    public void unggahBuktiPembayaran(String idBayar, String pathBukti,
            BigDecimal nominalDibayar) throws SQLException {
        Pembayaran pembayaran = cariById(idBayar);
        if (pembayaran == null)
            throw new IllegalArgumentException("Data pembayaran tidak ditemukan");
        pembayaran.unggahBuktiPembayaran(pathBukti, LocalDateTime.now(), nominalDibayar);
        if (!pembayaranDAO.ubah(pembayaran))
            throw new SQLException("Data bukti pembayaran gagal diperbarui");
    }

    public void verifikasiPembayaran(String idBayar, boolean diterima,
            String keterangan) throws SQLException {
        Pembayaran pembayaran = cariById(idBayar);
        if (pembayaran == null)
            throw new IllegalArgumentException("Data pembayaran tidak ditemukan");
        pembayaran.verifikasiPembayaran(diterima, keterangan);
        if (!pembayaranDAO.ubah(pembayaran))
            throw new SQLException("Status pembayaran gagal diperbarui");
    }

    public BigDecimal hitungTotalValidByIdSewa(String idSewa) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        for (Pembayaran p : cariByIdSewa(idSewa)) {
            if (Pembayaran.VALID.equals(p.getStatusVerifikasi()))
                total = total.add(p.getNominal());
        }
        return total;
    }

    public BigDecimal hitungTotalSeluruhPembayaranValid() throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        for (Pembayaran p : cariSemua()) {
            if (Pembayaran.VALID.equals(p.getStatusVerifikasi()))
                total = total.add(p.getNominal());
        }
        return total;
    }

    private void validasiId(String id, String nama) {
        if (id == null || id.trim().isEmpty())
            throw new IllegalArgumentException(nama + " tidak boleh kosong");
    }
}

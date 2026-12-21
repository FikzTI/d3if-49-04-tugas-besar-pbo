package id.ac.telkom.kostku.service;

import id.ac.telkom.kostku.dao.PembayaranDAO;
import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.User;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class LaporanService {
    private final PembayaranDAO pembayaranDAO;

    public LaporanService(PembayaranDAO pembayaranDAO) {
        if (pembayaranDAO == null) {
            throw new IllegalArgumentException("PembayaranDAO tidak boleh null");
        }
        this.pembayaranDAO = pembayaranDAO;
    }

    public List<Pembayaran> ambilPembayaranValid(User pemilik) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        return pembayaranDAO.cariByStatus(Pembayaran.VALID);
    }

    public BigDecimal hitungTotalPemasukanValid(User pemilik) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        return pembayaranDAO.hitungTotalValid();
    }

    public int hitungJumlahByStatus(User pemilik, String statusVerifikasi) throws SQLException {
        AuthService.wajibPemilik(pemilik);
        return pembayaranDAO.cariByStatus(statusVerifikasi).size();
    }
}

package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.Pembayaran;
import id.ac.telkom.kostku.model.PembayaranBulanan;
import id.ac.telkom.kostku.model.PembayaranTahunan;
import id.ac.telkom.kostku.util.IdUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {
    private final Connection connection;

    public PembayaranDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambah(Pembayaran pembayaran) throws SQLException {
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak boleh kosong");
        }

        String sql = "INSERT INTO PEMBAYARAN "
                + "(idSewa, terminKe, jumlahBulanDibayar, tanggalJatuhTempo, nominal, statusVerifikasi) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, IdUtil.konversiId(pembayaran.getIdSewa()));
            ps.setInt(2, pembayaran.getTerminKe());
            ps.setInt(3, pembayaran.getJumlahBulanDibayar());
            ps.setDate(4, java.sql.Date.valueOf(pembayaran.getTanggalJatuhTempo()));
            ps.setBigDecimal(5, pembayaran.getNominal());
            ps.setString(6, pembayaran.getStatusVerifikasi());

            int hasil = ps.executeUpdate();
            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        pembayaran.setIdBayar(String.valueOf(rs.getLong(1)));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public void hapusByIdSewa(String idSewa) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM PEMBAYARAN WHERE idSewa = ?")) {
            ps.setLong(1, IdUtil.konversiId(idSewa));
            ps.executeUpdate();
        }
    }

    public Pembayaran cariById(String idBayar) throws SQLException {
        String sql = "SELECT * FROM PEMBAYARAN WHERE idBayar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idBayar));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public List<Pembayaran> cariByIdSewa(String idSewa) throws SQLException {
        List<Pembayaran> daftar = new ArrayList<>();
        String sql = "SELECT * FROM PEMBAYARAN WHERE idSewa = ? ORDER BY terminKe";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idSewa));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(ubahKeObjek(rs));
                }
            }
        }
        return daftar;
    }

    public List<Pembayaran> cariByIdPenyewa(String idPenyewa) throws SQLException {
        List<Pembayaran> daftar = new ArrayList<>();
        String sql = "SELECT p.* FROM PEMBAYARAN p "
                + "INNER JOIN SEWA s ON p.idSewa = s.idSewa "
                + "WHERE s.idUser_penyewa = ? "
                + "ORDER BY p.idSewa DESC, p.terminKe ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idPenyewa));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(ubahKeObjek(rs));
                }
            }
        }
        return daftar;
    }

    public List<Pembayaran> cariByStatus(String statusVerifikasi) throws SQLException {
        List<Pembayaran> daftar = new ArrayList<>();
        String sql = "SELECT * FROM PEMBAYARAN WHERE statusVerifikasi = ? ORDER BY idBayar";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statusVerifikasi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(ubahKeObjek(rs));
                }
            }
        }
        return daftar;
    }

    public List<Pembayaran> cariSemua() throws SQLException {
        List<Pembayaran> daftar = new ArrayList<>();
        String sql = "SELECT * FROM PEMBAYARAN ORDER BY idBayar";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(ubahKeObjek(rs));
            }
        }
        return daftar;
    }

    public BigDecimal hitungTotalValid() throws SQLException {
        String sql = "SELECT COALESCE(SUM(nominal), 0) FROM PEMBAYARAN WHERE statusVerifikasi = 'VALID'";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public boolean ubah(Pembayaran pembayaran) throws SQLException {
        if (pembayaran == null) {
            throw new IllegalArgumentException("Data pembayaran tidak boleh kosong");
        }

        String sql = "UPDATE PEMBAYARAN SET tanggalBayar = ?, buktiBayar = ?, "
                + "statusVerifikasi = ?, keterangan = ? WHERE idBayar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (pembayaran.getTanggalBayar() == null) {
                ps.setNull(1, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(1, Timestamp.valueOf(pembayaran.getTanggalBayar()));
            }
            ps.setString(2, pembayaran.getBuktiBayar());
            ps.setString(3, pembayaran.getStatusVerifikasi());
            ps.setString(4, pembayaran.getKeterangan());
            ps.setLong(5, IdUtil.konversiId(pembayaran.getIdBayar()));
            return ps.executeUpdate() > 0;
        }
    }

    private Pembayaran ubahKeObjek(ResultSet rs) throws SQLException {
        Pembayaran pembayaran;
        if (rs.getInt("jumlahBulanDibayar") == 1) {
            pembayaran = new PembayaranBulanan();
        } else {
            pembayaran = new PembayaranTahunan();
        }
        pembayaran.setIdBayar(String.valueOf(rs.getLong("idBayar")));
        pembayaran.setIdSewa(String.valueOf(rs.getLong("idSewa")));
        pembayaran.setTerminKe(rs.getInt("terminKe"));
        pembayaran.setJumlahBulanDibayar(rs.getInt("jumlahBulanDibayar"));

        java.sql.Date jatuhTempo = rs.getDate("tanggalJatuhTempo");
        if (jatuhTempo != null) {
            pembayaran.setTanggalJatuhTempo(jatuhTempo.toLocalDate());
        }
        pembayaran.setNominal(rs.getBigDecimal("nominal"));

        Timestamp tanggal = rs.getTimestamp("tanggalBayar");
        if (tanggal != null) {
            pembayaran.setTanggalBayar(tanggal.toLocalDateTime());
        }
        pembayaran.setBuktiBayar(rs.getString("buktiBayar"));
        pembayaran.setStatusVerifikasi(rs.getString("statusVerifikasi"));
        pembayaran.setKeterangan(rs.getString("keterangan"));
        return pembayaran;
    }
}

package id.ac.telkom.kostku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

import id.ac.telkom.kostku.model.Pembayaran;

public class PembayaranDAO {

    private Connection connection;

    public PembayaranDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Koneksi database tidak boleh null");
        }

        this.connection = connection;
    }

    private long konversiId(String id) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "ID tidak boleh kosong");
        }

        try {
            long hasil = Long.parseLong(id.trim());

            if (hasil <= 0) {
                throw new IllegalArgumentException(
                        "ID harus lebih dari 0");
            }

            return hasil;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "ID harus berupa angka", e);
        }
    }

    public boolean tambah(Pembayaran pembayaran)
            throws SQLException {
        if (pembayaran == null) {
            throw new IllegalArgumentException(
                    "Data pembayaran tidak boleh kosong");
        }

        String sql = "INSERT INTO PEMBAYARAN "
                + "(idSewa, terminKe, jumlahBulanDibayar, "
                + "tanggalJatuhTempo, nominal, statusVerifikasi) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, konversiId(pembayaran.getIdSewa()));
            ps.setInt(2, pembayaran.getTerminKe());
            ps.setInt(3, pembayaran.getJumlahBulanDibayar());

            ps.setDate(4, java.sql.Date.valueOf(
                    pembayaran.getTanggalJatuhTempo()));

            ps.setBigDecimal(5, pembayaran.getNominal());

            ps.setString(
                    6, pembayaran.getStatusVerifikasi());

            int hasil = ps.executeUpdate();

            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        pembayaran.setIdBayar(
                                String.valueOf(rs.getLong(1)));
                    }
                }

                return true;
            }

            return false;
        }
    }

    public Pembayaran cariById(String idBayar)
            throws SQLException {

        String sql = "SELECT * FROM PEMBAYARAN "
                + "WHERE idBayar = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, konversiId(idBayar));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }

        return null;
    }

    public List<Pembayaran> cariByIdSewa(String idSewa)
            throws SQLException {

        List<Pembayaran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM PEMBAYARAN "
                + "WHERE idSewa = ? ORDER BY terminKe";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, konversiId(idSewa));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(ubahKeObjek(rs));
                }
            }
        }

        return daftar;
    }

    public List<Pembayaran> cariSemua()
            throws SQLException {

        List<Pembayaran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM PEMBAYARAN "
                + "ORDER BY idBayar";

        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(ubahKeObjek(rs));
            }
        }

        return daftar;
    }

    public boolean ubah(Pembayaran pembayaran)
            throws SQLException {
        if (pembayaran == null) {
            throw new IllegalArgumentException(
                    "Data pembayaran tidak boleh kosong");
        }

        String sql = "UPDATE PEMBAYARAN SET "
                + "tanggalBayar = ?, "
                + "buktiBayar = ?, "
                + "statusVerifikasi = ?, "
                + "keterangan = ? "
                + "WHERE idBayar = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            if (pembayaran.getTanggalBayar() == null) {
                ps.setNull(1, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(
                        1,
                        Timestamp.valueOf(pembayaran.getTanggalBayar()));
            }

            ps.setString(2, pembayaran.getBuktiBayar());
            ps.setString(3, pembayaran.getStatusVerifikasi());
            ps.setString(4, pembayaran.getKeterangan());

            ps.setLong(5, konversiId(pembayaran.getIdBayar()));

            return ps.executeUpdate() > 0;
        }
    }

    private Pembayaran ubahKeObjek(ResultSet rs)
            throws SQLException {

        Pembayaran pembayaran = new Pembayaran();

        pembayaran.setIdBayar(
                String.valueOf(rs.getLong("idBayar")));

        pembayaran.setIdSewa(
                String.valueOf(rs.getLong("idSewa")));

        pembayaran.setTerminKe(rs.getInt("terminKe"));

        pembayaran.setJumlahBulanDibayar(
                rs.getInt("jumlahBulanDibayar"));

        java.sql.Date jatuhTempo = rs.getDate("tanggalJatuhTempo");
        if (jatuhTempo != null) {
            pembayaran.setTanggalJatuhTempo(jatuhTempo.toLocalDate());
        }

        pembayaran.setNominal(rs.getBigDecimal("nominal"));

        Timestamp tanggal = rs.getTimestamp("tanggalBayar");

        if (tanggal != null) {
            pembayaran.setTanggalBayar(
                    tanggal.toLocalDateTime());
        }

        pembayaran.setBuktiBayar(
                rs.getString("buktiBayar"));

        pembayaran.setStatusVerifikasi(
                rs.getString("statusVerifikasi"));

        pembayaran.setKeterangan(
                rs.getString("keterangan"));

        return pembayaran;
    }
}

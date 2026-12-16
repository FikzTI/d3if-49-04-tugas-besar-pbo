package id.ac.telkom.kostku.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

import id.ac.telkom.kostku.model.Kamar;

public class KamarDAO {

    private Connection connection;

    public KamarDAO(Connection connection) {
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

    public boolean tambah(Kamar kamar) throws SQLException {

        if (kamar == null) {
            throw new IllegalArgumentException(
                    "Data kamar tidak boleh kosong");
        }

        String sql = "INSERT INTO KAMAR "
                + "(nomorKamar, hargaPerBulan, deskripsi, "
                + "statusKamar, statusSewa, idUser_pemilik) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, kamar.getNomorKamar());
            ps.setBigDecimal(2, kamar.getHargaPerBulan());
            ps.setString(3, kamar.getDeskripsi());
            ps.setString(4, kamar.getStatusKamar());
            ps.setString(5, kamar.getStatusSewa());
            ps.setLong(6, konversiId(kamar.getIdUserPemilik()));

            int hasil = ps.executeUpdate();

            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        kamar.setIdKamar(
                                String.valueOf(rs.getLong(1)));
                    }
                }

                return true;
            }

            return false;
        }
    }

    public List<Kamar> cariSemua() throws SQLException {

        List<Kamar> daftarKamar = new ArrayList<>();

        String sql = "SELECT * FROM KAMAR ORDER BY idKamar";

        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarKamar.add(ubahKeObjek(rs));
            }
        }

        return daftarKamar;
    }

    public Kamar cariById(String idKamar) throws SQLException {

        String sql = "SELECT * FROM KAMAR WHERE idKamar = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, konversiId(idKamar));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }

        return null;
    }

    public boolean ubah(Kamar kamar) throws SQLException {

        if (kamar == null) {
            throw new IllegalArgumentException(
                    "Data kamar tidak boleh kosong");
        }

        String sql = "UPDATE KAMAR SET "
                + "nomorKamar = ?, "
                + "hargaPerBulan = ?, "
                + "deskripsi = ?, "
                + "statusKamar = ?, "
                + "statusSewa = ?, "
                + "idUser_pemilik = ? "
                + "WHERE idKamar = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, kamar.getNomorKamar());
            ps.setBigDecimal(2, kamar.getHargaPerBulan());
            ps.setString(3, kamar.getDeskripsi());
            ps.setString(4, kamar.getStatusKamar());
            ps.setString(5, kamar.getStatusSewa());
            ps.setLong(6, konversiId(kamar.getIdUserPemilik()));
            ps.setLong(7, konversiId(kamar.getIdKamar()));

            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String idKamar) throws SQLException {

        String sql = "DELETE FROM KAMAR WHERE idKamar = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, konversiId(idKamar));

            return ps.executeUpdate() > 0;
        }
    }

    private Kamar ubahKeObjek(ResultSet rs) throws SQLException {

        Kamar kamar = new Kamar();

        kamar.setIdKamar(
                String.valueOf(rs.getLong("idKamar")));

        kamar.setNomorKamar(
                rs.getString("nomorKamar"));

        kamar.setHargaPerBulan(
                rs.getBigDecimal("hargaPerBulan"));

        kamar.setDeskripsi(
                rs.getString("deskripsi"));

        kamar.setStatusKamar(
                rs.getString("statusKamar"));

        kamar.setStatusSewa(
                rs.getString("statusSewa"));

        kamar.setIdUserPemilik(
                String.valueOf(rs.getLong("idUser_pemilik")));

        return kamar;
    }
}

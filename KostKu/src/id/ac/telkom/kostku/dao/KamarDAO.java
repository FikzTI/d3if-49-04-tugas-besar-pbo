package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.Kamar;
import id.ac.telkom.kostku.util.IdUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class KamarDAO {
    private final Connection connection;

    public KamarDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambah(Kamar kamar) throws SQLException {
        String sql = "INSERT INTO KAMAR (nomorKamar, hargaPerBulan, deskripsi, statusKamar, statusSewa, idUser_pemilik) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kamar.getNomorKamar());
            ps.setBigDecimal(2, kamar.getHargaPerBulan());
            ps.setString(3, kamar.getDeskripsi());
            ps.setString(4, kamar.getStatusKamar());
            ps.setString(5, kamar.getStatusSewa());
            ps.setLong(6, IdUtil.konversiId(kamar.getIdUserPemilik()));

            int hasil = ps.executeUpdate();
            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        kamar.setIdKamar(String.valueOf(rs.getLong(1)));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public List<Kamar> cariSemua() throws SQLException {
        List<Kamar> daftar = new ArrayList<>();
        String sql = "SELECT * FROM KAMAR ORDER BY idKamar";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(ubahKeObjek(rs));
            }
        }
        return daftar;
    }

    public List<Kamar> cariTersedia() throws SQLException {
        List<Kamar> daftar = new ArrayList<>();
        String sql = "SELECT * FROM KAMAR WHERE statusKamar = 'KOSONG' "
                + "AND statusSewa IN ('TERSEDIA', 'SELESAI') ORDER BY idKamar";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(ubahKeObjek(rs));
            }
        }
        return daftar;
    }

    public Kamar cariById(String idKamar) throws SQLException {
        String sql = "SELECT * FROM KAMAR WHERE idKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public Kamar cariByNomorKamar(String nomorKamar) throws SQLException {
        String sql = "SELECT * FROM KAMAR WHERE nomorKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nomorKamar.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public boolean ubah(Kamar kamar) throws SQLException {
        String sql = "UPDATE KAMAR SET nomorKamar = ?, hargaPerBulan = ?, deskripsi = ?, "
                + "statusKamar = ?, statusSewa = ? WHERE idKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, kamar.getNomorKamar());
            ps.setBigDecimal(2, kamar.getHargaPerBulan());
            ps.setString(3, kamar.getDeskripsi());
            ps.setString(4, kamar.getStatusKamar());
            ps.setString(5, kamar.getStatusSewa());
            ps.setLong(6, IdUtil.konversiId(kamar.getIdKamar()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahStatus(String idKamar, String statusKamar, String statusSewa) throws SQLException {
        String sql = "UPDATE KAMAR SET statusKamar = ?, statusSewa = ? WHERE idKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statusKamar);
            ps.setString(2, statusSewa);
            ps.setLong(3, IdUtil.konversiId(idKamar));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String idKamar) throws SQLException {
        String sql = "DELETE FROM KAMAR WHERE idKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            return ps.executeUpdate() > 0;
        }
    }

    private Kamar ubahKeObjek(ResultSet rs) throws SQLException {
        Kamar kamar = new Kamar();
        kamar.setIdKamar(String.valueOf(rs.getLong("idKamar")));
        kamar.setNomorKamar(rs.getString("nomorKamar"));
        kamar.setHargaPerBulan(rs.getBigDecimal("hargaPerBulan"));
        kamar.setDeskripsi(rs.getString("deskripsi"));
        kamar.setStatusKamar(rs.getString("statusKamar"));
        kamar.setStatusSewa(rs.getString("statusSewa"));
        kamar.setIdUserPemilik(String.valueOf(rs.getLong("idUser_pemilik")));
        return kamar;
    }
}

package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.util.IdUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KamarFasilitasDAO {
    private final Connection connection;

    public KamarFasilitasDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambah(String idKamar, String idFasilitas) throws SQLException {
        String sql = "INSERT INTO KAMAR_FASILITAS (idKamar, idFasilitas) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            ps.setLong(2, IdUtil.konversiId(idFasilitas));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String idKamar, String idFasilitas) throws SQLException {
        String sql = "DELETE FROM KAMAR_FASILITAS WHERE idKamar = ? AND idFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            ps.setLong(2, IdUtil.konversiId(idFasilitas));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sudahTerhubung(String idKamar, String idFasilitas) throws SQLException {
        String sql = "SELECT COUNT(*) FROM KAMAR_FASILITAS WHERE idKamar = ? AND idFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            ps.setLong(2, IdUtil.konversiId(idFasilitas));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Fasilitas> cariFasilitasByKamar(String idKamar) throws SQLException {
        List<Fasilitas> daftar = new ArrayList<>();
        String sql = "SELECT f.idFasilitas, f.namaFasilitas, f.keterangan "
                + "FROM FASILITAS f "
                + "INNER JOIN KAMAR_FASILITAS kf ON f.idFasilitas = kf.idFasilitas "
                + "WHERE kf.idKamar = ? "
                + "ORDER BY f.idFasilitas";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Fasilitas fasilitas = new Fasilitas();
                    fasilitas.setIdFasilitas(String.valueOf(rs.getLong("idFasilitas")));
                    fasilitas.setNamaFasilitas(rs.getString("namaFasilitas"));
                    fasilitas.setKeterangan(rs.getString("keterangan"));
                    daftar.add(fasilitas);
                }
            }
        }
        return daftar;
    }
}

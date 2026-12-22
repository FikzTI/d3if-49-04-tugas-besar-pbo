package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.Fasilitas;
import id.ac.telkom.kostku.util.IdUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FasilitasDAO {
    private final Connection connection;

    public FasilitasDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambah(Fasilitas fasilitas) throws SQLException {
        String sql = "INSERT INTO FASILITAS (namaFasilitas, keterangan) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fasilitas.getNamaFasilitas());
            ps.setString(2, fasilitas.getKeterangan());

            int hasil = ps.executeUpdate();
            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        fasilitas.setIdFasilitas(String.valueOf(rs.getLong(1)));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public List<Fasilitas> cariSemua() throws SQLException {
        List<Fasilitas> daftar = new ArrayList<>();
        String sql = "SELECT * FROM FASILITAS ORDER BY idFasilitas";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(ubahKeObjek(rs));
            }
        }
        return daftar;
    }

    public Fasilitas cariById(String idFasilitas) throws SQLException {
        String sql = "SELECT * FROM FASILITAS WHERE idFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idFasilitas));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public Fasilitas cariByNama(String namaFasilitas) throws SQLException {
        String sql = "SELECT * FROM FASILITAS WHERE namaFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, namaFasilitas.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public boolean ubah(Fasilitas fasilitas) throws SQLException {
        String sql = "UPDATE FASILITAS SET namaFasilitas = ?, keterangan = ? WHERE idFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, fasilitas.getNamaFasilitas());
            ps.setString(2, fasilitas.getKeterangan());
            ps.setLong(3, IdUtil.konversiId(fasilitas.getIdFasilitas()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String idFasilitas) throws SQLException {
        String sql = "DELETE FROM FASILITAS WHERE idFasilitas = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idFasilitas));
            return ps.executeUpdate() > 0;
        }
    }

    private Fasilitas ubahKeObjek(ResultSet rs) throws SQLException {
        Fasilitas fasilitas = new Fasilitas();
        fasilitas.setIdFasilitas(String.valueOf(rs.getLong("idFasilitas")));
        fasilitas.setNamaFasilitas(rs.getString("namaFasilitas"));
        fasilitas.setKeterangan(rs.getString("keterangan"));
        return fasilitas;
    }
}

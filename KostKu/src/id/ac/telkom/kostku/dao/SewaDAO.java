package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.Sewa;
import id.ac.telkom.kostku.util.IdUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SewaDAO {
    private final Connection connection;

    public SewaDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambah(Sewa sewa) throws SQLException {
        if (sewa == null) {
            throw new IllegalArgumentException("Data sewa tidak boleh kosong");
        }

        String sql = "INSERT INTO SEWA (idUser_penyewa, idKamar, tanggalSewa, durasiSewa) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, IdUtil.konversiId(sewa.getIdUserPenyewa()));
            ps.setLong(2, IdUtil.konversiId(sewa.getIdKamar()));
            ps.setDate(3, java.sql.Date.valueOf(sewa.getTanggalSewa()));
            ps.setInt(4, sewa.getDurasiSewa());

            int hasil = ps.executeUpdate();
            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        sewa.setIdSewa(String.valueOf(rs.getLong(1)));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public List<Sewa> cariSemua() throws SQLException {
        List<Sewa> daftarSewa = new ArrayList<>();
        String sql = "SELECT * FROM SEWA ORDER BY idSewa";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarSewa.add(ubahKeObjek(rs));
            }
        }
        return daftarSewa;
    }

    public List<Sewa> cariByIdPenyewa(String idPenyewa) throws SQLException {
        List<Sewa> daftarSewa = new ArrayList<>();
        String sql = "SELECT * FROM SEWA WHERE idUser_penyewa = ? ORDER BY idSewa DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idPenyewa));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarSewa.add(ubahKeObjek(rs));
                }
            }
        }
        return daftarSewa;
    }

    public List<Sewa> cariByIdKamar(String idKamar) throws SQLException {
        List<Sewa> daftarSewa = new ArrayList<>();
        String sql = "SELECT * FROM SEWA WHERE idKamar = ? ORDER BY idSewa DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarSewa.add(ubahKeObjek(rs));
                }
            }
        }
        return daftarSewa;
    }

    public Sewa cariById(String idSewa) throws SQLException {
        String sql = "SELECT * FROM SEWA WHERE idSewa = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idSewa));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public boolean kamarPunyaRiwayatSewa(String idKamar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SEWA WHERE idKamar = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idKamar));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean penyewaPunyaRiwayatSewa(String idPenyewa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SEWA WHERE idUser_penyewa = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idPenyewa));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean ubah(Sewa sewa) throws SQLException {
        if (sewa == null) {
            throw new IllegalArgumentException("Data sewa tidak boleh kosong");
        }

        String sql = "UPDATE SEWA SET idUser_penyewa = ?, idKamar = ?, tanggalSewa = ?, durasiSewa = ? "
                + "WHERE idSewa = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(sewa.getIdUserPenyewa()));
            ps.setLong(2, IdUtil.konversiId(sewa.getIdKamar()));
            ps.setDate(3, java.sql.Date.valueOf(sewa.getTanggalSewa()));
            ps.setInt(4, sewa.getDurasiSewa());
            ps.setLong(5, IdUtil.konversiId(sewa.getIdSewa()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(String idSewa) throws SQLException {
        String sql = "DELETE FROM SEWA WHERE idSewa = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idSewa));
            return ps.executeUpdate() > 0;
        }
    }

    private Sewa ubahKeObjek(ResultSet rs) throws SQLException {
        Sewa sewa = new Sewa();
        sewa.setIdSewa(String.valueOf(rs.getLong("idSewa")));
        sewa.setIdUserPenyewa(String.valueOf(rs.getLong("idUser_penyewa")));
        sewa.setIdKamar(String.valueOf(rs.getLong("idKamar")));

        java.sql.Date tanggal = rs.getDate("tanggalSewa");
        if (tanggal != null) {
            sewa.setTanggalSewa(tanggal.toLocalDate());
        }
        sewa.setDurasiSewa(rs.getInt("durasiSewa"));
        return sewa;
    }
}

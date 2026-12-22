package id.ac.telkom.kostku.dao;

import id.ac.telkom.kostku.model.PemilikKost;
import id.ac.telkom.kostku.model.Penyewa;
import id.ac.telkom.kostku.model.User;
import id.ac.telkom.kostku.util.IdUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AuthDAO {
    private final Connection connection;

    public AuthDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.connection = connection;
    }

    public boolean tambahUser(User user) throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("Data pengguna tidak boleh kosong");
        }

        String sql = "INSERT INTO USER (nama, email, password, noHp, roleUser, fotoUser) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getNama());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getNoHp());
            ps.setString(5, user.getRoleUser());
            ps.setString(6, user.getFotoUser());

            int hasil = ps.executeUpdate();
            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setIdUser(String.valueOf(rs.getLong(1)));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public User cariByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM USER WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public User cariById(String idUser) throws SQLException {
        String sql = "SELECT * FROM USER WHERE idUser = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idUser));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ubahKeObjek(rs);
                }
            }
        }
        return null;
    }

    public boolean cekEmailSudahAda(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USER WHERE email = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean cekEmailDipakaiUserLain(String email, String idUser) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USER WHERE email = ? AND idUser <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setLong(2, IdUtil.konversiId(idUser));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Penyewa> cariSemuaPenyewa() throws SQLException {
        List<Penyewa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM USER WHERE roleUser = 'PENYEWA' ORDER BY idUser";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User user = ubahKeObjek(rs);
                if (user instanceof Penyewa) {
                    daftar.add((Penyewa) user);
                }
            }
        }
        return daftar;
    }

    public boolean ubahProfil(User user) throws SQLException {
        String sql = "UPDATE USER SET nama = ?, email = ?, noHp = ?, fotoUser = ? WHERE idUser = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, user.getNama());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getNoHp());
            ps.setString(4, user.getFotoUser());
            ps.setLong(5, IdUtil.konversiId(user.getIdUser()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahPassword(String idUser, String passwordHash) throws SQLException {
        String sql = "UPDATE USER SET password = ? WHERE idUser = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, IdUtil.konversiId(idUser));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusPenyewa(String idUser) throws SQLException {
        String sql = "DELETE FROM USER WHERE idUser = ? AND roleUser = 'PENYEWA'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, IdUtil.konversiId(idUser));
            return ps.executeUpdate() > 0;
        }
    }

    private User ubahKeObjek(ResultSet rs) throws SQLException {
        String idUser = String.valueOf(rs.getLong("idUser"));
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String noHp = rs.getString("noHp");
        String roleUser = rs.getString("roleUser");
        String fotoUser = rs.getString("fotoUser");

        if (User.ROLE_PEMILIK.equals(roleUser)) {
            return new PemilikKost(idUser, nama, email, password, noHp, fotoUser);
        }
        return new Penyewa(idUser, nama, email, password, noHp, fotoUser);
    }
}

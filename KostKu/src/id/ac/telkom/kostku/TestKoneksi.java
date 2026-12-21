package id.ac.telkom.kostku;

import java.sql.Connection;
import id.ac.telkom.kostku.config.DatabaseConnection;

public class TestKoneksi {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: "
                    + connection.getCatalog());

        } catch (Exception e) {

            System.out.println("Koneksi database gagal!");
            System.out.println("Pesan: " + e.getMessage());

        }
    }
}

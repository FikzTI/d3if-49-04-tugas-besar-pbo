package id.ac.telkom.kostku;

import id.ac.telkom.kostku.config.DBConnection;
import id.ac.telkom.kostku.controller.AppContext;
import id.ac.telkom.kostku.util.ConsoleUI;
import id.ac.telkom.kostku.util.InputUtil;
import id.ac.telkom.kostku.view.MenuUtamaCLI;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        ConsoleUI.cetakInfoAwal();
        try (Connection connection = DBConnection.getConnection();
                Scanner scanner = new Scanner(System.in)) {

            ConsoleUI.tampilkanSukses("Koneksi ke database MySQL berhasil.");
            AppContext context = new AppContext(connection);
            InputUtil input = new InputUtil(scanner);

            MenuUtamaCLI menuUtama = new MenuUtamaCLI(context, input);
            menuUtama.mulai();

        } catch (SQLException e) {
            System.out.println();
            ConsoleUI.tampilkanError("Gagal terhubung ke database MySQL.");
            System.out.println("Detail: " + e.getMessage());
            System.out.println("Pastikan:");
            System.out.println("  1. MySQL Server sudah berjalan.");
            System.out.println("  2. Database 'kostku_db' sudah dibuat (jalankan database/schema.sql).");
            System.out.println("  3. File mysql-connector-j-*.jar tersedia di folder lib/.");
        }
    }
}

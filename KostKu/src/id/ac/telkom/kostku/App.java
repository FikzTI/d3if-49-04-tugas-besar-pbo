package id.ac.telkom.kostku;

import id.ac.telkom.kostku.config.DatabaseConnection;
import id.ac.telkom.kostku.view.KamarPanel;
import id.ac.telkom.kostku.view.FasilitasPanel;

import java.sql.Connection;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class App {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                Connection connection =
                        DatabaseConnection.getConnection();

                JFrame frame = new JFrame("KostKu");

                frame.setDefaultCloseOperation(
                        JFrame.EXIT_ON_CLOSE
                );

                frame.setSize(1000, 600);
                frame.setLocationRelativeTo(null);

                JTabbedPane tabbedPane = new JTabbedPane();

                tabbedPane.addTab(
                        "Data Kamar",
                        new KamarPanel(connection)
                );

                tabbedPane.addTab(
                        "Data Fasilitas",
                        new FasilitasPanel(connection)
                );

                frame.add(tabbedPane);

                frame.setVisible(true);

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        null,
                        "Gagal menjalankan aplikasi: "
                                + e.getMessage(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                );

                e.printStackTrace();
            }
        });
    }
}

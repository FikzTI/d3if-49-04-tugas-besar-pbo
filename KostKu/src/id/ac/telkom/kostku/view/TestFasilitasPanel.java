package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.config.DatabaseConnection;
import java.sql.Connection;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class TestFasilitasPanel {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection connection
                        = DatabaseConnection.getConnection();

                JFrame frame = new JFrame("KostKu - Data Fasilitas");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(800, 500);
                frame.setLocationRelativeTo(null);

                frame.setContentPane(
                        new FasilitasPanel(connection)
                );

                frame.setVisible(true);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal menjalankan FasilitasPanel: "
                        + e.getMessage()
                );
                e.printStackTrace();
            }
        });
    }
}

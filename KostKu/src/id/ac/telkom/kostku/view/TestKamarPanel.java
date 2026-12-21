package id.ac.telkom.kostku.view;

import id.ac.telkom.kostku.config.DatabaseConnection;
import java.sql.Connection;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class TestKamarPanel {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection connection = DatabaseConnection.getConnection();

                JFrame frame = new JFrame("KostKu - Data Kamar");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(1000, 600);
                frame.setLocationRelativeTo(null);
                frame.setContentPane(new KamarPanel(connection));
                frame.setVisible(true);

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal menjalankan KamarPanel: " + e.getMessage()
                );
                e.printStackTrace();
            }
        });
    }
}

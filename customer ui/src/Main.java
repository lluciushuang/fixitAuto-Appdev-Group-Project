import controller.LoginController;
import model.DataAccessObject;
import view.LoginView;
import javax.swing.*;

/**
 * Kelas utama untuk menjalankan aplikasi.
 * Bertanggung jawab untuk inisialisasi awal dan memulai UI Login.
 */
public class Main {
    public static void main(String[] args) {
        try {
            // Menggunakan look and feel dari sistem operasi agar tampilan lebih natural
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Menjalankan aplikasi di Event Dispatch Thread (EDT) Swing
        SwingUtilities.invokeLater(() -> {
            LoginView loginView = new LoginView();
            DataAccessObject model = new DataAccessObject();
            new LoginController(loginView, model);
            loginView.setVisible(true);
        });
    }
}

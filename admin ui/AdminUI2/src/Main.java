import controller.MainController;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(new FlatMacLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
            // Fallback ke L&F sistem jika gagal
        }

        // Jalankan aplikasi di Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new MainController().showMainFrame();
        });
    }
}
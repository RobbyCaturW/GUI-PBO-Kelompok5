
import javax.swing.*;
import view.MainFrame;

public class App {

    public static void main(String[] args) {
        // Optional: pakai look and feel sistem OS
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}

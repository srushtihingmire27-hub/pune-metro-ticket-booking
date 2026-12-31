package ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the Pune Metro Swing application.
 *
 * Run with:  java -cp out ui.MetroApp
 */
public final class MetroApp {

    private MetroApp() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the default Swing look and feel.
            }
            MetroBackend backend = new MetroBackend();
            MainFrame frame = new MainFrame(backend);
            frame.setVisible(true);
        });
    }
}

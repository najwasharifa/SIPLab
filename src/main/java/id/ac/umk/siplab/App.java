package id.ac.umk.siplab;

import id.ac.umk.siplab.view.LoginFrame;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* Gunakan tampilan Swing bawaan. */ }
            new LoginFrame().setVisible(true);
        });
    }
}

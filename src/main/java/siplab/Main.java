package siplab;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import siplab.view.LoginForm;

/**
 * Titik masuk aplikasi SIPLab.
 *   mvn compile exec:java            -> membuka GUI (form login)
 *   mvn compile exec:java -Dexec.args=demo  -> demo polymorphism di konsol (tanpa database)
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "demo".equalsIgnoreCase(args[0])) {
            DemoPolimorfisme.jalankan();
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // pakai look and feel bawaan bila tema sistem tidak tersedia
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}

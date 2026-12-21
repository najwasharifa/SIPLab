package siplab.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import siplab.dao.PetugasDao;
import siplab.model.Petugas;
import siplab.util.Sesi;
import siplab.util.Validasi;

public class LoginForm extends JFrame {

    private final PetugasDao petugasDao = new PetugasDao();
    private final JTextField tfUser = new JTextField(16);
    private final JPasswordField pfPass = new JPasswordField(16);

    public LoginForm() {
        super("SIPLab - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        JLabel judul = new JLabel("Sistem Informasi Peminjaman Alat Laboratorium");
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(judul, g);

        g.gridwidth = 1;
        g.gridy = 1; g.gridx = 0; p.add(new JLabel("Username"), g);
        g.gridx = 1; p.add(tfUser, g);
        g.gridy = 2; g.gridx = 0; p.add(new JLabel("Password"), g);
        g.gridx = 1; p.add(pfPass, g);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> login());
        g.gridy = 3; g.gridx = 1; g.anchor = GridBagConstraints.EAST;
        p.add(btnLogin, g);

        getRootPane().setDefaultButton(btnLogin);
        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            String user = Validasi.wajibIsi(tfUser.getText(), "Username");
            String pass = Validasi.wajibIsi(new String(pfPass.getPassword()), "Password");
            Petugas petugas = petugasDao.login(user, pass);
            if (petugas == null) {
                Ui.info(this, "Username atau password salah.");
                pfPass.setText("");
                return;
            }
            Sesi.setPetugas(petugas);
            new MenuUtama().setVisible(true);
            dispose();
        } catch (IllegalArgumentException | SQLException e) {
            Ui.error(this, e);
        }
    }
}

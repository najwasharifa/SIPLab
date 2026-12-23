package id.ac.umk.siplab.view;

import id.ac.umk.siplab.model.Petugas;
import id.ac.umk.siplab.service.LoginService;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JButton masuk = new JButton("Masuk");
    private final JLabel status = new JLabel(" ");
    private final LoginService service = new LoginService();

    public LoginFrame() {
        super("SIPLab — Login Petugas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        add(Tampilan.judul("SIPLab", "Sistem Informasi Peminjaman Alat Laboratorium"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.weightx = 1;
        g.anchor = GridBagConstraints.WEST; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 0, 5, 0);
        isi.add(new JLabel("Username"), g);
        g.gridy++; isi.add(username, g);
        g.gridy++; isi.add(new JLabel("Password"), g);
        g.gridy++; isi.add(password, g);
        g.gridy++; isi.add(status, g);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton keluar = new JButton("Keluar");
        tombol.add(keluar); tombol.add(masuk);
        g.gridy++; isi.add(tombol, g);
        add(isi, BorderLayout.CENTER);
        masuk.addActionListener(e -> autentikasi());
        keluar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(masuk);
        pack(); setMinimumSize(new Dimension(430, 290)); setLocationRelativeTo(null);
    }

    private void autentikasi() {
        String user = username.getText();
        char[] sandi = password.getPassword();
        masuk.setEnabled(false); status.setText("Menghubungi database...");
        new SwingWorker<Petugas, Void>() {
            @Override protected Petugas doInBackground() throws Exception {
                try { return service.login(user, sandi); }
                finally { Arrays.fill(sandi, '\0'); }
            }
            @Override protected void done() {
                masuk.setEnabled(true); status.setText(" ");
                try {
                    Petugas p = get();
                    if (p == null) {
                        status.setText("Username atau password salah.");
                        password.setText(""); password.requestFocusInWindow();
                    } else {
                        password.setText("");
                        dispose(); new MenuUtamaFrame(p).setVisible(true);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause();
                    Tampilan.pesanError(LoginFrame.this, cause instanceof Exception e ? e : ex);
                }
            }
        }.execute();
    }
}

package front;

import config.Session;
import dao.AuthDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.AkunPengguna;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private AuthDAO authDAO = new AuthDAO();

    public LoginFrame() {
        setTitle("Login — Udayana Medika");
        setSize(420, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // Judul
        JLabel lblTitle = new JLabel("<html><center><span style='font-size:18px; font-weight:bold; color:#0B2447;'>UDAYANA MEDIKA</span><br>"
                + "<span style='font-size:11px; color:#64748B;'>Sistem Informasi Pelayanan Klinik UNUD</span></center></html>", SwingConstants.CENTER);
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // Form Input
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 5, 6));
        formPanel.setBackground(Color.WHITE);

        formPanel.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(txtPassword);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Tombol Login & Daftar Pasien
        JPanel southPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        southPanel.setBackground(Color.WHITE);

        JButton btnLogin = new JButton("MASUK");
        btnLogin.setBackground(new Color(11, 36, 71));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 40));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin()); // biar bisa tekan Enter langsung

        JButton btnDaftar = new JButton("Belum punya akun? Daftar Pasien Baru");
        btnDaftar.setContentAreaFilled(false);
        btnDaftar.setBorderPainted(false);
        btnDaftar.setForeground(new Color(11, 132, 118));
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDaftar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDaftar.addActionListener(e -> bukaDialogDaftarPasien());

        southPanel.add(btnLogin);
        southPanel.add(btnDaftar);

        mainPanel.add(southPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void bukaDialogDaftarPasien() {
        JTextField fUser = new JTextField();
        JPasswordField fPass = new JPasswordField();
        JTextField fNama = new JTextField();
        JTextField fNik = new JTextField();
        JTextField fNim = new JTextField();
        JComboBox<String> cbJk = new JComboBox<>(new String[]{"L", "P"});
        JTextField fTglLahir = new JTextField("2005-01-01");
        JTextField fAlamat = new JTextField();
        JTextField fNoHp = new JTextField();
        JComboBox<String> cbKategori = new JComboBox<>(new String[]{"mahasiswa", "dosen", "tendik", "umum"});
        JTextField fAlergi = new JTextField();

        JPanel p = new JPanel(new GridLayout(11, 2, 8, 6));
        p.add(new JLabel("Username *:")); p.add(fUser);
        p.add(new JLabel("Password *:")); p.add(fPass);
        p.add(new JLabel("Nama Lengkap *:")); p.add(fNama);
        p.add(new JLabel("NIK *:")); p.add(fNik);
        p.add(new JLabel("NIM / NIP (Opsional):")); p.add(fNim);
        p.add(new JLabel("Jenis Kelamin:")); p.add(cbJk);
        p.add(new JLabel("Tgl Lahir (YYYY-MM-DD) *:")); p.add(fTglLahir);
        p.add(new JLabel("Alamat *:")); p.add(fAlamat);
        p.add(new JLabel("No. HP *:")); p.add(fNoHp);
        p.add(new JLabel("Kategori:")); p.add(cbKategori);
        p.add(new JLabel("Riwayat Alergi (Opsional):")); p.add(fAlergi);

        int ok = JOptionPane.showConfirmDialog(this, p, "Registrasi Pasien Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            String user = fUser.getText().trim();
            String pass = new String(fPass.getPassword()).trim();
            String nama = fNama.getText().trim();
            String nik = fNik.getText().trim();
            String tgl = fTglLahir.getText().trim();
            String alamat = fAlamat.getText().trim();
            String hp = fNoHp.getText().trim();

            if (user.isEmpty() || pass.isEmpty() || nama.isEmpty() || nik.isEmpty() || alamat.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field bertanda (*) wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!tgl.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Format tanggal lahir harus YYYY-MM-DD!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                authDAO.registerPasien(user, pass, nik, fNim.getText().trim(), nama,
                        cbJk.getSelectedItem().toString(), tgl, alamat, hp,
                        cbKategori.getSelectedItem().toString(), fAlergi.getText().trim());
                JOptionPane.showMessageDialog(this, "Registrasi berhasil! Silakan login dengan username '" + user + "'.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                txtUsername.setText(user);
                txtPassword.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Registrasi gagal (username/NIK mungkin sudah terdaftar): " + ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            AkunPengguna akun = authDAO.login(user, pass);
            if (akun != null) {
                Session.setUserAktif(akun);
                dispose();
                new MainFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}


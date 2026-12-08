package front.pasien;

import config.Session;
import dao.AntreanDAO;
import exception.KuotaPenuhException;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Pasien;

public class AmbilAntreanPanel extends JPanel {
    private JComboBox<String> cbPoli, cbDokter, cbPenjamin;
    private JTextField txtTanggal;
    private AntreanDAO antreanDAO = new AntreanDAO();
    private MainFrame mainFrame;

    public AmbilAntreanPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(MainFrame.BG_LIGHT);

        RoundedPanel cardForm = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardForm.setLayout(new BorderLayout(15, 15));
        cardForm.setPreferredSize(new Dimension(480, 410));
        cardForm.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel lblJudul = new JLabel("Pendaftaran Antrean Klinik", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudul.setForeground(MainFrame.TEAL_DARK);
        cardForm.add(lblJudul, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(8, 1, 5, 6));
        fields.setOpaque(false);

        fields.add(new JLabel("Pilih Poli Tujuan:"));
        cbPoli = new JComboBox<>();
        fields.add(cbPoli);

        fields.add(new JLabel("Pilih Dokter Praktik:"));
        cbDokter = new JComboBox<>();
        fields.add(cbDokter);

        fields.add(new JLabel("Tanggal Kunjungan (YYYY-MM-DD):"));
        txtTanggal = new JTextField(LocalDate.now().toString());
        fields.add(txtTanggal);

        fields.add(new JLabel("Metode Penjamin:"));
        cbPenjamin = new JComboBox<>(new String[]{"KTM", "BPJS", "UMUM"});
        fields.add(cbPenjamin);

        cardForm.add(fields, BorderLayout.CENTER);

        JButton btnDaftar = new JButton("AMBIL NOMOR ANTREAN");
        btnDaftar.setBackground(MainFrame.TEAL_DARK);
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnDaftar.setPreferredSize(new Dimension(0, 42));
        btnDaftar.setFocusPainted(false);
        btnDaftar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDaftar.addActionListener(e -> prosesDaftar());

        cardForm.add(btnDaftar, BorderLayout.SOUTH);
        add(cardForm);

        muatPoli();
        cbPoli.addActionListener(e -> muatDokter());
    }

    private void muatPoli() {
        try {
            cbPoli.removeAllItems();
            for (String p : antreanDAO.getDaftarPoli()) {
                cbPoli.addItem(p);
            }
            muatDokter();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error load poli: " + e.getMessage());
        }
    }

    private void muatDokter() {
        if (cbPoli.getSelectedItem() == null) return;
        String selected = cbPoli.getSelectedItem().toString();
        int poliId = Integer.parseInt(selected.split(" - ")[0]);

        try {
            cbDokter.removeAllItems();
            for (String d : antreanDAO.getDaftarDokterByPoli(poliId)) {
                cbDokter.addItem(d);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error load dokter: " + e.getMessage());
        }
    }

    private void prosesDaftar() {
        if (cbPoli.getSelectedItem() == null || cbDokter.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih poli dan dokter terlebih dahulu!");
            return;
        }

        Pasien pasien = (Pasien) Session.getUserAktif();
        int poliId = Integer.parseInt(cbPoli.getSelectedItem().toString().split(" - ")[0]);
        int dokterId = Integer.parseInt(cbDokter.getSelectedItem().toString().split(" - ")[0]);
        String tgl = txtTanggal.getText().trim();
        if (!tgl.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Format tanggal kunjungan harus YYYY-MM-DD (contoh: 2026-12-08)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String penjamin = cbPenjamin.getSelectedItem().toString();

        try {
            String noAntrean = antreanDAO.daftarAntrean(pasien.getPasienId(), dokterId, poliId, tgl, penjamin);
            JOptionPane.showMessageDialog(this,
                    "Pendaftaran Berhasil!\nNomor Antrean Anda: " + noAntrean + "\nTanggal: " + tgl,
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            mainFrame.pindahHalaman("Beranda");
        } catch (KuotaPenuhException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kuota Penuh", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mendaftar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

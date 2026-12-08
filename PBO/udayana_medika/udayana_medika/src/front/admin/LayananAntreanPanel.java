package front.admin;

import dao.AdminDAO;
import dao.AntreanDAO;
import exception.KuotaPenuhException;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class LayananAntreanPanel extends JPanel {
    private AdminDAO adminDAO = new AdminDAO();
    private AntreanDAO antreanDAO = new AntreanDAO();

    // Komponen Tab Antrean & Riwayat
    private JLabel lblSedangDipanggil;
    private JComboBox<String> cbFilterPoli, cbFilterStatus;
    private DefaultTableModel modelAntrean;
    private JTable tabelAntrean;
    private List<String[]> daftarKunjungan = new ArrayList<>();

    // Komponen Tab Walk-in
    private JTextField txtNama, txtNik, txtTglLahir, txtNoHp, txtNimNip, txtNoBpjs, txtTglKunjungan;
    private JComboBox<String> cbJk, cbPoliWalkIn, cbDokterWalkIn;
    private JLabel lblInfoKuota;

    public LayananAntreanPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(20, 28, 22, 28));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Antrean & Riwayat Kunjungan", buatPanelAntrean());
        tabs.addTab("Pendaftaran Walk-in Loket", buatPanelWalkIn());

        add(tabs, BorderLayout.CENTER);
        muatDataPoli();
        muatDataAntrean();
    }

    private JPanel buatPanelAntrean() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Baris Filter & Indikator Sedang Dipanggil
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterPanel.setOpaque(false);
        cbFilterPoli = new JComboBox<>(new String[]{"Semua Poli"});
        cbFilterStatus = new JComboBox<>(new String[]{"Semua Status", "Menunggu", "Diperiksa", "Selesai", "Batal"});
        JButton btnFilter = new JButton("Tampilkan");
        btnFilter.addActionListener(e -> muatDataAntrean());

        filterPanel.add(new JLabel("Poli:"));
        filterPanel.add(cbFilterPoli);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(cbFilterStatus);
        filterPanel.add(btnFilter);

        lblSedangDipanggil = new JLabel("Sedang Dipanggil: -");
        lblSedangDipanggil.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSedangDipanggil.setForeground(MainFrame.TEAL_DARK);

        topBar.add(filterPanel, BorderLayout.WEST);
        topBar.add(lblSedangDipanggil, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        // Tabel Antrean & Riwayat
        String[] kolom = {"Tanggal", "No. Antrean", "Nama Pasien", "Poli", "Dokter", "Status", "Diagnosa"};
        modelAntrean = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelAntrean = new JTable(modelAntrean);
        tabelAntrean.setRowHeight(32);
        card.add(new JScrollPane(tabelAntrean), BorderLayout.CENTER);

        // Tombol Aksi
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setOpaque(false);

        JButton btnDetail = new JButton("Lihat Detail Rekam Medis");
        btnDetail.addActionListener(e -> lihatDetailKunjungan());

        JButton btnBatal = new JButton("Batalkan Antrean");
        btnBatal.setBackground(new Color(220, 38, 38));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.addActionListener(e -> prosesUbahStatus("batal"));

        JButton btnPanggil = new JButton("Panggil Masuk Poli");
        btnPanggil.setBackground(MainFrame.TEAL_DARK);
        btnPanggil.setForeground(Color.WHITE);
        btnPanggil.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnPanggil.addActionListener(e -> prosesUbahStatus("diperiksa"));

        bottomBar.add(btnDetail);
        bottomBar.add(btnBatal);
        bottomBar.add(btnPanggil);
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buatPanelWalkIn() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel lblJudul = new JLabel("Form Pendaftaran Pasien Walk-in");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblInfoKuota = new JLabel("Sisa Kuota Hari Ini: -");
        lblInfoKuota.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblInfoKuota.setForeground(MainFrame.TEAL_DARK);
        head.add(lblJudul, BorderLayout.WEST);
        head.add(lblInfoKuota, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(10, 2, 14, 4));
        form.setOpaque(false);

        txtNama = new JTextField();
        txtNik = new JTextField();
        txtTglLahir = new JTextField("2004-01-01");
        cbJk = new JComboBox<>(new String[]{"L", "P"});
        txtNoHp = new JTextField();
        txtNimNip = new JTextField();
        txtNoBpjs = new JTextField();
        txtTglKunjungan = new JTextField(LocalDate.now().toString());
        cbPoliWalkIn = new JComboBox<>();
        cbDokterWalkIn = new JComboBox<>();

        cbPoliWalkIn.addActionListener(e -> updateDokterDanKuota());

        form.add(new JLabel("Nama Lengkap *:")); form.add(new JLabel("NIK:"));
        form.add(txtNama); form.add(txtNik);

        form.add(new JLabel("Tanggal Lahir (YYYY-MM-DD) *:")); form.add(new JLabel("Jenis Kelamin *:"));
        form.add(txtTglLahir); form.add(cbJk);

        form.add(new JLabel("No. HP *:")); form.add(new JLabel("NIM / NIP (opsional):"));
        form.add(txtNoHp); form.add(txtNimNip);

        form.add(new JLabel("No. BPJS (opsional):")); form.add(new JLabel("Tanggal Kunjungan:"));
        form.add(txtNoBpjs); form.add(txtTglKunjungan);

        form.add(new JLabel("Poli Tujuan *:")); form.add(new JLabel("Dokter Pemeriksa *:"));
        form.add(cbPoliWalkIn); form.add(cbDokterWalkIn);

        card.add(form, BorderLayout.CENTER);

        JButton btnDaftar = new JButton("Daftarkan & Buat Nomor Antrean");
        btnDaftar.setBackground(MainFrame.TEAL_DARK);
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDaftar.setPreferredSize(new Dimension(0, 40));
        btnDaftar.addActionListener(e -> simpanWalkIn());
        card.add(btnDaftar, BorderLayout.SOUTH);

        return card;
    }

    private void muatDataPoli() {
        try {
            for (String[] p : adminDAO.getSemuaPoli()) {
                cbFilterPoli.addItem(p[2]);
            }
            for (String item : antreanDAO.getDaftarPoli()) {
                cbPoliWalkIn.addItem(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error load poli: " + e.getMessage());
        }
    }

    private void updateDokterDanKuota() {
        if (cbPoliWalkIn.getSelectedItem() == null) return;
        try {
            int poliId = Integer.parseInt(cbPoliWalkIn.getSelectedItem().toString().split(" - ")[0]);
            cbDokterWalkIn.removeAllItems();
            for (String d : antreanDAO.getDaftarDokterByPoli(poliId)) {
                cbDokterWalkIn.addItem(d);
            }
            int[] kuota = adminDAO.cekKuotaPoli(poliId, txtTglKunjungan.getText().trim());
            lblInfoKuota.setText("Sisa Kuota: " + (kuota[0] - kuota[1]) + " dari " + kuota[0]);
        } catch (Exception ignored) {}
    }

    private void muatDataAntrean() {
        try {
            lblSedangDipanggil.setText("Sedang Dipanggil: " + adminDAO.getNomorDipanggil());
            modelAntrean.setRowCount(0);
            daftarKunjungan = adminDAO.getDaftarKunjungan(
                cbFilterPoli.getSelectedItem().toString(),
                cbFilterStatus.getSelectedItem().toString()
            );
            for (String[] r : daftarKunjungan) {
                modelAntrean.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5], r[6], r[7]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat antrean: " + e.getMessage());
        }
    }

    private void prosesUbahStatus(String statusBaru) {
        int row = tabelAntrean.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pasien pada tabel terlebih dahulu!");
            return;
        }
        String[] data = daftarKunjungan.get(row);
        if ("SELESAI".equals(data[6])) {
            JOptionPane.showMessageDialog(this, "Kunjungan ini sudah selesai diperiksa.");
            return;
        }
        try {
            adminDAO.ubahStatusAntrean(Integer.parseInt(data[0]), statusBaru);
            muatDataAntrean();
            if ("diperiksa".equals(statusBaru)) {
                JOptionPane.showMessageDialog(this, "Pasien " + data[2] + " (" + data[3] + ") berhasil dipanggil!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void lihatDetailKunjungan() {
        int row = tabelAntrean.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pasien terlebih dahulu!");
            return;
        }
        String[] d = daftarKunjungan.get(row);
        String pesan = "Tanggal : " + d[1] + "\n"
                     + "Pasien  : " + d[3] + " (" + d[2] + ")\n"
                     + "Poli    : " + d[4] + " - " + d[5] + "\n"
                     + "Status  : " + d[6] + "\n"
                     + "Keluhan : " + d[8] + "\n"
                     + "Diagnosa: " + d[7] + "\n"
                     + "Tindakan: " + d[9];
        JOptionPane.showMessageDialog(this, pesan, "Detail Kunjungan Pasien", JOptionPane.INFORMATION_MESSAGE);
    }

    private void simpanWalkIn() {
        if (txtNama.getText().trim().isEmpty() || txtNoHp.getText().trim().isEmpty() || cbDokterWalkIn.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Nama lengkap, no. HP, poli, dan dokter wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String tglLahir = txtTglLahir.getText().trim();
        String tglKunj = txtTglKunjungan.getText().trim();
        if (!tglLahir.matches("\\d{4}-\\d{2}-\\d{2}") || !tglKunj.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Format tanggal lahir dan tanggal kunjungan harus YYYY-MM-DD!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int poliId = Integer.parseInt(cbPoliWalkIn.getSelectedItem().toString().split(" - ")[0]);
            int dokterId = Integer.parseInt(cbDokterWalkIn.getSelectedItem().toString().split(" - ")[0]);
            String[] hasil = adminDAO.daftarWalkIn(
                txtNama.getText().trim(), txtNik.getText().trim(), tglLahir,
                cbJk.getSelectedItem().toString(), txtNoHp.getText().trim(),
                txtNimNip.getText().trim(), txtNoBpjs.getText().trim(),
                poliId, dokterId, tglKunj
            );
            JOptionPane.showMessageDialog(this,
                "Pendaftaran Walk-in Berhasil!\nNomor Antrean: " + hasil[0]
                + "\nUsername Login Pasien: " + hasil[1]
                + "\nPassword Default: 12345678",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            txtNama.setText(""); txtNik.setText(""); txtNoHp.setText(""); txtNimNip.setText(""); txtNoBpjs.setText("");
            updateDokterDanKuota();
            muatDataAntrean();
        } catch (KuotaPenuhException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kuota Penuh", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mendaftarkan pasien: " + e.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
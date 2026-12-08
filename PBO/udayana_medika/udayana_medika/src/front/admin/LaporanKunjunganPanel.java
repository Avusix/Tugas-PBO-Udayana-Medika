package front.admin;

import dao.AdminDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class LaporanKunjunganPanel extends JPanel {
    private AdminDAO adminDAO = new AdminDAO();
    private JTextField txtTglMulai, txtTglSelesai;
    private JComboBox<String> cbPoli;
    private JLabel lblTotal, lblSelesai, lblAktif, lblRujukan;
    private DefaultTableModel modelLaporan;
    private JTable tabelLaporan;

    public LaporanKunjunganPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(20, 28, 22, 28));

        // ==================== BAGIAN ATAS: FILTER PERIODE + RINGKASAN ====================
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        RoundedPanel filterCard = new RoundedPanel(16, Color.WHITE, new Color(229, 231, 235));
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        LocalDate hariIni = LocalDate.now();
        txtTglMulai = new JTextField(hariIni.withDayOfMonth(1).toString(), 10);
        txtTglSelesai = new JTextField(hariIni.toString(), 10);
        cbPoli = new JComboBox<>(new String[]{"Semua Poli"});

        JButton btnTampil = new JButton("Tampilkan Laporan");
        btnTampil.setBackground(MainFrame.TEAL_DARK);
        btnTampil.setForeground(Color.WHITE);
        btnTampil.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTampil.setFocusPainted(false);
        btnTampil.addActionListener(e -> muatLaporan());

        JButton btnCetak = new JButton("Cetak Tabel");
        btnCetak.addActionListener(e -> cetakTabel());

        filterCard.add(new JLabel("Periode:"));
        filterCard.add(txtTglMulai);
        filterCard.add(new JLabel("s/d"));
        filterCard.add(txtTglSelesai);
        filterCard.add(new JLabel("  Poli:"));
        filterCard.add(cbPoli);
        filterCard.add(btnTampil);
        filterCard.add(btnCetak);

        topSection.add(filterCard);
        topSection.add(Box.createVerticalStrut(14));

        // 4 Kartu Ringkasan Olahan
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        lblTotal = new JLabel("0");
        lblSelesai = new JLabel("0");
        lblAktif = new JLabel("0");
        lblRujukan = new JLabel("0");

        kpiGrid.add(buatKartuRingkasan("Total Kunjungan", lblTotal, MainFrame.TEAL_DARK));
        kpiGrid.add(buatKartuRingkasan("Selesai Diperiksa", lblSelesai, new Color(22, 163, 74)));
        kpiGrid.add(buatKartuRingkasan("Menunggu / Diperiksa", lblAktif, new Color(217, 119, 6)));
        kpiGrid.add(buatKartuRingkasan("Pasien Dirujuk", lblRujukan, new Color(29, 78, 216)));

        topSection.add(kpiGrid);
        add(topSection, BorderLayout.NORTH);

        // ==================== TABEL LAPORAN ====================
        RoundedPanel tableCard = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblJudul = new JLabel("Rincian Kunjungan Pasien");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        tableCard.add(lblJudul, BorderLayout.NORTH);

        String[] kolom = {"Tanggal", "No. Antrean", "Nama Pasien", "Poli", "Dokter", "Penjamin", "Status", "Diagnosa", "Rujukan"};
        modelLaporan = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelLaporan = new JTable(modelLaporan);
        tabelLaporan.setRowHeight(30);
        tabelLaporan.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tableCard.add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);

        muatPoli();
        muatLaporan();
    }

    private JPanel buatKartuRingkasan(String judul, JLabel lblAngka, Color warna) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new GridLayout(2, 1));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lJudul.setForeground(new Color(107, 114, 128));

        lblAngka.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblAngka.setForeground(warna);

        card.add(lJudul);
        card.add(lblAngka);
        return card;
    }

    private void muatPoli() {
        try {
            for (String[] p : adminDAO.getSemuaPoli()) {
                cbPoli.addItem(p[2]);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar poli: " + e.getMessage());
        }
    }

    private void muatLaporan() {
        String mulai = txtTglMulai.getText().trim();
        String selesai = txtTglSelesai.getText().trim();
        if (!mulai.matches("\\d{4}-\\d{2}-\\d{2}") || !selesai.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-01)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            modelLaporan.setRowCount(0);
            List<String[]> data = adminDAO.getLaporanKunjungan(mulai, selesai, cbPoli.getSelectedItem().toString());

            int total = data.size();
            int jmlSelesai = 0, jmlAktif = 0, jmlRujukan = 0;

            for (String[] row : data) {
                modelLaporan.addRow(row);
                if ("SELESAI".equals(row[6])) jmlSelesai++;
                else if ("MENUNGGU".equals(row[6]) || "DIPERIKSA".equals(row[6])) jmlAktif++;
                if (!"-".equals(row[8])) jmlRujukan++;
            }

            lblTotal.setText(String.valueOf(total));
            lblSelesai.setText(String.valueOf(jmlSelesai));
            lblAktif.setText(String.valueOf(jmlAktif));
            lblRujukan.setText(String.valueOf(jmlRujukan));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage());
        }
    }

    private void cetakTabel() {
        try {
            tabelLaporan.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + e.getMessage());
        }
    }
}

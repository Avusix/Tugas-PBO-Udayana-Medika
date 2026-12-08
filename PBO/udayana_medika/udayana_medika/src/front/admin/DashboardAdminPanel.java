package front.admin;

import config.Session;
import dao.AdminDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardAdminPanel extends JPanel {
    private JLabel lblAntreanHariIni, lblTotalPasien, lblObatMenipis;
    private DefaultTableModel modelObat, modelAntrean;
    private AdminDAO adminDAO = new AdminDAO();

    public DashboardAdminPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(16, 16));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(22, 28, 22, 28));

        // Bagian Atas: Sapaan + 3 Kartu KPI
        JPanel topPanel = new JPanel(new BorderLayout(0, 14));
        topPanel.setOpaque(false);

        JLabel lblSalam = new JLabel("Selamat datang, " + Session.getUserAktif().getNamaTampilan());
        lblSalam.setFont(new Font("SansSerif", Font.BOLD, 18));
        topPanel.add(lblSalam, BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 95));

        lblAntreanHariIni = new JLabel("0");
        lblTotalPasien = new JLabel("0");
        lblObatMenipis = new JLabel("0");

        kpiGrid.add(buatKartuKpi("Antrean Hari Ini", lblAntreanHariIni, "Pasien berkunjung hari ini", MainFrame.TEAL_DARK, Color.WHITE));
        kpiGrid.add(buatKartuKpi("Jumlah Pasien", lblTotalPasien, "Total pasien terdaftar", MainFrame.TEAL_DARK, Color.WHITE));
        kpiGrid.add(buatKartuKpi("Obat Stok Menipis", lblObatMenipis, "Stok di bawah 15 unit", new Color(194, 65, 12), new Color(255, 247, 237)));

        topPanel.add(kpiGrid, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Bagian Tengah: Tabel Antrean Terbaru (Kiri) & Obat Stok Menipis (Kanan)
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        centerGrid.setOpaque(false);

        // Panel Antrean Terbaru
        RoundedPanel cardAntrean = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardAntrean.setLayout(new BorderLayout(10, 10));
        cardAntrean.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel headAntrean = new JPanel(new BorderLayout());
        headAntrean.setOpaque(false);
        JLabel lblJudulAntrean = new JLabel("Antrean Terbaru");
        lblJudulAntrean.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton btnKelola = new JButton("Kelola Antrean ->");
        btnKelola.addActionListener(e -> mainFrame.pindahHalaman("Layanan & Antrean"));
        headAntrean.add(lblJudulAntrean, BorderLayout.WEST);
        headAntrean.add(btnKelola, BorderLayout.EAST);
        cardAntrean.add(headAntrean, BorderLayout.NORTH);

        modelAntrean = new DefaultTableModel(new String[]{"No. Antrean", "Nama Pasien", "Poli", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelAntrean = new JTable(modelAntrean);
        tabelAntrean.setRowHeight(30);
        cardAntrean.add(new JScrollPane(tabelAntrean), BorderLayout.CENTER);

        // Panel Obat Stok Menipis
        RoundedPanel cardObat = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardObat.setLayout(new BorderLayout(10, 10));
        cardObat.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel headObat = new JPanel(new BorderLayout());
        headObat.setOpaque(false);
        JLabel lblJudulObat = new JLabel("Obat Stok Menipis");
        lblJudulObat.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton btnRestok = new JButton("Restok Obat ->");
        btnRestok.addActionListener(e -> mainFrame.pindahHalaman("Master Data"));
        headObat.add(lblJudulObat, BorderLayout.WEST);
        headObat.add(btnRestok, BorderLayout.EAST);
        cardObat.add(headObat, BorderLayout.NORTH);

        modelObat = new DefaultTableModel(new String[]{"Nama Obat", "Sisa Stok"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelObat = new JTable(modelObat);
        tabelObat.setRowHeight(30);
        cardObat.add(new JScrollPane(tabelObat), BorderLayout.CENTER);

        centerGrid.add(cardAntrean);
        centerGrid.add(cardObat);
        add(centerGrid, BorderLayout.CENTER);

        muatDashboard();
    }

    private JPanel buatKartuKpi(String judul, JLabel lblAngka, String ket, Color warnaTeks, Color warnaBg) {
        RoundedPanel card = new RoundedPanel(16, warnaBg, new Color(229, 231, 235));
        card.setLayout(new GridLayout(3, 1));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lJudul.setForeground(new Color(107, 114, 128));

        lblAngka.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblAngka.setForeground(warnaTeks);

        JLabel lKet = new JLabel(ket);
        lKet.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lKet.setForeground(new Color(156, 163, 175));

        card.add(lJudul);
        card.add(lblAngka);
        card.add(lKet);
        return card;
    }

    private void muatDashboard() {
        try {
            int jmlAntrean = adminDAO.hitungAntreanHariIni();
            int jmlPasien = adminDAO.hitungTotalPasien();
            int jmlObatLow = adminDAO.hitungObatMenipis();

            lblAntreanHariIni.setText(String.valueOf(jmlAntrean));
            lblTotalPasien.setText(String.valueOf(jmlPasien));
            lblObatMenipis.setText(String.valueOf(jmlObatLow));

            modelAntrean.setRowCount(0);
            List<String[]> antrean = adminDAO.getDaftarKunjungan("Semua Poli", "Semua Status");
            int batas = Math.min(antrean.size(), 10);
            for (int i = 0; i < batas; i++) {
                String[] r = antrean.get(i);
                modelAntrean.addRow(new Object[]{r[2], r[3], r[4], r[6]});
            }

            modelObat.setRowCount(0);
            for (String[] o : adminDAO.getObatMenipis()) {
                modelObat.addRow(o);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        }
    }
}
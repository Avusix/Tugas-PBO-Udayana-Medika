package front.dokter;

import config.Session;
import dao.DokterDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Dokter;

public class AntreanDokterPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable tabel;
    private JTextField txtCari;
    private JComboBox<String> cbStatus;
    private JLabel lblValTotal, lblValMenunggu, lblValSelesai;
    private DokterDAO dokterDAO = new DokterDAO();
    private MainFrame mainFrame;
    private Dokter dokter;

    public AntreanDokterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.dokter = (Dokter) Session.getUserAktif();

        setLayout(new BorderLayout(16, 16));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        JPanel subHeader = new JPanel(new BorderLayout());
        subHeader.setOpaque(false);
        JLabel lblPoli = new JLabel(dokter.getSpesialisasi());
        lblPoli.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblPoli.setForeground(new Color(17, 24, 39));

        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel lblTanggal = new JLabel(tgl);
        lblTanggal.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTanggal.setForeground(new Color(107, 114, 128));

        subHeader.add(lblPoli, BorderLayout.WEST);
        subHeader.add(lblTanggal, BorderLayout.EAST);
        topSection.add(subHeader);
        topSection.add(Box.createVerticalStrut(14));

        // Kartu KPI
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        lblValTotal = new JLabel("0");
        lblValMenunggu = new JLabel("0");
        lblValSelesai = new JLabel("0");

        kpiGrid.add(buatKpiCard("Total Antrean", lblValTotal, MainFrame.TEAL_DARK, new Color(240, 253, 250)));
        kpiGrid.add(buatKpiCard("Menunggu", lblValMenunggu, new Color(217, 119, 6), new Color(254, 243, 199)));
        kpiGrid.add(buatKpiCard("Selesai", lblValSelesai, new Color(22, 163, 74), new Color(220, 252, 231)));

        topSection.add(kpiGrid);
        add(topSection, BorderLayout.NORTH);

        // Kartu Tabel Antrean
        RoundedPanel cardTable = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardTable.setLayout(new BorderLayout(12, 12));
        cardTable.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setOpaque(false);

        txtCari = new JTextField();
        txtCari.setToolTipText("Ketik nama pasien atau nomor antrean lalu tekan Enter");
        txtCari.addActionListener(e -> muatData());

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setOpaque(false);

        cbStatus = new JComboBox<>(new String[]{"Semua Status", "Menunggu", "Diperiksa", "Selesai"});
        cbStatus.addActionListener(e -> muatData());

        JButton btnMuatUlang = new JButton("Muat Ulang");
        btnMuatUlang.setBackground(Color.WHITE);
        btnMuatUlang.setForeground(MainFrame.TEAL_DARK);
        btnMuatUlang.setFocusPainted(false);
        btnMuatUlang.addActionListener(e -> {
            txtCari.setText("");
            cbStatus.setSelectedIndex(0);
            muatData();
        });

        JButton btnPeriksa = new JButton("Periksa Pasien  →");
        btnPeriksa.setBackground(MainFrame.TEAL_DARK);
        btnPeriksa.setForeground(Color.WHITE);
        btnPeriksa.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnPeriksa.setFocusPainted(false);
        btnPeriksa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPeriksa.addActionListener(e -> prosesMulaiPeriksa());

        rightControls.add(cbStatus);
        rightControls.add(btnMuatUlang);
        rightControls.add(btnPeriksa);

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(rightControls, BorderLayout.EAST);
        cardTable.add(filterBar, BorderLayout.NORTH);

        String[] kolom = {"ID", "No. Antrean", "Nama Pasien", "Umur", "Jam Datang", "Penjamin", "Status", "PasienID"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabel = new JTable(tableModel);
        tabel.setRowHeight(34);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabel.getColumnModel().getColumn(0).setMinWidth(0);
        tabel.getColumnModel().getColumn(0).setMaxWidth(0);
        tabel.getColumnModel().getColumn(7).setMinWidth(0);
        tabel.getColumnModel().getColumn(7).setMaxWidth(0);

        cardTable.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(cardTable, BorderLayout.CENTER);

        muatData();
    }

    private JPanel buatKpiCard(String judul, JLabel lblAngka, Color warnaAngka, Color warnaBgIkon) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel badge = new JLabel("●", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warnaBgIkon);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setPreferredSize(new Dimension(40, 40));
        badge.setForeground(warnaAngka);
        badge.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTitle.setForeground(new Color(107, 114, 128));

        lblAngka.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblAngka.setForeground(warnaAngka);

        teks.add(lblTitle);
        teks.add(lblAngka);

        card.add(badge, BorderLayout.WEST);
        card.add(teks, BorderLayout.CENTER);
        return card;
    }

    private void muatData() {
        try {
            int[] stats = dokterDAO.getStatistikAntrean(dokter.getDokterId());
            lblValTotal.setText(String.valueOf(stats[0]));
            lblValMenunggu.setText(String.valueOf(stats[1]));
            lblValSelesai.setText(String.valueOf(stats[2]));

            tableModel.setRowCount(0);
            List<String[]> list = dokterDAO.getAntreanDokter(
                    dokter.getDokterId(),
                    txtCari.getText(),
                    cbStatus.getSelectedItem().toString()
            );
            for (String[] row : list) {
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat antrean: " + e.getMessage());
        }
    }

    private void prosesMulaiPeriksa() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris pasien pada tabel terlebih dahulu!");
            return;
        }
        String status = tableModel.getValueAt(row, 6).toString();
        if ("SELESAI".equals(status)) {
            JOptionPane.showMessageDialog(this, "Pasien ini sudah selesai diperiksa.");
            return;
        }

        int kunjunganId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String noAntrean = tableModel.getValueAt(row, 1).toString();
        String namaPasien = tableModel.getValueAt(row, 2).toString();
        String umur = tableModel.getValueAt(row, 3).toString();
        int pasienId = Integer.parseInt(tableModel.getValueAt(row, 7).toString());

        try {
            dokterDAO.mulaiPeriksaPasien(kunjunganId);
            mainFrame.setHalaman(new FormPemeriksaanPanel(mainFrame, kunjunganId, pasienId, noAntrean, namaPasien, umur));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memanggil pasien: " + e.getMessage());
        }
    }
}
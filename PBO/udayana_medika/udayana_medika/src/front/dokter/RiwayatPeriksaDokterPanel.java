package front.dokter;

import config.Session;
import dao.DokterDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Dokter;

public class RiwayatPeriksaDokterPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable tabel;
    private JTextField txtCari;
    private DokterDAO dokterDAO = new DokterDAO();
    private Dokter dokter;
    private List<String[]> daftarRiwayat = new ArrayList<>();

    public RiwayatPeriksaDokterPanel() {
        this.dokter = (Dokter) Session.getUserAktif();
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedPanel cardTable = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardTable.setLayout(new BorderLayout(12, 12));
        cardTable.setBorder(new EmptyBorder(20, 22, 20, 22));

        // Header + Pencarian + Tombol Detail
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JLabel lblJudul = new JLabel("Riwayat Pasien yang Telah Diperiksa");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblJudul.setForeground(new Color(17, 24, 39));
        topPanel.add(lblJudul, BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setOpaque(false);

        txtCari = new JTextField();
        txtCari.setToolTipText("Cari nama pasien, no. antrean, atau diagnosa lalu tekan Enter");
        txtCari.addActionListener(e -> muatData());

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData());

        JButton btnReset = new JButton("Muat Ulang");
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            muatData();
        });

        JButton btnDetail = new JButton("Lihat Detail Pemeriksaan");
        btnDetail.setBackground(MainFrame.TEAL_DARK);
        btnDetail.setForeground(Color.WHITE);
        btnDetail.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDetail.setFocusPainted(false);
        btnDetail.addActionListener(e -> tampilkanDetail());

        rightBtns.add(btnCari);
        rightBtns.add(btnReset);
        rightBtns.add(btnDetail);

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(rightBtns, BorderLayout.EAST);
        topPanel.add(filterBar, BorderLayout.CENTER);

        cardTable.add(topPanel, BorderLayout.NORTH);

        String[] kolom = {"Tanggal", "No. Antrean", "Nama Pasien", "Keluhan", "Diagnosa", "Tindakan", "Rujukan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabel = new JTable(tableModel);
        tabel.setRowHeight(32);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        cardTable.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(cardTable, BorderLayout.CENTER);
        muatData();
    }

    private void muatData() {
        try {
            tableModel.setRowCount(0);
            daftarRiwayat = dokterDAO.getRiwayatPeriksaDokter(dokter.getDokterId(), txtCari.getText());
            for (String[] row : daftarRiwayat) {
                tableModel.addRow(new Object[]{row[0], row[1], row[2], row[3], row[4], row[5], row[6]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat pemeriksaan: " + e.getMessage());
        }
    }

    private void tampilkanDetail() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris riwayat pemeriksaan terlebih dahulu!");
            return;
        }
        String[] d = daftarRiwayat.get(row);
        String detail = "====================================================\n"
                + "          DETAIL REKAM PEMERIKSAAN PASIEN\n"
                + "====================================================\n"
                + "Tanggal        : " + d[0] + "\n"
                + "No. Antrean    : " + d[1] + "\n"
                + "Nama Pasien    : " + d[2] + "\n"
                + "Tekanan Darah  : " + d[7] + " mmHg\n"
                + "Suhu Tubuh     : " + d[8] + " °C\n"
                + "Keluhan        : " + d[3] + "\n"
                + "Diagnosa       : " + d[4] + "\n"
                + "Tindakan       : " + d[5] + "\n"
                + "Catatan Dokter : " + d[9] + "\n"
                + "Status Rujukan : " + d[6] + "\n\n"
                + "--- E-RESEP OBAT ---\n"
                + d[10];

        JTextArea area = new JTextArea(detail, 18, 52);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detail Pemeriksaan", JOptionPane.PLAIN_MESSAGE);
    }
}

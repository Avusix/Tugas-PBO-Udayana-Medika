package front.pasien;

import config.Session;
import dao.AntreanDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Pasien;

public class RekamMedisPasienPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable tabel;
    private AntreanDAO antreanDAO = new AntreanDAO();
    private List<String[]> dataLengkap = new ArrayList<>();
    private Pasien pasien;

    public RekamMedisPasienPanel() {
        this.pasien = (Pasien) Session.getUserAktif();
        setLayout(new BorderLayout(15, 15));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedPanel cardTable = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardTable.setLayout(new BorderLayout(12, 12));
        cardTable.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblJudul = new JLabel("Riwayat Rekam Medis & Surat Rujukan Saya");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblJudul.setForeground(new Color(17, 24, 39));
        header.add(lblJudul, BorderLayout.WEST);

        JButton btnDetail = new JButton("Lihat Resep & Surat Rujukan");
        btnDetail.setBackground(MainFrame.TEAL_DARK);
        btnDetail.setForeground(Color.WHITE);
        btnDetail.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDetail.setFocusPainted(false);
        btnDetail.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDetail.addActionListener(e -> tampilkanDetail());
        header.add(btnDetail, BorderLayout.EAST);

        cardTable.add(header, BorderLayout.NORTH);

        String[] kolom = {"Tanggal", "Poli", "Dokter Pemeriksa", "Keluhan", "Diagnosa", "Tindakan", "Status Rujukan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabel = new JTable(tableModel);
        tabel.setRowHeight(32);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        cardTable.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(cardTable, BorderLayout.CENTER);

        try {
            dataLengkap = antreanDAO.getRiwayatMedisPasien(pasien.getPasienId());
            for (String[] row : dataLengkap) {
                tableModel.addRow(new Object[]{
                    row[0], row[1], row[2], row[3], row[4], row[5], row[6]
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat medis: " + e.getMessage());
        }
    }

    private void tampilkanDetail() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu riwayat pemeriksaan di tabel terlebih dahulu!");
            return;
        }

        String[] d = dataLengkap.get(row);
        StringBuilder info = new StringBuilder();
        info.append("====================================================\n")
            .append("         RINGKASAN REKAM MEDIS PASIEN\n")
            .append("         UDAYANA MEDIKA — KLINIK UNUD\n")
            .append("====================================================\n")
            .append("Nama Pasien    : ").append(pasien.getNama()).append("\n")
            .append("NIM / NIP      : ").append(pasien.getNimNip() != null ? pasien.getNimNip() : "-").append("\n")
            .append("Tanggal Periksa: ").append(d[0]).append("\n")
            .append("Poli / Dokter  : ").append(d[1]).append(" — ").append(d[2]).append("\n")
            .append("Tensi / Suhu   : ").append(d[13]).append(" mmHg  |  ").append(d[14]).append(" °C\n")
            .append("Keluhan        : ").append(d[3]).append("\n")
            .append("Diagnosa       : ").append(d[4]).append("\n")
            .append("Tindakan       : ").append(d[5]).append("\n\n")
            .append("--- E-RESEP OBAT APOTEK ---\n")
            .append(d[7]).append("\n");

        if (!d[8].isEmpty()) {
            info.append("\n====================================================\n")
                .append("         SURAT RUJUKAN MEDIS DIGITAL\n")
                .append("====================================================\n")
                .append("No. Rujukan    : ").append(d[10]).append("\n")
                .append("Tanggal Terbit : ").append(d[11]).append("\n")
                .append("Dokter Perujuk : ").append(d[2]).append(" (STR: ").append(d[12]).append(")\n")
                .append("Faskes Tujuan  : ").append(d[8]).append("\n")
                .append("Alasan Rujukan : ").append(d[9]).append("\n")
                .append("Keterangan     : Harap membawa surat rujukan digital\n")
                .append("                 ini ke fasilitas kesehatan tujuan.\n");
        } else {
            info.append("\nStatus Rujukan : Tidak memerlukan rujukan lanjutan.\n");
        }

        JTextArea area = new JTextArea(info.toString(), 22, 54);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);

        Object[] opsi = {"Cetak Dokumen", "Tutup"};
        int pilih = JOptionPane.showOptionDialog(
                this,
                new JScrollPane(area),
                "Detail Pemeriksaan, Resep & Surat Rujukan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opsi,
                opsi[1]
        );
        if (pilih == 0) {
            try {
                area.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak dokumen: " + ex.getMessage());
            }
        }
    }
}

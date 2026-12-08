package front.dokter;

import config.Session;
import dao.DokterDAO;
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
import model.Dokter;

public class RujukanDokterPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable tabel;
    private JTextField txtCari;
    private DokterDAO dokterDAO = new DokterDAO();
    private Dokter dokter;
    private List<String[]> daftarRujukan = new ArrayList<>();

    public RujukanDokterPanel() {
        this.dokter = (Dokter) Session.getUserAktif();
        setLayout(new BorderLayout(16, 16));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Daftar Surat Rujukan Medis Pasien");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(new Color(17, 24, 39));
        topPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setOpaque(false);

        txtCari = new JTextField();
        txtCari.setToolTipText("Cari nama pasien, faskes tujuan, atau diagnosa lalu tekan Enter");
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

        JButton btnPreview = new JButton("Lihat & Cetak Surat Rujukan");
        btnPreview.setBackground(MainFrame.TEAL_DARK);
        btnPreview.setForeground(Color.WHITE);
        btnPreview.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnPreview.setFocusPainted(false);
        btnPreview.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPreview.addActionListener(e -> tampilkanSuratRujukan());

        rightBtns.add(btnCari);
        rightBtns.add(btnReset);
        rightBtns.add(btnPreview);

        filterBar.add(txtCari, BorderLayout.CENTER);
        filterBar.add(rightBtns, BorderLayout.EAST);
        topPanel.add(filterBar, BorderLayout.CENTER);

        card.add(topPanel, BorderLayout.NORTH);

        String[] kolom = {"No. Rujukan", "Tanggal", "No. Antrean", "Nama Pasien", "NIM/NIP", "Diagnosa", "Faskes Tujuan", "Alasan Rujukan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabel = new JTable(tableModel);
        tabel.setRowHeight(32);
        tabel.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
        muatData();
    }

    private void muatData() {
        try {
            tableModel.setRowCount(0);
            daftarRujukan = dokterDAO.getDaftarRujukanDokter(dokter.getDokterId(), txtCari.getText());
            for (String[] row : daftarRujukan) {
                tableModel.addRow(new Object[]{row[0], row[1], row[2], row[3], row[4], row[5], row[6], row[7]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data rujukan: " + e.getMessage());
        }
    }

    private void tampilkanSuratRujukan() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris surat rujukan terlebih dahulu!");
            return;
        }

        String[] r = daftarRujukan.get(row);
        // Memanfaatkan method dari interface PenerbitRujukan yang diimplementasikan oleh Dokter
        String surat = dokter.buatHeaderSuratRujukan()
                + "Poli Asal      : " + r[8] + "\n"
                + "No. STR Dokter : " + r[9] + "\n"
                + "----------------------------------------------------\n"
                + "Nomor Rujukan  : " + r[0] + "\n"
                + "Tanggal Terbit : " + r[1] + "\n"
                + "Kepada Yth.    : " + r[6] + "\n\n"
                + "Mohon pemeriksaan dan penanganan lebih lanjut untuk:\n"
                + "Nama Pasien    : " + r[3] + "\n"
                + "NIM / NIP      : " + r[4] + "\n"
                + "No. Antrean    : " + r[2] + "\n"
                + "Keluhan Awal   : " + r[10] + "\n"
                + "Diagnosa Awal  : " + r[5] + "\n"
                + "Alasan Rujukan : " + r[7] + "\n\n"
                + "Demikian surat rujukan ini disampaikan agar pasien\n"
                + "dapat segera memperoleh penanganan lanjutan.\n\n"
                + "Hormat kami,\n"
                + dokter.getNamaDokter() + "\n"
                + dokter.getSpesialisasi() + " — No. STR: " + r[9] + "\n"
                + "====================================================";

        JTextArea area = new JTextArea(surat, 24, 54);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);

        Object[] opsi = {"Cetak Surat", "Tutup"};
        int pilih = JOptionPane.showOptionDialog(
                this,
                new JScrollPane(area),
                "Pratinjau Surat Rujukan Digital — " + r[0],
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
                JOptionPane.showMessageDialog(this, "Gagal mencetak surat: " + ex.getMessage());
            }
        }
    }
}

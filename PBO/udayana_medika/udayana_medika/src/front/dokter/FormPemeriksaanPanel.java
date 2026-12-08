package front.dokter;

import dao.DokterDAO;
import exception.StokObatKurangException;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FormPemeriksaanPanel extends JPanel {
    private MainFrame mainFrame;
    private int kunjunganId;
    private DokterDAO dokterDAO = new DokterDAO();

    private JTextField txtKeluhan, txtTensi, txtSuhu, txtDiagnosa, txtCatatan;
    private JComboBox<String> cbTindakan;
    private JCheckBox chkPerluRujukan;
    private JComboBox<String> cbTujuanRujukan;
    private JTextField txtAlasanRujukan;

    private JComboBox<String> cbObat;
    private JSpinner spJumlahObat;
    private JComboBox<String> cbDosis;
    private DefaultTableModel resepModel;
    private JTable tabelResep;
    private List<Object[]> keranjangResep = new ArrayList<>();

    public FormPemeriksaanPanel(MainFrame mainFrame, int kunjunganId, int pasienId, String noAntrean, String namaPasien, String umur) {
        this.mainFrame = mainFrame;
        this.kunjunganId = kunjunganId;

        setLayout(new BorderLayout(14, 14));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(18, 28, 18, 28));

        // Header Info Pasien + Peringatan Alergi
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);

        RoundedPanel headerPasien = new RoundedPanel(16, Color.WHITE, new Color(229, 231, 235));
        headerPasien.setLayout(new BorderLayout());
        headerPasien.setBorder(new EmptyBorder(12, 18, 12, 18));
        headerPasien.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lblInfo = new JLabel("<html><b style='color:#0D8A7B; font-size:14px;'>" + namaPasien + "</b>"
                + " &nbsp;•&nbsp; Usia: <b>" + umur + "</b>"
                + " &nbsp;•&nbsp; No. Antrean: <b>" + noAntrean + "</b></html>");
        headerPasien.add(lblInfo, BorderLayout.WEST);
        topWrapper.add(headerPasien);

        try {
            String alergi = dokterDAO.getPeringatanAlergi(pasienId);
            if (alergi != null) {
                topWrapper.add(Box.createVerticalStrut(8));
                RoundedPanel alertAlergi = new RoundedPanel(12, new Color(254, 226, 226), new Color(248, 113, 113));
                alertAlergi.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 8));
                alertAlergi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
                JLabel lblAlergi = new JLabel("⚠ PERINGATAN ALERGI PASIEN: " + alergi);
                lblAlergi.setForeground(new Color(185, 28, 28));
                lblAlergi.setFont(new Font("SansSerif", Font.BOLD, 12));
                alertAlergi.add(lblAlergi);
                topWrapper.add(alertAlergi);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat informasi alergi: " + ex.getMessage());
        }

        add(topWrapper, BorderLayout.NORTH);

        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        mainGrid.setOpaque(false);

        // ==================== KOLOM KIRI: REKAM PEMERIKSAAN & RUJUKAN ====================
        RoundedPanel cardKlinis = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardKlinis.setLayout(new BorderLayout(8, 8));
        cardKlinis.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblKlinis = new JLabel("1. Rekam Pemeriksaan & Rujukan");
        lblKlinis.setFont(new Font("SansSerif", Font.BOLD, 14));
        cardKlinis.add(lblKlinis, BorderLayout.NORTH);

        JPanel formFields = new JPanel(new GridLayout(15, 1, 2, 4));
        formFields.setOpaque(false);
        formFields.setBorder(new EmptyBorder(4, 2, 4, 6));

        formFields.add(new JLabel("Keluhan Utama *:"));
        txtKeluhan = new JTextField();
        txtKeluhan.setToolTipText("Masukkan keluhan pasien, misal: demam sejak 2 hari");
        formFields.add(txtKeluhan);

        JPanel labelVital = new JPanel(new GridLayout(1, 2, 10, 0));
        labelVital.setOpaque(false);
        labelVital.add(new JLabel("Tekanan Darah * (cth: 120/80):"));
        labelVital.add(new JLabel("Suhu Tubuh °C * (cth: 36.5):"));
        formFields.add(labelVital);

        JPanel vitalPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        vitalPanel.setOpaque(false);
        txtTensi = new JTextField();
        txtTensi.setToolTipText("Format sistol/diastol, contoh: 120/80");
        txtSuhu = new JTextField();
        txtSuhu.setToolTipText("Suhu tubuh dalam derajat Celcius, contoh: 36.5");
        vitalPanel.add(txtTensi);
        vitalPanel.add(txtSuhu);
        formFields.add(vitalPanel);

        formFields.add(new JLabel("Diagnosa Medis *:"));
        txtDiagnosa = new JTextField();
        txtDiagnosa.setToolTipText("Masukkan diagnosa medis dokter");
        formFields.add(txtDiagnosa);

        formFields.add(new JLabel("Tindakan Medis *:"));
        String[] daftarTindakan = {
            "-- Pilih atau ketik tindakan --",
            "Konsultasi & Terapi Obat",
            "Pemeriksaan Fisik Umum",
            "Pembersihan & Perawatan Luka",
            "Nebulisasi / Terapi Uap",
            "Pemeriksaan & Tambal Gigi",
            "Pencabutan Gigi",
            "Pemeriksaan Kehamilan (ANC)",
            "Imunisasi / Vaksinasi",
            "Observasi & Rujukan Lanjutan"
        };
        cbTindakan = new JComboBox<>(daftarTindakan);
        cbTindakan.setEditable(true);
        formFields.add(cbTindakan);

        formFields.add(new JLabel("Catatan Dokter (Opsional):"));
        txtCatatan = new JTextField();
        txtCatatan.setToolTipText("Anjuran istirahat, pantangan, atau kontrol ulang");
        formFields.add(txtCatatan);

        chkPerluRujukan = new JCheckBox("Perlu Rujukan ke Rumah Sakit Lanjutan");
        chkPerluRujukan.setOpaque(false);
        chkPerluRujukan.setFont(new Font("SansSerif", Font.BOLD, 12));
        chkPerluRujukan.setForeground(MainFrame.TEAL_DARK);
        formFields.add(chkPerluRujukan);

        formFields.add(new JLabel("Faskes / RS Tujuan Rujukan:"));
        String[] daftarRs = {
            "RS Universitas Udayana Jimbaran",
            "RSUP Prof. Dr. I.G.N.G. Ngoerah (Sanglah)",
            "RSUD Bali Mandara",
            "RSUD Mangusada Badung",
            "RS Surya Husadha Nusa Dua"
        };
        cbTujuanRujukan = new JComboBox<>(daftarRs);
        cbTujuanRujukan.setEditable(true);
        cbTujuanRujukan.setEnabled(false);
        formFields.add(cbTujuanRujukan);

        formFields.add(new JLabel("Alasan Rujukan:"));
        txtAlasanRujukan = new JTextField();
        txtAlasanRujukan.setEnabled(false);
        txtAlasanRujukan.setToolTipText("Alasan medis mengapa pasien perlu dirujuk");
        formFields.add(txtAlasanRujukan);

        chkPerluRujukan.addActionListener(e -> {
            boolean aktif = chkPerluRujukan.isSelected();
            cbTujuanRujukan.setEnabled(aktif);
            txtAlasanRujukan.setEnabled(aktif);
            if (!aktif) {
                txtAlasanRujukan.setText("");
            }
        });

        JScrollPane scrollForm = new JScrollPane(formFields);
        scrollForm.setBorder(null);
        cardKlinis.add(scrollForm, BorderLayout.CENTER);
        mainGrid.add(cardKlinis);

        // ==================== KOLOM KANAN: E-RESEP OBAT ====================
        RoundedPanel cardResep = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        cardResep.setLayout(new BorderLayout(10, 10));
        cardResep.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblResep = new JLabel("2. E-Resep Obat Apotek (Opsional)");
        lblResep.setFont(new Font("SansSerif", Font.BOLD, 14));
        cardResep.add(lblResep, BorderLayout.NORTH);

        JPanel inputResep = new JPanel(new GridLayout(4, 2, 8, 8));
        inputResep.setOpaque(false);

        inputResep.add(new JLabel("Pilih Obat:"));
        cbObat = new JComboBox<>();
        inputResep.add(cbObat);

        inputResep.add(new JLabel("Jumlah:"));
        spJumlahObat = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        inputResep.add(spJumlahObat);

        inputResep.add(new JLabel("Aturan Pakai:"));
        String[] daftarDosis = {
            "3x1 sesudah makan",
            "3x1 sebelum makan",
            "2x1 sesudah makan",
            "2x1 sebelum makan",
            "1x1 sesudah makan",
            "1x1 malam sebelum tidur",
            "3x1 bila demam / nyeri",
            "Oleskan 2x sehari"
        };
        cbDosis = new JComboBox<>(daftarDosis);
        cbDosis.setEditable(true);
        inputResep.add(cbDosis);

        JButton btnHapusObat = new JButton("Hapus Obat");
        btnHapusObat.setBackground(new Color(254, 226, 226));
        btnHapusObat.setForeground(new Color(185, 28, 28));
        btnHapusObat.setFocusPainted(false);
        btnHapusObat.addActionListener(e -> hapusItemResep());

        JButton btnTambahObat = new JButton("+ Tambah Obat");
        btnTambahObat.setBackground(new Color(240, 253, 250));
        btnTambahObat.setForeground(MainFrame.TEAL_DARK);
        btnTambahObat.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTambahObat.setFocusPainted(false);
        btnTambahObat.addActionListener(e -> tambahItemResep());

        inputResep.add(btnHapusObat);
        inputResep.add(btnTambahObat);

        resepModel = new DefaultTableModel(new String[]{"Nama Obat", "Jumlah", "Aturan Pakai"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelResep = new JTable(resepModel);
        tabelResep.setRowHeight(28);
        tabelResep.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel resepCenter = new JPanel(new BorderLayout(0, 10));
        resepCenter.setOpaque(false);
        resepCenter.add(inputResep, BorderLayout.NORTH);
        resepCenter.add(new JScrollPane(tabelResep), BorderLayout.CENTER);
        cardResep.add(resepCenter, BorderLayout.CENTER);

        mainGrid.add(cardResep);
        add(mainGrid, BorderLayout.CENTER);

        // Bar Bawah: Kembali & Simpan
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        bottomBar.setOpaque(false);

        JButton btnBatal = new JButton("Kembali ke Antrean");
        btnBatal.addActionListener(e -> mainFrame.pindahHalaman("Antrean Hari Ini"));

        JButton btnSimpan = new JButton("SIMPAN & SELESAIKAN PEMERIKSAAN");
        btnSimpan.setBackground(MainFrame.TEAL_DARK);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSimpan.setPreferredSize(new Dimension(290, 40));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.addActionListener(e -> prosesSimpan());

        bottomBar.add(btnBatal);
        bottomBar.add(btnSimpan);
        add(bottomBar, BorderLayout.SOUTH);

        muatObat();
    }

    private void muatObat() {
        try {
            cbObat.removeAllItems();
            for (String o : dokterDAO.getDaftarObat()) {
                cbObat.addItem(o);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar obat: " + e.getMessage());
        }
    }

    private void tambahItemResep() {
        if (cbObat.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Belum ada data obat yang tersedia.");
            return;
        }
        String selected = cbObat.getSelectedItem().toString();
        int obatId = Integer.parseInt(selected.split(" - ")[0]);
        String namaObat = selected.split(" - ")[1].split(" \\(")[0];
        int jumlah = (Integer) spJumlahObat.getValue();
        String dosis = cbDosis.getSelectedItem() != null ? cbDosis.getSelectedItem().toString().trim() : "";

        if (dosis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih atau isi aturan pakai obat terlebih dahulu!");
            return;
        }

        // Cek jika obat yang sama sudah ada di keranjang -> gabungkan jumlahnya
        for (int i = 0; i < keranjangResep.size(); i++) {
            Object[] item = keranjangResep.get(i);
            if ((int) item[0] == obatId) {
                int jumlahBaru = (int) item[2] + jumlah;
                item[2] = jumlahBaru;
                item[3] = dosis;
                resepModel.setValueAt(jumlahBaru, i, 1);
                resepModel.setValueAt(dosis, i, 2);
                spJumlahObat.setValue(1);
                return;
            }
        }

        keranjangResep.add(new Object[]{obatId, namaObat, jumlah, dosis});
        resepModel.addRow(new Object[]{namaObat, jumlah, dosis});
        spJumlahObat.setValue(1);
    }

    private void hapusItemResep() {
        int row = tabelResep.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris obat pada tabel resep yang ingin dihapus!");
            return;
        }
        keranjangResep.remove(row);
        resepModel.removeRow(row);
    }

    private void prosesSimpan() {
        String keluhan = txtKeluhan.getText().trim();
        String tensi = txtTensi.getText().trim();
        String suhuStr = txtSuhu.getText().trim().replace(",", ".");
        String diagnosa = txtDiagnosa.getText().trim();
        String tindakan = cbTindakan.getSelectedItem() != null ? cbTindakan.getSelectedItem().toString().trim() : "";
        String catatan = txtCatatan.getText().trim();

        if (keluhan.isEmpty() || diagnosa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keluhan utama dan diagnosa medis wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tensi.isEmpty() || !tensi.matches("\\d{2,3}/\\d{2,3}")) {
            JOptionPane.showMessageDialog(this, "Tekanan darah wajib diisi dengan format benar (contoh: 120/80)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (suhuStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Suhu tubuh wajib diisi (contoh: 36.5)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tindakan.isEmpty() || tindakan.startsWith("--")) {
            JOptionPane.showMessageDialog(this, "Pilih atau ketik tindakan medis terlebih dahulu!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double suhu;
        try {
            suhu = Double.parseDouble(suhuStr);
            if (suhu < 30.0 || suhu > 45.0) {
                JOptionPane.showMessageDialog(this, "Suhu tubuh harus berada di rentang 30.0 - 45.0 °C!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format suhu tubuh harus angka (contoh: 36.5)!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tujuanRujukan = cbTujuanRujukan.getSelectedItem() != null ? cbTujuanRujukan.getSelectedItem().toString().trim() : "";
        String alasanRujukan = txtAlasanRujukan.getText().trim();

        if (chkPerluRujukan.isSelected()) {
            if (tujuanRujukan.isEmpty() || alasanRujukan.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Faskes tujuan dan alasan rujukan wajib diisi jika pasien perlu dirujuk!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            dokterDAO.simpanPemeriksaanLengkap(
                    kunjunganId, keluhan, tensi, suhu,
                    diagnosa, tindakan, catatan.isEmpty() ? "-" : catatan,
                    keranjangResep,
                    chkPerluRujukan.isSelected(), tujuanRujukan, alasanRujukan
            );

            String pesan = "Pemeriksaan berhasil disimpan dan stok obat otomatis diperbarui!";
            if (chkPerluRujukan.isSelected()) {
                pesan += "\nSurat rujukan digital telah diterbitkan (lihat di menu 'Rujukan Medis' dan otomatis tampil di akun Pasien).";
            }
            JOptionPane.showMessageDialog(this, pesan, "Pemeriksaan Selesai", JOptionPane.INFORMATION_MESSAGE);
            mainFrame.pindahHalaman("Antrean Hari Ini");

        } catch (StokObatKurangException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\nTransaksi dibatalkan (rollback) agar data tetap konsisten.", "Stok Obat Tidak Mencukupi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}

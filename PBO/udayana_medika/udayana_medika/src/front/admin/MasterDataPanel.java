package front.admin;

import dao.AdminDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MasterDataPanel extends JPanel {
    private AdminDAO adminDAO = new AdminDAO();

    // Tab Pasien
    private DefaultTableModel modelPasien;
    private JTable tabelPasien;
    private JTextField txtCariPasien;
    private List<String[]> listPasien = new ArrayList<>();

    // Tab Dokter
    private DefaultTableModel modelDokter;
    private JTable tabelDokter;
    private JTextField txtCariDokter;
    private List<String[]> listDokter = new ArrayList<>();

    // Tab Poli & Kuota
    private DefaultTableModel modelPoli;
    private JTable tabelPoli;
    private JTextField txtCariPoli;
    private List<String[]> listPoli = new ArrayList<>();

    // Tab Obat
    private DefaultTableModel modelObat;
    private JTable tabelObat;
    private JTextField txtCariObat;
    private List<String[]> listObat = new ArrayList<>();

    public MasterDataPanel() {
        setLayout(new BorderLayout(14, 14));
        setBackground(MainFrame.BG_LIGHT);
        setBorder(new EmptyBorder(20, 28, 22, 28));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Data Pasien & Alergi", buatTabPasien());
        tabs.addTab("Data Dokter", buatTabDokter());
        tabs.addTab("Data Poli & Kuota", buatTabPoli());
        tabs.addTab("Data Obat Apotek", buatTabObat());

        add(tabs, BorderLayout.CENTER);
        muatSemuaData();
    }

    private void muatSemuaData() {
        muatPoli();
        muatPasien();
        muatDokter();
        muatObat();
    }

    // ==================== 1. TAB PASIEN & ALERGI ====================
    private JPanel buatTabPasien() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        txtCariPasien = new JTextField();
        txtCariPasien.setToolTipText("Cari nama, NIK, atau NIM/NIP lalu tekan Enter");
        txtCariPasien.addActionListener(e -> muatPasien());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatPasien());

        JButton btnTambah = new JButton("+ Tambah Pasien");
        btnTambah.setBackground(MainFrame.TEAL_DARK);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> dialogTambahPasien());

        JButton btnUbah = new JButton("Ubah");
        btnUbah.addActionListener(e -> dialogUbahPasien());

        JButton btnAlergi = new JButton("+ Alergi");
        btnAlergi.setBackground(new Color(217, 119, 6));
        btnAlergi.setForeground(Color.WHITE);
        btnAlergi.addActionListener(e -> dialogTambahAlergi());

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusPasien());

        btns.add(btnCari);
        btns.add(btnTambah);
        btns.add(btnUbah);
        btns.add(btnAlergi);
        btns.add(btnHapus);
        top.add(txtCariPasien, BorderLayout.CENTER);
        top.add(btns, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        modelPasien = new DefaultTableModel(new String[]{"Nama Pasien", "NIK", "Tgl Lahir", "No. HP", "NIM/NIP", "No. BPJS", "Alergi"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelPasien = new JTable(modelPasien);
        tabelPasien.setRowHeight(30);
        tabelPasien.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(new JScrollPane(tabelPasien), BorderLayout.CENTER);
        return card;
    }

    private void muatPasien() {
        try {
            modelPasien.setRowCount(0);
            listPasien = adminDAO.getSemuaPasien(txtCariPasien.getText().trim());
            for (String[] r : listPasien) {
                modelPasien.addRow(new Object[]{r[2], r[3], r[4], r[5], r[6], r[7], r[8]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pasien: " + e.getMessage());
        }
    }

    private void dialogTambahPasien() {
        JTextField fUser = new JTextField();
        JTextField fPass = new JTextField("12345678");
        JTextField fNama = new JTextField();
        JTextField fNik = new JTextField();
        JTextField fTgl = new JTextField("2005-01-01");
        JComboBox<String> cbJk = new JComboBox<>(new String[]{"L", "P"});
        JTextField fHp = new JTextField();
        JTextField fNim = new JTextField();
        JTextField fBpjs = new JTextField();
        JTextField fAlamat = new JTextField();
        JComboBox<String> cbKat = new JComboBox<>(new String[]{"mahasiswa", "dosen", "tendik", "umum"});

        JPanel p = new JPanel(new GridLayout(11, 2, 8, 6));
        p.add(new JLabel("Username *:")); p.add(fUser);
        p.add(new JLabel("Password *:")); p.add(fPass);
        p.add(new JLabel("Nama Lengkap *:")); p.add(fNama);
        p.add(new JLabel("NIK:")); p.add(fNik);
        p.add(new JLabel("Tgl Lahir (YYYY-MM-DD) *:")); p.add(fTgl);
        p.add(new JLabel("Jenis Kelamin:")); p.add(cbJk);
        p.add(new JLabel("No. HP *:")); p.add(fHp);
        p.add(new JLabel("NIM / NIP (Opsional):")); p.add(fNim);
        p.add(new JLabel("No. BPJS (Opsional):")); p.add(fBpjs);
        p.add(new JLabel("Alamat:")); p.add(fAlamat);
        p.add(new JLabel("Kategori:")); p.add(cbKat);

        if (JOptionPane.showConfirmDialog(this, p, "Tambah Pasien Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String user = fUser.getText().trim();
            String pass = fPass.getText().trim();
            String nama = fNama.getText().trim();
            String tgl = fTgl.getText().trim();
            String hp = fHp.getText().trim();

            if (user.isEmpty() || pass.isEmpty() || nama.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username, password, nama, dan no. HP wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!tgl.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Format tanggal lahir harus YYYY-MM-DD (contoh: 2005-05-20)!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                adminDAO.tambahPasien(user, pass, nama, fNik.getText().trim(), tgl,
                        cbJk.getSelectedItem().toString(), hp, fNim.getText().trim(),
                        fBpjs.getText().trim(), fAlamat.getText().trim(), cbKat.getSelectedItem().toString());
                muatPasien();
                JOptionPane.showMessageDialog(this, "Data pasien berhasil ditambahkan!");
            } catch (SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(this, "Username atau NIK sudah terdaftar!", "Data Ganda", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan pasien: " + e.getMessage());
            }
        }
    }

    private void dialogUbahPasien() {
        int row = tabelPasien.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris pasien yang ingin diubah terlebih dahulu!");
            return;
        }
        String[] d = listPasien.get(row);
        int pasienId = Integer.parseInt(d[0]);

        JTextField fNama = new JTextField(d[2]);
        JTextField fNik = new JTextField("-".equals(d[3]) ? "" : d[3]);
        JTextField fTgl = new JTextField("-".equals(d[4]) ? "2005-01-01" : d[4]);
        JComboBox<String> cbJk = new JComboBox<>(new String[]{"L", "P"});
        cbJk.setSelectedItem(d[9]);
        JTextField fHp = new JTextField("-".equals(d[5]) ? "" : d[5]);
        JTextField fNim = new JTextField("-".equals(d[6]) ? "" : d[6]);
        JTextField fBpjs = new JTextField("-".equals(d[7]) ? "" : d[7]);
        JTextField fAlamat = new JTextField("-".equals(d[10]) ? "" : d[10]);
        JComboBox<String> cbKat = new JComboBox<>(new String[]{"mahasiswa", "dosen", "tendik", "umum"});
        cbKat.setSelectedItem(d[11].toLowerCase());

        JPanel p = new JPanel(new GridLayout(9, 2, 8, 6));
        p.add(new JLabel("Nama Lengkap *:")); p.add(fNama);
        p.add(new JLabel("NIK:")); p.add(fNik);
        p.add(new JLabel("Tgl Lahir (YYYY-MM-DD) *:")); p.add(fTgl);
        p.add(new JLabel("Jenis Kelamin:")); p.add(cbJk);
        p.add(new JLabel("No. HP *:")); p.add(fHp);
        p.add(new JLabel("NIM / NIP:")); p.add(fNim);
        p.add(new JLabel("No. BPJS:")); p.add(fBpjs);
        p.add(new JLabel("Alamat:")); p.add(fAlamat);
        p.add(new JLabel("Kategori:")); p.add(cbKat);

        if (JOptionPane.showConfirmDialog(this, p, "Ubah Data Pasien", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String nama = fNama.getText().trim();
            String tgl = fTgl.getText().trim();
            String hp = fHp.getText().trim();
            if (nama.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama lengkap dan no. HP wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!tgl.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Format tanggal lahir harus YYYY-MM-DD!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                adminDAO.ubahPasien(pasienId, nama, fNik.getText().trim(), tgl,
                        cbJk.getSelectedItem().toString(), hp, fNim.getText().trim(),
                        fBpjs.getText().trim(), fAlamat.getText().trim(), cbKat.getSelectedItem().toString());
                muatPasien();
                JOptionPane.showMessageDialog(this, "Data pasien berhasil diperbarui!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah pasien: " + e.getMessage());
            }
        }
    }

    private void dialogTambahAlergi() {
        int row = tabelPasien.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pasien terlebih dahulu!");
            return;
        }
        int pasienId = Integer.parseInt(listPasien.get(row)[0]);

        JComboBox<String> cbJenis = new JComboBox<>(new String[]{"obat", "makanan", "lainnya"});
        JTextField txtAlergen = new JTextField();
        JTextField txtReaksi = new JTextField();
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Jenis Alergi:")); p.add(cbJenis);
        p.add(new JLabel("Nama Alergen *:")); p.add(txtAlergen);
        p.add(new JLabel("Reaksi *:")); p.add(txtReaksi);

        if (JOptionPane.showConfirmDialog(this, p, "Tambah Catatan Alergi — " + listPasien.get(row)[2], JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (txtAlergen.getText().trim().isEmpty() || txtReaksi.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama alergen dan reaksi wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                adminDAO.tambahAlergi(pasienId, cbJenis.getSelectedItem().toString(), txtAlergen.getText().trim(), txtReaksi.getText().trim());
                muatPasien();
                JOptionPane.showMessageDialog(this, "Catatan alergi berhasil ditambahkan!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menambah alergi: " + e.getMessage());
            }
        }
    }

    private void hapusPasien() {
        int row = tabelPasien.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pasien yang ingin dihapus terlebih dahulu!");
            return;
        }
        String nama = listPasien.get(row)[2];
        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data pasien '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;

        try {
            adminDAO.hapusPasien(Integer.parseInt(listPasien.get(row)[0]), Integer.parseInt(listPasien.get(row)[1]));
            muatPasien();
            JOptionPane.showMessageDialog(this, "Data pasien berhasil dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Pasien tidak dapat dihapus karena masih memiliki riwayat kunjungan.", "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==================== 2. TAB DOKTER ====================
    private JPanel buatTabDokter() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        txtCariDokter = new JTextField();
        txtCariDokter.setToolTipText("Cari nama dokter, spesialisasi, atau poli lalu tekan Enter");
        txtCariDokter.addActionListener(e -> muatDokter());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatDokter());

        JButton btnTambah = new JButton("+ Tambah Dokter");
        btnTambah.setBackground(MainFrame.TEAL_DARK);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> dialogTambahDokter());

        JButton btnUbah = new JButton("Ubah");
        btnUbah.addActionListener(e -> dialogUbahDokter());

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusDokter());

        btns.add(btnCari);
        btns.add(btnTambah);
        btns.add(btnUbah);
        btns.add(btnHapus);
        top.add(txtCariDokter, BorderLayout.CENTER);
        top.add(btns, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        modelDokter = new DefaultTableModel(new String[]{"Nama Dokter", "Spesialisasi", "Poli", "No. STR", "Username"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelDokter = new JTable(modelDokter);
        tabelDokter.setRowHeight(30);
        tabelDokter.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(new JScrollPane(tabelDokter), BorderLayout.CENTER);
        return card;
    }

    private void muatDokter() {
        try {
            modelDokter.setRowCount(0);
            listDokter = adminDAO.getSemuaDokter(txtCariDokter.getText().trim());
            for (String[] r : listDokter) {
                modelDokter.addRow(new Object[]{r[2], r[3], r[4], r[5], r[6]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data dokter: " + e.getMessage());
        }
    }

    private void dialogTambahDokter() {
        JTextField fUser = new JTextField();
        JTextField fPass = new JTextField("12345678");
        JTextField fNama = new JTextField();
        JTextField fSpes = new JTextField();
        JTextField fStr = new JTextField();
        JComboBox<String> cbPoli = new JComboBox<>();
        for (String[] p : listPoli) cbPoli.addItem(p[0] + " - " + p[2]);

        JPanel p = new JPanel(new GridLayout(6, 2, 8, 8));
        p.add(new JLabel("Username *:")); p.add(fUser);
        p.add(new JLabel("Password *:")); p.add(fPass);
        p.add(new JLabel("Nama & Gelar *:")); p.add(fNama);
        p.add(new JLabel("Spesialisasi *:")); p.add(fSpes);
        p.add(new JLabel("Poli *:")); p.add(cbPoli);
        p.add(new JLabel("No. STR:")); p.add(fStr);

        if (JOptionPane.showConfirmDialog(this, p, "Tambah Dokter Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (fUser.getText().trim().isEmpty() || fPass.getText().trim().isEmpty()
                    || fNama.getText().trim().isEmpty() || fSpes.getText().trim().isEmpty()
                    || cbPoli.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Username, password, nama dokter, spesialisasi, dan poli wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int poliId = Integer.parseInt(cbPoli.getSelectedItem().toString().split(" - ")[0]);
                adminDAO.tambahDokter(fUser.getText().trim(), fPass.getText().trim(), fNama.getText().trim(),
                        fSpes.getText().trim(), poliId, fStr.getText().trim());
                muatDokter();
                JOptionPane.showMessageDialog(this, "Data dokter berhasil ditambahkan!");
            } catch (SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(this, "Username sudah dipakai, gunakan username lain!", "Data Ganda", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menambah dokter: " + e.getMessage());
            }
        }
    }

    private void dialogUbahDokter() {
        int row = tabelDokter.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dokter yang ingin diubah terlebih dahulu!");
            return;
        }
        String[] d = listDokter.get(row);
        int dokterId = Integer.parseInt(d[0]);

        JTextField fNama = new JTextField(d[2]);
        JTextField fSpes = new JTextField(d[3]);
        JTextField fStr = new JTextField("-".equals(d[5]) ? "" : d[5]);
        JComboBox<String> cbPoli = new JComboBox<>();
        int indexPoliDipilih = 0;
        for (int i = 0; i < listPoli.size(); i++) {
            String[] p = listPoli.get(i);
            cbPoli.addItem(p[0] + " - " + p[2]);
            if (p[0].equals(d[7])) indexPoliDipilih = i;
        }
        if (cbPoli.getItemCount() > 0) cbPoli.setSelectedIndex(indexPoliDipilih);

        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("Nama & Gelar *:")); p.add(fNama);
        p.add(new JLabel("Spesialisasi *:")); p.add(fSpes);
        p.add(new JLabel("Poli *:")); p.add(cbPoli);
        p.add(new JLabel("No. STR:")); p.add(fStr);

        if (JOptionPane.showConfirmDialog(this, p, "Ubah Data Dokter", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (fNama.getText().trim().isEmpty() || fSpes.getText().trim().isEmpty() || cbPoli.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Nama dokter, spesialisasi, dan poli wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int poliId = Integer.parseInt(cbPoli.getSelectedItem().toString().split(" - ")[0]);
                adminDAO.ubahDokter(dokterId, fNama.getText().trim(), fSpes.getText().trim(), poliId, fStr.getText().trim());
                muatDokter();
                JOptionPane.showMessageDialog(this, "Data dokter berhasil diperbarui!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah dokter: " + e.getMessage());
            }
        }
    }

    private void hapusDokter() {
        int row = tabelDokter.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dokter yang ingin dihapus terlebih dahulu!");
            return;
        }
        String nama = listDokter.get(row)[2];
        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data dokter '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;

        try {
            adminDAO.hapusDokter(Integer.parseInt(listDokter.get(row)[0]), Integer.parseInt(listDokter.get(row)[1]));
            muatDokter();
            JOptionPane.showMessageDialog(this, "Data dokter berhasil dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Dokter tidak dapat dihapus karena masih memiliki riwayat kunjungan/pemeriksaan.", "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==================== 3. TAB POLI & KUOTA ====================
    private JPanel buatTabPoli() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        txtCariPoli = new JTextField();
        txtCariPoli.setToolTipText("Cari kode poli atau nama poli lalu tekan Enter");
        txtCariPoli.addActionListener(e -> muatPoli());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatPoli());

        JButton btnTambah = new JButton("+ Tambah Poli");
        btnTambah.setBackground(MainFrame.TEAL_DARK);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> dialogTambahPoli());

        JButton btnUbah = new JButton("Ubah / Atur Kuota");
        btnUbah.addActionListener(e -> dialogUbahPoli());

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusPoli());

        btns.add(btnCari);
        btns.add(btnTambah);
        btns.add(btnUbah);
        btns.add(btnHapus);
        top.add(txtCariPoli, BorderLayout.CENTER);
        top.add(btns, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        modelPoli = new DefaultTableModel(new String[]{"Kode Poli", "Nama Poli", "Kuota Harian"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelPoli = new JTable(modelPoli);
        tabelPoli.setRowHeight(30);
        tabelPoli.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(new JScrollPane(tabelPoli), BorderLayout.CENTER);
        return card;
    }

    private void muatPoli() {
        try {
            modelPoli.setRowCount(0);
            listPoli = adminDAO.getSemuaPoli(txtCariPoli.getText().trim());
            for (String[] r : listPoli) {
                modelPoli.addRow(new Object[]{r[1], r[2], r[3]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data poli: " + e.getMessage());
        }
    }

    private void dialogTambahPoli() {
        JTextField fKode = new JTextField();
        JTextField fNama = new JTextField();
        JTextField fKuota = new JTextField();
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Kode Poli * (cth: MT):")); p.add(fKode);
        p.add(new JLabel("Nama Poli *:")); p.add(fNama);
        p.add(new JLabel("Kuota Harian *:")); p.add(fKuota);

        if (JOptionPane.showConfirmDialog(this, p, "Tambah Poli Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String kode = fKode.getText().trim();
            String nama = fNama.getText().trim();
            if (kode.isEmpty() || nama.isEmpty() || fKuota.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kode poli, nama poli, dan kuota harian wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int kuota = Integer.parseInt(fKuota.getText().trim());
                if (kuota <= 0) {
                    JOptionPane.showMessageDialog(this, "Kuota harian harus lebih dari 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                adminDAO.tambahPoli(kode, nama, kuota);
                muatPoli();
                JOptionPane.showMessageDialog(this, "Data poli berhasil ditambahkan!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Kuota harian harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this, "Kode poli '" + kode.toUpperCase() + "' sudah terdaftar!", "Data Ganda", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan poli: " + ex.getMessage());
            }
        }
    }

    private void dialogUbahPoli() {
        int row = tabelPoli.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih poli yang ingin diubah terlebih dahulu!");
            return;
        }
        String[] d = listPoli.get(row);
        JTextField fKode = new JTextField(d[1]);
        JTextField fNama = new JTextField(d[2]);
        JTextField fKuota = new JTextField(d[3]);
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Kode Poli *:")); p.add(fKode);
        p.add(new JLabel("Nama Poli *:")); p.add(fNama);
        p.add(new JLabel("Kuota Harian *:")); p.add(fKuota);

        if (JOptionPane.showConfirmDialog(this, p, "Ubah Poli & Kuota", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String kode = fKode.getText().trim();
            String nama = fNama.getText().trim();
            if (kode.isEmpty() || nama.isEmpty() || fKuota.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field poli wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int kuota = Integer.parseInt(fKuota.getText().trim());
                if (kuota <= 0) {
                    JOptionPane.showMessageDialog(this, "Kuota harian harus lebih dari 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                adminDAO.ubahKuotaPoli(Integer.parseInt(d[0]), kode, nama, kuota);
                muatPoli();
                muatDokter();
                JOptionPane.showMessageDialog(this, "Data poli berhasil diperbarui!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Kuota harian harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah poli: " + ex.getMessage());
            }
        }
    }

    private void hapusPoli() {
        int row = tabelPoli.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih poli yang ingin dihapus terlebih dahulu!");
            return;
        }
        String nama = listPoli.get(row)[2];
        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus poli '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;

        try {
            adminDAO.hapusPoli(Integer.parseInt(listPoli.get(row)[0]));
            muatPoli();
            JOptionPane.showMessageDialog(this, "Data poli berhasil dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Poli tidak dapat dihapus karena masih digunakan oleh dokter atau data kunjungan.", "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ==================== 4. TAB OBAT APOTEK ====================
    private JPanel buatTabObat() {
        RoundedPanel card = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(12, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        txtCariObat = new JTextField();
        txtCariObat.setToolTipText("Cari nama obat lalu tekan Enter");
        txtCariObat.addActionListener(e -> muatObat());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatObat());

        JButton btnTambah = new JButton("+ Tambah Obat");
        btnTambah.setBackground(MainFrame.TEAL_DARK);
        btnTambah.setForeground(Color.WHITE);
        btnTambah.addActionListener(e -> dialogTambahObat());

        JButton btnUbah = new JButton("Ubah / Restok");
        btnUbah.addActionListener(e -> dialogUbahObat());

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusObat());

        btns.add(btnCari);
        btns.add(btnTambah);
        btns.add(btnUbah);
        btns.add(btnHapus);
        top.add(txtCariObat, BorderLayout.CENTER);
        top.add(btns, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        modelObat = new DefaultTableModel(new String[]{"Nama Obat", "Satuan", "Stok", "Harga (Rp)", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelObat = new JTable(modelObat);
        tabelObat.setRowHeight(30);
        tabelObat.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(new JScrollPane(tabelObat), BorderLayout.CENTER);
        return card;
    }

    private void muatObat() {
        try {
            modelObat.setRowCount(0);
            listObat = adminDAO.getSemuaObat(txtCariObat.getText().trim());
            for (String[] r : listObat) {
                modelObat.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5]});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data obat: " + e.getMessage());
        }
    }

    private void dialogTambahObat() {
        JTextField fNama = new JTextField();
        JComboBox<String> cbSat = new JComboBox<>(new String[]{"Strip", "Tablet", "Kapsul", "Botol", "Tube", "Sachet"});
        cbSat.setEditable(true);
        JTextField fStok = new JTextField();
        JTextField fHarga = new JTextField();

        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("Nama Obat *:")); p.add(fNama);
        p.add(new JLabel("Satuan *:")); p.add(cbSat);
        p.add(new JLabel("Stok Awal *:")); p.add(fStok);
        p.add(new JLabel("Harga (Rp) *:")); p.add(fHarga);

        if (JOptionPane.showConfirmDialog(this, p, "Tambah Obat Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String nama = fNama.getText().trim();
            String satuan = cbSat.getSelectedItem() != null ? cbSat.getSelectedItem().toString().trim() : "";
            if (nama.isEmpty() || satuan.isEmpty() || fStok.getText().trim().isEmpty() || fHarga.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama obat, satuan, stok, dan harga wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int stok = Integer.parseInt(fStok.getText().trim());
                double harga = Double.parseDouble(fHarga.getText().trim());
                if (stok < 0 || harga <= 0) {
                    JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif dan harga harus lebih dari 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                adminDAO.tambahObat(nama, satuan, stok, harga);
                muatObat();
                JOptionPane.showMessageDialog(this, "Data obat berhasil ditambahkan!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stok dan harga harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menambah obat: " + ex.getMessage());
            }
        }
    }

    private void dialogUbahObat() {
        int row = tabelObat.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang ingin diubah terlebih dahulu!");
            return;
        }
        String[] d = listObat.get(row);
        JTextField fNama = new JTextField(d[1]);
        JComboBox<String> cbSat = new JComboBox<>(new String[]{"Strip", "Tablet", "Kapsul", "Botol", "Tube", "Sachet"});
        cbSat.setEditable(true);
        cbSat.setSelectedItem(d[2]);
        JTextField fStok = new JTextField(d[3]);
        JTextField fHarga = new JTextField(d[4]);

        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("Nama Obat *:")); p.add(fNama);
        p.add(new JLabel("Satuan *:")); p.add(cbSat);
        p.add(new JLabel("Stok *:")); p.add(fStok);
        p.add(new JLabel("Harga (Rp) *:")); p.add(fHarga);

        if (JOptionPane.showConfirmDialog(this, p, "Ubah / Restok Obat", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String nama = fNama.getText().trim();
            String satuan = cbSat.getSelectedItem() != null ? cbSat.getSelectedItem().toString().trim() : "";
            if (nama.isEmpty() || satuan.isEmpty() || fStok.getText().trim().isEmpty() || fHarga.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field obat wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int stok = Integer.parseInt(fStok.getText().trim());
                double harga = Double.parseDouble(fHarga.getText().trim());
                if (stok < 0 || harga <= 0) {
                    JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif dan harga harus lebih dari 0!", "Validasi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                adminDAO.ubahObat(Integer.parseInt(d[0]), nama, satuan, stok, harga);
                muatObat();
                JOptionPane.showMessageDialog(this, "Data obat berhasil diperbarui!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stok dan harga harus berupa angka!", "Validasi", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengubah obat: " + ex.getMessage());
            }
        }
    }

    private void hapusObat() {
        int row = tabelObat.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang ingin dihapus terlebih dahulu!");
            return;
        }
        String nama = listObat.get(row)[1];
        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus obat '" + nama + "'?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirm != JOptionPane.YES_OPTION) return;

        try {
            adminDAO.hapusObat(Integer.parseInt(listObat.get(row)[0]));
            muatObat();
            JOptionPane.showMessageDialog(this, "Data obat berhasil dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Obat sudah tercatat di resep pasien sehingga tidak bisa dihapus.", "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
        }
    }
}

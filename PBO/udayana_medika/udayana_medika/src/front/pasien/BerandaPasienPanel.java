package front.pasien;

import config.Session;
import dao.AntreanDAO;
import front.MainFrame;
import front.RoundedPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Pasien;

public class BerandaPasienPanel extends JPanel {
    private AntreanDAO antreanDAO = new AntreanDAO();

    public BerandaPasienPanel(MainFrame mainFrame) {
        Pasien pasien = (Pasien) Session.getUserAktif();

        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_LIGHT);

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(MainFrame.BG_LIGHT);
        container.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Banner "SELAMAT DATANG"
        RoundedPanel banner = new RoundedPanel(18, MainFrame.TEAL_DARK, null);
        banner.setLayout(new GridLayout(3, 1, 0, 4));
        banner.setBorder(new EmptyBorder(22, 26, 22, 26));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tglHariIni = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel lblTgl = new JLabel(tglHariIni);
        lblTgl.setForeground(new Color(209, 250, 229));
        lblTgl.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel lblSapa = new JLabel("Selamat datang, " + pasien.getNama());
        lblSapa.setForeground(Color.WHITE);
        lblSapa.setFont(new Font("SansSerif", Font.BOLD, 21));

        JLabel lblSub = new JLabel("Daftar antrean klinik tanpa perlu datang lebih awal.");
        lblSub.setForeground(new Color(236, 253, 245));
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));

        banner.add(lblTgl);
        banner.add(lblSapa);
        banner.add(lblSub);
        container.add(banner);
        container.add(Box.createVerticalStrut(18));

        // TIGA KARTU AKSI CEPAT
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        cardsRow.setOpaque(false);
        cardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        cardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String subAntreanAktif = "Pantau antrean hari ini";
        try {
            List<String[]> aktif = antreanDAO.getAntreanAktifPasien(pasien.getPasienId());
            if (!aktif.isEmpty()) {
                subAntreanAktif = "Nomor aktif: " + aktif.get(0)[0] + " (" + aktif.get(0)[5] + ")";
            }
        } catch (SQLException ignored) {}

        cardsRow.add(buatKartuAksi("+", "Ambil Antrean", "Pilih jadwal layanan Anda", () -> mainFrame.pindahHalaman("Ambil Antrean")));
        cardsRow.add(buatKartuAksi("#", "Antrean Saya", subAntreanAktif, () -> tampilkanPopupAntreanAktif(pasien.getPasienId())));
        cardsRow.add(buatKartuAksi("≡", "Rekam Medis", "Lihat kunjungan sebelumnya", () -> mainFrame.pindahHalaman("Rekam Medis")));

        container.add(cardsRow);
        container.add(Box.createVerticalStrut(18));

        // Tampilan untuk jam operasional
        RoundedPanel jamCard = new RoundedPanel(18, Color.WHITE, new Color(229, 231, 235));
        jamCard.setLayout(new BorderLayout(0, 14));
        jamCard.setBorder(new EmptyBorder(20, 24, 22, 24));
        jamCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        jamCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel jamHeader = new JPanel(new BorderLayout());
        jamHeader.setOpaque(false);
        JLabel lblJamTitle = new JLabel("Jam Operasional");
        lblJamTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJamTitle.setForeground(new Color(17, 24, 39));
        JLabel lblWita = new JLabel("Waktu Indonesia Tengah (WITA)");
        lblWita.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblWita.setForeground(new Color(107, 114, 128));
        jamHeader.add(lblJamTitle, BorderLayout.WEST);
        jamHeader.add(lblWita, BorderLayout.EAST);
        jamCard.add(jamHeader, BorderLayout.NORTH);

        JPanel jamGrid = new JPanel(new GridLayout(1, 3, 20, 0));
        jamGrid.setOpaque(false);
        jamGrid.add(new JLabel("<html><b style='color:#111827; font-size:12px;'>Dokter Umum dan Bidan</b><br>"
                + "<span style='color:#6B7280; font-size:11px;'>Senin–Jumat &nbsp;•&nbsp; <b>08.00–19.30 WITA</b><br>"
                + "Sabtu–Minggu &nbsp;•&nbsp; <b>08.00–13.30 WITA</b></span></html>"));
        jamGrid.add(new JLabel("<html><b style='color:#111827; font-size:12px;'>Dokter Gigi</b><br>"
                + "<span style='color:#6B7280; font-size:11px;'>Senin–Jumat<br>"
                + "<b>08.00–15.00 WITA</b></span></html>"));
        jamGrid.add(new JLabel("<html><b style='color:#0D8A7B; font-size:12px;'>Civitas akademika dengan KTM</b><br>"
                + "<span style='color:#6B7280; font-size:11px;'>Ditanggung penuh: Senin–Jumat<br>"
                + "08.00–15.00 WITA<br>(kecuali darurat atau bersurat).</span></html>"));
        jamCard.add(jamGrid, BorderLayout.CENTER);

        container.add(jamCard);
        container.add(Box.createVerticalStrut(18));

        // Info untuk layout  IGD
        RoundedPanel infoIgd = new RoundedPanel(14, new Color(240, 253, 250), new Color(153, 246, 228));
        infoIgd.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 12));
        infoIgd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        infoIgd.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblIgd = new JLabel("ⓘ  Kondisi gawat darurat 24 jam dialihkan ke IGD RS Universitas Udayana Jimbaran.");
        lblIgd.setForeground(new Color(15, 118, 110));
        lblIgd.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoIgd.add(lblIgd);

        container.add(infoIgd);
        add(new JScrollPane(container), BorderLayout.CENTER);
    }

    private JPanel buatKartuAksi(String ikon, String judul, String subjudul, Runnable aksiKlik) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, new Color(229, 231, 235));
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblIcon = new JLabel(ikon, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 253, 250));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblIcon.setPreferredSize(new Dimension(42, 42));
        lblIcon.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblIcon.setForeground(MainFrame.TEAL_DARK);

        JLabel lblTeks = new JLabel("<html><b style='color:#111827; font-size:13px;'>" + judul + "</b><br>"
                + "<span style='color:#6B7280; font-size:11px;'>" + subjudul + "</span></html>");

        JLabel lblPanah = new JLabel("›");
        lblPanah.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblPanah.setForeground(new Color(156, 163, 175));

        card.add(lblIcon, BorderLayout.WEST);
        card.add(lblTeks, BorderLayout.CENTER);
        card.add(lblPanah, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                aksiKlik.run();
            }
        });
        return card;
    }

    private void tampilkanPopupAntreanAktif(int pasienId) {
        try {
            List<String[]> list = antreanDAO.getAntreanAktifPasien(pasienId);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Anda belum memiliki antrean aktif hari ini.\nKlik 'Ambil Antrean' untuk mendaftar.", "Antrean Saya", JOptionPane.INFORMATION_MESSAGE);
            } else {
                String[] a = list.get(0);
                JOptionPane.showMessageDialog(this,
                        "Nomor Antrean: " + a[0] + "\nTanggal: " + a[1] + "\nPoli: " + a[2] + "\nDokter: " + a[3] + "\nStatus: " + a[5],
                        "Detail Antrean Aktif", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}


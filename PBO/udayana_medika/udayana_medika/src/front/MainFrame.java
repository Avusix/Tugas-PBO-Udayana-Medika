package front;

import config.Session;
import front.admin.DashboardAdminPanel;
import front.admin.LaporanKunjunganPanel;
import front.admin.LayananAntreanPanel;
import front.admin.MasterDataPanel;
import front.dokter.AntreanDokterPanel;
import front.dokter.RiwayatPeriksaDokterPanel;
import front.dokter.RujukanDokterPanel;
import front.pasien.AmbilAntreanPanel;
import front.pasien.BerandaPasienPanel;
import front.pasien.RekamMedisPasienPanel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.AkunPengguna;

public class MainFrame extends JFrame {

    public static final Color TEAL_DARK = new Color(11, 132, 118);
    public static final Color TEAL_HOVER = new Color(16, 150, 134);
    public static final Color TEAL_ACTIVE = new Color(45, 165, 152);
    public static final Color BG_LIGHT = new Color(247, 249, 250);

    private JLabel lblJudulHeader;
    private JPanel contentArea;
    private List<JButton> daftarTombolMenu = new ArrayList<>();
    private String menuAktif = "";

    public MainFrame() {
        AkunPengguna user = Session.getUserAktif();
        setTitle("E-Klinik Unud — Udayana Medika");
        setSize(1200, 740);
        setMinimumSize(new Dimension(1024, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buatSidebar(user), BorderLayout.WEST);

        JPanel panelKanan = new JPanel(new BorderLayout());
        panelKanan.setBackground(BG_LIGHT);
        panelKanan.add(buatHeaderAtas(user), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BG_LIGHT);
        panelKanan.add(contentArea, BorderLayout.CENTER);

        add(panelKanan, BorderLayout.CENTER);

        String[] menus = user.getDaftarMenu();
        if (menus.length > 0) {
            pindahHalaman(menus[0]);
        }
    }

    private JPanel buatSidebar(AkunPengguna user) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(TEAL_DARK);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel topBrand = new JPanel();
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));
        topBrand.setOpaque(false);

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        JLabel logoBulat = new JLabel("UM", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(29, 78, 216));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(250, 204, 21));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoBulat.setPreferredSize(new Dimension(40, 40));
        logoBulat.setForeground(Color.WHITE);
        logoBulat.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel lblBrand = new JLabel("<html><b>E-Klinik</b><br>Unud</html>");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 16));
        brandRow.add(logoBulat);
        brandRow.add(lblBrand);

        JLabel lblRole = new JLabel(user.getRole().toUpperCase());
        lblRole.setForeground(new Color(204, 251, 241));
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblRole.setBorder(new EmptyBorder(24, 12, 10, 0));

        JPanel roleWrap = new JPanel(new BorderLayout());
        roleWrap.setOpaque(false);
        roleWrap.add(lblRole, BorderLayout.WEST);

        topBrand.add(brandRow);
        topBrand.add(roleWrap);

        JPanel menuList = new JPanel();
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setOpaque(false);

        for (String namaMenu : user.getDaftarMenu()) {
            if (namaMenu.equalsIgnoreCase("Logout")) continue;

            JButton btn = new JButton("  " + namaMenu) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (namaMenu.equals(menuAktif)) {
                        g2.setColor(TEAL_ACTIVE);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    } else if (getModel().isRollover()) {
                        g2.setColor(TEAL_HOVER);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setMaximumSize(new Dimension(215, 42));
            btn.setPreferredSize(new Dimension(215, 42));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(0, 14, 0, 14));
            btn.setActionCommand(namaMenu);

            btn.addActionListener(e -> pindahHalaman(namaMenu));
            daftarTombolMenu.add(btn);
            menuList.add(btn);
            menuList.add(Box.createVerticalStrut(6));
        }

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(topBrand, BorderLayout.NORTH);
        centerWrap.add(menuList, BorderLayout.CENTER);
        sidebar.add(centerWrap, BorderLayout.CENTER);

        // Kartu Profil Bawah + Tombol Keluar
        RoundedPanel profileCard = new RoundedPanel(16, new Color(255, 255, 255, 22), new Color(255, 255, 255, 45));
        profileCard.setLayout(new BorderLayout(0, 10));
        profileCard.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel infoRow = new JPanel(new BorderLayout(10, 0));
        infoRow.setOpaque(false);

        String inisial = ambilInisial(user.getNamaTampilan());
        JLabel avatar = new JLabel(inisial, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setForeground(TEAL_DARK);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lblUserInfo = new JLabel("<html><b>" + potongTeks(user.getNamaTampilan(), 17) + "</b><br>"
                + "<span style='color:#CCFBF1;font-size:10px;'>" + kapitalAwal(user.getRole()) + "</span></html>");
        lblUserInfo.setForeground(Color.WHITE);
        lblUserInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        infoRow.add(avatar, BorderLayout.WEST);
        infoRow.add(lblUserInfo, BorderLayout.CENTER);

        JButton btnKeluar = new JButton("↪  Keluar");
        btnKeluar.setHorizontalAlignment(SwingConstants.LEFT);
        btnKeluar.setForeground(Color.WHITE);
        btnKeluar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnKeluar.setContentAreaFilled(false);
        btnKeluar.setBorderPainted(false);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKeluar.setBorder(new EmptyBorder(6, 4, 2, 4));
        btnKeluar.addActionListener(e -> prosesLogout());

        profileCard.add(infoRow, BorderLayout.NORTH);
        profileCard.add(btnKeluar, BorderLayout.SOUTH);

        sidebar.add(profileCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buatHeaderAtas(AkunPengguna user) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 68));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(235, 238, 240)),
                new EmptyBorder(12, 28, 12, 28)
        ));

        lblJudulHeader = new JLabel("Dashboard");
        lblJudulHeader.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblJudulHeader.setForeground(new Color(24, 34, 48));
        header.add(lblJudulHeader, BorderLayout.WEST);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightInfo.setOpaque(false);

        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel lblKanan = new JLabel("<html><div style='text-align:right;'>"
                + "<span style='color:#9CA3AF;font-size:10px;'>" + tanggal + "</span><br>"
                + "<b>" + user.getNamaTampilan() + " • " + kapitalAwal(user.getRole()) + "</b></div></html>");
        lblKanan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblKanan.setForeground(new Color(31, 41, 55));

        String inisial = ambilInisial(user.getNamaTampilan());
        JLabel avatarKanan = new JLabel(inisial, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(224, 242, 239));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatarKanan.setPreferredSize(new Dimension(36, 36));
        avatarKanan.setForeground(TEAL_DARK);
        avatarKanan.setFont(new Font("SansSerif", Font.BOLD, 12));

        rightInfo.add(lblKanan);
        rightInfo.add(avatarKanan);
        header.add(rightInfo, BorderLayout.EAST);

        return header;
    }

    public void pindahHalaman(String namaMenu) {
        this.menuAktif = namaMenu;
        lblJudulHeader.setText(namaMenu);

        for (JButton btn : daftarTombolMenu) {
            boolean aktif = btn.getActionCommand().equals(namaMenu);
            btn.setFont(new Font("SansSerif", aktif ? Font.BOLD : Font.PLAIN, 13));
            btn.repaint();
        }

        if (namaMenu.equals("Beranda") || namaMenu.equals("Antrean Saya")) {
            setHalaman(new BerandaPasienPanel(this));
        } else if (namaMenu.equals("Ambil Antrean")) {
            setHalaman(new AmbilAntreanPanel(this));
        } else if (namaMenu.equals("Rekam Medis")) {
            setHalaman(new RekamMedisPasienPanel());
        } else if (namaMenu.equals("Antrean Hari Ini")) {
            setHalaman(new AntreanDokterPanel(this));
        } else if (namaMenu.equals("Riwayat Pemeriksaan") || namaMenu.equals("Riwayat Periksa")) {
            setHalaman(new RiwayatPeriksaDokterPanel());
        } else if (namaMenu.equals("Rujukan Medis")) {
            setHalaman(new RujukanDokterPanel());
        } else if (namaMenu.equals("Dashboard")) {
            setHalaman(new DashboardAdminPanel(this));
        } else if (namaMenu.equals("Layanan & Antrean")) {
            setHalaman(new LayananAntreanPanel());
        } else if (namaMenu.equals("Master Data")) {
            setHalaman(new MasterDataPanel());
        } else if (namaMenu.equals("Laporan Kunjungan")) {
            setHalaman(new LaporanKunjunganPanel());
        } else {
            JPanel placeholder = new JPanel(new GridBagLayout());
            placeholder.setBackground(BG_LIGHT);
            JLabel lbl = new JLabel("Halaman: " + namaMenu);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
            lbl.setForeground(Color.GRAY);
            placeholder.add(lbl);
            setHalaman(placeholder);
        }
    }

    public void setHalaman(JPanel panelBaru) {
        contentArea.removeAll();
        contentArea.add(panelBaru, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void prosesLogout() {
        int konfirm = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar dari aplikasi?", "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (konfirm == JOptionPane.YES_OPTION) {
            Session.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private String ambilInisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) return "UM";
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) return bagian[0].substring(0, Math.min(2, bagian[0].length())).toUpperCase();
        return ("" + bagian[0].charAt(0) + bagian[1].charAt(0)).toUpperCase();
    }

    private String kapitalAwal(String teks) {
        if (teks == null || teks.isEmpty()) return "";
        return teks.substring(0, 1).toUpperCase() + teks.substring(1).toLowerCase();
    }

    private String potongTeks(String teks, int max) {
        return teks.length() > max ? teks.substring(0, max - 2) + ".." : teks;
    }
}
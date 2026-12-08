package dao;

import config.Koneksi;
import exception.KuotaPenuhException;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // ==================== 1. STATISTIK DASHBOARD ====================
    public int hitungAntreanHariIni() throws SQLException {
        String sql = "SELECT COUNT(*) FROM kunjungan WHERE tgl_kunjungan = CURDATE() AND status != 'batal'";
        return hitungSatuAngka(sql);
    }

    public int hitungTotalPasien() throws SQLException {
        return hitungSatuAngka("SELECT COUNT(*) FROM pasien");
    }

    public int hitungObatMenipis() throws SQLException {
        return hitungSatuAngka("SELECT COUNT(*) FROM obat WHERE stok < 15");
    }

    private int hitungSatuAngka(String sql) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<String[]> getObatMenipis() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT nama_obat, stok, satuan FROM obat WHERE stok < 15 ORDER BY stok ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("nama_obat"),
                    rs.getInt("stok") + " " + rs.getString("satuan")
                });
            }
        }
        return list;
    }

    // ==================== 2. KELOLA ANTREAN & RIWAYAT KUNJUNGAN ====================
    public String getNomorDipanggil() throws SQLException {
        String sql = "SELECT no_antrean FROM kunjungan WHERE status = 'diperiksa' ORDER BY kunjungan_id DESC LIMIT 1";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString("no_antrean") : "-";
        }
    }

    public List<String[]> getDaftarKunjungan(String poli, String status) throws SQLException {
        List<String[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT k.kunjungan_id, k.tgl_kunjungan, k.no_antrean, p.nama, po.nama_poli, " +
            "d.nama_dokter, k.status, IFNULL(pm.diagnosa, '-') AS diagnosa, " +
            "IFNULL(pm.keluhan, '-') AS keluhan, IFNULL(pm.tindakan, '-') AS tindakan " +
            "FROM kunjungan k " +
            "JOIN pasien p ON k.pasien_id = p.pasien_id " +
            "JOIN poli po ON k.poli_id = po.poli_id " +
            "JOIN dokter d ON k.dokter_id = d.dokter_id " +
            "LEFT JOIN pemeriksaan pm ON k.kunjungan_id = pm.kunjungan_id " +
            "WHERE 1=1 "
        );

        boolean filterPoli = poli != null && !poli.equals("Semua Poli");
        boolean filterStatus = status != null && !status.equals("Semua Status");
        if (filterPoli) sql.append("AND po.nama_poli = ? ");
        if (filterStatus) sql.append("AND k.status = ? ");
        sql.append("ORDER BY k.tgl_kunjungan DESC, k.kunjungan_id DESC");

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (filterPoli) ps.setString(idx++, poli);
            if (filterStatus) ps.setString(idx++, status.toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("kunjungan_id")),
                        rs.getString("tgl_kunjungan"),
                        rs.getString("no_antrean"),
                        rs.getString("nama"),
                        rs.getString("nama_poli"),
                        rs.getString("nama_dokter"),
                        rs.getString("status").toUpperCase(),
                        rs.getString("diagnosa"),
                        rs.getString("keluhan"),
                        rs.getString("tindakan")
                    });
                }
            }
        }
        return list;
    }

    public void ubahStatusAntrean(int kunjunganId, String statusBaru) throws SQLException {
        String sql = "UPDATE kunjungan SET status = ? WHERE kunjungan_id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, kunjunganId);
            ps.executeUpdate();
        }
    }

    // ==================== 3. PENDAFTARAN WALK-IN ====================
    public int[] cekKuotaPoli(int poliId, String tanggal) throws SQLException {
        int kuotaMax = 20;
        int terpakai = 0;
        try (Connection conn = Koneksi.getKoneksi()) {
            try (PreparedStatement ps1 = conn.prepareStatement("SELECT kuota_harian FROM poli WHERE poli_id = ?")) {
                ps1.setInt(1, poliId);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (rs1.next()) kuotaMax = rs1.getInt(1);
                }
            }
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT COUNT(*) FROM kunjungan WHERE poli_id = ? AND tgl_kunjungan = ? AND status != 'batal'")) {
                ps2.setInt(1, poliId);
                ps2.setString(2, tanggal);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) terpakai = rs2.getInt(1);
                }
            }
        }
        return new int[]{kuotaMax, terpakai};
    }

    // Mengembalikan array {noAntrean, username}
    public String[] daftarWalkIn(String nama, String nik, String tglLahir, String jk, String noHp,
                                 String nimNip, String noBpjs, int poliId, int dokterId, String tglKunjungan)
            throws SQLException, KuotaPenuhException {

        int[] infoKuota = cekKuotaPoli(poliId, tglKunjungan);
        if (infoKuota[1] >= infoKuota[0]) {
            throw new KuotaPenuhException("Kuota poli pada tanggal " + tglKunjungan + " sudah penuh (" + infoKuota[0] + " pasien)!");
        }

        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                String kodePoli = "UM";
                try (PreparedStatement psPoli = conn.prepareStatement("SELECT kode_poli FROM poli WHERE poli_id = ?")) {
                    psPoli.setInt(1, poliId);
                    try (ResultSet rsPoli = psPoli.executeQuery()) {
                        if (rsPoli.next()) kodePoli = rsPoli.getString("kode_poli");
                    }
                }

                // Simpan akun baru
                String username = !nimNip.isEmpty() ? nimNip
                        : (!nik.isEmpty() ? nik : "pasien" + (System.currentTimeMillis() % 100000));
                int akunId = 0;
                try (PreparedStatement psAkun = conn.prepareStatement(
                        "INSERT INTO akun (username, password, role) VALUES (?, '12345678', 'pasien')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    psAkun.setString(1, username);
                    psAkun.executeUpdate();
                    try (ResultSet rsAkun = psAkun.getGeneratedKeys()) {
                        if (rsAkun.next()) akunId = rsAkun.getInt(1);
                    }
                }

                // Simpan profil pasien
                String kategori = !nimNip.isEmpty() ? "mahasiswa" : "umum";
                int pasienId = 0;
                String sqlPasien = "INSERT INTO pasien (akun_id, nim_nip, nik, nama, jk, tgl_lahir, alamat, no_hp, no_bpjs, kategori, riwayat_alergi) " +
                                   "VALUES (?, ?, ?, ?, ?, ?, '-', ?, ?, ?, 'Tidak ada')";
                try (PreparedStatement psPasien = conn.prepareStatement(sqlPasien, Statement.RETURN_GENERATED_KEYS)) {
                    psPasien.setInt(1, akunId);
                    psPasien.setString(2, nimNip.isEmpty() ? null : nimNip);
                    psPasien.setString(3, nik.isEmpty() ? null : nik);
                    psPasien.setString(4, nama);
                    psPasien.setString(5, jk);
                    psPasien.setString(6, tglLahir);
                    psPasien.setString(7, noHp);
                    psPasien.setString(8, noBpjs.isEmpty() ? null : noBpjs);
                    psPasien.setString(9, kategori);
                    psPasien.executeUpdate();
                    try (ResultSet rsPasien = psPasien.getGeneratedKeys()) {
                        if (rsPasien.next()) pasienId = rsPasien.getInt(1);
                    }
                }

                // Simpan kunjungan / antrean
                int urutan = infoKuota[1] + 1;
                String noAntrean = String.format("%s-%03d", kodePoli, urutan);
                String penjamin = !noBpjs.isEmpty() ? "bpjs" : (!nimNip.isEmpty() ? "ktm" : "umum");

                String sqlKunj = "INSERT INTO kunjungan (pasien_id, dokter_id, poli_id, tgl_kunjungan, no_antrean, urutan, jam_datang, jenis_daftar, penjamin, status) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?, 'walk_in', ?, 'menunggu')";
                try (PreparedStatement psKunj = conn.prepareStatement(sqlKunj)) {
                    psKunj.setInt(1, pasienId);
                    psKunj.setInt(2, dokterId);
                    psKunj.setInt(3, poliId);
                    psKunj.setString(4, tglKunjungan);
                    psKunj.setString(5, noAntrean);
                    psKunj.setInt(6, urutan);
                    psKunj.setTime(7, Time.valueOf(LocalTime.now()));
                    psKunj.setString(8, penjamin);
                    psKunj.executeUpdate();
                }

                conn.commit();
                return new String[]{noAntrean, username};
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ==================== 4. MASTER DATA PASIEN & ALERGI ====================
    public List<String[]> getSemuaPasien(String cari) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT p.pasien_id, p.akun_id, p.nama, p.nik, p.tgl_lahir, p.jk, p.no_hp, p.nim_nip, p.no_bpjs, p.alamat, p.kategori, " +
                     "IFNULL(GROUP_CONCAT(a.nama_alergen SEPARATOR ', '), IFNULL(p.riwayat_alergi, 'Tidak ada')) AS alergi " +
                     "FROM pasien p LEFT JOIN alergi_pasien a ON p.pasien_id = a.pasien_id " +
                     "WHERE p.nama LIKE ? OR IFNULL(p.nik,'') LIKE ? OR IFNULL(p.nim_nip,'') LIKE ? " +
                     "GROUP BY p.pasien_id ORDER BY p.pasien_id DESC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (cari == null ? "" : cari.trim()) + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("pasien_id")),
                        String.valueOf(rs.getInt("akun_id")),
                        rs.getString("nama"),
                        rs.getString("nik") != null ? rs.getString("nik") : "-",
                        rs.getString("tgl_lahir") != null ? rs.getString("tgl_lahir") : "-",
                        rs.getString("no_hp") != null ? rs.getString("no_hp") : "-",
                        rs.getString("nim_nip") != null ? rs.getString("nim_nip") : "-",
                        rs.getString("no_bpjs") != null ? rs.getString("no_bpjs") : "-",
                        rs.getString("alergi"),
                        rs.getString("jk") != null ? rs.getString("jk") : "L",
                        rs.getString("alamat") != null ? rs.getString("alamat") : "-",
                        rs.getString("kategori") != null ? rs.getString("kategori") : "umum"
                    });
                }
            }
        }
        return list;
    }

    public void tambahPasien(String username, String password, String nama, String nik, String tglLahir,
                             String jk, String noHp, String nimNip, String noBpjs, String alamat, String kategori) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                int akunId = 0;
                try (PreparedStatement psAkun = conn.prepareStatement(
                        "INSERT INTO akun (username, password, role) VALUES (?, ?, 'pasien')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    psAkun.setString(1, username);
                    psAkun.setString(2, password);
                    psAkun.executeUpdate();
                    try (ResultSet rs = psAkun.getGeneratedKeys()) {
                        if (rs.next()) akunId = rs.getInt(1);
                    }
                }

                String sql = "INSERT INTO pasien (akun_id, nik, nim_nip, no_bpjs, nama, jk, tgl_lahir, alamat, no_hp, kategori, riwayat_alergi) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Tidak ada')";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, akunId);
                    ps.setString(2, nik.isEmpty() ? null : nik);
                    ps.setString(3, nimNip.isEmpty() ? null : nimNip);
                    ps.setString(4, noBpjs.isEmpty() ? null : noBpjs);
                    ps.setString(5, nama);
                    ps.setString(6, jk);
                    ps.setString(7, tglLahir);
                    ps.setString(8, alamat.isEmpty() ? "-" : alamat);
                    ps.setString(9, noHp);
                    ps.setString(10, kategori.toLowerCase());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void ubahPasien(int pasienId, String nama, String nik, String tglLahir, String jk,
                           String noHp, String nimNip, String noBpjs, String alamat, String kategori) throws SQLException {
        String sql = "UPDATE pasien SET nama=?, nik=?, tgl_lahir=?, jk=?, no_hp=?, nim_nip=?, no_bpjs=?, alamat=?, kategori=? " +
                     "WHERE pasien_id=?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, nik.isEmpty() || "-".equals(nik) ? null : nik);
            ps.setString(3, tglLahir);
            ps.setString(4, jk);
            ps.setString(5, noHp);
            ps.setString(6, nimNip.isEmpty() || "-".equals(nimNip) ? null : nimNip);
            ps.setString(7, noBpjs.isEmpty() || "-".equals(noBpjs) ? null : noBpjs);
            ps.setString(8, alamat.isEmpty() ? "-" : alamat);
            ps.setString(9, kategori.toLowerCase());
            ps.setInt(10, pasienId);
            ps.executeUpdate();
        }
    }

    public void tambahAlergi(int pasienId, String jenis, String alergen, String reaksi) throws SQLException {
        String sql = "INSERT INTO alergi_pasien (pasien_id, jenis_alergi, nama_alergen, reaksi) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pasienId);
            ps.setString(2, jenis);
            ps.setString(3, alergen);
            ps.setString(4, reaksi);
            ps.executeUpdate();
        }
    }

    public void hapusPasien(int pasienId, int akunId) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psAlergi = conn.prepareStatement("DELETE FROM alergi_pasien WHERE pasien_id = ?")) {
                    psAlergi.setInt(1, pasienId);
                    psAlergi.executeUpdate();
                }
                try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM pasien WHERE pasien_id = ?")) {
                    ps1.setInt(1, pasienId);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM akun WHERE akun_id = ?")) {
                    ps2.setInt(1, akunId);
                    ps2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ==================== 5. MASTER DATA DOKTER ====================
    public List<String[]> getSemuaDokter(String cari) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT d.dokter_id, d.akun_id, d.nama_dokter, d.spesialisasi, po.nama_poli, d.no_str, a.username, d.poli_id " +
                     "FROM dokter d " +
                     "JOIN poli po ON d.poli_id = po.poli_id " +
                     "JOIN akun a ON d.akun_id = a.akun_id " +
                     "WHERE d.nama_dokter LIKE ? OR d.spesialisasi LIKE ? OR po.nama_poli LIKE ? " +
                     "ORDER BY d.dokter_id ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (cari == null ? "" : cari.trim()) + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("dokter_id")),
                        String.valueOf(rs.getInt("akun_id")),
                        rs.getString("nama_dokter"),
                        rs.getString("spesialisasi"),
                        rs.getString("nama_poli"),
                        rs.getString("no_str") != null ? rs.getString("no_str") : "-",
                        rs.getString("username"),
                        String.valueOf(rs.getInt("poli_id"))
                    });
                }
            }
        }
        return list;
    }

    public void tambahDokter(String username, String password, String nama, String spesialisasi, int poliId, String noStr) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                int akunId = 0;
                try (PreparedStatement psAkun = conn.prepareStatement(
                        "INSERT INTO akun (username, password, role) VALUES (?, ?, 'dokter')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    psAkun.setString(1, username);
                    psAkun.setString(2, password);
                    psAkun.executeUpdate();
                    try (ResultSet rs = psAkun.getGeneratedKeys()) {
                        if (rs.next()) akunId = rs.getInt(1);
                    }
                }

                try (PreparedStatement psDok = conn.prepareStatement(
                        "INSERT INTO dokter (akun_id, poli_id, nama_dokter, spesialisasi, no_str) VALUES (?, ?, ?, ?, ?)")) {
                    psDok.setInt(1, akunId);
                    psDok.setInt(2, poliId);
                    psDok.setString(3, nama);
                    psDok.setString(4, spesialisasi);
                    psDok.setString(5, noStr);
                    psDok.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void ubahDokter(int dokterId, String nama, String spesialisasi, int poliId, String noStr) throws SQLException {
        String sql = "UPDATE dokter SET nama_dokter=?, spesialisasi=?, poli_id=?, no_str=? WHERE dokter_id=?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, spesialisasi);
            ps.setInt(3, poliId);
            ps.setString(4, noStr);
            ps.setInt(5, dokterId);
            ps.executeUpdate();
        }
    }

    public void hapusDokter(int dokterId, int akunId) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM dokter WHERE dokter_id = ?")) {
                    ps1.setInt(1, dokterId);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM akun WHERE akun_id = ?")) {
                    ps2.setInt(1, akunId);
                    ps2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ==================== 6. MASTER DATA POLI & KUOTA ====================
    public List<String[]> getSemuaPoli() throws SQLException {
        return getSemuaPoli("");
    }

    public List<String[]> getSemuaPoli(String cari) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT poli_id, kode_poli, nama_poli, kuota_harian FROM poli " +
                     "WHERE kode_poli LIKE ? OR nama_poli LIKE ? ORDER BY poli_id ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (cari == null ? "" : cari.trim()) + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("poli_id")),
                        rs.getString("kode_poli"),
                        rs.getString("nama_poli"),
                        String.valueOf(rs.getInt("kuota_harian"))
                    });
                }
            }
        }
        return list;
    }

    public void tambahPoli(String kode, String nama, int kuota) throws SQLException {
        String sql = "INSERT INTO poli (kode_poli, nama_poli, kuota_harian) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim().toUpperCase());
            ps.setString(2, nama.trim());
            ps.setInt(3, kuota);
            ps.executeUpdate();
        }
    }

    public void ubahKuotaPoli(int poliId, String kode, String nama, int kuota) throws SQLException {
        String sql = "UPDATE poli SET kode_poli=?, nama_poli=?, kuota_harian=? WHERE poli_id=?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim().toUpperCase());
            ps.setString(2, nama.trim());
            ps.setInt(3, kuota);
            ps.setInt(4, poliId);
            ps.executeUpdate();
        }
    }

    public void hapusPoli(int poliId) throws SQLException {
        String sql = "DELETE FROM poli WHERE poli_id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, poliId);
            ps.executeUpdate();
        }
    }

    // ==================== 7. MASTER DATA OBAT ====================
    public List<String[]> getSemuaObat(String cari) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT obat_id, nama_obat, satuan, stok, harga FROM obat WHERE nama_obat LIKE ? ORDER BY stok ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (cari == null ? "" : cari.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int stok = rs.getInt("stok");
                    list.add(new String[]{
                        String.valueOf(rs.getInt("obat_id")),
                        rs.getString("nama_obat"),
                        rs.getString("satuan"),
                        String.valueOf(stok),
                        String.format("%.0f", rs.getDouble("harga")),
                        stok < 15 ? "Stok Rendah" : "Aman"
                    });
                }
            }
        }
        return list;
    }

    public void tambahObat(String nama, String satuan, int stok, double harga) throws SQLException {
        String sql = "INSERT INTO obat (nama_obat, satuan, stok, harga) VALUES (?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setString(2, satuan.trim());
            ps.setInt(3, stok);
            ps.setDouble(4, harga);
            ps.executeUpdate();
        }
    }

    public void ubahObat(int obatId, String nama, String satuan, int stok, double harga) throws SQLException {
        String sql = "UPDATE obat SET nama_obat=?, satuan=?, stok=?, harga=? WHERE obat_id=?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setString(2, satuan.trim());
            ps.setInt(3, stok);
            ps.setDouble(4, harga);
            ps.setInt(5, obatId);
            ps.executeUpdate();
        }
    }

    public void hapusObat(int obatId) throws SQLException {
        String sql = "DELETE FROM obat WHERE obat_id=?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, obatId);
            ps.executeUpdate();
        }
    }

    // ==================== 8. LAPORAN KUNJUNGAN BERDASARKAN PERIODE ====================
    public List<String[]> getLaporanKunjungan(String tglMulai, String tglSelesai, String poli) throws SQLException {
        List<String[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT k.tgl_kunjungan, k.no_antrean, p.nama, po.nama_poli, d.nama_dokter, " +
            "k.penjamin, k.status, IFNULL(pm.diagnosa, '-') AS diagnosa, " +
            "IF(r.rujukan_id IS NOT NULL, CONCAT('Dirujuk ke ', r.faskes_tujuan), '-') AS rujukan " +
            "FROM kunjungan k " +
            "JOIN pasien p ON k.pasien_id = p.pasien_id " +
            "JOIN poli po ON k.poli_id = po.poli_id " +
            "JOIN dokter d ON k.dokter_id = d.dokter_id " +
            "LEFT JOIN pemeriksaan pm ON k.kunjungan_id = pm.kunjungan_id " +
            "LEFT JOIN rujukan r ON pm.pemeriksaan_id = r.pemeriksaan_id " +
            "WHERE k.tgl_kunjungan BETWEEN ? AND ? "
        );

        boolean filterPoli = poli != null && !poli.equals("Semua Poli");
        if (filterPoli) {
            sql.append("AND po.nama_poli = ? ");
        }
        sql.append("ORDER BY k.tgl_kunjungan DESC, k.urutan ASC");

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, tglMulai);
            ps.setString(2, tglSelesai);
            if (filterPoli) {
                ps.setString(3, poli);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("tgl_kunjungan"),
                        rs.getString("no_antrean"),
                        rs.getString("nama"),
                        rs.getString("nama_poli"),
                        rs.getString("nama_dokter"),
                        rs.getString("penjamin").toUpperCase(),
                        rs.getString("status").toUpperCase(),
                        rs.getString("diagnosa"),
                        rs.getString("rujukan")
                    });
                }
            }
        }
        return list;
    }
}

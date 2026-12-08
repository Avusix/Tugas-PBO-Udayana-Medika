package dao;

import config.Koneksi;
import exception.StokObatKurangException;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class DokterDAO {

    // 1. Statistik Antrean Dokter (Total, Menunggu, Selesai)
    public int[] getStatistikAntrean(int dokterId) throws SQLException {
        int total = 0, menunggu = 0, selesai = 0;
        String sql = "SELECT status, COUNT(*) AS jml FROM kunjungan WHERE dokter_id = ? GROUP BY status";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dokterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status");
                    int jml = rs.getInt("jml");
                    if (!"batal".equals(st)) total += jml;
                    if ("menunggu".equals(st) || "diperiksa".equals(st)) menunggu += jml;
                    if ("selesai".equals(st)) selesai += jml;
                }
            }
        }
        return new int[]{total, menunggu, selesai};
    }

    // 2. Ambil Daftar Antrean Pasien Dokter (dengan PreparedStatement)
    public List<String[]> getAntreanDokter(int dokterId, String keyword, String filterStatus) throws SQLException {
        List<String[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT k.kunjungan_id, k.no_antrean, p.pasien_id, p.nama, p.tgl_lahir, " +
            "TIME_FORMAT(k.jam_datang, '%H:%i WITA') AS jam, k.penjamin, k.status " +
            "FROM kunjungan k " +
            "JOIN pasien p ON k.pasien_id = p.pasien_id " +
            "WHERE k.dokter_id = ? "
        );

        boolean pakaiFilterStatus = filterStatus != null && !filterStatus.equals("Semua Status");
        boolean pakaiKeyword = keyword != null && !keyword.trim().isEmpty();

        if (pakaiFilterStatus) {
            sql.append("AND k.status = ? ");
        } else {
            sql.append("AND k.status != 'batal' ");
        }

        if (pakaiKeyword) {
            sql.append("AND (p.nama LIKE ? OR k.no_antrean LIKE ?) ");
        }
        sql.append("ORDER BY FIELD(k.status, 'diperiksa', 'menunggu', 'selesai'), k.tgl_kunjungan DESC, k.urutan ASC");

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, dokterId);
            if (pakaiFilterStatus) {
                ps.setString(idx++, filterStatus.toLowerCase());
            }
            if (pakaiKeyword) {
                String q = "%" + keyword.trim() + "%";
                ps.setString(idx++, q);
                ps.setString(idx++, q);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tglLahir = rs.getDate("tgl_lahir");
                    String umurStr = "-";
                    if (tglLahir != null) {
                        int umur = Period.between(tglLahir.toLocalDate(), LocalDate.now()).getYears();
                        umurStr = umur + " tahun";
                    }
                    list.add(new String[]{
                        String.valueOf(rs.getInt("kunjungan_id")),
                        rs.getString("no_antrean"),
                        rs.getString("nama"),
                        umurStr,
                        rs.getString("jam") != null ? rs.getString("jam") : "-",
                        rs.getString("penjamin").toUpperCase(),
                        rs.getString("status").toUpperCase(),
                        String.valueOf(rs.getInt("pasien_id"))
                    });
                }
            }
        }
        return list;
    }

    // 3. Ubah Status Antrean jadi 'diperiksa' saat pasien dipanggil
    public void mulaiPeriksaPasien(int kunjunganId) throws SQLException {
        String sql = "UPDATE kunjungan SET status = 'diperiksa' WHERE kunjungan_id = ? AND status = 'menunggu'";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kunjunganId);
            ps.executeUpdate();
        }
    }

    // 4. Cek Peringatan Alergi Pasien (dari tabel alergi_pasien & kolom riwayat_alergi)
    public String getPeringatanAlergi(int pasienId) throws SQLException {
        List<String> alergiList = new ArrayList<>();
        try (Connection conn = Koneksi.getKoneksi()) {
            String sql = "SELECT jenis_alergi, nama_alergen, reaksi FROM alergi_pasien WHERE pasien_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, pasienId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        alergiList.add(rs.getString("nama_alergen") + " (" + rs.getString("jenis_alergi") + " — " + rs.getString("reaksi") + ")");
                    }
                }
            }

            if (alergiList.isEmpty()) {
                String sqlPasien = "SELECT riwayat_alergi FROM pasien WHERE pasien_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlPasien)) {
                    ps.setInt(1, pasienId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String riwayat = rs.getString("riwayat_alergi");
                            if (riwayat != null && !riwayat.trim().isEmpty()
                                    && !riwayat.equalsIgnoreCase("Tidak ada")
                                    && !riwayat.equals("-")) {
                                alergiList.add(riwayat.trim());
                            }
                        }
                    }
                }
            }
        }
        return alergiList.isEmpty() ? null : String.join(", ", alergiList);
    }

    // 5. Ambil Daftar Obat untuk ComboBox Resep
    public List<String> getDaftarObat() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT obat_id, nama_obat, satuan, stok FROM obat ORDER BY nama_obat ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getInt("obat_id") + " - " + rs.getString("nama_obat")
                        + " (Stok: " + rs.getInt("stok") + " " + rs.getString("satuan") + ")");
            }
        }
        return list;
    }

    // 6. Transaksi Master-Detail: Simpan Pemeriksaan + Resep Obat + Potong Stok + Rujukan (commit/rollback)
    public void simpanPemeriksaanLengkap(
            int kunjunganId, String keluhan, String tekananDarah, double suhuTubuh,
            String diagnosa, String tindakan, String catatan,
            List<Object[]> daftarResep,
            boolean perluRujukan, String tujuanRujukan, String alasanRujukan
    ) throws SQLException, StokObatKurangException {

        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                // A. Simpan header pemeriksaan
                int pemeriksaanId = 0;
                String sqlPeriksa = "INSERT INTO pemeriksaan (kunjungan_id, keluhan, tekanan_darah, suhu_tubuh, diagnosa, tindakan, catatan) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPeriksa, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, kunjunganId);
                    ps.setString(2, keluhan);
                    ps.setString(3, tekananDarah);
                    ps.setDouble(4, suhuTubuh);
                    ps.setString(5, diagnosa);
                    ps.setString(6, tindakan);
                    ps.setString(7, catatan);
                    ps.executeUpdate();

                    try (ResultSet rsKey = ps.getGeneratedKeys()) {
                        if (rsKey.next()) pemeriksaanId = rsKey.getInt(1);
                    }
                }

                // B. Simpan detail resep obat & potong stok
                String sqlCekStok = "SELECT stok FROM obat WHERE obat_id = ? FOR UPDATE";
                String sqlInsertResep = "INSERT INTO resep_obat (pemeriksaan_id, obat_id, jumlah, dosis) VALUES (?, ?, ?, ?)";
                String sqlPotongStok = "UPDATE obat SET stok = stok - ? WHERE obat_id = ?";

                for (Object[] item : daftarResep) {
                    int obatId = (int) item[0];
                    String namaObat = (String) item[1];
                    int jumlahDiminta = (int) item[2];
                    String dosis = (String) item[3];

                    int stokTersedia = 0;
                    try (PreparedStatement psCek = conn.prepareStatement(sqlCekStok)) {
                        psCek.setInt(1, obatId);
                        try (ResultSet rsStok = psCek.executeQuery()) {
                            if (rsStok.next()) stokTersedia = rsStok.getInt("stok");
                        }
                    }

                    if (stokTersedia < jumlahDiminta) {
                        throw new StokObatKurangException(
                            "Stok obat '" + namaObat + "' tidak mencukupi! (Sisa stok: "
                            + stokTersedia + ", Diminta: " + jumlahDiminta + ")"
                        );
                    }

                    try (PreparedStatement psResep = conn.prepareStatement(sqlInsertResep)) {
                        psResep.setInt(1, pemeriksaanId);
                        psResep.setInt(2, obatId);
                        psResep.setInt(3, jumlahDiminta);
                        psResep.setString(4, dosis);
                        psResep.executeUpdate();
                    }

                    try (PreparedStatement psPotong = conn.prepareStatement(sqlPotongStok)) {
                        psPotong.setInt(1, jumlahDiminta);
                        psPotong.setInt(2, obatId);
                        psPotong.executeUpdate();
                    }
                }

                // C. Simpan surat rujukan jika diperlukan
                if (perluRujukan && tujuanRujukan != null && !tujuanRujukan.trim().isEmpty()) {
                    String sqlRujukan = "INSERT INTO rujukan (pemeriksaan_id, faskes_tujuan, alasan_rujukan, tgl_rujukan) " +
                                        "VALUES (?, ?, ?, CURDATE())";
                    try (PreparedStatement psRuj = conn.prepareStatement(sqlRujukan)) {
                        psRuj.setInt(1, pemeriksaanId);
                        psRuj.setString(2, tujuanRujukan.trim());
                        psRuj.setString(3, alasanRujukan.trim());
                        psRuj.executeUpdate();
                    }
                }

                // D. Update status kunjungan jadi 'selesai'
                String sqlSelesai = "UPDATE kunjungan SET status = 'selesai' WHERE kunjungan_id = ?";
                try (PreparedStatement psStatus = conn.prepareStatement(sqlSelesai)) {
                    psStatus.setInt(1, kunjunganId);
                    psStatus.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | StokObatKurangException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 7. Riwayat Pemeriksaan Dokter (lengkap dengan detail vital, resep, & status rujukan)
    public List<String[]> getRiwayatPeriksaDokter(int dokterId, String keyword) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT pm.pemeriksaan_id, k.tgl_kunjungan, k.no_antrean, p.nama, " +
                     "pm.keluhan, pm.tekanan_darah, pm.suhu_tubuh, pm.diagnosa, pm.tindakan, pm.catatan, " +
                     "r.faskes_tujuan " +
                     "FROM pemeriksaan pm " +
                     "JOIN kunjungan k ON pm.kunjungan_id = k.kunjungan_id " +
                     "JOIN pasien p ON k.pasien_id = p.pasien_id " +
                     "LEFT JOIN rujukan r ON r.pemeriksaan_id = pm.pemeriksaan_id " +
                     "WHERE k.dokter_id = ? " +
                     "AND (p.nama LIKE ? OR pm.diagnosa LIKE ? OR k.no_antrean LIKE ?) " +
                     "ORDER BY k.tgl_kunjungan DESC, pm.pemeriksaan_id DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setInt(1, dokterId);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pemeriksaanId = rs.getInt("pemeriksaan_id");
                    String faskes = rs.getString("faskes_tujuan");
                    String statusRujukan = (faskes != null && !faskes.isEmpty()) ? "Dirujuk ke " + faskes : "Tidak Ada";
                    String resepStr = ambilResepByPemeriksaan(conn, pemeriksaanId);

                    list.add(new String[]{
                        rs.getString("tgl_kunjungan"),
                        rs.getString("no_antrean"),
                        rs.getString("nama"),
                        rs.getString("keluhan"),
                        rs.getString("diagnosa"),
                        rs.getString("tindakan") != null ? rs.getString("tindakan") : "-",
                        statusRujukan,
                        rs.getString("tekanan_darah") != null ? rs.getString("tekanan_darah") : "-",
                        String.valueOf(rs.getDouble("suhu_tubuh")),
                        rs.getString("catatan") != null ? rs.getString("catatan") : "-",
                        resepStr
                    });
                }
            }
        }
        return list;
    }

    private String ambilResepByPemeriksaan(Connection conn, int pemeriksaanId) throws SQLException {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT o.nama_obat, ro.jumlah, o.satuan, ro.dosis " +
                     "FROM resep_obat ro JOIN obat o ON ro.obat_id = o.obat_id " +
                     "WHERE ro.pemeriksaan_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pemeriksaanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sb.append("- ").append(rs.getString("nama_obat"))
                      .append(" (").append(rs.getInt("jumlah")).append(" ")
                      .append(rs.getString("satuan")).append(") — ")
                      .append(rs.getString("dosis")).append("\n");
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "- Tidak ada resep obat -";
    }

    // 8. Daftar Surat Rujukan Dokter
    public List<String[]> getDaftarRujukanDokter(int dokterId, String keyword) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT r.rujukan_id, IFNULL(r.tgl_rujukan, k.tgl_kunjungan) AS tgl, " +
                     "k.no_antrean, p.nama, p.nim_nip, p.nik, po.nama_poli, d.no_str, " +
                     "pm.keluhan, pm.diagnosa, r.faskes_tujuan, r.alasan_rujukan " +
                     "FROM rujukan r " +
                     "JOIN pemeriksaan pm ON r.pemeriksaan_id = pm.pemeriksaan_id " +
                     "JOIN kunjungan k ON pm.kunjungan_id = k.kunjungan_id " +
                     "JOIN pasien p ON k.pasien_id = p.pasien_id " +
                     "JOIN poli po ON k.poli_id = po.poli_id " +
                     "JOIN dokter d ON k.dokter_id = d.dokter_id " +
                     "WHERE k.dokter_id = ? " +
                     "AND (p.nama LIKE ? OR r.faskes_tujuan LIKE ? OR pm.diagnosa LIKE ?) " +
                     "ORDER BY r.rujukan_id DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setInt(1, dokterId);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idRujukan = rs.getInt("rujukan_id");
                    list.add(new String[]{
                        "RUJ-" + String.format("%04d", idRujukan),
                        rs.getString("tgl"),
                        rs.getString("no_antrean"),
                        rs.getString("nama"),
                        rs.getString("nim_nip") != null ? rs.getString("nim_nip") : "-",
                        rs.getString("diagnosa"),
                        rs.getString("faskes_tujuan"),
                        rs.getString("alasan_rujukan"),
                        rs.getString("nama_poli"),
                        rs.getString("no_str") != null ? rs.getString("no_str") : "-",
                        rs.getString("keluhan")
                    });
                }
            }
        }
        return list;
    }
}

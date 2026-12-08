package dao;

import config.Koneksi;
import exception.KuotaPenuhException;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AntreanDAO {

    // Untuk ambil daftar Poli untuk ComboBox (dengan format: "1 - Poli Umum (UM)")
    public List<String> getDaftarPoli() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT poli_id, kode_poli, nama_poli FROM poli";
        try (Connection conn = Koneksi.getKoneksi();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getInt("poli_id") + " - " + rs.getString("nama_poli") + " (" + rs.getString("kode_poli") + ")");
            }
        }
        return list;
    }

    // Ambil daftar Dokter berdasarkan poli_id
    public List<String> getDaftarDokterByPoli(int poliId) throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT dokter_id, nama_dokter FROM dokter WHERE poli_id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, poliId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getInt("dokter_id") + " - " + rs.getString("nama_dokter"));
            }
        }
        return list;
    }

    // Proses daftar antrean baru + validasi kuota (Custom Exception)
    public String daftarAntrean(int pasienId, int dokterId, int poliId, String tglKunjungan, String penjamin)
            throws SQLException, KuotaPenuhException {
        try (Connection conn = Koneksi.getKoneksi()) {
            // 1. Cek kuota harian poli & kode poli
            int kuotaMax = 25;
            String kodePoli = "UM";
            String sqlPoli = "SELECT kode_poli, kuota_harian FROM poli WHERE poli_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlPoli)) {
                ps.setInt(1, poliId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    kodePoli = rs.getString("kode_poli");
                    kuotaMax = rs.getInt("kuota_harian");
                }
            }

            // 2. Hitung jumlah antrean pada tanggal & poli tersebut
            int jumlahTerdaftar = 0;
            String sqlHitung = "SELECT COUNT(*) AS total FROM kunjungan WHERE poli_id = ? AND tgl_kunjungan = ? AND status != 'batal'";
            try (PreparedStatement ps = conn.prepareStatement(sqlHitung)) {
                ps.setInt(1, poliId);
                ps.setString(2, tglKunjungan);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    jumlahTerdaftar = rs.getInt("total");
                }
            }

            // Kondisi Ketika Lempar Custom Exception jika kuota penuh!
            if (jumlahTerdaftar >= kuotaMax) {
                throw new KuotaPenuhException("Maaf, kuota harian untuk poli ini pada tanggal " + tglKunjungan + " sudah penuh (" + kuotaMax + " pasien)!");
            }

            // 3. Generate Nomor Antrean (contoh: UM-001)
            int urutanBaru = jumlahTerdaftar + 1;
            String noAntrean = String.format("%s-%03d", kodePoli, urutanBaru);

            // 4. Simpan ke tabel kunjungan
            String sqlInsert = "INSERT INTO kunjungan (pasien_id, dokter_id, poli_id, tgl_kunjungan, no_antrean, urutan, jam_datang, jenis_daftar, penjamin, status) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, 'mandiri', ?, 'menunggu')";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, pasienId);
                ps.setInt(2, dokterId);
                ps.setInt(3, poliId);
                ps.setString(4, tglKunjungan);
                ps.setString(5, noAntrean);
                ps.setInt(6, urutanBaru);
                ps.setTime(7, Time.valueOf(LocalTime.now()));
                ps.setString(8, penjamin.toLowerCase());
                ps.executeUpdate();
            }

            return noAntrean;
        }
    }

    // Ambil Antrean Aktif Pasien yang statusnya menunggu / diperiksa
    public List<String[]> getAntreanAktifPasien(int pasienId) throws SQLException {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT k.no_antrean, k.tgl_kunjungan, p.nama_poli, d.nama_dokter, k.penjamin, k.status " +
                     "FROM kunjungan k " +
                     "JOIN poli p ON k.poli_id = p.poli_id " +
                     "JOIN dokter d ON k.dokter_id = d.dokter_id " +
                     "WHERE k.pasien_id = ? AND k.status IN ('menunggu', 'diperiksa') " +
                     "ORDER BY k.tgl_kunjungan DESC, k.urutan ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pasienId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                data.add(new String[]{
                    rs.getString("no_antrean"),
                    rs.getString("tgl_kunjungan"),
                    rs.getString("nama_poli"),
                    rs.getString("nama_dokter"),
                    rs.getString("penjamin").toUpperCase(),
                    rs.getString("status").toUpperCase()
                });
            }
        }
        return data;
    }

    // Ambil Riwayat Rekam Medis Pasien beserta E-Resep & Surat Rujukan
    public List<String[]> getRiwayatMedisPasien(int pasienId) throws SQLException {
        List<String[]> data = new ArrayList<>();
        String sql = "SELECT pm.pemeriksaan_id AS pid, k.tgl_kunjungan, p.nama_poli, d.nama_dokter, d.no_str, " +
                     "pm.keluhan, pm.tekanan_darah, pm.suhu_tubuh, pm.diagnosa, pm.tindakan, " +
                     "r.rujukan_id, IFNULL(r.tgl_rujukan, k.tgl_kunjungan) AS tgl_rujukan, " +
                     "r.faskes_tujuan, r.alasan_rujukan " +
                     "FROM kunjungan k " +
                     "JOIN poli p ON k.poli_id = p.poli_id " +
                     "JOIN dokter d ON k.dokter_id = d.dokter_id " +
                     "JOIN pemeriksaan pm ON k.kunjungan_id = pm.kunjungan_id " +
                     "LEFT JOIN rujukan r ON r.pemeriksaan_id = pm.pemeriksaan_id " +
                     "WHERE k.pasien_id = ? ORDER BY k.kunjungan_id DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pasienId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pid = rs.getInt("pid");
                    int rujukanId = rs.getInt("rujukan_id");
                    String faskes = rs.getString("faskes_tujuan");
                    String alasan = rs.getString("alasan_rujukan");
                    String noRujukan = rujukanId > 0 ? "RUJ-" + String.format("%04d", rujukanId) : "";
                    String statusRujukan = (faskes != null && !faskes.isEmpty())
                            ? "DIRUJUK ke " + faskes
                            : "Tidak Ada";

                    // Ambil daftar obat dari resep_obat untuk pemeriksaan ini
                    StringBuilder resepStr = new StringBuilder();
                    String sqlResep = "SELECT o.nama_obat, ro.jumlah, o.satuan, ro.dosis " +
                                      "FROM resep_obat ro JOIN obat o ON ro.obat_id = o.obat_id " +
                                      "WHERE ro.pemeriksaan_id = ?";
                    try (PreparedStatement psObat = conn.prepareStatement(sqlResep)) {
                        psObat.setInt(1, pid);
                        try (ResultSet rsObat = psObat.executeQuery()) {
                            while (rsObat.next()) {
                                resepStr.append("- ")
                                        .append(rsObat.getString("nama_obat"))
                                        .append(" (").append(rsObat.getInt("jumlah")).append(" ")
                                        .append(rsObat.getString("satuan")).append(") — ")
                                        .append(rsObat.getString("dosis")).append("\n");
                            }
                        }
                    }

                    data.add(new String[]{
                        rs.getString("tgl_kunjungan"),
                        rs.getString("nama_poli"),
                        rs.getString("nama_dokter"),
                        rs.getString("keluhan"),
                        rs.getString("diagnosa"),
                        rs.getString("tindakan") != null ? rs.getString("tindakan") : "-",
                        statusRujukan,
                        resepStr.length() > 0 ? resepStr.toString() : "- Tidak ada resep obat -",
                        faskes != null ? faskes : "",
                        alasan != null ? alasan : "",
                        noRujukan,
                        rs.getString("tgl_rujukan") != null ? rs.getString("tgl_rujukan") : rs.getString("tgl_kunjungan"),
                        rs.getString("no_str") != null ? rs.getString("no_str") : "-",
                        rs.getString("tekanan_darah") != null ? rs.getString("tekanan_darah") : "-",
                        String.valueOf(rs.getDouble("suhu_tubuh"))
                    });
                }
            }
        }
        return data;
    }
}







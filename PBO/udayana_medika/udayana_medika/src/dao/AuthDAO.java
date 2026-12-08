package dao;

import config.Koneksi;
import java.sql.*;
import model.*;

public class AuthDAO {

    // Proses Login yg otomatis mendeteksi role & mengembalikan objek subclass AkunPengguna
    public AkunPengguna login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM akun WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int akunId = rs.getInt("akun_id");
                String role = rs.getString("role");

                if ("pasien".equals(role)) {
                    return getProfilPasien(conn, akunId, username);
                } else if ("dokter".equals(role)) {
                    return getProfilDokter(conn, akunId, username);
                } else if ("admin".equals(role)) {
                    return new Admin(akunId, username);
                }
            }
        }
        return null; // Login gagal (username/password salah)
    }

    private Pasien getProfilPasien(Connection conn, int akunId, String username) throws SQLException {
        String sql = "SELECT * FROM pasien WHERE akun_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, akunId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Pasien(
                    akunId, username,
                    rs.getInt("pasien_id"),
                    rs.getString("nik"),
                    rs.getString("nim_nip"),
                    rs.getString("nama"),
                    rs.getString("kategori"),
                    rs.getString("riwayat_alergi")
                );
            }
        }
        return null;
    }

    private Dokter getProfilDokter(Connection conn, int akunId, String username) throws SQLException {
        String sql = "SELECT * FROM dokter WHERE akun_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, akunId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Dokter(
                    akunId, username,
                    rs.getInt("dokter_id"),
                    rs.getInt("poli_id"),
                    rs.getString("nama_dokter"),
                    rs.getString("spesialisasi")
                );
            }
        }
        return null;
    }

    // Proses Registrasi Akun Pasien Baru (Transaksi 2 tabel: akun & pasien)
    public boolean registerPasien(String username, String password, String nik, String nimNip,
                                  String nama, String jk, String tglLahir, String alamat,
                                  String noHp, String kategori, String alergi) throws SQLException {
        Connection conn = Koneksi.getKoneksi();
        try {
            conn.setAutoCommit(false);

            String sqlAkun = "INSERT INTO akun (username, password, role) VALUES (?, ?, 'pasien')";
            int akunIdBaru = 0;
            try (PreparedStatement psAkun = conn.prepareStatement(sqlAkun, Statement.RETURN_GENERATED_KEYS)) {
                psAkun.setString(1, username);
                psAkun.setString(2, password);
                psAkun.executeUpdate();
                ResultSet keys = psAkun.getGeneratedKeys();
                if (keys.next()) akunIdBaru = keys.getInt(1);
            }

            String sqlPasien = "INSERT INTO pasien (akun_id, nik, nim_nip, nama, jk, tgl_lahir, alamat, no_hp, kategori, riwayat_alergi) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psPasien = conn.prepareStatement(sqlPasien)) {
                psPasien.setInt(1, akunIdBaru);
                psPasien.setString(2, nik);
                psPasien.setString(3, nimNip.isEmpty() ? null : nimNip);
                psPasien.setString(4, nama);
                psPasien.setString(5, jk);
                psPasien.setString(6, tglLahir);
                psPasien.setString(7, alamat);
                psPasien.setString(8, noHp);
                psPasien.setString(9, kategori);
                psPasien.setString(10, alergi.isEmpty() ? "Tidak ada" : alergi);
                psPasien.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
}




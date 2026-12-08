package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/udayana_medika";
    private static final String USER = "root";
    private static final String PASS = "";

    private Koneksi() {}

    public static Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (Connection conn = getKoneksi()) {
            if (conn != null) {
                System.out.println("BERHASIL konek ke database udayana_medika!");
            }
        } catch (SQLException e) {
            System.out.println("GAGAL konek: " + e.getMessage());
        }
    }
}
package model;

public class Admin extends AkunPengguna {

    public Admin(int id, String username) {
        super(id, username, "admin");
    }

    public Admin(int id, String username, String role) {
        super(id, username, role);
    }

    @Override
    public String getNamaTampilan() {
        return "Administrator";
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{
            "Dashboard",
            "Layanan & Antrean",
            "Master Data",
            "Laporan Kunjungan"
        };
    }
}
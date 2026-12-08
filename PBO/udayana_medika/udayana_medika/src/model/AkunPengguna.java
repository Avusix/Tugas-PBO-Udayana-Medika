package model;

public abstract class AkunPengguna {
    private final int akunId;
    private final String username;
    private final String role;

    public AkunPengguna(int akunId, String username, String role) {
        this.akunId = akunId;
        this.username = username;
        this.role = role;
    }

    public int getAkunId() { return akunId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    public abstract String getNamaTampilan();
    public abstract String[] getDaftarMenu();
}



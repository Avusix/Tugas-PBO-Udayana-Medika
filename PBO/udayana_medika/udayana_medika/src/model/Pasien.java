package model;

public class Pasien extends AkunPengguna {
    private final int pasienId;
    private String nik;
    private String nimNip;
    private String nama;
    private String kategori;
    private String riwayatAlergi;

    public Pasien(int akunId, String username, int pasienId, String nik, String nimNip, String nama, String kategori, String riwayatAlergi) {
        super(akunId, username, "pasien");
        this.pasienId = pasienId;
        this.nik = nik;
        this.nimNip = nimNip;
        this.nama = nama;
        this.kategori = kategori;
        this.riwayatAlergi = riwayatAlergi;
    }

    public int getPasienId() { return pasienId; }
    public String getNik() { return nik; }
    public String getNimNip() { return nimNip; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getRiwayatAlergi() { return riwayatAlergi; }

    @Override
    public String getNamaTampilan() {
        return nama + " (" + kategori.toUpperCase() + ")";
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{"Beranda", "Ambil Antrean", "Rekam Medis"};
    }
}



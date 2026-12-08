package model;

public class Dokter extends AkunPengguna implements PenerbitRujukan {
    private final int dokterId;
    private int poliId;
    private String namaDokter;
    private String spesialisasi;

    public Dokter(int akunId, String username, int dokterId, int poliId, String namaDokter, String spesialisasi) {
        super(akunId, username, "dokter");
        this.dokterId = dokterId;
        this.poliId = poliId;
        this.namaDokter = namaDokter;
        this.spesialisasi = spesialisasi;
    }

    public int getDokterId() { return dokterId; }
    public int getPoliId() { return poliId; }
    public String getNamaDokter() { return namaDokter; }
    public String getSpesialisasi() { return spesialisasi; }

    @Override
    public String getNamaTampilan() {
        return namaDokter;
    }

    @Override
    public String[] getDaftarMenu() {
        return new String[]{"Antrean Hari Ini", "Riwayat Pemeriksaan", "Rujukan Medis"};
    }

    @Override
    public String buatHeaderSuratRujukan() {
        return "====================================================\n"
             + "            SURAT RUJUKAN MEDIS DIGITAL\n"
             + "        KLINIK UDAYANA MEDIKA — UNUD BALI\n"
             + "====================================================\n"
             + "Dokter Perujuk : " + namaDokter + " (" + spesialisasi + ")\n";
    }
}







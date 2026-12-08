package model;

/**
 * Interface kustom untuk peran yang memiliki kewenangan menerbitkan surat rujukan medis.
 * Diimplementasikan oleh class Dokter.
 */
public interface PenerbitRujukan {
    String buatHeaderSuratRujukan();
}

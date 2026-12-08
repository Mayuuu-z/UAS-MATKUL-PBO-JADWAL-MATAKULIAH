package model;

import java.util.Locale;
import model.JadwalKuliah.*;
import model.*;

public final class JadwalKuliah {
    public enum Jenis { MKU, MKF, PRODI }

    public enum Status {
        DITETAPKAN("Ditetapkan untuk Kepala MKU"),
        DRAF("Draf"),
        MENUNGGU_PERSETUJUAN("Menunggu Persetujuan Dekan"),
        DISETUJUI_DEKAN("Disetujui Dekan"),
        PERLU_REVISI("Perlu Revisi"),
        DIKEMBALIKAN("Dikembalikan"),
        MENUNGGU_PENGECEKAN("Menunggu Pengecekan"),
        SIAP_DIPETAKAN("Siap Dipetakan"),
        TERPETAKAN("Terpetakan"),
        DIRILIS("Dirilis");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private final String kode;
    private final String nama;
    private final Jenis jenis;
    private Status status;
    private String dosen;
    private SlotJadwal slot;
    private String catatan = "";

    public JadwalKuliah(String kode, String nama) throws DataTidakValidException {
        this(kode, nama, Jenis.MKU, Status.DITETAPKAN, null, null);
    }

    JadwalKuliah(String kode, String nama, Jenis jenis, Status status,
                        String dosen, SlotJadwal slot) throws DataTidakValidException {
        this.kode = normalisasiKode(kode);
        this.nama = JadwalKuliah.teks(nama, "Nama mata kuliah");
        this.jenis = jenis;
        this.status = status;
        this.dosen = dosen == null ? null : teks(dosen, "Dosen");
        this.slot = slot;
    }

    public static JadwalKuliah dariFile(String kode, String nama, Jenis jenis, String dosen,
                                     Status status, SlotJadwal slot, String catatan)
            throws DataTidakValidException {
        if (status == Status.DITETAPKAN && (jenis != Jenis.MKU || slot != null)) {
            throw new DataTidakValidException("Status Ditetapkan hanya untuk MKU yang belum memiliki slot.");
        }
        if (jenis == Jenis.MKU && switch (status) {
            case DRAF, MENUNGGU_PERSETUJUAN, PERLU_REVISI, DISETUJUI_DEKAN -> true;
            default -> false;
        }) {
            throw new DataTidakValidException("Status draf atau persetujuan Dekan hanya untuk MKF dan prodi.");
        }
        if (status != Status.DITETAPKAN && dosen.isBlank()) {
            throw new DataTidakValidException("Dosen wajib diisi untuk status " + status.getLabel() + ".");
        }
        if ((status == Status.SIAP_DIPETAKAN || status == Status.TERPETAKAN || status == Status.DIRILIS)
                && slot == null) {
            throw new DataTidakValidException("Tanggal, jam, dan ruang wajib diisi untuk status " + status.getLabel() + ".");
        }
        if (status == Status.DIRILIS && jenis != Jenis.PRODI) {
            throw new DataTidakValidException("Hanya jadwal prodi yang boleh berstatus Dirilis.");
        }
        JadwalKuliah hasil = new JadwalKuliah(kode, nama, jenis, status,
                dosen.isBlank() ? null : JadwalKuliah.teks(dosen, "Dosen"), slot);
        if (status == Status.PERLU_REVISI || status == Status.DIKEMBALIKAN || !catatan.isBlank()) {
            hasil.catatan = JadwalKuliah.teks(catatan, "Catatan");
        }
        return hasil;
    }

    static String normalisasiKode(String kode) throws DataTidakValidException {
        String hasil = JadwalKuliah.teks(kode, "Kode").toUpperCase(Locale.ROOT);
        if (!hasil.matches("[A-Z0-9][A-Z0-9-]{1,14}")) {
            throw new DataTidakValidException("Kode harus 2–15 karakter berupa huruf, angka, atau tanda hubung.");
        }
        return hasil;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public Jenis getJenis() { return jenis; }
    public Status getStatus() { return status; }
    public String getDosen() { return dosen; }

    public String getNamaDosen() { return dosen == null ? "" : dosen; }
    public SlotJadwal getSlot() { return slot; }
    public String getCatatan() { return catatan; }

    public void setDosen(String dosen) throws DataTidakValidException {
        bolehDitanganiKepalaMku();
        if (dosen == null) {
            throw new DataTidakValidException("Dosen wajib dipilih.");
        }
        this.dosen = dosen == null ? null : teks(dosen, "Dosen");
    }

    void bolehDitanganiKepalaMku() throws DataTidakValidException {
        if (jenis != Jenis.MKU || (status != Status.DITETAPKAN && status != Status.DIKEMBALIKAN)) {
            throw new DataTidakValidException("Pilih MKU yang baru ditetapkan atau dikembalikan BPAP.");
        }
    }

    public void kirimMku() throws DataTidakValidException {
        bolehDitanganiKepalaMku();
        if (dosen == null) {
            throw new DataTidakValidException("Pilih dosen pengampu sebelum mengirim MKU ke BPAP.");
        }
        catatan = "";
        status = Status.MENUNGGU_PENGECEKAN;
    }

    void wajibDrafKaprodi() throws DataTidakValidException {
        if (jenis == Jenis.MKU || (status != Status.DRAF
                && status != Status.PERLU_REVISI && status != Status.DIKEMBALIKAN)) {
            throw new DataTidakValidException("Pilih draf MKF/prodi, atau jadwal yang perlu diperbaiki.");
        }
    }

    public void putuskanDekan(boolean setuju, String alasan) throws DataTidakValidException {
        wajibBerstatus(Status.MENUNGGU_PERSETUJUAN);
        catatan = setuju ? "" : JadwalKuliah.teks(alasan, "Catatan revisi");
        status = setuju ? Status.DISETUJUI_DEKAN : Status.PERLU_REVISI;
    }

    public boolean siapDicekBpap() {
        return status == Status.MENUNGGU_PENGECEKAN || status == Status.DISETUJUI_DEKAN
                || status == Status.SIAP_DIPETAKAN;
    }

    public void kembalikanKePengirim(String alasan) throws DataTidakValidException {
        if (!siapDicekBpap()) {
            throw new DataTidakValidException("Hanya jadwal dalam tahap pengecekan BPAP yang bisa dikembalikan.");
        }
        catatan = JadwalKuliah.teks(alasan, "Catatan bentrok");
        status = Status.DIKEMBALIKAN;
    }

    boolean slotDipesan() {
        return status == Status.SIAP_DIPETAKAN || status == Status.TERPETAKAN || status == Status.DIRILIS;
    }

    void wajibBerstatus(Status target) throws DataTidakValidException {
        if (status != target) {
            throw new DataTidakValidException(kode + " berstatus " + status.getLabel()
                    + ". Tahap ini memerlukan status " + target.getLabel() + ".");
        }
    }

    void catatSlotLolos(SlotJadwal usulan) {
        slot = usulan;
        status = Status.SIAP_DIPETAKAN;
    }

    void petakan() { status = Status.TERPETAKAN; }

    void rilis() throws DataTidakValidException {
        if (jenis != Jenis.PRODI) {
            throw new DataTidakValidException("Hanya jadwal prodi yang bisa dirilis. MKU dan MKF menjadi acuan.");
        }
        wajibBerstatus(Status.TERPETAKAN);
        status = Status.DIRILIS;
    }
    void simpanPerbaikan(String dosen, SlotJadwal slot) throws DataTidakValidException {
        this.dosen = dosen == null ? null : teks(dosen, "Dosen");
        this.slot = slot;
        this.status = Status.DRAF;
    }

    void tandaiDiajukan() {
        catatan = "";
        status = Status.MENUNGGU_PERSETUJUAN;
    }
    public static String teks(String nilai, String namaKolom) throws DataTidakValidException {
        if (nilai == null || nilai.isBlank()) {
            throw new DataTidakValidException(namaKolom + " wajib diisi.");
        }
        if (nilai.chars().anyMatch(c -> c == ';' || Character.isISOControl(c))) {
            throw new DataTidakValidException(namaKolom + " tidak boleh memuat titik koma atau karakter kontrol.");
        }
        return nilai.strip();
    }

    public static class DataTidakValidException extends Exception {
        private static final long serialVersionUID = 1L;
    
        public DataTidakValidException(String pesan) {
            super(pesan);
        }
    }

    public static class JadwalBentrokException extends Exception {
        private static final long serialVersionUID = 1L;
    
        public JadwalBentrokException(String pesan) {
            super(pesan);
        }
    }

    public static class FormatDataException extends Exception {
        private static final long serialVersionUID = 1L;
    
        public FormatDataException(String pesan) {
            super(pesan);
        }
    }
}

package model;

import java.util.ArrayList;
import java.util.List;
import model.DaftarJadwal;
import model.JadwalKuliah;
import model.JadwalKuliah.Jenis;
import model.Pengguna;

/** Ringkasan status terbaru dari data jadwal yang sudah ada. */
public final class Notifikasi {
    private final String pesan;

    private Notifikasi(String pesan) { this.pesan = pesan; }

    public String getPesan() { return pesan; }

    public static List<Notifikasi> untuk(Pengguna penerima, DaftarJadwal daftar) {
        List<Notifikasi> hasil = new ArrayList<>();
        for (JadwalKuliah jadwal : daftar.semua()) {
            String isi = pesanUntuk(penerima, jadwal);
            if (!isi.isEmpty()) {
                hasil.add(new Notifikasi(jadwal.getKode() + " | " + isi));
            }
        }
        return List.copyOf(hasil);
    }

    private static String pesanUntuk(Pengguna penerima, JadwalKuliah jadwal) {
        boolean mku = jadwal.getJenis() == Jenis.MKU;
        return switch (jadwal.getStatus()) {
            case DITETAPKAN -> penerima instanceof KepalaMku ? "MKU dari WRA siap ditangani." : "";
            case MENUNGGU_PERSETUJUAN -> penerima instanceof Dekan ? "Draf menunggu persetujuan." : "";
            case MENUNGGU_PENGECEKAN -> penerima instanceof Bpap ? "Jadwal masuk untuk diperiksa." : "";
            case DISETUJUI_DEKAN -> penerima instanceof Bpap ? "Jadwal disetujui dan siap diperiksa."
                    : penerima instanceof Kaprodi ? "Jadwal disetujui Dekan." : "";
            case PERLU_REVISI -> penerima instanceof Kaprodi ? "Dekan meminta revisi. " + jadwal.getCatatan() : "";
            case DIKEMBALIKAN -> ((mku && penerima instanceof KepalaMku) || (!mku && penerima instanceof Kaprodi))
                    ? "BPAP mengembalikan jadwal. " + jadwal.getCatatan() : "";
            case TERPETAKAN -> penerima instanceof Kaprodi && jadwal.getJenis() != Jenis.PRODI
                    ? "Acuan " + jadwal.getJenis() + " terpetakan." : "";
            default -> "";
        };
    }
}

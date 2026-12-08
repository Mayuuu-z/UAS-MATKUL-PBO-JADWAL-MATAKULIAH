package model;

import java.util.List;
import model.JadwalKuliah.*;
import model.*;

public abstract class Pengguna {
    public enum Aksi {
        INPUT_MKU("Input dan tetapkan MKU"),
        PILIH_DOSEN("Pilih atau ganti dosen pengampu MKU"),
        KIRIM_MKU("Kirim MKU ke BPAP"),
        DRAF_MKF("Susun draf MKF"),
        DRAF_PRODI("Susun draf prodi"),
        PERBAIKI_DRAF("Perbaiki draf MKF atau prodi"),
        AJUKAN("Ajukan draf ke Dekan"),
        SETUJUI("Setujui jadwal dan teruskan ke BPAP"),
        MINTA_REVISI("Minta revisi jadwal"),
        CEK_BENTROK("Cek bentrok usulan ruang dan waktu"),
        PETAKAN("Petakan slot yang sudah lolos"),
        RILIS("Rilis jadwal prodi"),
        LIHAT_DAFTAR("Lihat jadwal dan catatan"),
        LIHAT_NOTIFIKASI("Lihat notifikasi jadwal");

        private final String label;
        Aksi(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private final String namaPeran;

    protected Pengguna(String namaPeran) { this.namaPeran = namaPeran; }

    public String getNamaPeran() { return namaPeran; }

    public abstract List<Aksi> daftarAksi();

    public static Pengguna login(String username, String password) throws DataTidakValidException {
        if (!"demo123".equals(password)) {
            throw new DataTidakValidException("Username atau password salah.");
        }
        return switch (username.toLowerCase(java.util.Locale.ROOT)) {
            case "wra" -> new Wra();
            case "kepalamku" -> new KepalaMku();
            case "kaprodi" -> new Kaprodi();
            case "dekan" -> new Dekan();
            case "bpap" -> new Bpap();
            default -> throw new DataTidakValidException("Username atau password salah.");
        };
    }
}

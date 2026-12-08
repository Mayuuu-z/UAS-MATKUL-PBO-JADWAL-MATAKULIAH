package view;

import model.JadwalKuliah.DataTidakValidException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import model.JadwalKuliah;
import model.Pengguna;
import model.Pengguna.Aksi;
import model.SlotJadwal;
import model.Notifikasi;

public final class ConsoleView {
    private final Scanner input;
    private final PrintStream output;

    public ConsoleView(InputStream input, PrintStream output) {
        this.input = new Scanner(input, StandardCharsets.UTF_8);
        this.output = output;
    }

    public void menuUtama(boolean belumDisimpan) {
        pesan("\n=== SIAKAD | Perilisan Jadwal Kuliah Prodi ===");
        if (belumDisimpan) {
            pesan("Ada perubahan yang belum disimpan ke file.");
        }
        pesan("1. Login");
        pesan("2. Lihat jadwal publik (Mahasiswa)");
        pesan("3. Simpan CSV");
        pesan("4. Muat ulang CSV");
        pesan("0. Keluar");
    }

    public void menuPengguna(Pengguna petugas, List<Aksi> aksi) {
        pesan("\n=== " + petugas.getNamaPeran() + " ===");
        for (int i = 0; i < aksi.size(); i++) {
            pesan((i + 1) + ". " + aksi.get(i).getLabel());
        }
        pesan("0. Kembali ke menu utama");
    }

    public void tampilkanJadwal(List<JadwalKuliah> daftar) {
        if (daftar.isEmpty()) {
            pesan("Tidak ada jadwal untuk ditampilkan.");
            return;
        }
        for (JadwalKuliah jadwal : daftar) {
            pesan(jadwal.getKode() + " | " + jadwal.getJenis() + " | " + jadwal.getNama()
                    + " | " + jadwal.getStatus().getLabel());
            if (!jadwal.getNamaDosen().isEmpty()) {
                pesan("   Dosen: " + jadwal.getNamaDosen());
            }
            SlotJadwal slot = jadwal.getSlot();
            if (slot != null) {
                String label = switch (jadwal.getStatus()) {
                    case TERPETAKAN, DIRILIS -> "Slot";
                    default -> "Usulan";
                };
                pesan("   " + label + ": " + slot.getTanggal() + " | " + slot.getMulai() + "–"
                        + slot.getSelesai() + " | Ruang " + slot.getRuang());
            }
            if (!jadwal.getCatatan().isEmpty()) {
                pesan("   Catatan: " + jadwal.getCatatan());
            }
        }
    }

    public String baca(String pertanyaan) {
        output.print(pertanyaan + ": ");
        output.flush();
        return input.nextLine().strip();
    }

    public void tampilkanNotifikasi(List<Notifikasi> notifikasi) {
        if (notifikasi.isEmpty()) {
            pesan("Belum ada notifikasi untuk peran ini.");
        } else {
            notifikasi.forEach(item -> pesan(item.getPesan()));
        }
    }

    public String wajibIsi(String pertanyaan) throws DataTidakValidException {
        String nilai = baca(pertanyaan);
        if (nilai.isEmpty()) {
            throw new DataTidakValidException(pertanyaan + " wajib diisi.");
        }
        return nilai;
    }

    public void pesan(String teks) { output.println(teks); }

    public void pemisah() { pesan("----------------------------------------"); }

    public void tutup() { input.close(); }
}

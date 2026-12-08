package controller;

import java.util.List;
import java.util.function.Predicate;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah;
import model.SlotJadwal;
import view.ConsoleView;

/** Membaca dan memvalidasi pilihan, dosen, dan slot dari console. */
public final class InputJadwalController {
    private final ConsoleView view;
    private final DaftarJadwal jadwal;
    private final List<String> daftarDosen = List.of("Rina Pratama", "Budi Wijaya", "Maya Putri");

    public InputJadwalController(ConsoleView view, DaftarJadwal jadwal) {
        this.view = view;
        this.jadwal = jadwal;
    }
    public JadwalKuliah pilihJadwal(Predicate<JadwalKuliah> filter, String jikaKosong)
            throws DataTidakValidException {
        List<JadwalKuliah> daftar = jadwal.semua().stream().filter(filter).toList();
        if (daftar.isEmpty()) {
            throw new DataTidakValidException(jikaKosong);
        }
        view.tampilkanJadwal(daftar);
        JadwalKuliah item = jadwal.cari(view.wajibIsi("Kode jadwal"));
        if (!filter.test(item)) {
            throw new DataTidakValidException(item.getKode() + " tidak tersedia untuk aksi ini. Pilih dari daftar.");
        }
        return item;
    }

    public String pilihDosen() throws DataTidakValidException {
        for (int i = 0; i < daftarDosen.size(); i++) {
            view.pesan((i + 1) + ". " + daftarDosen.get(i));
        }
        return daftarDosen.get(bacaPilihan(1, daftarDosen.size()) - 1);
    }

    public SlotJadwal bacaSlot() throws DataTidakValidException {
        return new SlotJadwal(view.wajibIsi("Tanggal (YYYY-MM-DD)"), view.wajibIsi("Jam mulai (HH:mm)"),
                view.wajibIsi("Jam selesai (HH:mm)"), view.wajibIsi("Ruang"));
    }

    public boolean ya(String pertanyaan) { return view.baca(pertanyaan).equalsIgnoreCase("y"); }

    public int bacaPilihan(int min, int max) throws DataTidakValidException {
        int nilai = Integer.parseInt(view.wajibIsi("Pilihan"));
        if (nilai < min || nilai > max) {
            throw new DataTidakValidException("Pilih angka " + min + " sampai " + max + ".");
        }
        return nilai;
    }

    public void tampilkan(Predicate<JadwalKuliah> filter) {
        view.tampilkanJadwal(jadwal.semua().stream().filter(filter).toList());
    }
}

package controller;

import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.JadwalKuliah.Jenis;
import model.JadwalKuliah.Status;
import model.KepalaMku;
import model.Pengguna;
import model.Pengguna.Aksi;
import model.Wra;
import view.ConsoleView;

public final class MkuController {
    private final ConsoleView view;
    private final DaftarJadwal jadwal;
    private final InputJadwalController input;

    public MkuController(ConsoleView view, DaftarJadwal jadwal) {
        this.view = view;
        this.jadwal = jadwal;
        this.input = new InputJadwalController(view, jadwal);
    }

    public boolean jalankan(Pengguna pengguna, Aksi aksi)
            throws DataTidakValidException, JadwalBentrokException {
        switch (aksi) {
            case INPUT_MKU -> {
                ((Wra) pengguna).tetapkanMku(jadwal, view.wajibIsi("Kode MKU"), view.wajibIsi("Nama mata kuliah"));
                view.pesan("MKU ditetapkan. Kepala MKU dapat membuka jadwal untuk memilih dosen.");
            }
            case PILIH_DOSEN -> {
                JadwalKuliah item = input.pilihJadwal(this::masukMenuKepalaMku, "Belum ada MKU yang ditetapkan atau dikembalikan.");
                ((KepalaMku) pengguna).pilihPengampu(item, input.pilihDosen());
                view.pesan("Dosen tersimpan. Gunakan menu Kirim MKU untuk meneruskan ke BPAP.");
            }
            case KIRIM_MKU -> {
                JadwalKuliah item = input.pilihJadwal(this::masukMenuKepalaMku, "Belum ada MKU yang dapat dikirim.");
                ((KepalaMku) pengguna).kirimKeBpap(item);
                view.pesan("MKU dikirim. BPAP dapat melihat status Menunggu Pengecekan.");
            }
            default -> throw new DataTidakValidException("Aksi tidak sesuai controller.");
        }
        return true;
    }
    private boolean masukMenuKepalaMku(JadwalKuliah item) {
        return item.getJenis() == Jenis.MKU
                && (item.getStatus() == Status.DITETAPKAN || item.getStatus() == Status.DIKEMBALIKAN);
    }
}

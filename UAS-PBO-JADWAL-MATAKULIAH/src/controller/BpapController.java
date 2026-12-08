package controller;

import model.Bpap;
import model.Kaprodi;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.JadwalKuliah.Jenis;
import model.JadwalKuliah.Status;
import model.Pengguna;
import model.Pengguna.Aksi;
import model.SlotJadwal;
import view.ConsoleView;

public final class BpapController {
    private final ConsoleView view;
    private final DaftarJadwal jadwal;
    private final InputJadwalController input;

    public BpapController(ConsoleView view, DaftarJadwal jadwal) {
        this.view = view;
        this.jadwal = jadwal;
        this.input = new InputJadwalController(view, jadwal);
    }

    public boolean jalankan(Pengguna pengguna, Aksi aksi)
            throws DataTidakValidException, JadwalBentrokException {
        switch (aksi) {
            case CEK_BENTROK -> { return cekBentrok((Bpap) pengguna); }
            case PETAKAN -> {
                JadwalKuliah item = input.pilihJadwal(j -> j.getStatus() == Status.SIAP_DIPETAKAN,
                        "Belum ada jadwal berstatus Siap Dipetakan.");
                ((Bpap) pengguna).petakan(jadwal, item.getKode());
                view.pesan(item.getJenis() == Jenis.PRODI
                        ? "Slot prodi terpetakan dan bisa dirilis."
                        : "Jadwal terpetakan dan tersedia bagi Kaprodi sebagai acuan.");
            }
            case RILIS -> {
                JadwalKuliah item = input.pilihJadwal(j -> j.getJenis() == Jenis.PRODI && j.getStatus() == Status.TERPETAKAN,
                        "Belum ada jadwal prodi berstatus Terpetakan.");
                ((Bpap) pengguna).rilis(jadwal, item.getKode());
                view.pesan("Jadwal prodi dirilis. Dosen dan mahasiswa dapat melihatnya.");
            }
            default -> throw new DataTidakValidException("Aksi tidak sesuai controller.");
        }
        return true;
    }
    private boolean cekBentrok(Bpap bpap) throws DataTidakValidException {
        JadwalKuliah item = input.pilihJadwal(JadwalKuliah::siapDicekBpap,
                "Belum ada jadwal yang menunggu pengecekan.");
        SlotJadwal slot = item.getSlot();
        if (slot == null || !input.ya("Pakai slot usulan yang tampil? (y/t)")) {
            slot = input.bacaSlot();
        }
        try {
            bpap.periksaBentrok(jadwal, item.getKode(), slot);
            view.pesan("Usulan bebas bentrok. Status: Siap Dipetakan.");
            return true;
        } catch (JadwalBentrokException e) {
            view.pesan("Jadwal bentrok: " + e.getMessage());
            if (input.ya("Kembalikan jadwal ke pengirim dengan catatan ini? (y/t)")) {
                bpap.kembalikan(item, e.getMessage());
                String penerima = item.getJenis() == Jenis.MKU ? "Kepala MKU" : "Kaprodi";
                view.pesan("Status: Dikembalikan. Catatan tersedia untuk " + penerima + ".");
                return true;
            }
            view.pesan("Status sebelumnya dipertahankan. BPAP dapat mencoba slot lain.");
            return false;
        }
    }
}

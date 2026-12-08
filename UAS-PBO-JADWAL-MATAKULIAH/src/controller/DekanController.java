package controller;

import model.Kaprodi;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.Dekan;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.JadwalKuliah.Status;
import model.Pengguna;
import model.Pengguna.Aksi;
import view.ConsoleView;

public final class DekanController {
    private final ConsoleView view;
    private final DaftarJadwal jadwal;
    private final InputJadwalController input;

    public DekanController(ConsoleView view, DaftarJadwal jadwal) {
        this.view = view;
        this.jadwal = jadwal;
        this.input = new InputJadwalController(view, jadwal);
    }

    public boolean jalankan(Pengguna pengguna, Aksi aksi)
            throws DataTidakValidException, JadwalBentrokException {
        switch (aksi) {
            case SETUJUI, MINTA_REVISI -> {
                JadwalKuliah item = input.pilihJadwal(j -> j.getStatus() == Status.MENUNGGU_PERSETUJUAN,
                        "Belum ada jadwal yang menunggu persetujuan.");
                boolean setuju = aksi == Aksi.SETUJUI;
                Dekan dekan = (Dekan) pengguna;
                if (setuju) {
                    dekan.setujui(item);
                } else {
                    dekan.mintaRevisi(item, view.wajibIsi("Catatan revisi"));
                }
                view.pesan(setuju ? "Jadwal disetujui dan diteruskan ke daftar pengecekan BPAP."
                        : "Catatan revisi tersimpan. Kaprodi dapat membukanya dari daftar jadwal.");
            }
            default -> throw new DataTidakValidException("Aksi tidak sesuai controller.");
        }
        return true;
    }

}

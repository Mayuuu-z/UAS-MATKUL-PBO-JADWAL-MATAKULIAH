package controller;

import model.Kaprodi;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.Dekan;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.JadwalKuliah.Jenis;
import model.JadwalKuliah.Status;
import model.Pengguna;
import model.Pengguna.Aksi;
import view.ConsoleView;

public final class KaprodiController {
    private final ConsoleView view;
    private final DaftarJadwal jadwal;
    private final InputJadwalController input;

    public KaprodiController(ConsoleView view, DaftarJadwal jadwal) {
        this.view = view;
        this.jadwal = jadwal;
        this.input = new InputJadwalController(view, jadwal);
    }

    public boolean jalankan(Pengguna pengguna, Aksi aksi)
            throws DataTidakValidException, JadwalBentrokException {
        switch (aksi) {
            case DRAF_MKF -> buatDraf((Kaprodi) pengguna, Jenis.MKF);
            case DRAF_PRODI -> buatDraf((Kaprodi) pengguna, Jenis.PRODI);
            case PERBAIKI_DRAF -> {
                JadwalKuliah item = input.pilihJadwal(j -> j.getJenis() != Jenis.MKU && switch (j.getStatus()) {
                    case DRAF, PERLU_REVISI, DIKEMBALIKAN -> true;
                    default -> false;
                }, "Belum ada draf atau jadwal yang perlu diperbaiki.");
                ((Kaprodi) pengguna).perbaikiDraf(jadwal, item.getKode(), input.pilihDosen(), input.bacaSlot());
                view.pesan("Perbaikan tersimpan sebagai draf. Gunakan Ajukan draf untuk mengirim ke Dekan.");
            }
            case AJUKAN -> {
                JadwalKuliah item = input.pilihJadwal(j -> j.getStatus() == Status.DRAF, "Belum ada draf untuk diajukan.");
                ((Kaprodi) pengguna).ajukanKeDekan(jadwal, item.getKode());
                view.pesan("Draf diajukan. Dekan dapat melihat status Menunggu Persetujuan.");
            }
            default -> throw new DataTidakValidException("Aksi tidak sesuai controller.");
        }
        return true;
    }
    private void buatDraf(Kaprodi kaprodi, Jenis jenis) throws DataTidakValidException, JadwalBentrokException {
        jadwal.wajibAcuan(jenis);
        view.pesan("Acuan yang sudah terpetakan:");
        input.tampilkan(j -> j.getStatus() == Status.TERPETAKAN && (j.getJenis() == Jenis.MKU
                || jenis == Jenis.PRODI && j.getJenis() == Jenis.MKF));
        if (jenis == Jenis.MKF) {
            view.pesan("Masukkan usulan MKF hasil koordinasi Kaprodi satu fakultas.");
        }
        String kode = view.wajibIsi("Kode " + jenis);
        String nama = view.wajibIsi("Nama mata kuliah");
        kaprodi.susunDraf(jadwal, kode, nama, jenis, input.pilihDosen(), input.bacaSlot());
        view.pesan("Draf " + jenis + " tersimpan. Pilih Ajukan draf untuk meminta persetujuan Dekan.");
    }
}

package model;

import java.util.List;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah.Jenis;
import model.SlotJadwal;
import model.Pengguna;

public final class Kaprodi extends Pengguna {
    public Kaprodi() { super("Kaprodi"); }

    @Override
    public List<Aksi> daftarAksi() {
        return List.of(Aksi.DRAF_MKF, Aksi.DRAF_PRODI, Aksi.PERBAIKI_DRAF, Aksi.AJUKAN, Aksi.LIHAT_DAFTAR, Aksi.LIHAT_NOTIFIKASI);
    }

    public void susunDraf(DaftarJadwal daftar, String kode, String nama, Jenis jenis,
                         String dosen, SlotJadwal slot) throws DataTidakValidException, JadwalBentrokException {
        daftar.buatDraf(kode, nama, jenis, dosen, slot);
    }

    public void perbaikiDraf(DaftarJadwal daftar, String kode, String dosen, SlotJadwal slot)
            throws DataTidakValidException, JadwalBentrokException {
        daftar.perbaikiDraf(kode, dosen, slot);
    }

    public void ajukanKeDekan(DaftarJadwal daftar, String kode)
            throws DataTidakValidException, JadwalBentrokException {
        daftar.ajukanKeDekan(kode);
    }
}

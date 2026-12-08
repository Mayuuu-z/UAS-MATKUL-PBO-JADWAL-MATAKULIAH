package model;

import java.util.List;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.SlotJadwal;
import model.Pengguna;

public final class Bpap extends Pengguna {
    public Bpap() { super("BPAP"); }

    @Override
    public List<Aksi> daftarAksi() {
        return List.of(Aksi.CEK_BENTROK, Aksi.PETAKAN, Aksi.RILIS, Aksi.LIHAT_DAFTAR, Aksi.LIHAT_NOTIFIKASI);
    }

    public void periksaBentrok(DaftarJadwal daftar, String kode, SlotJadwal slot)
            throws DataTidakValidException, JadwalBentrokException {
        daftar.cekUsulan(kode, slot);
    }

    public void kembalikan(JadwalKuliah jadwal, String catatan) throws DataTidakValidException {
        jadwal.kembalikanKePengirim(catatan);
    }

    public void petakan(DaftarJadwal daftar, String kode)
            throws DataTidakValidException, JadwalBentrokException {
        daftar.petakan(kode);
    }

    public void rilis(DaftarJadwal daftar, String kode) throws DataTidakValidException {
        daftar.rilis(kode);
    }
}

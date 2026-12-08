package model;

import java.util.List;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah;
import model.Pengguna;

public final class Dekan extends Pengguna {
    public Dekan() { super("Dekan"); }

    @Override
    public List<Aksi> daftarAksi() { return List.of(Aksi.SETUJUI, Aksi.MINTA_REVISI, Aksi.LIHAT_DAFTAR, Aksi.LIHAT_NOTIFIKASI); }

    public void setujui(JadwalKuliah jadwal) throws DataTidakValidException {
        jadwal.putuskanDekan(true, "");
    }

    public void mintaRevisi(JadwalKuliah jadwal, String catatan) throws DataTidakValidException {
        jadwal.putuskanDekan(false, catatan);
    }
}

package model;

import java.util.List;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah;
import model.Pengguna;

public final class KepalaMku extends Pengguna {
    public KepalaMku() { super("Kepala MKU"); }

    @Override
    public List<Aksi> daftarAksi() { return List.of(Aksi.PILIH_DOSEN, Aksi.KIRIM_MKU, Aksi.LIHAT_DAFTAR, Aksi.LIHAT_NOTIFIKASI); }

    public void pilihPengampu(JadwalKuliah jadwal, String dosen) throws DataTidakValidException {
        jadwal.setDosen(dosen);
    }

    public void kirimKeBpap(JadwalKuliah jadwal) throws DataTidakValidException {
        jadwal.kirimMku();
    }
}

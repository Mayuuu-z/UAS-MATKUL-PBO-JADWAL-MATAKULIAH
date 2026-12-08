package model;

import java.util.List;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah;
import model.Pengguna;

public final class Wra extends Pengguna {
    public Wra() { super("Wakil Rektor Akademik"); }

    @Override
    public List<Aksi> daftarAksi() { return List.of(Aksi.INPUT_MKU, Aksi.LIHAT_DAFTAR); }

    public void tetapkanMku(DaftarJadwal daftar, String kode, String nama)
            throws DataTidakValidException, JadwalBentrokException {
        daftar.tambah(new JadwalKuliah(kode, nama));
    }
}

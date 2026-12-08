package model;

import model.JadwalKuliah.DataTidakValidException;

public final class Ruangan {
    private final String kode;

    public Ruangan(String kode) throws DataTidakValidException {
        this.kode = JadwalKuliah.teks(kode, "Ruang");
    }

    public String getKode() { return kode; }

    public boolean samaDengan(Ruangan lain) {
        return kode.equalsIgnoreCase(lain.kode);
    }
}

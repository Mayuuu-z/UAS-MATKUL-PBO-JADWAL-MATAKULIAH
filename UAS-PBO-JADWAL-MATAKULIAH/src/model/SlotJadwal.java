package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import model.JadwalKuliah.*;
import model.*;

public final class SlotJadwal {
    private static final DateTimeFormatter JAM =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final LocalDate tanggal;
    private final LocalTime mulai;
    private final LocalTime selesai;
    private final Ruangan ruang;

    public SlotJadwal(String tanggal, String mulai, String selesai, String ruang)
            throws DataTidakValidException {
        this.tanggal = LocalDate.parse(JadwalKuliah.teks(tanggal, "Tanggal"));
        this.mulai = LocalTime.parse(JadwalKuliah.teks(mulai, "Jam mulai"), JAM);
        this.selesai = LocalTime.parse(JadwalKuliah.teks(selesai, "Jam selesai"), JAM);
        this.ruang = new Ruangan(ruang);
        if (!this.mulai.isBefore(this.selesai)) {
            throw new DataTidakValidException("Jam selesai harus lebih akhir dari jam mulai.");
        }
    }

    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getMulai() { return mulai; }
    public LocalTime getSelesai() { return selesai; }
    public String getRuang() { return ruang.getKode(); }
    public Ruangan getRuangan() { return ruang; }

    public boolean waktunyaBertumpuk(SlotJadwal lain) {
        // Jadwal 09:00–10:00 dan 10:00–11:00 boleh memakai ruang yang sama.
        return tanggal.equals(lain.tanggal)
                && mulai.isBefore(lain.selesai) && lain.mulai.isBefore(selesai);
    }
}

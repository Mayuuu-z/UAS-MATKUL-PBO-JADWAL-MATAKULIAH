package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.JadwalKuliah.*;
import model.*;

public final class DaftarJadwal {
    private final Map<String, JadwalKuliah> data = new LinkedHashMap<>();

    public List<JadwalKuliah> semua() { return List.copyOf(data.values()); }

    public void tambah(JadwalKuliah jadwal) throws DataTidakValidException, JadwalBentrokException {
        if (data.containsKey(jadwal.getKode())) {
            throw new DataTidakValidException("Kode " + jadwal.getKode() + " sudah digunakan.");
        }
        if (jadwal.slotDipesan()) {
            periksaBentrok(jadwal, jadwal.getSlot());
        }
        data.put(jadwal.getKode(), jadwal);
    }

    public JadwalKuliah cari(String kode) throws DataTidakValidException {
        String kunci = JadwalKuliah.normalisasiKode(kode);
        JadwalKuliah jadwal = data.get(kunci);
        if (jadwal == null) {
            throw new DataTidakValidException("Kode " + kunci + " tidak ditemukan. Pilih kode dari daftar.");
        }
        return jadwal;
    }

    public void cekUsulan(String kode, SlotJadwal slot)
            throws DataTidakValidException, JadwalBentrokException {
        JadwalKuliah jadwal = cari(kode);
        if (!jadwal.siapDicekBpap()) {
            throw new DataTidakValidException("BPAP menerima MKU yang dikirim atau jadwal yang disetujui Dekan.");
        }
        periksaBentrok(jadwal, slot);
        jadwal.catatSlotLolos(slot);
    }

    public void petakan(String kode) throws DataTidakValidException, JadwalBentrokException {
        JadwalKuliah jadwal = cari(kode);
        jadwal.wajibBerstatus(JadwalKuliah.Status.SIAP_DIPETAKAN);
        periksaBentrok(jadwal, jadwal.getSlot());
        jadwal.petakan();
    }

    public void rilis(String kode) throws DataTidakValidException {
        cari(kode).rilis();
    }

    public void buatDraf(String kode, String nama, JadwalKuliah.Jenis jenis, String dosen, SlotJadwal slot)
            throws DataTidakValidException, JadwalBentrokException {
        if (jenis == JadwalKuliah.Jenis.MKU) {
            throw new DataTidakValidException("Gunakan penetapan WRA untuk membuat MKU.");
        }
        wajibAcuan(jenis);
        JadwalKuliah item = new JadwalKuliah(kode, nama, jenis, JadwalKuliah.Status.DRAF, dosen, slot);
        periksaBentrok(item, slot);
        tambah(item);
    }

    public void perbaikiDraf(String kode, String dosen, SlotJadwal slot)
            throws DataTidakValidException, JadwalBentrokException {
        JadwalKuliah item = cari(kode);
        item.wajibDrafKaprodi();
        JadwalKuliah revisi = new JadwalKuliah(item.getKode(), item.getNama(), item.getJenis(), item.getStatus(), dosen, slot);
        periksaBentrok(revisi, slot);
        item.simpanPerbaikan(dosen, slot);
    }

    public void ajukanKeDekan(String kode) throws DataTidakValidException, JadwalBentrokException {
        JadwalKuliah item = cari(kode);
        item.wajibBerstatus(JadwalKuliah.Status.DRAF);
        wajibAcuan(item.getJenis());
        if (item.getDosen() == null || item.getSlot() == null) {
            throw new DataTidakValidException("Lengkapi dosen, tanggal, jam, dan ruang sebelum mengajukan draf.");
        }
        periksaBentrok(item, item.getSlot());
        item.tandaiDiajukan();
    }

    public void wajibAcuan(JadwalKuliah.Jenis jenis) throws DataTidakValidException {
        wajibTerpetakan(JadwalKuliah.Jenis.MKU);
        if (jenis == JadwalKuliah.Jenis.PRODI) {
            wajibTerpetakan(JadwalKuliah.Jenis.MKF);
        }
    }

    private void wajibTerpetakan(JadwalKuliah.Jenis jenis) throws DataTidakValidException {
        if (data.values().stream().noneMatch(item -> item.getJenis() == jenis
                && item.getStatus() == JadwalKuliah.Status.TERPETAKAN)) {
            throw new DataTidakValidException("Acuan " + jenis + " belum tersedia. Tunggu pemetaan BPAP.");
        }
    }

    private void periksaBentrok(JadwalKuliah jadwal, SlotJadwal usulan) throws JadwalBentrokException {
        for (JadwalKuliah lain : data.values()) {
            SlotJadwal slotLain = lain.getSlot();
            if (lain.getKode().equals(jadwal.getKode()) || !lain.slotDipesan() || !usulan.waktunyaBertumpuk(slotLain)) {
                continue;
            }
            boolean ruangSama = usulan.getRuangan().samaDengan(slotLain.getRuangan());
            boolean dosenSama = jadwal.getNamaDosen().equalsIgnoreCase(lain.getNamaDosen());
            if (ruangSama || dosenSama) {
                String sumber = ruangSama && dosenSama ? "Ruang dan dosen"
                        : ruangSama ? "Ruang " + slotLain.getRuang() : "Dosen " + lain.getNamaDosen();
                throw new JadwalBentrokException(sumber + " sudah dipakai oleh " + lain.getKode()
                        + " pada " + slotLain.getTanggal() + " pukul " + slotLain.getMulai()
                        + "–" + slotLain.getSelesai() + ". Pilih ruang atau waktu lain.");
            }
        }
    }
}

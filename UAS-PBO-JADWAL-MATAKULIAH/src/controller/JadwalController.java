package controller;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import model.DaftarJadwal;
import model.JadwalKuliah.DataTidakValidException;
import model.Dekan;
import model.FileJadwal;
import model.JadwalKuliah.FormatDataException;
import model.JadwalKuliah.JadwalBentrokException;
import model.JadwalKuliah.Jenis;
import model.KepalaMku;
import model.Notifikasi;
import model.Pengguna;
import model.Pengguna.Aksi;
import model.Wra;
import view.ConsoleView;

public final class JadwalController {
    private final ConsoleView view;
    private final FileJadwal file;
    private DaftarJadwal jadwal = new DaftarJadwal();
    private boolean belumDisimpan;

    public JadwalController(ConsoleView view, FileJadwal file) {
        this.view = view;
        this.file = file;
    }

    public void mulai() {
        try {
            muatFile();
            while (true) {
                view.menuUtama(belumDisimpan);
                if (!jalankanMenu()) {
                    return;
                }
            }
        } catch (NoSuchElementException e) {
            view.pesan("\nInput berakhir. Program ditutup dengan aman.");
        } finally {
            if (belumDisimpan) {
                view.pesan("Perubahan belum disimpan ke CSV.");
            }
            view.tutup();
        }
    }

    private boolean jalankanMenu() {
        try {
            switch (new InputJadwalController(view, jadwal).bacaPilihan(0, 4)) {
                case 0 -> { return false; }
                case 1 -> {
                    String username = view.wajibIsi("Username");
                    String password = view.wajibIsi("Password");
                    menuPengguna(Pengguna.login(username, password));
                }
                case 2 -> new InputJadwalController(view, jadwal).tampilkan(
                        j -> j.getStatus() == model.JadwalKuliah.Status.DIRILIS);
                case 3 -> {
                    file.simpan(jadwal);
                    belumDisimpan = false;
                    view.pesan("Data berhasil disimpan ke " + file.getPath());
                }
                case 4 -> {
                    if (!belumDisimpan || new InputJadwalController(view, jadwal).ya("Buang perubahan di memori dan muat ulang? (y/t)")) {
                        muatFile();
                    } else {
                        view.pesan("Muat ulang dibatalkan. Data masih ada di memori.");
                    }
                }
            }
        } catch (NumberFormatException e) {
            view.pesan("Pilihan harus berupa angka yang ada di menu.");
        } catch (DataTidakValidException e) {
            view.pesan(e.getMessage());
        } catch (IOException e) {
            view.pesan("Gagal menyimpan CSV. Data masih ada di memori. Detail: " + e.getMessage());
        } finally {
            view.pemisah();
        }
        return true;
    }

    private void menuPengguna(Pengguna pengguna) {
        // Upcasting ke Pengguna. Java memilih daftarAksi milik objek saat program berjalan.
        List<Aksi> aksi = pengguna.daftarAksi();
        while (true) {
            view.menuPengguna(pengguna, aksi);
            try {
                int pilihan = new InputJadwalController(view, jadwal).bacaPilihan(0, aksi.size());
                if (pilihan == 0) {
                    return;
                }
                belumDisimpan |= jalankanAksi(pengguna, aksi.get(pilihan - 1));
            } catch (NumberFormatException e) {
                view.pesan("Masukkan angka yang tersedia pada menu atau daftar dosen.");
            } catch (DateTimeParseException e) {
                view.pesan("Tanggal/jam tidak valid. Contoh: 2026-12-14 dan 09:30.");
            } catch (DataTidakValidException e) {
                view.pesan("Aksi ditolak: " + e.getMessage());
            } catch (JadwalBentrokException e) {
                view.pesan("Usulan bentrok: " + e.getMessage());
            } finally {
                view.pemisah();
            }
        }
    }

    private boolean jalankanAksi(Pengguna pengguna, Aksi aksi)
            throws DataTidakValidException, JadwalBentrokException {
        switch (aksi) {
            case INPUT_MKU, PILIH_DOSEN, KIRIM_MKU -> { return new MkuController(view, jadwal).jalankan(pengguna, aksi); }
            case DRAF_MKF, DRAF_PRODI, PERBAIKI_DRAF, AJUKAN -> { return new KaprodiController(view, jadwal).jalankan(pengguna, aksi); }
            case SETUJUI, MINTA_REVISI -> { return new DekanController(view, jadwal).jalankan(pengguna, aksi); }
            case CEK_BENTROK, PETAKAN, RILIS -> { return new BpapController(view, jadwal).jalankan(pengguna, aksi); }
            case LIHAT_DAFTAR -> {
                new InputJadwalController(view, jadwal).tampilkan(j -> {
                    if (pengguna instanceof Wra || pengguna instanceof KepalaMku) {
                        return j.getJenis() == Jenis.MKU;
                    }
                    return !(pengguna instanceof Dekan) || j.getJenis() != Jenis.MKU;
                });
                return false;
            }
            case LIHAT_NOTIFIKASI -> {
                view.tampilkanNotifikasi(Notifikasi.untuk(pengguna, jadwal));
                return false;
            }
        }
        return false;
    }

    private void muatFile() {
        try {
            jadwal = file.baca();
            belumDisimpan = false;
            view.pesan("Berhasil memuat " + jadwal.semua().size() + " jadwal dari CSV.");
        } catch (NoSuchFileException e) {
            view.pesan("CSV tidak ditemukan di " + file.getPath() + ". Data di memori tetap tersedia.");
        } catch (FormatDataException e) {
            view.pesan("Format CSV salah. " + e.getMessage() + " Data di memori tetap tersedia.");
        } catch (IOException e) {
            view.pesan("CSV tidak bisa dibaca. Periksa izin, lokasi, dan encoding UTF-8. Detail: " + e.getMessage());
        }
    }
}

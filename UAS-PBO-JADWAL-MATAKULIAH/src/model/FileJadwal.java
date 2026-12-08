package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeParseException;
import model.JadwalKuliah.*;
import model.*;

public final class FileJadwal {
    private static final String HEADER_LAMA = "kode;nama;jenis;dosen;status;tanggal;mulai;selesai;ruang";
    private static final String HEADER = HEADER_LAMA + ";catatan";
    private final Path path;

    public FileJadwal(Path path) {
        this.path = path.toAbsolutePath().normalize();
    }

    public Path getPath() { return path; }

    public DaftarJadwal baca() throws IOException, FormatDataException {
        // Daftar baru dipakai hanya setelah seluruh baris lolos pemeriksaan.
        DaftarJadwal hasil = new DaftarJadwal();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            boolean formatLama = HEADER_LAMA.equals(header);
            if (!formatLama && !HEADER.equals(header)) {
                throw new FormatDataException("Baris 1 harus berisi header: " + HEADER);
            }
            String baris;
            int nomor = 1;
            while ((baris = reader.readLine()) != null) {
                nomor++;
                if (!baris.isBlank()) {
                    bacaBaris(hasil, baris, nomor, formatLama);
                }
            }
        }
        return hasil;
    }

    private void bacaBaris(DaftarJadwal hasil, String baris, int nomor, boolean formatLama)
            throws FormatDataException {
        String[] kolom = baris.split(";", -1);
        int jumlah = formatLama ? 9 : 10;
        if (kolom.length != jumlah) {
            throw new FormatDataException("Baris " + nomor + ": perlu " + jumlah
                    + " kolom, ditemukan " + kolom.length + ".");
        }
        try {
            boolean adaSlot = !kolom[5].isBlank() || !kolom[6].isBlank()
                    || !kolom[7].isBlank() || !kolom[8].isBlank();
            SlotJadwal slot = adaSlot ? new SlotJadwal(kolom[5], kolom[6], kolom[7], kolom[8]) : null;
            JadwalKuliah jadwal = JadwalKuliah.dariFile(kolom[0], kolom[1],
                    JadwalKuliah.Jenis.valueOf(kolom[2].strip()), kolom[3],
                    JadwalKuliah.Status.valueOf(kolom[4].strip()), slot, formatLama ? "" : kolom[9]);
            hasil.tambah(jadwal);
        } catch (DateTimeParseException e) {
            throw new FormatDataException("Baris " + nomor + ": gunakan tanggal YYYY-MM-DD dan jam HH:mm yang valid.");
        } catch (IllegalArgumentException e) {
            throw new FormatDataException("Baris " + nomor + ": jenis atau status tidak dikenal. Cek contoh CSV.");
        } catch (DataTidakValidException | JadwalBentrokException e) {
            throw new FormatDataException("Baris " + nomor + ": " + e.getMessage());
        }
    }

    public void simpan(DaftarJadwal jadwal) throws IOException {
        Path folder = path.getParent();
        Files.createDirectories(folder);
        Path sementara = Files.createTempFile(folder, "jadwal-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (JadwalKuliah item : jadwal.semua()) {
                    writer.write(keBaris(item));
                    writer.newLine();
                }
            }
            try {
                Files.move(sementara, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                // Tetap bisa menyimpan pada sistem file yang tidak mendukung atomic move.
                Files.move(sementara, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(sementara);
            } catch (IOException gagalBersih) {
                e.addSuppressed(gagalBersih);
            }
            throw e;
        }
    }

    private String keBaris(JadwalKuliah item) {
        SlotJadwal slot = item.getSlot();
        return String.join(";", item.getKode(), item.getNama(), item.getJenis().name(),
                item.getNamaDosen(), item.getStatus().name(),
                slot == null ? "" : slot.getTanggal().toString(),
                slot == null ? "" : slot.getMulai().toString(),
                slot == null ? "" : slot.getSelesai().toString(),
                slot == null ? "" : slot.getRuang(), item.getCatatan());
    }
}

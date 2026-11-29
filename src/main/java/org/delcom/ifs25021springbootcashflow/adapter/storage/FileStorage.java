package org.delcom.ifs25021springbootcashflow.adapter.storage;

import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Menyimpan upload (foto profil / bukti transaksi) ke UPLOAD_DIR dengan nama UUID + ekstensi. */
public class FileStorage {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path uploadDir;

    public FileStorage(String uploadDir) throws DomainException {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new DomainException("Folder upload tidak dapat dibuat: " + e.getMessage(), e);
        }
    }

    /** Simpan file dan kembalikan nama file relatif (mis. "3f2a....png"). */
    public String store(String originalName, byte[] data) throws DomainException {
        String name = Objects.toString(originalName, "");
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) throw new ValidationException("Format file harus PNG, JPG, GIF, atau WEBP");
        if (Objects.requireNonNullElse(data, new byte[0]).length == 0) throw new ValidationException("File kosong");
        if (data.length > MAX_BYTES) throw new ValidationException("Ukuran file maksimal 5 MB");
        String stored = UUID.randomUUID() + "." + ext;
        try {
            Files.write(uploadDir.resolve(stored), data);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage(), e);
        }
        return stored;
    }

    /** Hapus file hasil store (aman dari path traversal). true bila file benar-benar terhapus. */
    public boolean delete(String storedName) {
        try {
            return Files.deleteIfExists(uploadDir.resolve(Path.of(storedName).getFileName()));
        } catch (IOException e) {
            return false;
        }
    }

    /** URL publik untuk nama file hasil store (dilayani di /uploads/**). */
    public String urlOf(String storedName) {
        return "/uploads/" + storedName;
    }

    public Path getUploadDir() {
        return uploadDir;
    }
}

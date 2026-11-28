package org.delcom.ifs25034springbootcashflow.adapter.storage;

import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Simpan upload (foto profil & bukti transaksi) ke UPLOAD_DIR. Dilayani di /uploads/**. */
public class FileStorage {

    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path getRoot() {
        return root;
    }

    /** Menyimpan file dan mengembalikan nama file (UUID + ekstensi). */
    public String store(String originalName, byte[] data) throws DomainException {
        String extension = extensionOf(originalName);
        if (!ALLOWED.contains(extension)) {
            throw new ValidationException("Format gambar harus JPG, PNG, GIF, atau WEBP");
        }
        try {
            Files.createDirectories(root);
            String fileName = UUID.randomUUID() + "." + extension;
            Files.write(root.resolve(fileName), data);
            return fileName;
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file", e);
        }
    }

    /** Hapus file; kegagalan dibiarkan senyap karena hanya pembersihan. */
    public void delete(String fileName) {
        try {
            Files.deleteIfExists(root.resolve(fileName));
        } catch (IOException e) {
            // abaikan: file yatim tidak mengganggu aplikasi
        }
    }

    private static String extensionOf(String name) {
        String clean = Objects.toString(name, "");
        int dot = clean.lastIndexOf('.');
        return dot < 0 ? "" : clean.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}

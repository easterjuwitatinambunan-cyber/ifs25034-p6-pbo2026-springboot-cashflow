package org.delcom.ifs25034springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {

    @TempDir
    Path tmp;

    @Test
    void storesAllowedImageWithUuidName() throws Exception {
        FileStorage storage = new FileStorage(tmp.resolve("uploads").toString());
        String name = storage.store("Foto Saya.PNG", new byte[]{1, 2, 3});
        assertTrue(name.endsWith(".png"));
        assertArrayEquals(new byte[]{1, 2, 3}, Files.readAllBytes(storage.getRoot().resolve(name)));
    }

    @Test
    void rejectsUnsupportedOrMissingExtension() {
        FileStorage storage = new FileStorage(tmp.toString());
        assertThrows(ValidationException.class, () -> storage.store("dokumen.pdf", new byte[]{1}));
        assertThrows(ValidationException.class, () -> storage.store("tanpa-ekstensi", new byte[]{1}));
        assertThrows(ValidationException.class, () -> storage.store(null, new byte[]{1}));
    }

    @Test
    void reportsIoFailure() throws Exception {
        Path file = Files.createFile(tmp.resolve("bukan-folder"));
        FileStorage storage = new FileStorage(file.toString());
        DomainException e = assertThrows(DomainException.class, () -> storage.store("a.jpg", new byte[]{1}));
        assertEquals("Gagal menyimpan file", e.getMessage());
    }

    @Test
    void deleteIsBestEffort() throws Exception {
        FileStorage storage = new FileStorage(tmp.toString());
        String name = storage.store("a.webp", new byte[]{1});
        storage.delete(name);
        assertFalse(Files.exists(tmp.resolve(name)));
        storage.delete(name); // sudah tidak ada: tidak error

        Path dir = Files.createDirectory(tmp.resolve("folder"));
        Files.createFile(dir.resolve("isi.txt"));
        storage.delete("folder"); // folder tidak kosong: gagal tapi disenyapkan
        assertTrue(Files.exists(dir));
    }
}

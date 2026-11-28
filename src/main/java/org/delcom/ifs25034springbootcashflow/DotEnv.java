package org.delcom.ifs25034springbootcashflow;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Memuat berkas .env ke System properties sebelum Spring Boot start (env OS tetap diutamakan). */
public final class DotEnv {

    private DotEnv() {
    }

    public static void load() {
        load(Path.of(".env"));
    }

    static void load(Path file) {
        if (!Files.exists(file)) {
            return;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        lines.forEach(DotEnv::apply);
    }

    private static void apply(String rawLine) {
        String line = rawLine.trim();
        int equals = line.indexOf('=');
        if (line.startsWith("#") || equals <= 0) {
            return;
        }
        String key = line.substring(0, equals).trim();
        String value = line.substring(equals + 1).trim().replaceAll("^([\"'])(.*)\\1$", "$2");
        if (System.getenv(key) == null && System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }
}
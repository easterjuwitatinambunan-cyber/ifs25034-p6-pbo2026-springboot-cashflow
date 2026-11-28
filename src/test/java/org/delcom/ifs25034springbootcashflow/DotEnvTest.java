package org.delcom.ifs25034springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    private static final List<String> KEYS = List.of("DOTENV_T_A", "DOTENV_T_B", "DOTENV_T_C", "DOTENV_T_PRESET");

    @TempDir
    Path tmp;

    @AfterEach
    void cleanUp() {
        KEYS.forEach(System::clearProperty);
    }

    @Test
    void loadsKeyValuePairsAndSkipsInvalidLines() throws Exception {
        System.setProperty("DOTENV_T_PRESET", "asli");
        Path env = tmp.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar", "", "DOTENV_T_A=nilai", "DOTENV_T_B=\"dengan spasi\"", "DOTENV_T_C='kutip tunggal'",
                "=tanpa-kunci", "TANPA_SAMA_DENGAN", "DOTENV_T_PRESET=baru", "PATH=jangan-timpa"));
        DotEnv.load(env);
        assertEquals("nilai", System.getProperty("DOTENV_T_A"));
        assertEquals("dengan spasi", System.getProperty("DOTENV_T_B"));
        assertEquals("kutip tunggal", System.getProperty("DOTENV_T_C"));
        assertEquals("asli", System.getProperty("DOTENV_T_PRESET"));
        assertNull(System.getProperty("TANPA_SAMA_DENGAN"));
        assertNotEquals("jangan-timpa", System.getProperty("PATH"));
    }

    @Test
    void missingFileIsIgnoredAndDirectoryFails() {
        DotEnv.load(tmp.resolve("tidak-ada.env"));
        assertThrows(UncheckedIOException.class, () -> DotEnv.load(tmp));
    }

    @Test
    void defaultLoadDoesNotFail() {
        assertDoesNotThrow(() -> DotEnv.load());
    }
}

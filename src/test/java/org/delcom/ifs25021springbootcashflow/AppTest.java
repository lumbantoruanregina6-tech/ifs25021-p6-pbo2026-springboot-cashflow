package org.delcom.ifs25021springbootcashflow;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AppTest {
    @Test
    void dotEnvMemuatFileDanMengabaikanBarisTidakValid() throws Exception {
        Path env = Files.createTempFile("dotenv", ".env");
        Files.writeString(env, "# komentar\n\nTANPA_SAMA_DENGAN\nAPPTEST_KEY_A = nilai-a\nAPPTEST_KEY_B=x=y\n");
        System.setProperty("APPTEST_KEY_PRESET", "sudah-ada");
        Files.writeString(env, Files.readString(env) + "APPTEST_KEY_PRESET=timpa\n");
        DotEnv.load(env);
        assertEquals("nilai-a", System.getProperty("APPTEST_KEY_A"));
        assertEquals("x=y", System.getProperty("APPTEST_KEY_B"));
        assertEquals("sudah-ada", System.getProperty("APPTEST_KEY_PRESET"));
        assertNull(System.getProperty("TANPA_SAMA_DENGAN"));
        Files.delete(env);
    }

    @Test
    void dotEnvTidakMenimpaVariabelEnvironmentOs() throws Exception {
        String existing = System.getenv().keySet().stream()
                .filter(k -> k.matches("[A-Za-z_][A-Za-z0-9_]*")).findFirst().orElseThrow();
        String before = System.getProperty(existing);
        Path env = Files.createTempFile("dotenv", ".env");
        Files.writeString(env, existing + "=dari-file\n");
        DotEnv.load(env);
        assertEquals(before, System.getProperty(existing));
        Files.delete(env);
    }

    @Test
    void dotEnvTidakGagalBilaFileTidakAda() throws Exception {
        DotEnv.load(Path.of("tidak-ada-" + System.nanoTime() + ".env"));
        DotEnv.load(); // memakai .env di direktori kerja bila ada
    }
}

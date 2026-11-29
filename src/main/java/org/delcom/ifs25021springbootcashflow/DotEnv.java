package org.delcom.ifs25021springbootcashflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Memuat file .env ke System properties sebelum Spring Boot start. */
public final class DotEnv {
    private DotEnv() {}

    public static void load() throws IOException {
        load(Path.of(".env"));
    }

    public static void load(Path env) throws IOException {
        if (!Files.exists(env)) return;
        for (String line : Files.readAllLines(env)) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#") || !s.contains("=")) continue;
            int i = s.indexOf('=');
            String key = s.substring(0, i).trim();
            String val = s.substring(i + 1).trim();
            if (System.getenv(key) == null && System.getProperty(key) == null) {
                System.setProperty(key, val);
            }
        }
    }
}

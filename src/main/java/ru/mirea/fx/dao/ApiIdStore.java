package ru.mirea.fx.dao;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Сохраняет совместимые числовые идентификаторы JavaFX для UUID серверной БД. */
final class ApiIdStore {
    private static final Path FILE = Path.of(System.getProperty("user.home"), ".grooming-salon", "api-ids.properties");
    private static final Properties IDS = new Properties();
    private static long next = 1;
    static {
        try {
            if (Files.exists(FILE)) try (InputStream in = Files.newInputStream(FILE)) { IDS.load(in); }
            for (String key : IDS.stringPropertyNames()) try { next = Math.max(next, Long.parseLong(IDS.getProperty(key)) + 1); } catch (NumberFormatException ignored) {}
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private ApiIdStore() {}
    static synchronized long local(String type, String uuid) {
        String key = type + ":" + uuid;
        String value = IDS.getProperty(key);
        if (value != null) return Long.parseLong(value);
        long id = next++;
        IDS.setProperty(key, Long.toString(id));
        save();
        return id;
    }
    static synchronized String remote(String type, long localId) {
        String expected = Long.toString(localId);
        return IDS.stringPropertyNames().stream().filter(k -> k.startsWith(type + ":") && expected.equals(IDS.getProperty(k)))
                .map(k -> k.substring(type.length() + 1)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Не найден серверный идентификатор " + localId));
    }
    private static void save() {
        try { Files.createDirectories(FILE.getParent()); try (OutputStream out = Files.newOutputStream(FILE)) { IDS.store(out, "Grooming Salon REST identifier map"); } }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
}

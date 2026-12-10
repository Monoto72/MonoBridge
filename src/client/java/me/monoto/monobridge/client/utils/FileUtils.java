package me.monoto.monobridge.client.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

public final class FileUtils {

    private FileUtils() {}

    private static final Logger LOGGER = LoggerFactory.getLogger("MonoBridge");
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static <T> T loadJson(Path file, Class<T> type, Supplier<T> fallback) {
        if (!Files.exists(file)) return fallback.get();

        try {
            T value = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), type);
            return value != null ? value : fallback.get();
        } catch (Exception e) {
            LOGGER.warn("Failed to read {}, using defaults", file, e);
            return fallback.get();
        }
    }

    public static void saveJson(Path file, Object data) {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.writeString(file, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.warn("Failed to write {}", file, e);
        }
    }
}

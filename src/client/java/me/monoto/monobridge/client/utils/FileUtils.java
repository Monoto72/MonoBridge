package me.monoto.monobridge.client.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileUtils {

    private FileUtils() {}

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static <T> T loadJson(Path file, Class<T> type, T fallback) {
        try {
            if (!Files.exists(file)) return fallback;
            String json = Files.readString(file, StandardCharsets.UTF_8);
            return GSON.fromJson(json, type);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    public static void saveJson(Path file, Object data) {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);

            String json = GSON.toJson(data);
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}

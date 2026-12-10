package me.monoto.monobridge.client.stores;

import me.monoto.monobridge.client.config.MainConfig;
import me.monoto.monobridge.client.utils.FileUtils;

import java.nio.file.Path;

public final class ConfigStore {

    private final Path file;
    private final MainConfig config;

    public ConfigStore(Path file) {
        this.file = file;
        this.config = FileUtils.loadJson(file, MainConfig.class, MainConfig::new);
        if (config.botName == null || config.botName.isBlank()) config.botName = MainConfig.DEFAULT_BOT_NAME;
        save();
    }

    public String getBotName() {
        return config.botName;
    }

    public void setBotName(String name) {
        config.botName = name == null ? "" : name.trim();
        save();
    }

    private void save() {
        FileUtils.saveJson(file, config);
    }
}

package me.monoto.monobridge.client.stores;

import me.monoto.monobridge.client.config.BlockedPlayersConfig;
import me.monoto.monobridge.client.config.MainConfig;
import me.monoto.monobridge.client.utils.FileUtils;

import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

public final class BlockedPlayersStore {

    private final Path file;
    private final BlockedPlayersConfig config;

    public BlockedPlayersStore(Path file) {
        this.file = file;
        this.config = FileUtils.loadJson(file, BlockedPlayersConfig.class, new BlockedPlayersConfig());
        normalize();
        save();
    }

    public boolean addPlayer(String name) {
        String n = norm(name);
        if (n.isEmpty()) return false;

        if (!config.blockedPlayers.contains(n)) {
            config.blockedPlayers.add(n);
            normalize();
            save();
            return true;
        }
        return false;
    }

    public boolean removePlayer(String name) {
        boolean removed = config.blockedPlayers.remove(norm(name));
        if (removed) save();
        return removed;
    }

    public void removeAllPlayers() {
        config.blockedPlayers.clear();
        save();
    }

    public boolean isBlocked(String name) {
        return config.blockedPlayers.contains(norm(name));
    }

    public List<String> getAll() {
        return Collections.unmodifiableList(config.blockedPlayers);
    }

    public List<String> getPage(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;

        int start = (page - 1) * pageSize;
        if (start >= config.blockedPlayers.size()) return List.of();

        int end = Math.min(start + pageSize, config.blockedPlayers.size());
        return config.blockedPlayers.subList(start, end);
    }

    public int totalPages(int pageSize) {
        if (pageSize < 1) pageSize = 10;
        return Math.max(1,
                (int) Math.ceil(config.blockedPlayers.size() / (double) pageSize));
    }

    private void normalize() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String s : config.blockedPlayers) {
            String n = norm(s);
            if (!n.isEmpty()) set.add(n);
        }
        config.blockedPlayers.clear();
        config.blockedPlayers.addAll(set);
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim();
    }

    private void save() {
        FileUtils.saveJson(file, config);
    }
}
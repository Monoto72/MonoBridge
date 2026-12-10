package me.monoto.monobridge.client.stores;

import me.monoto.monobridge.client.config.BlockedPlayersConfig;
import me.monoto.monobridge.client.utils.FileUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class BlockedPlayersStore {

    private final Path file;
    private final List<String> players;

    public BlockedPlayersStore(Path file) {
        this.file = file;
        BlockedPlayersConfig config = FileUtils.loadJson(file, BlockedPlayersConfig.class, BlockedPlayersConfig::new);
        this.players = dedupe(config.blockedPlayers);
        save();
    }

    public boolean addPlayer(String name) {
        String n = norm(name);
        if (n.isEmpty() || isBlocked(n)) return false;

        players.add(n);
        save();
        return true;
    }

    public boolean removePlayer(String name) {
        String n = norm(name);
        boolean removed = players.removeIf(p -> p.equalsIgnoreCase(n));
        if (removed) save();
        return removed;
    }

    public void removeAllPlayers() {
        players.clear();
        save();
    }

    public boolean isBlocked(String name) {
        String n = norm(name);
        if (n.isEmpty()) return false;
        return players.stream().anyMatch(p -> p.equalsIgnoreCase(n));
    }

    public List<String> getAll() {
        return List.copyOf(players);
    }

    public List<String> getPage(int page, int pageSize) {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;

        int start = (page - 1) * pageSize;
        if (start >= players.size()) return List.of();

        int end = Math.min(start + pageSize, players.size());
        return List.copyOf(players.subList(start, end));
    }

    public int totalPages(int pageSize) {
        if (pageSize < 1) pageSize = 10;
        return Math.max(1, Math.ceilDiv(players.size(), pageSize));
    }

    private static List<String> dedupe(List<String> raw) {
        Set<String> seen = new HashSet<>();
        List<String> out = new ArrayList<>();
        if (raw == null) return out;

        for (String s : raw) {
            String n = norm(s);
            if (!n.isEmpty() && seen.add(n.toLowerCase(Locale.ROOT))) {
                out.add(n);
            }
        }
        return out;
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim();
    }

    private void save() {
        BlockedPlayersConfig config = new BlockedPlayersConfig();
        config.blockedPlayers = new ArrayList<>(players);
        FileUtils.saveJson(file, config);
    }
}

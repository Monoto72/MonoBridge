package me.monoto.monobridge.client.records;

public record ParsedGuildMessage(
        String from,
        String to,
        String message
) {
    public boolean isRouted() {
        return to != null && !to.isEmpty();
    }
}
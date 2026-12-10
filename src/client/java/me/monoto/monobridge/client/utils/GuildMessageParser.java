package me.monoto.monobridge.client.utils;

import me.monoto.monobridge.client.records.ParsedGuildMessage;

public final class GuildMessageParser {
    private GuildMessageParser() {}

    public static ParsedGuildMessage parse(String content) {
        String[] colonSplit = content.split(":", 2);
        String left = colonSplit[0].trim();
        String message = colonSplit.length > 1 ? colonSplit[1].trim() : "";

        String from;
        String to = null;

        if (left.contains("⇾")) {
            String[] arrowSplit = left.split("⇾", 2);
            from = arrowSplit[0].trim();
            to = arrowSplit[1].trim();
        } else {
            from = left;
        }

        return new ParsedGuildMessage(from, to, message);
    }
}

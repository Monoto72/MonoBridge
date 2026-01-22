package me.monoto.monobridge.client.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public final class ChatUI {

    private ChatUI() {}

    public static final NamedTextColor PREFIX = NamedTextColor.AQUA;
    public static final NamedTextColor TITLE = NamedTextColor.GOLD;
    public static final NamedTextColor TEXT = NamedTextColor.GRAY;
    public static final NamedTextColor OK = NamedTextColor.GREEN;
    public static final NamedTextColor WARN = NamedTextColor.YELLOW;
    public static final NamedTextColor BAD = NamedTextColor.RED;

    public static final NamedTextColor BTN = NamedTextColor.AQUA;
    public static final NamedTextColor BTN_DANGER = NamedTextColor.RED;

    public static final NamedTextColor FINAL = NamedTextColor.WHITE;
    public static final NamedTextColor BOT = NamedTextColor.DARK_GREEN;

    private static final String BAR = "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";

    public static Component prefix() {
        return Component.text()
                .append(Component.text("MonoBridge ", PREFIX).decorate(TextDecoration.BOLD))
                .append(Component.text("").decoration(TextDecoration.BOLD, false))
                .build();
    }

    public static Component bar() {
        return Component.text(BAR, TEXT).decorate(TextDecoration.STRIKETHROUGH);
    }

    public static Component hover(String text) {
        return Component.text(text, TEXT);
    }

    public static Component buttonRun(String label, String command, Component hover, NamedTextColor color) {
        return Component.text(label, color)
                .clickEvent(ClickEvent.runCommand(command))
                .hoverEvent(HoverEvent.showText(hover));
    }

    public static Component buttonSuggest(String label, String command, Component hover, NamedTextColor color) {
        return Component.text(label, color)
                .clickEvent(ClickEvent.suggestCommand(command))
                .hoverEvent(HoverEvent.showText(hover));
    }

    public static Component lineGap() {
        return Component.text("  ", TEXT);
    }

    public static Component helpHint(String commandName) {
        return Component.text()
                .append(prefix())
                .append(Component.text("Use ", TEXT))
                .append(
                        buttonSuggest(
                                "/" + commandName + " help",
                                "/" + commandName + " help",
                                hover("Click to paste into chat"),
                                PREFIX
                        )
                )
                .append(Component.text(" for available commands.", TEXT))
                .build();
    }
}

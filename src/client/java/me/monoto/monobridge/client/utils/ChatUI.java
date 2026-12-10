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
    public static final NamedTextColor RECIPIENT = NamedTextColor.LIGHT_PURPLE;

    private static final String BAR = "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";
    private static final String PASTE_HINT = "Click to paste into chat";

    // wrapped so stuff appended after isn't bold
    public static Component prefix() {
        return Component.textOfChildren(Component.text("MonoBridge ", PREFIX, TextDecoration.BOLD));
    }

    public static Component bar() {
        return Component.text(BAR, TEXT, TextDecoration.STRIKETHROUGH);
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

    public static Component pasteButton(String command, NamedTextColor color) {
        return buttonSuggest(command, command, hover(PASTE_HINT), color);
    }

    public static Component lineGap() {
        return Component.text("  ", TEXT);
    }

    public static Component helpHint(String commandName) {
        return prefix()
                .append(Component.text("Use ", TEXT))
                .append(pasteButton("/" + commandName + " help", PREFIX))
                .append(Component.text(" for available commands.", TEXT));
    }

    public static Component usage(String baseCommandName, String usage) {
        String display = "/" + baseCommandName + " " + usage;
        String suggest = "/" + baseCommandName + " " + usage.replaceAll("<[^>]+>", "").trim() + " ";

        return prefix()
                .append(Component.text("Usage: ", TEXT))
                .append(buttonSuggest(display, suggest, hover(PASTE_HINT), BTN));
    }
}

package me.monoto.monobridge.client.utils;

import me.monoto.monobridge.client.MonobridgeClient;
import me.monoto.monobridge.client.stores.BlockedPlayersStore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

import java.util.List;

public final class BlockedPlayersUtils {

    private BlockedPlayersUtils() {}

    public static Component addMsg(String name, boolean added) {
        String n = safeName(name);
        return Component.text()
                .append(ChatUI.prefix())
                .append(Component.text(added ? "Added " : "Already blocked: ", added ? ChatUI.OK : ChatUI.WARN))
                .append(Component.text(n, ChatUI.TITLE))
                .build();
    }

    public static Component removeMsg(String name, boolean removed) {
        String n = safeName(name);
        return Component.text()
                .append(ChatUI.prefix())
                .append(Component.text(removed ? "Removed " : "Not blocked: ", removed ? ChatUI.OK : ChatUI.WARN))
                .append(Component.text(n, ChatUI.TITLE))
                .build();
    }

    public static Component clearMsg() {
        return Component.text()
                .append(ChatUI.prefix())
                .append(Component.text("Cleared the block list.", ChatUI.OK))
                .build();
    }

    public static Component listMsg(BlockedPlayersStore store, int page, int pageSize) {
        int totalPages = store.totalPages(pageSize);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        List<String> names = store.getPage(page, pageSize);

        TextComponent.Builder out = Component.text();

        out.append(ChatUI.bar()).append(Component.newline());
        out.append(ChatUI.prefix())
                .append(Component.text("Blocked Players ", ChatUI.PREFIX))
                .append(Component.text("(Page " + page + " / " + totalPages + ")", ChatUI.TEXT))
                .append(Component.newline());
        out.append(ChatUI.bar()).append(Component.newline());

        if (names.isEmpty()) {
            out.append(ChatUI.prefix())
                    .append(Component.text("No blocked players on this page.", ChatUI.WARN))
                    .append(Component.newline());
            out.append(ChatUI.bar());
            return out.build();
        }

        int startIndex = (page - 1) * pageSize;

        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            int idx = startIndex + i + 1;

            out.append(Component.text(String.format("%2d", idx) + ". ", ChatUI.TEXT))
                    .append(Component.text(name, ChatUI.TITLE))
                    .append(ChatUI.lineGap());

            Component removeBtn = ChatUI.buttonRun(
                    "[Remove]",
                    String.format("/%s block remove %s", MonobridgeClient.MOD_INFER, name),
                    ChatUI.hover("Click to remove this player from the block list."),
                    ChatUI.BTN_DANGER
            );

            out.append(removeBtn).append(Component.newline());
        }

        out.append(ChatUI.bar()).append(Component.newline());

        boolean hasPrev = page > 1;
        boolean hasNext = page < totalPages;

        if (hasPrev) {
            out.append(ChatUI.buttonRun(
                    "[Prev]",
                    String.format("/%s block list %d", MonobridgeClient.MOD_INFER, page - 1),
                    ChatUI.hover("Go to the previous page."),
                    ChatUI.BTN
            ));
        }

        if (hasPrev && hasNext) out.append(ChatUI.lineGap());

        if (hasNext) {
            out.append(ChatUI.buttonRun(
                    "[Next]",
                    String.format("/%s block list %d", MonobridgeClient.MOD_INFER, page + 1),
                    ChatUI.hover("Go to the next page."),
                    ChatUI.BTN
            ));
        }

        out.append(ChatUI.lineGap());

        out.append(ChatUI.buttonRun(
                "[Clear]",
                String.format("/%s block clear", MonobridgeClient.MOD_INFER),
                ChatUI.hover("Clear the entire block list."),
                ChatUI.BTN_DANGER
        ));

        return out.build();
    }

    private static String safeName(String name) {
        String n = name == null ? "" : name.trim();
        return n.isEmpty() ? "<unknown>" : n;
    }
}

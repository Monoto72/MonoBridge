package me.monoto.monobridge.client.subcommands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.monoto.monobridge.client.MonobridgeClient;
import me.monoto.monobridge.client.stores.BlockedPlayersStore;
import me.monoto.monobridge.client.utils.BlockedPlayersUtils;
import me.monoto.monobridge.client.utils.ChatUI;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BlockCommand {

    private BlockCommand() {}

    private static final int PAGE_SIZE = 10;

    public static LiteralCommandNode<FabricClientCommandSource> build(String baseCommandName) {
        Map<String, String> usageMap = new LinkedHashMap<>();
        usageMap.put("block", "Show this help message");
        usageMap.put("block add <name>", "Add a player to the blocklist");
        usageMap.put("block remove <name>", "Remove a player from the blocklist");
        usageMap.put("block list [page]", "List blocked players");
        usageMap.put("block clear", "Clear the blocklist");

        return ClientCommandManager.literal("block")
                .executes(ctx -> HelpCommand.runHelpCommand(baseCommandName, usageMap))

                .then(ClientCommandManager.literal("add")
                        // /<base> block add   (missing name)
                        .executes(ctx -> {
                            sendUsage(baseCommandName, "block add <name>");
                            return 1;
                        })
                        // /<base> block add <name>
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    BlockedPlayersStore store = MonobridgeClient.blockedStore;
                                    if (store == null) return 0;

                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean added = store.addPlayer(name);

                                    audience().sendMessage(BlockedPlayersUtils.addMsg(name, added));
                                    return 1;
                                })))

                .then(ClientCommandManager.literal("remove")
                        // /<base> block remove  (missing name)
                        .executes(ctx -> {
                            sendUsage(baseCommandName, "block remove <name>");
                            return 1;
                        })
                        // /<base> block remove <name>
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    BlockedPlayersStore store = MonobridgeClient.blockedStore;
                                    if (store == null) return 0;

                                    String name = StringArgumentType.getString(ctx, "name");
                                    boolean removed = store.removePlayer(name);

                                    audience().sendMessage(BlockedPlayersUtils.removeMsg(name, removed));
                                    return 1;
                                })))

                .then(ClientCommandManager.literal("clear")
                        .executes(ctx -> {
                            BlockedPlayersStore store = MonobridgeClient.blockedStore;
                            if (store == null) return 0;

                            store.removeAllPlayers();
                            audience().sendMessage(BlockedPlayersUtils.clearMsg());
                            return 1;
                        }))

                .then(ClientCommandManager.literal("list")
                        .executes(ctx -> listPage(1))
                        .then(ClientCommandManager.argument("page", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int page = IntegerArgumentType.getInteger(ctx, "page");
                                    return listPage(page);
                                })))

                .build();
    }

    private static int listPage(int page) {
        BlockedPlayersStore store = MonobridgeClient.blockedStore;
        if (store == null) return 0;

        audience().sendMessage(BlockedPlayersUtils.listMsg(store, page, PAGE_SIZE));
        return 1;
    }

    private static void sendUsage(String base, String usage) {
        Audience audience = MonobridgeClient.audience;
        if (audience == null) return;

        String display = "/" + base + " " + usage;
        String suggest = "/" + base + " " + usage.replaceAll("<[^>]+>", "").trim() + " ";

        Component msg = ChatUI.prefix()
                .append(Component.text("Usage: ", ChatUI.TEXT))
                .append(
                        ChatUI.buttonSuggest(
                                display,
                                suggest,
                                ChatUI.hover("Click to paste command"),
                                ChatUI.BTN
                        )
                );

        audience.sendMessage(msg);
    }


    private static Audience audience() {
        return MonobridgeClient.audience;
    }
}

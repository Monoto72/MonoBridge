package me.monoto.monobridge.client.subcommands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.monoto.monobridge.client.MonobridgeClient;
import me.monoto.monobridge.client.stores.BlockedPlayersStore;
import me.monoto.monobridge.client.utils.BlockedPlayersUtils;
import me.monoto.monobridge.client.utils.ChatUI;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.text.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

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

        return ClientCommands.literal("block")
                .executes(ctx -> HelpCommand.runHelpCommand(baseCommandName, usageMap))

                .then(ClientCommands.literal("add")
                        .executes(ctx -> sendUsage(baseCommandName, "block add <name>"))
                        .then(ClientCommands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    return withStore(store ->
                                            BlockedPlayersUtils.addMsg(name, store.addPlayer(name)));
                                })))

                .then(ClientCommands.literal("remove")
                        .executes(ctx -> sendUsage(baseCommandName, "block remove <name>"))
                        .then(ClientCommands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "name");
                                    return withStore(store ->
                                            BlockedPlayersUtils.removeMsg(name, store.removePlayer(name)));
                                })))

                .then(ClientCommands.literal("clear")
                        .executes(ctx -> withStore(store -> {
                            store.removeAllPlayers();
                            return BlockedPlayersUtils.clearMsg();
                        })))

                .then(ClientCommands.literal("list")
                        .executes(ctx -> listPage(1))
                        .then(ClientCommands.argument("page", IntegerArgumentType.integer(1))
                                .executes(ctx -> listPage(IntegerArgumentType.getInteger(ctx, "page")))))

                .build();
    }

    private static int listPage(int page) {
        return withStore(store -> BlockedPlayersUtils.listMsg(store, page, PAGE_SIZE));
    }

    private static int withStore(Function<BlockedPlayersStore, Component> action) {
        BlockedPlayersStore store = MonobridgeClient.blockedStore;
        if (store == null) return 0;

        MonobridgeClient.audience.sendMessage(action.apply(store));
        return 1;
    }

    private static int sendUsage(String base, String usage) {
        MonobridgeClient.audience.sendMessage(ChatUI.usage(base, usage));
        return 1;
    }
}

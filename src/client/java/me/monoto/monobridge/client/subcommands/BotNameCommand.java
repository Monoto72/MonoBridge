package me.monoto.monobridge.client.subcommands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.monoto.monobridge.client.MonobridgeClient;
import me.monoto.monobridge.client.stores.ConfigStore;
import me.monoto.monobridge.client.utils.ChatUI;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.text.Component;

public final class BotNameCommand {

    private BotNameCommand() {}

    public static LiteralCommandNode<FabricClientCommandSource> build(String baseCommandName) {
        return ClientCommandManager.literal("botname")
                .executes(ctx -> {
                    ConfigStore config = MonobridgeClient.configStore;
                    if (config == null || MonobridgeClient.audience == null) return 0;

                    MonobridgeClient.audience.sendMessage(
                            ChatUI.prefix()
                                    .append(Component.text("Current bot name: ", ChatUI.TEXT))
                                    .append(Component.text(config.getBotName(), ChatUI.TITLE))
                    );
                    return 1;
                })
                .then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            ConfigStore config = MonobridgeClient.configStore;
                            if (config == null || MonobridgeClient.audience == null) return 0;

                            String name = StringArgumentType.getString(ctx, "name").trim();
                            if (name.isEmpty()) {
                                String usage = "botname <name>";
                                String display = "/" + baseCommandName + " " + usage;
                                String suggest = "/" + baseCommandName + " botname ";

                                MonobridgeClient.audience.sendMessage(
                                        ChatUI.prefix()
                                                .append(Component.text("Usage: ", ChatUI.TEXT))
                                                .append(ChatUI.buttonSuggest(
                                                        display,
                                                        suggest,
                                                        ChatUI.hover("Click to paste into chat"),
                                                        ChatUI.BTN
                                                ))
                                );
                                return 1;
                            }

                            config.setBotName(name);

                            MonobridgeClient.audience.sendMessage(
                                    ChatUI.prefix()
                                            .append(Component.text("Bot name set to ", ChatUI.TEXT))
                                            .append(Component.text(name, ChatUI.OK))
                            );
                            return 1;
                        }))

                .build();
    }
}

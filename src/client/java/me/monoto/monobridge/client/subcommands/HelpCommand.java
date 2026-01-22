package me.monoto.monobridge.client.subcommands;

import com.mojang.brigadier.tree.LiteralCommandNode;
import me.monoto.monobridge.client.MonobridgeClient;
import me.monoto.monobridge.client.utils.ChatUI;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.Map;

public final class HelpCommand {

    private HelpCommand() {}

    public static LiteralCommandNode<FabricClientCommandSource> build(String baseCommandName, Map<String, String> usageMap) {
        return ClientCommandManager.literal("help")
                .executes(ctx -> runHelpCommand(baseCommandName, usageMap))
                .build();
    }

    public static int runHelpCommand(String baseCommandName, Map<String, String> usageMap) {
        Audience audience = MonobridgeClient.audience;
        if (audience == null) return 0;

        audience.sendMessage(ChatUI.bar());
        audience.sendMessage(
                ChatUI.prefix()
                        .append(Component.text("Commands", ChatUI.PREFIX))
                        .append(Component.text("  (click to paste)", ChatUI.TEXT))
        );
        audience.sendMessage(ChatUI.bar());

        for (Map.Entry<String, String> entry : usageMap.entrySet()) {
            String cmd = entry.getKey();
            String desc = entry.getValue();

            String full = (cmd == null || cmd.isBlank())
                    ? "/" + baseCommandName
                    : "/" + baseCommandName + " " + cmd.trim();

            Component clickableCmd = ChatUI.buttonSuggest(
                    full,
                    full,
                    ChatUI.hover("Click to paste into chat"),
                    ChatUI.BTN
            );

            Component line = Component.text("• ", ChatUI.TEXT)
                    .append(clickableCmd)
                    .append(Component.text(" - " + desc, ChatUI.TEXT));

            audience.sendMessage(line);
        }

        audience.sendMessage(Component.empty());
        audience.sendMessage(
                ChatUI.prefix()
                        .append(Component.text("Tip: ", ChatUI.TEXT))
                        .append(Component.text("Use TAB for suggestions.", ChatUI.TEXT))
        );
        audience.sendMessage(ChatUI.bar());

        return 1;
    }
}

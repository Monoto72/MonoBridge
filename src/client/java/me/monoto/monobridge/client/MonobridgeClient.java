package me.monoto.monobridge.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.monoto.monobridge.client.records.ParsedGuildMessage;
import me.monoto.monobridge.client.stores.BlockedPlayersStore;
import me.monoto.monobridge.client.stores.ConfigStore;
import me.monoto.monobridge.client.subcommands.BlockCommand;
import me.monoto.monobridge.client.subcommands.BotNameCommand;
import me.monoto.monobridge.client.subcommands.HelpCommand;
import me.monoto.monobridge.client.utils.ChatUI;
import me.monoto.monobridge.client.utils.GuildMessageParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MonobridgeClient implements ClientModInitializer {

    public static final String MOD_INFER = "monobridge";

    private static final Pattern GUILD_CHAT_PATTERN =
            Pattern.compile("^Guild > (\\[.*?] )?(\\w{3,16})( \\[.*?])?: (.+)$");
    private static final Pattern FORMATTING_CODES = Pattern.compile("§[0-9a-fk-or]");
    private static final Pattern LINE_BREAKS = Pattern.compile("\\r\\n|\\r|\\n");

    public static Audience audience;
    public static ConfigStore configStore;
    public static BlockedPlayersStore blockedStore;
    public static boolean showBlocked = true;

    /**
     * Re-entrancy guard: set to true while we are dispatching a bridge message
     * via audience.sendMessage(). This prevents the injected component from
     * looping back through ALLOW_GAME → GAME_CANCELED → sendMessage → …
     */
    private static volatile boolean dispatchingBridgeMessage = false;

    @Override
    public void onInitializeClient() {
        Path configDir = FabricLoader.getInstance().getConfigDir();

        audience = MinecraftClientAudiences.of().audience();
        configStore = new ConfigStore(configDir.resolve("monobridge.json"));
        blockedStore = new BlockedPlayersStore(configDir.resolve(MOD_INFER).resolve("blocked_players.json"));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(buildRootCommand(MOD_INFER));
            dispatcher.register(buildRootCommand("fc"));
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((component, overlay) ->
                dispatchingBridgeMessage || matchBotMessage(component.getString()) == null);

        ClientReceiveMessageEvents.GAME_CANCELED.register((component, overlay) -> {
            if (dispatchingBridgeMessage) return;

            String body = matchBotMessage(component.getString());
            if (body == null) return;

            Component toSend = buildBridgeMessage(GuildMessageParser.parse(body));
            if (toSend == null) return;

            dispatchingBridgeMessage = true;
            try {
                audience.sendMessage(toSend);
            } finally {
                dispatchingBridgeMessage = false;
            }
        });
    }

    // returns the message body if it's from the bot, null otherwise
    private static String matchBotMessage(String raw) {
        String stripped = FORMATTING_CODES.matcher(raw).replaceAll("");
        stripped = LINE_BREAKS.matcher(stripped).replaceAll(" ");

        Matcher matcher = GUILD_CHAT_PATTERN.matcher(stripped);
        if (!matcher.matches()) return null;
        if (!configStore.getBotName().equalsIgnoreCase(matcher.group(2))) return null;

        return matcher.group(4);
    }

    // null = don't show it
    private static Component buildBridgeMessage(ParsedGuildMessage msg) {
        if (blockedStore.isBlocked(msg.from())) return null;

        Component message = Component.text("Bridge > ", ChatUI.BOT)
                .append(Component.text(msg.from(), ChatUI.PREFIX));

        if (msg.isRouted()) {
            Component recipient;
            if (blockedStore.isBlocked(msg.to())) {
                if (!showBlocked) return null;
                recipient = Component.text("Blocked", ChatUI.BAD)
                        .hoverEvent(HoverEvent.showText(Component.text("Blocked Name: " + msg.to(), ChatUI.BAD)));
            } else {
                recipient = Component.text(msg.to(), ChatUI.RECIPIENT);
            }

            message = message
                    .append(Component.text("⇾", ChatUI.TEXT))
                    .append(recipient);
        }

        return message
                .append(Component.text(": ", ChatUI.TEXT))
                .append(Component.text(msg.message(), ChatUI.FINAL));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildRootCommand(String name) {
        Map<String, String> usageMap = new LinkedHashMap<>();
        usageMap.put("block", "Manage the block list");
        usageMap.put("botname <name>", "Set the bot name");
        usageMap.put("help", "Shows this help menu");

        return ClientCommands.literal(name)
                .executes(ctx -> {
                    audience.sendMessage(ChatUI.helpHint(name));
                    return 1;
                })
                .then(BlockCommand.build(name))
                .then(BotNameCommand.build(name))
                .then(HelpCommand.build(name, usageMap));
    }
}

package me.monoto.monobridge.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import me.monoto.monobridge.client.stores.BlockedPlayersStore;
import me.monoto.monobridge.client.records.ParsedGuildMessage;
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
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MonobridgeClient implements ClientModInitializer {

    public static Audience audience;
    public static BlockedPlayersStore blockedStore;

    public static final String MOD_INFER = "monobridge";
    private static final Pattern GUILD_CHAT_PATTERN = Pattern.compile("^Guild > (\\[.*?] )?([\\w]{3,16})( \\[.*?])?: (.+)$");

    public static ConfigStore configStore;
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

        Path configFile = configDir.resolve("monobridge.json");
        Path modDir = configDir.resolve(MOD_INFER);

        Path blockedFile = modDir.resolve("blocked_players.json");

        audience = MinecraftClientAudiences.of().audience();

        configStore = new ConfigStore(configFile);
        blockedStore = new BlockedPlayersStore(blockedFile);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(buildRootCommand(MOD_INFER));
            dispatcher.register(buildRootCommand("fc"));
        });

        ClientReceiveMessageEvents.ALLOW_GAME.register((component, overlay) -> {
            if (dispatchingBridgeMessage) return true;

            String stripped = component.getString().replaceAll("§[0-9a-fk-or]", "");
            stripped = normalizeIncoming(stripped);

            Matcher matcher = GUILD_CHAT_PATTERN.matcher(stripped);
            if (!matcher.matches()) return true;

            String guildSpeaker = matcher.group(2);
            return !configStore.getBotName().equalsIgnoreCase(guildSpeaker);
        });

        ClientReceiveMessageEvents.GAME_CANCELED.register((component, overlay) -> {
            if (dispatchingBridgeMessage) return;

            String stripped = component.getString().replaceAll("§[0-9a-fk-or]", "");
            stripped = normalizeIncoming(stripped);

            Matcher matcher = GUILD_CHAT_PATTERN.matcher(stripped);
            if (!matcher.matches()) return;

            String guildSpeaker = matcher.group(2);
            if (!configStore.getBotName().equalsIgnoreCase(guildSpeaker)) return;

            String body = matcher.group(4);
            ParsedGuildMessage msg = GuildMessageParser.parse(body);

            String sender = msg.from();
            String recipient = msg.to();

            if (blockedStore.isBlocked(sender)) return;

            Component toSend;

            if (msg.isRouted()) {
                boolean recipBlocked = blockedStore.isBlocked(recipient);

                if (recipBlocked) {
                    if (!showBlocked) return;
                    toSend = buildBridgedMessageWithBlockedRecipient(msg, recipient);
                } else {
                    toSend = getRebuilt(msg);
                }
            } else {
                toSend = getRebuilt(msg);
            }

            dispatchingBridgeMessage = true;
            try {
                audience.sendMessage(toSend);
            } finally {
                dispatchingBridgeMessage = false;
            }
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildRootCommand(String name) {
        Map<String, String> usageMap = new LinkedHashMap<>();
        usageMap.put("block", "Show this help message");
        usageMap.put("botname <name>", "Set the bot name");
        usageMap.put("help", "Shows this help menu");

        return ClientCommands.literal(name)
                .executes(ctx -> {
                    MinecraftClientAudiences.of().audience().sendMessage(
                            ChatUI.helpHint(name)
                    );
                    return 1;
                })
                .then(BlockCommand.build(name))
                .then(BotNameCommand.build(name))
                .then(HelpCommand.build(name, usageMap));
    }

    private static String normalizeIncoming(String s) {
        if (s == null) return "";
        return s.replace("\r\n", " ")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private static @NotNull Component getRebuilt(ParsedGuildMessage msg) {
        Component rebuilt = Component.text("Bridge > ", NamedTextColor.DARK_GREEN)
                .append(Component.text(msg.from(), ChatUI.PREFIX));

        if (msg.isRouted()) {
            rebuilt = rebuilt
                    .append(Component.text("⇾", ChatUI.TEXT))
                    .append(Component.text(msg.to(), NamedTextColor.LIGHT_PURPLE));
        }

        rebuilt = rebuilt
                .append(Component.text(": ", ChatUI.TEXT))
                .append(Component.text(msg.message(), ChatUI.FINAL));
        return rebuilt;
    }

    private static @NotNull Component buildBridgedMessageWithBlockedRecipient(ParsedGuildMessage msg, String realRecipient) {
        Component prefix = Component.text("Bridge > ", ChatUI.BOT);
        Component sender = Component.text(msg.from(), ChatUI.PREFIX);
        Component arrow = Component.text("⇾", ChatUI.TEXT);

        Component blockedRecipient = Component.text("Blocked", ChatUI.BAD)
                .hoverEvent(HoverEvent.showText(
                        Component.text("Blocked Name: " + realRecipient, ChatUI.BAD)
                ));

        Component rest = Component.text(": ", ChatUI.TEXT)
                .append(Component.text(msg.message(), ChatUI.FINAL));

        return prefix.append(sender).append(arrow).append(blockedRecipient).append(rest);
    }
}
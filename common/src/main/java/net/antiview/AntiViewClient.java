package net.antiview;

import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AntiViewClient implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("AntiView");
    private static Config config;
    private static Sequencer sequencer;
    private static List<String> lastLines;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        sequencer = new Sequencer(config.settleTicks, config.rearmTicks, config.rollTimeoutTicks,
                config.returnTimeoutTicks, config.returnRetries);
        LOG.info("AntiView loaded (enabled={}, server={})", config.enabled, config.server);
    }

    /** Handles /antiview. Returns true if the command must not be sent to the server. */
    public static boolean command(String command) {
        String[] parts = command.trim().toLowerCase(Locale.ROOT).split("\\s+");
        if (!parts[0].equals("antiview") || sequencer == null) return false;
        String arg = parts.length > 1 ? parts[1] : "";
        if (arg.equals("on") || arg.equals("off")) {
            config.enabled = arg.equals("on");
            sequencer.reset(); // "off" also cancels a /roll sequence in progress
            config.save();
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            say(player, "AntiView is " + (config.enabled ? "ON" : "OFF") + ". Use /antiview on or /antiview off.");
        }
        return true;
    }

    /** Called at the end of every client tick by MinecraftMixin. */
    public static void tick(Minecraft client) {
        if (sequencer == null || !config.enabled) return;
        try {
            if (!onServer(client)) {
                sequencer.reset();
                return;
            }
            LocalPlayer player = client.player;
            int count = -1;
            if (player != null && client.level != null) {
                if (player.isDeadOrDying()) { // a respawn must not look like a /roll world switch
                    sequencer.abort();
                    return;
                }
                List<String> lines = ScoreboardReader.read(client.level.getScoreboard());
                if (config.debug && !lines.equals(lastLines)) LOG.info("Sidebar: {}", lines);
                lastLines = lines;
                count = SpectatorParser.count(lines);
            }
            act(sequencer.tick(count, player), player);
        } catch (Exception e) {
            LOG.error("AntiView stopped after an error", e);
            config.enabled = false;
        }
    }

    private static void act(Sequencer.Action action, LocalPlayer player) {
        if (player == null) {
            if (action != Sequencer.Action.NONE) LOG.warn("AntiView: {}", action);
            return;
        }
        switch (action) {
            case SEND_ROLL -> player.connection.sendCommand(config.rollCommand);
            case SEND_RETURN -> player.connection.sendCommand(config.returnCommand);
            case ROLL_FAILED -> say(player, "No world switch after /" + config.rollCommand + ", so /"
                    + config.returnCommand + " was not sent.");
            case RETURN_FAILED -> say(player, "/" + config.returnCommand + " did not switch worlds. Run it yourself.");
            default -> { }
        }
    }

    private static void say(LocalPlayer player, String text) {
        Chat.show(player, Component.literal("[AntiView] " + text));
    }

    private static boolean onServer(Minecraft client) {
        if (config.server.isEmpty()) return true;
        ServerData data = client.getCurrentServer();
        if (data == null) return false;
        String host = data.ip.trim().toLowerCase(Locale.ROOT).replaceFirst(":\\d+$", "").replaceFirst("\\.$", "");
        return host.equals(config.server) || host.endsWith("." + config.server);
    }
}

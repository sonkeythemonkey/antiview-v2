package net.antiview;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Saved as config/antiview.json. Restart the game after editing. */
public final class Config {
    public boolean enabled = true;
    public String server = "mergemc.net"; // "" = every server and singleplayer
    public String rollCommand = "roll";
    public String returnCommand = "is";
    public int settleTicks = 20;          // wait after the world switch before /is (20 = 1 second)
    public int rearmTicks = 10;           // how long the count must stay lower to count as "viewer left"
    public int rollTimeoutTicks = 400;
    public int returnTimeoutTicks = 200;
    public int returnRetries = 1;
    public boolean debug = false;         // log the sidebar lines the mod reads

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("antiview.json");
    }

    void save() {
        try {
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception e) {
            AntiViewClient.LOG.warn("Could not save {}", file(), e);
        }
    }

    static Config load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path file = file();
        Config c = new Config();
        try {
            if (Files.exists(file)) {
                Config read = gson.fromJson(Files.readString(file), Config.class);
                if (read != null) c = read;
            } else {
                Files.writeString(file, gson.toJson(c));
            }
        } catch (Exception e) {
            AntiViewClient.LOG.warn("Could not read or write {}, using defaults", file, e);
        }
        c.clean();
        return c;
    }

    private void clean() {
        Config d = new Config();
        server = server == null ? d.server : server.trim().toLowerCase(java.util.Locale.ROOT);
        rollCommand = command(rollCommand, d.rollCommand);
        returnCommand = command(returnCommand, d.returnCommand);
        settleTicks = Math.max(1, settleTicks);
        rearmTicks = Math.max(1, rearmTicks);
        rollTimeoutTicks = Math.max(settleTicks + 100, rollTimeoutTicks);
        returnTimeoutTicks = Math.max(40, returnTimeoutTicks);
        returnRetries = Math.max(0, Math.min(3, returnRetries));
    }

    private static String command(String value, String fallback) {
        if (value == null) return fallback;
        String s = value.trim().replaceFirst("^/+", "");
        return s.isEmpty() ? fallback : s;
    }
}

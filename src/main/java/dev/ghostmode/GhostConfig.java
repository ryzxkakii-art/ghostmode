package dev.ghostmode;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class GhostConfig {
    public static boolean enabled = true;
    /** Sekunden, die ein Gegner nach dem letzten Treffer als "Kaempfer" gilt. */
    public static int combatSeconds = 15;
    /** Deckkraft der Geister in Prozent. */
    public static int ghostOpacity = 45;
    /** Tuerkisen Geister-Farbton an/aus. */
    public static boolean tint = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ghostmode.json");

    private static class Data {
        boolean enabled = true; int combatSeconds = 15; int ghostOpacity = 45; boolean tint = true;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) {
                    enabled = d.enabled;
                    combatSeconds = Math.max(1, d.combatSeconds);
                    ghostOpacity = Math.min(100, Math.max(5, d.ghostOpacity));
                    tint = d.tint;
                }
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled; d.combatSeconds = combatSeconds; d.ghostOpacity = ghostOpacity; d.tint = tint;
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** ARGB-Farbe fuer Geister. */
    public static int ghostColor() {
        int a = Math.round(255 * ghostOpacity / 100f);
        int rgb = tint ? 0x7DF2E6 : 0xFFFFFF; // helles Tuerkis wie im Screenshot
        return (a << 24) | rgb;
    }
}

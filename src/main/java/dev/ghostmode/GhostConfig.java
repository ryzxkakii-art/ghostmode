package dev.ghostmode;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class GhostConfig {
    public static boolean enabled = true;
    public static int combatSeconds = 15;
    public static int ghostOpacity = 20;
    public static boolean hideArmor = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ghostmode-v2.json");

    private static class Data {
        boolean enabled = true; int combatSeconds = 15; int ghostOpacity = 20; boolean hideArmor = false;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) {
                    enabled = d.enabled;
                    combatSeconds = Math.max(1, d.combatSeconds);
                    ghostOpacity = Math.min(100, Math.max(5, d.ghostOpacity));
                    hideArmor = d.hideArmor;
                }
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled; d.combatSeconds = combatSeconds; d.ghostOpacity = ghostOpacity; d.hideArmor = hideArmor;
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) { e.printStackTrace(); }
    }

    /** Weiss mit Deckkraft: der Skin behaelt seine normalen Farben. */
    public static int ghostColor() {
        int a = Math.round(255 * ghostOpacity / 100f);
        return (a << 24) | 0xFFFFFF;
    }
}

package com.shieldswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Cfg {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Cfg instance = new Cfg();

    public boolean enabled = true;
    /** Off by default: many servers forbid automatic item swapping. Singleplayer always works. */
    public boolean allowOnServers = false;
    public int restoreDelayTicks = 4;
    public int minBreach = 4;
    public int minUnbreaking = 3;
    /** GLFW key codes, -1 = unbound. Stored here, NOT in Minecraft's Controls screen. */
    public int toggleKey = -1;
    public int menuKey = 344; // Right Shift

    public static Cfg get() { return instance; }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("shieldswap.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Cfg c = GSON.fromJson(Files.readString(p), Cfg.class);
                if (c != null) instance = c;
            }
        } catch (Exception ignored) {}
        save();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (Exception ignored) {}
    }
}

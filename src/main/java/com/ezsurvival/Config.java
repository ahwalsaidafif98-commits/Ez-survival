package com.ezsurvival;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean esp = false;
    public boolean coal = true, iron = true, copper = true, gold = true, redstone = true;
    public boolean lapis = true, diamond = true, emerald = true, quartz = true, debris = true;
    public boolean emeraldCommand = true, piglinTrade = true;
    public int radius = 32;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ezsurvival.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[ez Survival] gagal membaca config: " + e);
        }
        return new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[ez Survival] gagal menyimpan config: " + e);
        }
    }
}

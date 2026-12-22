package com.example.flyspeed;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saved in .minecraft/config/flyspeed.json. You can edit this file by hand. */
public class FlySpeedConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("flyspeed.json");

    public float multiplier = 1.0f; // current speed (1.0 = normal)
    public float step = 0.5f;       // how much each key press changes it
    public float min = 0.5f;        // slowest allowed
    public float max = 10.0f;       // fastest allowed

    public static FlySpeedConfig load() {
        try {
            if (Files.exists(FILE)) {
                FlySpeedConfig c = GSON.fromJson(Files.readString(FILE), FlySpeedConfig.class);
                if (c != null) {
                    c.fix();
                    return c;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        FlySpeedConfig c = new FlySpeedConfig();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** keep the numbers sane if someone edits the file badly */
    private void fix() {
        if (step <= 0) step = 0.5f;
        if (min <= 0) min = 0.1f;
        if (max < min) max = min;
        multiplier = Math.max(min, Math.min(max, multiplier));
    }

    public void clampSpeed() {
        multiplier = Math.max(min, Math.min(max, multiplier));
    }
}

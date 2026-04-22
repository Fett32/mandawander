package me.fett.mandawander.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.fett.mandawander.MandaWander;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MandaWanderConfig {
    private static final String FILE_NAME = "mandawander.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static MandaWanderConfig INSTANCE;

    public String _maxHorizontal_info =
        "Clamp horizontal wander-target radius to at most this many blocks. " +
        "Smaller = tighter stay-near-home. Default: 12.";
    public int maxHorizontal = 12;

    public String _maxVertical_info =
        "Clamp vertical wander-target radius. Leave generous so flyers can " +
        "still reach tree-top apricorns. Default: 64.";
    public int maxVertical = 64;

    public String _scope_info =
        "Which Pokemon the clamp applies to: 'tethered' (only pastured), " +
        "'owned' (any Pokemon with an owner), or 'all' (every Pokemon). " +
        "Default: tethered.";
    public String scope = "tethered";

    public String _debugLogging_info =
        "Log every clamp event. Noisy — enable only for diagnosis. Default: false.";
    public boolean debugLogging = false;

    public static MandaWanderConfig get() {
        if (INSTANCE == null) INSTANCE = new MandaWanderConfig();
        return INSTANCE;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        try {
            if (Files.exists(path)) {
                String json = Files.readString(path);
                INSTANCE = GSON.fromJson(json, MandaWanderConfig.class);
                if (INSTANCE == null) INSTANCE = new MandaWanderConfig();
            } else {
                INSTANCE = new MandaWanderConfig();
                Files.writeString(path, GSON.toJson(INSTANCE));
                MandaWander.LOG.info("Wrote default MandaWander config to {}", path);
            }
        } catch (IOException e) {
            MandaWander.LOG.error("Failed to load MandaWander config, using defaults: {}", e.getMessage());
            INSTANCE = new MandaWanderConfig();
        }
    }
}

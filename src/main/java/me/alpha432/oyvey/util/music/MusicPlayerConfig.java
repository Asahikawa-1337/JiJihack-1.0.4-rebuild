/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.loader.api.FabricLoader
 */
package me.alpha432.oyvey.util.music;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class MusicPlayerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public boolean desktopLyrics = true;
    public boolean miniPlayer = true;
    public float volume01 = 0.8f;
    public String gdSource = "netease";
    public int gdBitrate = 320;
    public List<String> searchHistory = new ArrayList<String>();
    public String lastQuery = "";
    public int lastScroll = 0;

    public static Path path() {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("music");
        return dir.resolve("config.json");
    }

    public static MusicPlayerConfig load() {
        Path p = MusicPlayerConfig.path();
        try {
            if (!Files.exists(p, new LinkOption[0])) {
                return new MusicPlayerConfig();
            }
            String json = Files.readString(p, StandardCharsets.UTF_8);
            MusicPlayerConfig cfg = (MusicPlayerConfig)GSON.fromJson(json, MusicPlayerConfig.class);
            if (cfg == null) {
                return new MusicPlayerConfig();
            }
            if (cfg.searchHistory == null) {
                cfg.searchHistory = new ArrayList<String>();
            }
            cfg.volume01 = MusicPlayerConfig.clamp01(cfg.volume01);
            if (!MusicPlayerConfig.isValidSource(cfg.gdSource)) {
                cfg.gdSource = "netease";
            }
            if (!MusicPlayerConfig.isValidBitrate(cfg.gdBitrate)) {
                cfg.gdBitrate = 320;
            }
            if (cfg.lastQuery == null) {
                cfg.lastQuery = "";
            }
            if (cfg.lastScroll < 0) {
                cfg.lastScroll = 0;
            }
            return cfg;
        }
        catch (Throwable ignored) {
            return new MusicPlayerConfig();
        }
    }

    public void save() {
        Path p = MusicPlayerConfig.path();
        try {
            Files.createDirectories(p.getParent(), new FileAttribute[0]);
            Files.writeString(p, (CharSequence)GSON.toJson((Object)this), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public void pushSearch(String q) {
        if (q == null) {
            return;
        }
        String s = q.trim();
        if (s.isEmpty()) {
            return;
        }
        this.searchHistory.removeIf(x -> x != null && x.equalsIgnoreCase(s));
        this.searchHistory.add(0, s);
        if (this.searchHistory.size() > 30) {
            this.searchHistory = new ArrayList<String>(this.searchHistory.subList(0, 30));
        }
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        if (v > 1.0f) {
            return 1.0f;
        }
        return v;
    }

    private static boolean isValidSource(String source) {
        if (source == null) {
            return false;
        }
        return switch (source.trim().toLowerCase()) {
            case "netease", "kuwo", "joox" -> true;
            default -> false;
        };
    }

    private static boolean isValidBitrate(int bitrate) {
        return bitrate == 128 || bitrate == 192 || bitrate == 320 || bitrate == 740 || bitrate == 999;
    }
}


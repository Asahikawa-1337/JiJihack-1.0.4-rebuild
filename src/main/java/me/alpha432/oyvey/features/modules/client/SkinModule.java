/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12079$class_10726
 *  net.minecraft.class_12079$class_12081
 *  net.minecraft.class_2960
 *  net.minecraft.class_7920
 */
package me.alpha432.oyvey.features.modules.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.skin.SkinCacheEntry;
import me.alpha432.oyvey.features.modules.client.skin.SkinFetcher;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_12079;
import net.minecraft.class_2960;
import net.minecraft.class_7920;

public class SkinModule
extends Module {
    private static SkinModule INSTANCE;
    public final Setting<String> playerName = this.str("Name", "Notch");
    public final Setting<ModelType> modelType = this.mode("Model", ModelType.SLIM);
    public final Setting<Boolean> cape = this.bool("Cape", true);
    public final Setting<CapeType> capeType = this.mode("CapeType", CapeType.CIALLO);
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "OyVey-SkinFetcher");
        thread.setDaemon(true);
        return thread;
    });
    private final AtomicLong requestGeneration = new AtomicLong();
    private volatile Future<?> currentTask;
    private volatile SkinCacheEntry currentEntry;
    private volatile LoadState loadState = LoadState.IDLE;
    private volatile String requestedName = "";

    public SkinModule() {
        super("Skin", "Changes your local skin and cape.", Module.Category.CLIENT);
        this.capeType.setParent(this.cape);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.loadSkin(this.playerName.getValue());
    }

    @Override
    public void onDisable() {
        this.requestGeneration.incrementAndGet();
        this.cancelCurrentTask();
        this.currentEntry = null;
        this.loadState = LoadState.IDLE;
        this.requestedName = "";
    }

    @Override
    public void onTick() {
        String configuredName = this.playerName.getValue().trim();
        if (!configuredName.equals(this.requestedName)) {
            this.loadSkin(configuredName);
        }
    }

    @Override
    public String getDisplayInfo() {
        return switch (this.loadState.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> null;
            case 1 -> "...";
            case 2 -> {
                if (this.currentEntry != null) {
                    yield this.currentEntry.playerName();
                }
                yield null;
            }
            case 3 -> "Failed";
        };
    }

    public boolean hasSkin() {
        return this.isEnabled() && this.currentEntry != null;
    }

    public boolean isSkinRegistered() {
        SkinCacheEntry entry = this.currentEntry;
        return entry != null && entry.isRegistered();
    }

    public class_12079.class_12081 getSkinTexture() {
        SkinCacheEntry entry = this.currentEntry;
        if (entry == null) {
            return null;
        }
        class_2960 identifier = entry.identifier();
        return new class_12079.class_10726(identifier, identifier);
    }

    public class_7920 getModel() {
        if (this.modelType.getValue() == ModelType.SLIM) {
            return class_7920.field_41122;
        }
        if (this.modelType.getValue() == ModelType.DEFAULT) {
            return class_7920.field_41123;
        }
        SkinCacheEntry entry = this.currentEntry;
        return entry != null && entry.slim() ? class_7920.field_41122 : class_7920.field_41123;
    }

    public boolean hasCape() {
        return this.isEnabled() && this.cape.getValue() != false;
    }

    public class_12079.class_12081 getCapeTexture() {
        class_2960 identifier = class_2960.method_60655((String)"lalahack", (String)("cape/" + this.capeType.getValue().path()));
        return new class_12079.class_10726(identifier, identifier);
    }

    public static SkinModule getInstance() {
        return INSTANCE;
    }

    private void loadSkin(String rawName) {
        String name;
        this.requestedName = name = rawName.trim();
        long generation = this.requestGeneration.incrementAndGet();
        this.cancelCurrentTask();
        this.currentEntry = null;
        if (name.isEmpty()) {
            this.loadState = LoadState.FAILED;
            return;
        }
        SkinCacheEntry cached = SkinFetcher.getCached(name);
        if (cached != null) {
            this.currentEntry = cached;
            this.loadState = LoadState.SUCCESS;
            return;
        }
        this.loadState = LoadState.LOADING;
        this.currentTask = this.executor.submit(() -> {
            SkinCacheEntry entry = SkinFetcher.fetchSkin(name);
            if (generation != this.requestGeneration.get() || !this.isEnabled()) {
                return;
            }
            this.currentEntry = entry;
            this.loadState = entry == null ? LoadState.FAILED : LoadState.SUCCESS;
        });
    }

    private void cancelCurrentTask() {
        Future<?> task = this.currentTask;
        if (task != null) {
            task.cancel(true);
        }
        this.currentTask = null;
    }

    public static enum ModelType {
        AUTO,
        DEFAULT,
        SLIM;

    }

    public static enum CapeType {
        CIALLO("ciallo.png"),
        CREEPER("creeper.png"),
        HAOCHEN("haochen.png"),
        MONV("monv.png"),
        RINAN("rinan.png"),
        XINGYE("xingye.png"),
        ZHENXUN("zhenxun.png");

        private final String path;

        private CapeType(String path) {
            this.path = path;
        }

        public String path() {
            return this.path;
        }
    }

    public static enum LoadState {
        IDLE,
        LOADING,
        SUCCESS,
        FAILED;

    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.modules.client;

import java.util.Locale;
import me.alpha432.oyvey.features.gui.music.MusicHud;
import me.alpha432.oyvey.features.gui.music.MusicPlayerScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.music.MusicPlayerConfig;
import me.alpha432.oyvey.util.music.MusicPlayerService;
import net.minecraft.class_437;

public class MusicPlayerModule
extends Module {
    private static final MusicPlayerService SERVICE = new MusicPlayerService();
    private static final MusicPlayerConfig CONFIG = MusicPlayerConfig.load();
    public final Setting<Source> source = this.mode("Source", MusicPlayerModule.sourceFromConfig());
    public final Setting<Integer> bitrate;
    private static MusicPlayerModule INSTANCE;

    public MusicPlayerModule() {
        super("MusicPlayer", "Netease music player with lyrics and a mini HUD.", Module.Category.CLIENT);
        this.bitrate = this.num("Bitrate", Integer.valueOf(MusicPlayerModule.CONFIG.gdBitrate), Integer.valueOf(128), Integer.valueOf(999), 1);
        INSTANCE = this;
        SERVICE.setVolume01(MusicPlayerModule.CONFIG.volume01);
        this.applySourceSettings();
        EVENT_BUS.register(new MusicHud(SERVICE, CONFIG));
    }

    public static MusicPlayerModule getInstance() {
        return INSTANCE;
    }

    public static MusicPlayerService service() {
        return SERVICE;
    }

    public static MusicPlayerConfig config() {
        return CONFIG;
    }

    private static Source sourceFromConfig() {
        if (MusicPlayerModule.CONFIG.gdSource == null) {
            return Source.NETEASE;
        }
        try {
            return Source.valueOf(MusicPlayerModule.CONFIG.gdSource.trim().toUpperCase(Locale.ROOT));
        }
        catch (Throwable ignored) {
            return Source.NETEASE;
        }
    }

    private void applySourceSettings() {
        int requested;
        int n = requested = this.bitrate == null ? MusicPlayerModule.CONFIG.gdBitrate : this.bitrate.getValue();
        int snapped = requested >= 870 ? 999 : (requested >= 530 ? 740 : (requested >= 256 ? 320 : (requested >= 160 ? 192 : 128)));
        SERVICE.api().setGdSource((this.source == null ? Source.NETEASE : this.source.getValue()).name().toLowerCase(Locale.ROOT));
        SERVICE.api().setGdBitrate(snapped);
        MusicPlayerModule.CONFIG.gdSource = SERVICE.api().getGdSource();
        MusicPlayerModule.CONFIG.gdBitrate = SERVICE.api().getGdBitrate();
        CONFIG.save();
    }

    @Override
    public void onEnable() {
        if (mc != null) {
            this.applySourceSettings();
            mc.method_1507((class_437)new MusicPlayerScreen(SERVICE, CONFIG));
        }
        this.disable();
    }

    public static enum Source {
        NETEASE,
        KUWO,
        JOOX;

    }
}


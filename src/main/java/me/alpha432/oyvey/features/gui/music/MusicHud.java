/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.features.gui.music;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.hud.MusicHudModule;
import me.alpha432.oyvey.util.font.Fonts;
import me.alpha432.oyvey.util.music.MusicPlayerConfig;
import me.alpha432.oyvey.util.music.MusicPlayerService;
import me.alpha432.oyvey.util.music.NeteaseSong;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_332;

public final class MusicHud {
    private final MusicPlayerService service;
    private final MusicPlayerConfig config;

    public MusicHud(MusicPlayerService service, MusicPlayerConfig config) {
        this.service = service;
        this.config = config;
    }

    @Subscribe
    public void onRender2D(Render2DEvent event) {
        if (Util.mc == null || Util.mc.method_22683() == null || !this.config.desktopLyrics) {
            return;
        }
        NeteaseSong song = this.service.getCurrentSong();
        if (song == null) {
            return;
        }
        this.renderLyrics(event.getContext(), song);
    }

    private void renderLyrics(class_332 graphics, NeteaseSong song) {
        MusicHudModule module;
        MusicHudModule musicHudModule = module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(MusicHudModule.class);
        if (module == null) {
            return;
        }
        float size = module.lyricSize.getValue().floatValue();
        boolean shadow = module.lyricShadow.getValue();
        int screenWidth = Util.mc.method_22683().method_4486();
        int screenHeight = Util.mc.method_22683().method_4502();
        long position = this.service.getSongPositionMs();
        String line = this.service.getLyricAt(position);
        float y = (float)screenHeight - 54.0f + module.lyricY.getValue().floatValue();
        float step = (float)Fonts.sizedHeight(size) + 3.0f;
        if (line == null || line.isBlank()) {
            Fonts.drawSizedCentred(graphics, song.name() + " - " + song.artists(), (float)screenWidth / 2.0f, y, size, -4934476, shadow);
            return;
        }
        Fonts.drawSizedCentred(graphics, line, (float)screenWidth / 2.0f, y, size, -1, shadow);
        if (!module.lyricNextLine.getValue().booleanValue()) {
            return;
        }
        String next = this.service.getNextLyricAt(position);
        if (next != null && !next.isBlank()) {
            Fonts.drawSizedCentred(graphics, next, (float)screenWidth / 2.0f, y + step, size, -1761607681, shadow);
        }
    }
}


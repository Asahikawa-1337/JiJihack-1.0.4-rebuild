/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.music.MusicIcons;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.modules.client.MusicPlayerModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.Fonts;
import me.alpha432.oyvey.util.music.MusicPlayerService;
import me.alpha432.oyvey.util.music.NeteaseSong;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import org.joml.Vector2f;

public final class MusicHudModule
extends HudModule {
    private static final int PANEL_TINT = -1777069028;
    private static final int BLUR_RADIUS = 6;
    public final Setting<Float> hudSize = this.num("HudSize", Float.valueOf(9.0f), Float.valueOf(6.0f), Float.valueOf(18.0f), Float.valueOf(0.5f));
    public final Setting<Float> radius = this.num("Radius", Float.valueOf(6.0f), Float.valueOf(0.0f), Float.valueOf(20.0f), Float.valueOf(0.5f));
    public final Setting<Float> padding = this.num("Padding", Float.valueOf(6.0f), Float.valueOf(2.0f), Float.valueOf(16.0f), Float.valueOf(0.5f));
    public final Setting<Boolean> showProgress = this.bool("Progress", true);
    public final Setting<Boolean> showCover = this.bool("Cover", true);
    public final Setting<Float> lyricSize = this.num("LyricSize", Float.valueOf(9.0f), Float.valueOf(6.0f), Float.valueOf(24.0f), Float.valueOf(0.5f));
    public final Setting<Boolean> lyricShadow = this.bool("LyricShadow", true);
    public final Setting<Boolean> lyricNextLine = this.bool("LyricNextLine", true);
    public final Setting<Float> lyricY = this.num("LyricY", Float.valueOf(-60.0f), Float.valueOf(-300.0f), Float.valueOf(300.0f), Float.valueOf(1.0f));

    public MusicHudModule() {
        super("Music", "Displays the currently playing track.", 140.0f, 40.0f);
        this.pos.setValueNoEvent(new Vector2f(0.0f, 0.11629633f));
    }

    @Override
    protected void render(Render2DEvent event) {
        MusicPlayerService service = MusicPlayerModule.service();
        NeteaseSong song = service.getCurrentSong();
        float size = this.hudSize.getValue().floatValue();
        float pad = this.padding.getValue().floatValue();
        float line = Fonts.sizedHeight(size);
        float gap = Math.max(1.0f, pad * 0.4f);
        float textBlock = line * 2.0f + gap;
        float cover = this.showCover.getValue() != false ? textBlock : 0.0f;
        float bar = this.showProgress.getValue() != false ? Math.max(2.0f, pad * 0.5f) : 0.0f;
        String title = song == null ? "Nothing playing" : song.name();
        String artist = song == null ? "" : song.artists();
        float textW = Math.min(size * 15.0f, Math.max(size * 4.0f, (float)Math.max(Fonts.sizedWidth(title, size), Fonts.sizedWidth(artist, size))));
        float width = pad * 2.0f + textW + (cover > 0.0f ? cover + gap : 0.0f);
        float height = pad * 2.0f + textBlock + (bar > 0.0f ? gap + bar : 0.0f);
        this.setBounds(this.getX(), this.getY(), width, height);
        super.render(event);
        if (MusicHudModule.nullCheck() || !MusicPlayerModule.config().miniPlayer) {
            return;
        }
        class_332 graphics = event.getContext();
        float x = this.getX();
        float y = this.getY();
        float coverX = x + pad;
        float coverY = y + pad;
        class_2960 texture = song == null || cover <= 0.0f ? null : service.getAlbumTexFor(song);
        StrinovaBlur.drawRoundedRect(graphics, 6, x, y, width, height, this.radius.getValue().floatValue(), -1777069028);
        if (bar > 0.0f) {
            long duration;
            float barX = x + pad;
            float barY = y + height - pad - bar;
            float barW = width - pad * 2.0f;
            RoundedRect.fill(graphics, barX, barY, barW, bar, bar * 0.5f, 0x33FFFFFF);
            long l = duration = song == null ? 0L : song.durationMs();
            if (duration > 0L) {
                float progress = Math.min(1.0f, (float)service.getSongPositionMs() / (float)duration);
                RoundedRect.fill(graphics, barX, barY, barW * progress, bar, bar * 0.5f, -8622864);
            }
        }
        if (cover > 0.0f) {
            float coverRadius = this.radius.getValue().floatValue() * 0.5f;
            if (texture == null) {
                RoundedRect.fill(graphics, coverX, coverY, cover, cover, coverRadius, -14803418);
            } else {
                RoundedRect.texture(graphics, texture, coverX, coverY, cover, coverRadius);
            }
        }
        float textX = cover > 0.0f ? coverX + cover + gap : x + pad;
        int maxText = (int)textW;
        if (song == null) {
            Fonts.drawSized(graphics, MusicHudModule.ellipsize(title, maxText, size), textX, y + pad + (textBlock - line) / 2.0f, size, -9539974, false);
        } else {
            Fonts.drawSized(graphics, MusicHudModule.ellipsize(title, maxText, size), textX, y + pad, size, -855307, false);
            Fonts.drawSized(graphics, MusicHudModule.ellipsize(artist, maxText, size), textX, y + pad + line + gap, size, -6645083, false);
        }
        if (cover > 0.0f && texture == null) {
            Fonts.icon(graphics, MusicIcons.MUSIC_NOTE, coverX + cover / 2.0f, coverY + cover / 2.0f, size * 1.2f, -10855834);
        }
    }

    private static String ellipsize(String value, int maxWidth, float size) {
        int codePoint;
        int advance;
        int end;
        int step;
        if (value == null || value.isEmpty()) {
            return "";
        }
        if (Fonts.sizedWidth(value, size) <= maxWidth) {
            return value;
        }
        int budget = maxWidth - Fonts.sizedWidth("...", size);
        if (budget <= 0) {
            return "";
        }
        int used = 0;
        for (end = 0; end < value.length() && used + (advance = Fonts.sizedWidth(value.substring(end, end + (step = Character.charCount(codePoint = value.codePointAt(end)))), size)) <= budget; end += step) {
            used += advance;
        }
        return value.substring(0, end) + "...";
    }
}


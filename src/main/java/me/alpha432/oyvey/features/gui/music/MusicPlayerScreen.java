/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.gui.music;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.features.gui.music.MusicIcons;
import me.alpha432.oyvey.util.font.Fonts;
import me.alpha432.oyvey.util.music.MusicPlayerConfig;
import me.alpha432.oyvey.util.music.MusicPlayerService;
import me.alpha432.oyvey.util.music.NeteaseLoginManager;
import me.alpha432.oyvey.util.music.NeteaseSong;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class MusicPlayerScreen
extends class_437 {
    private static final int PANEL_MAX_W = 560;
    private static final int PANEL_MAX_H = 380;
    private static final int PANEL_MIN_W = 320;
    private static final int PANEL_MIN_H = 220;
    private static final float RADIUS = 8.0f;
    private static final float PILL_RADIUS = 4.0f;
    private static final int BLUR = 8;
    private static final int SIDEBAR_W = 140;
    private static final int TOP_H = 46;
    private static final int ROW_H = 46;
    private static final int PLAYER_H = 64;
    private static final int PAD = 14;
    private static final int ROW_COVER = 36;
    private static final int PLAYER_COVER = 44;
    private static final float COVER_RADIUS = 4.0f;
    private static final int SEEK_H = 3;
    private static final int FIELD_H = 26;
    private static final int TOGGLE = 26;
    private static final int VOL_W = 60;
    private static final int TAB_H = 26;
    private static final int TAB_STEP = 32;
    private static final int TAB_TOP = 52;
    private static final int PLAY_R = 15;
    private static final int HEART_HIT = 20;
    private static final int LOGIN_W = 236;
    private static final int LOGIN_H = 264;
    private static final int LOGIN_QR = 144;
    private static final int PANEL_TINT = -770436068;
    private static final int RAISED = -14803418;
    private static final int SUNKEN = 0x26000000;
    private static final int HAIRLINE = 0x14FFFFFF;
    private static final int HOVER = 0x14FFFFFF;
    private static final int TEXT = -855307;
    private static final int MUTED = -6645083;
    private static final int FAINT = -10855834;
    private static final int ACCENT = -8622864;
    private static final int ACCENT_DIM = 645688560;
    private static final int HEART = -1294015;
    private static final int FM_TOPUP_AT = 1;
    private static final long FM_RETRY_MS = 10000L;
    private static final int PODCAST_LIMIT = 60;
    private final MusicPlayerService service;
    private final MusicPlayerConfig config;
    private final NeteaseLoginManager login = NeteaseLoginManager.getInstance();
    private final List<NeteaseSong> results = new ArrayList<NeteaseSong>();
    private Tab tab = Tab.EXPLORE;
    private String query = "";
    private boolean searchFocused;
    private boolean loading;
    private String status = "";
    private float scroll;
    private long caretBlinkStart = System.currentTimeMillis();
    private boolean loginOpen;
    private String loginUnikey;
    private class_2960 qrTexture;
    private String loginMessage = "";
    private boolean draggingSeek;
    private boolean draggingVolume;
    private final List<NeteaseSong> station = new ArrayList<NeteaseSong>();
    private boolean stationLive;
    private boolean fmFetching;
    private long fmRetryAt;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private NeteaseSong frameSong;
    private long framePosition;
    private long frameDuration;
    private boolean framePaused;
    private float frameVolume;

    public MusicPlayerScreen(MusicPlayerService service, MusicPlayerConfig config) {
        super((class_2561)class_2561.method_43470((String)"Music"));
        this.service = service;
        this.config = config;
        this.query = config.lastQuery == null ? "" : config.lastQuery;
    }

    public boolean method_25421() {
        return false;
    }

    protected void method_25426() {
        this.layout();
        if (!this.query.isBlank() && this.results.isEmpty()) {
            this.search();
        }
    }

    public void method_25393() {
        this.topUpStation();
    }

    private void layout() {
        this.panelW = Math.max(320, Math.min(560, this.field_22789 - 40));
        this.panelH = Math.max(220, Math.min(380, this.field_22790 - 40));
        this.panelX = (this.field_22789 - this.panelW) / 2;
        this.panelY = (this.field_22790 - this.panelH) / 2;
    }

    private int contentX() {
        return this.panelX + 140;
    }

    private int panelRight() {
        return this.panelX + this.panelW;
    }

    private int listTop() {
        return this.panelY + 46;
    }

    private int playerTop() {
        return this.panelY + this.panelH - 64;
    }

    private int toggleY() {
        return this.panelY + 10;
    }

    private int miniToggleX() {
        return this.panelRight() - 14 - 26;
    }

    private int lyricsToggleX() {
        return this.miniToggleX() - 4 - 26;
    }

    private int fieldX() {
        return this.contentX() + 14;
    }

    private int fieldY() {
        return this.panelY + 10;
    }

    private int fieldW() {
        return Math.max(60, Math.min(240, this.lyricsToggleX() - 10 - this.fieldX()));
    }

    private int tabStep() {
        int available = this.accountY() - 8 - (this.panelY + 52);
        return Math.max(27, Math.min(32, available / Tab.ALL.length));
    }

    private int tabY(int index) {
        return this.panelY + 52 + index * this.tabStep();
    }

    private int accountY() {
        return this.playerTop() - 42;
    }

    private int seekX() {
        return this.panelX + 8;
    }

    private int seekW() {
        return this.panelW - 16;
    }

    private int volumeX() {
        return this.panelRight() - 14 - 60;
    }

    private float transportCentreX() {
        return (float)this.panelX + (float)this.panelW / 2.0f;
    }

    private float transportCentreY() {
        return (float)this.playerTop() + 32.0f;
    }

    private int playerCoverY() {
        return this.playerTop() + 10 + 2;
    }

    private int loginCardX() {
        return this.panelX + (this.panelW - 236) / 2;
    }

    private int loginCardY() {
        return this.panelY + (this.panelH - 264) / 2;
    }

    private int qrX() {
        return this.loginCardX() + 46;
    }

    private int qrY() {
        return this.loginCardY() + 42;
    }

    private int markX() {
        return this.panelRight() - 14 - 8;
    }

    private int heartX() {
        return this.markX() - 22;
    }

    private int rowY(int index) {
        return this.listTop() + index * 46 - Math.round(this.scroll);
    }

    private int firstRow() {
        return Math.max(0, (int)(this.scroll / 46.0f));
    }

    private int lastRow() {
        return Math.min(this.results.size(), this.firstRow() + (this.playerTop() - this.listTop()) / 46 + 2);
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        this.layout();
        this.snapshot();
        this.surfaces(graphics, mouseX, mouseY);
        this.content(graphics, mouseX, mouseY);
        if (this.loginOpen) {
            this.loginSurfaces(graphics, mouseX, mouseY);
            this.loginContent(graphics, mouseX, mouseY);
        }
    }

    private void snapshot() {
        this.frameSong = this.service.getCurrentSong();
        this.framePosition = this.service.getSongPositionMs();
        this.frameDuration = this.frameSong == null ? 0L : this.frameSong.durationMs();
        this.framePaused = this.service.isPaused();
        this.frameVolume = this.service.getVolume01();
    }

    private void surfaces(class_332 graphics, int mouseX, int mouseY) {
        StrinovaBlur.drawRoundedRect(graphics, 8, this.panelX, this.panelY, this.panelW, this.panelH, 8.0f, -770436068);
        this.sidebarSurfaces(graphics, mouseX, mouseY);
        this.topBarSurfaces(graphics, mouseX, mouseY);
        this.listSurfaces(graphics, mouseX, mouseY);
        this.playerSurfaces(graphics, mouseX, mouseY);
    }

    private void sidebarSurfaces(class_332 graphics, int mouseX, int mouseY) {
        for (int i = 0; i < Tab.ALL.length; ++i) {
            this.tabSurface(graphics, mouseX, mouseY, this.tabY(i), this.tab == Tab.ALL[i]);
        }
        int y = this.accountY();
        if (this.hovered(mouseX, mouseY, this.panelX, y, 140, 32)) {
            RoundedRect.fill(graphics, this.panelX + 8, y, 124.0f, 32.0f, 4.0f, 0x14FFFFFF);
        }
    }

    private void tabSurface(class_332 graphics, int mouseX, int mouseY, int y, boolean active) {
        boolean hover = this.hovered(mouseX, mouseY, this.panelX, y, 140, 26);
        if (active || hover) {
            RoundedRect.fill(graphics, this.panelX + 8, y, 124.0f, 26.0f, 4.0f, active ? 645688560 : 0x14FFFFFF);
        }
        if (active) {
            RoundedRect.fill(graphics, this.panelX + 8, (float)y + 7.0f, 3.0f, 12.0f, 1.5f, -8622864);
        }
    }

    private void topBarSurfaces(class_332 graphics, int mouseX, int mouseY) {
        RoundedRect.fill(graphics, this.fieldX(), this.fieldY(), this.fieldW(), 26.0f, 4.0f, this.searchFocused ? 645688560 : 0x26000000);
        this.toggleSurface(graphics, mouseX, mouseY, this.lyricsToggleX(), this.config.desktopLyrics);
        this.toggleSurface(graphics, mouseX, mouseY, this.miniToggleX(), this.config.miniPlayer);
    }

    private void toggleSurface(class_332 graphics, int mouseX, int mouseY, int x, boolean on) {
        int y = this.toggleY();
        if (on || this.hovered(mouseX, mouseY, x, y, 26, 26)) {
            RoundedRect.fill(graphics, x, y, 26.0f, 26.0f, 4.0f, on ? 645688560 : 0x14FFFFFF);
        }
    }

    private void listSurfaces(class_332 graphics, int mouseX, int mouseY) {
        int top = this.listTop();
        int bottom = this.playerTop();
        for (int i = this.firstRow(); i < this.lastRow(); ++i) {
            int y = this.rowY(i);
            NeteaseSong song = this.results.get(i);
            boolean playing = this.rowPlaying(song);
            if (playing || this.rowHovered(mouseX, mouseY, y)) {
                float fillTop = Math.max(y, top);
                float fillBottom = Math.min(y + 46, bottom);
                if (fillBottom - fillTop > 2.0f) {
                    RoundedRect.fill(graphics, this.contentX() + 6, fillTop, this.panelW - 140 - 12, fillBottom - fillTop, 4.0f, playing ? 645688560 : 0x14FFFFFF);
                }
            }
            this.coverSurface(graphics, this.service.getAlbumTexFor(song), this.contentX() + 14, y + 5, 36, top, bottom);
        }
    }

    private void playerSurfaces(class_332 graphics, int mouseX, int mouseY) {
        boolean hover;
        float centreY = this.transportCentreY();
        float centreX = this.transportCentreX();
        int top = this.playerTop();
        float trackX = this.seekX();
        float trackW = this.seekW();
        RoundedRect.fill(graphics, trackX, top, trackW, 3.0f, 1.5f, 0x1AFFFFFF);
        if (this.frameDuration > 0L) {
            float progress = Math.min(1.0f, (float)this.framePosition / (float)this.frameDuration);
            RoundedRect.fill(graphics, trackX, top, trackW * progress, 3.0f, 1.5f, -8622864);
        }
        RoundedRect.fill(graphics, centreX - 15.0f, centreY - 15.0f, 30.0f, 30.0f, 15.0f, (hover = this.hovered(mouseX, mouseY, (int)((centreX = this.transportCentreX()) - 15.0f), (int)((centreY = this.transportCentreY()) - 15.0f), 30, 30)) ? -7635723 : -8622864);
        int x = this.volumeX();
        RoundedRect.fill(graphics, x, centreY - 1.5f, 60.0f, 3.0f, 1.5f, 0x33FFFFFF);
        if (this.frameVolume > 0.0f) {
            RoundedRect.fill(graphics, x, centreY - 1.5f, 60.0f * this.frameVolume, 3.0f, 1.5f, -855307);
        }
        RoundedRect.fill(graphics, (float)x + 60.0f * this.frameVolume - 3.0f, centreY - 3.0f, 6.0f, 6.0f, 3.0f, -855307);
        if (this.frameSong != null) {
            this.coverSurface(graphics, this.service.getCurrentAlbumTex(), this.panelX + 14, this.playerCoverY(), 44);
        }
    }

    private void content(class_332 graphics, int mouseX, int mouseY) {
        RenderUtil.rect(graphics, (float)this.contentX(), (float)(this.listTop() - 1), (float)this.panelRight() - 8.0f, (float)this.listTop(), 0x14FFFFFF);
        RenderUtil.rect(graphics, (float)(this.contentX() - 1), (float)this.panelY + 8.0f, (float)this.contentX(), (float)this.playerTop(), 0x14FFFFFF);
        this.sidebarContent(graphics);
        this.topBarContent(graphics, mouseX, mouseY);
        this.listContent(graphics, mouseX, mouseY);
        this.playerContent(graphics, mouseX, mouseY);
    }

    private void sidebarContent(class_332 graphics) {
        Fonts.draw(graphics, "JiJihack Music", this.panelX + 14, this.panelY + 16, -855307, false);
        Fonts.draw(graphics, "\u7f51\u6613\u4e91", this.panelX + 14, this.panelY + 30, -10855834, false);
        for (int i = 0; i < Tab.ALL.length; ++i) {
            Tab entry = Tab.ALL[i];
            this.tabLabel(graphics, this.tabY(i), entry.icon, entry.label, this.tab == entry);
        }
        boolean loggedIn = this.login.isLoggedIn();
        int y = this.accountY();
        Fonts.icon(graphics, loggedIn ? MusicIcons.PERSON : MusicIcons.LOGIN, this.panelX + 14 + 8, y + 16, 11.0f, loggedIn ? -8622864 : -6645083);
        Fonts.draw(graphics, loggedIn ? "\u5df2\u767b\u5f55" : "\u626b\u7801\u767b\u5f55", this.panelX + 14 + 22, y + 11, loggedIn ? -855307 : -6645083, false);
    }

    private void tabLabel(class_332 graphics, int y, String icon, String label, boolean active) {
        Fonts.icon(graphics, icon, this.panelX + 14 + 8, (float)y + 13.0f, 11.0f, active ? -855307 : -6645083);
        Fonts.draw(graphics, label, this.panelX + 14 + 22, (float)y + 13.0f - 4.0f, active ? -855307 : -6645083, false);
    }

    private void topBarContent(class_332 graphics, int mouseX, int mouseY) {
        
        int x = this.fieldX();
        int y = this.fieldY();
        int fieldW = this.fieldW();
        Fonts.icon(graphics, MusicIcons.SEARCH, x + 14, (float)y + 13.0f, 10.0f, this.searchFocused ? -855307 : -10855834);
        int textX = x + 26;
        int textW = fieldW - 38;
        if (this.query.isEmpty() && !this.searchFocused) {
            Fonts.draw(graphics, Fonts.ellipsize("\u641c\u7d22\u6b4c\u66f2\u3001\u6b4c\u624b", textW), textX, y + 8, -10855834, false);
        } else {
            String shown = Fonts.ellipsize(this.query, textW);
            Fonts.draw(graphics, shown, textX, y + 8, -855307, false);
            if (this.searchFocused && (System.currentTimeMillis() - this.caretBlinkStart) % 1000L < 500L) {
                int caretX = textX + Fonts.width(shown) + 1;
                RenderUtil.rect(graphics, (float)caretX, (float)(y + 7), (float)(caretX + 1), (float)(y + 26 - 7), -8622864);
            }
        }
        String note = this.loading ? (this.tab == Tab.EXPLORE ? "\u641c\u7d22\u4e2d\u2026" : "\u52a0\u8f7d\u4e2d\u2026") : this.status;
        if (!note.isEmpty()) {
            int noteX = x + fieldW + 10;
            int noteW = this.lyricsToggleX() - 8 - noteX;
            if (noteW > 20) {
                Fonts.draw(graphics, Fonts.ellipsize(note, noteW), noteX, y + 8, this.loading ? -6645083 : -10855834, false);
            }
        }
        this.toggleIcon(graphics, mouseX, mouseY, this.lyricsToggleX(), MusicIcons.LYRICS, this.config.desktopLyrics);
        this.toggleIcon(graphics, mouseX, mouseY, this.miniToggleX(), MusicIcons.MUSIC_NOTE, this.config.miniPlayer);
    }

    private void toggleIcon(class_332 graphics, int mouseX, int mouseY, int x, String icon, boolean on) {
        int y = this.toggleY();
        boolean hover = this.hovered(mouseX, mouseY, x, y, 26, 26);
        Fonts.icon(graphics, icon, (float)x + 13.0f, (float)y + 13.0f, 11.0f, on ? -8622864 : (hover ? -855307 : -6645083));
    }

    private void listContent(class_332 graphics, int mouseX, int mouseY) {
        int top = this.listTop();
        int bottom = this.playerTop();
        int x = this.contentX();
        if (this.results.isEmpty()) {
            String hint = this.loading ? "" : (this.tab.needsLogin && !this.login.isLoggedIn() ? "\u9700\u8981\u767b\u5f55\uff0c\u70b9\u51fb\u5de6\u4e0b\u89d2\u626b\u7801" : this.tab.empty);
            Fonts.drawCentred(graphics, hint, (float)x + (float)(this.panelW - 140) / 2.0f, (float)(top + bottom) / 2.0f - 4.0f, -10855834, false);
            return;
        }
        graphics.method_44379(x, top, this.panelRight(), bottom);
        for (int i = this.firstRow(); i < this.lastRow(); ++i) {
            this.rowContent(graphics, mouseX, mouseY, this.results.get(i), i, this.rowY(i));
        }
        graphics.method_44380();
    }

    private void rowContent(class_332 graphics, int mouseX, int mouseY, NeteaseSong song, int index, int y) {
        int x = this.contentX();
        boolean hover = this.rowHovered(mouseX, mouseY, y);
        boolean playing = this.rowPlaying(song);
        Fonts.draw(graphics, "IRC+", this.hearts() ? (float)(this.heartX() - 52) : (float)(this.panelRight() - 14 - 32), (float)y + 23.0f - 4.0f, hover ? -8622864 : -6645083, false);
        int coverX = x + 14;
        int coverY = y + 5;
        this.coverContent(graphics, this.service.getAlbumTexFor(song), coverX, coverY, 36);
        int textX = coverX + 36 + 10;
        int textRight = this.hearts() ? this.heartX() - 10 - 6 : this.panelRight() - 14 - 40;
        int textW = Math.max(0, textRight - textX - 48);
        Fonts.draw(graphics, Fonts.ellipsize(song.name(), textW), textX, y + 11, playing ? -8622864 : -855307, false);
        Fonts.draw(graphics, Fonts.ellipsize(song.artists(), textW), textX, y + 25, -6645083, false);
        if (hover && this.hearts()) {
            boolean liked = this.service.isLiked(song.id());
            Fonts.icon(graphics, MusicIcons.FAVOURITE, this.heartX(), (float)y + 23.0f, 11.0f, liked ? -1294015 : (this.heartHovered(mouseX, mouseY, y) ? -855307 : -10855834));
        }
        float markX = this.markX();
        if (playing) {
            Fonts.icon(graphics, this.framePaused ? MusicIcons.PAUSE : MusicIcons.MUSIC_NOTE, markX, (float)y + 23.0f, 10.0f, -8622864);
        } else if (hover) {
            Fonts.icon(graphics, MusicIcons.PLAY, markX, (float)y + 23.0f, 11.0f, -855307);
        } else {
            String number = String.valueOf(index + 1);
            Fonts.draw(graphics, number, markX - (float)Fonts.width(number) / 2.0f, (float)y + 23.0f - 4.0f, -10855834, false);
        }
    }

    private void playerContent(class_332 graphics, int mouseX, int mouseY) {
        float centreX = this.transportCentreX();
        float centreY = this.transportCentreY();
        boolean loopOne = this.service.getPlayMode() == MusicPlayerService.PlayMode.LOOP_ONE;
        this.transport(graphics, mouseX, mouseY, loopOne ? MusicIcons.REPEAT_ONE : MusicIcons.REPEAT, centreX - 76.0f, centreY, 10.0f, loopOne);
        this.transport(graphics, mouseX, mouseY, MusicIcons.PREVIOUS, centreX - 40.0f, centreY, 12.0f, false);
        Fonts.icon(graphics, this.framePaused || this.frameSong == null ? MusicIcons.PLAY : MusicIcons.PAUSE, centreX, centreY, 13.0f, -15724518);
        this.transport(graphics, mouseX, mouseY, MusicIcons.NEXT, centreX + 40.0f, centreY, 12.0f, false);
        if (this.frameSong != null) {
            int coverY = this.playerCoverY();
            this.coverContent(graphics, this.service.getCurrentAlbumTex(), this.panelX + 14, coverY, 44);
            int textX = this.panelX + 14 + 44 + 10;
            int textW = Math.max(0, (int)(centreX - 90.0f) - textX);
            Fonts.draw(graphics, Fonts.ellipsize(this.frameSong.name(), textW), textX, coverY + 10, -855307, false);
            Fonts.draw(graphics, Fonts.ellipsize(this.frameSong.artists(), textW), textX, coverY + 24, -6645083, false);
        } else {
            Fonts.draw(graphics, "\u672a\u5728\u64ad\u653e", this.panelX + 14, centreY - 4.0f, -10855834, false);
        }
        if (this.panelW >= 460) {
            String time = MusicPlayerScreen.formatTime(this.framePosition) + " / " + MusicPlayerScreen.formatTime(this.frameDuration);
            Fonts.draw(graphics, time, this.volumeX() - 24 - Fonts.width(time), centreY - 4.0f, -10855834, false);
        }
        Fonts.icon(graphics, this.frameVolume <= 0.001f ? MusicIcons.VOLUME_OFF : MusicIcons.VOLUME_UP, this.volumeX() - 13, centreY, 10.0f, -6645083);
    }

    private void transport(class_332 graphics, int mouseX, int mouseY, String icon, float cx, float cy, float size, boolean active) {
        boolean hover = this.hovered(mouseX, mouseY, (int)(cx - 13.0f), (int)(cy - 13.0f), 26, 26);
        Fonts.icon(graphics, icon, cx, cy, size, active ? -8622864 : (hover ? -855307 : -6645083));
    }

    private void loginSurfaces(class_332 graphics, int mouseX, int mouseY) {
        int x = this.loginCardX();
        int y = this.loginCardY();
        RenderUtil.rect(graphics, (float)this.panelX, (float)this.panelY, (float)this.panelRight(), (float)(this.panelY + this.panelH), -1728053248);
        StrinovaBlur.drawRoundedRect(graphics, 8, x, y, 236.0f, 264.0f, 8.0f, -937813470);
        RoundedRect.fill(graphics, this.qrX() - 6, this.qrY() - 6, 156.0f, 156.0f, 4.0f, -1);
        RoundedRect.fill(graphics, (float)x + 70.0f, y + 264 - 38, 96.0f, 26.0f, 4.0f, this.refreshHovered(mouseX, mouseY) ? 0x14FFFFFF : 0x26000000);
    }

    private void loginContent(class_332 graphics, int mouseX, int mouseY) {
        int x = this.loginCardX();
        int y = this.loginCardY();
        Fonts.draw(graphics, "\u7f51\u6613\u4e91\u626b\u7801\u767b\u5f55", x + 14, y + 14, -855307, false);
        boolean closeHover = this.hovered(mouseX, mouseY, x + 236 - 36, y + 10, 26, 26);
        Fonts.icon(graphics, MusicIcons.CLOSE, x + 236 - 23, y + 23, 11.0f, closeHover ? -855307 : -6645083);
        if (this.qrTexture != null) {
            graphics.method_25302(class_10799.field_56883, this.qrTexture, this.qrX(), this.qrY(), 0.0f, 0.0f, 144, 144, 144, 144, 144, 144);
        } else {
            Fonts.drawCentred(graphics, "\u4e8c\u7ef4\u7801\u751f\u6210\u4e2d\u2026", (float)x + 118.0f, (float)this.qrY() + 72.0f - 4.0f, -12961212, false);
        }
        Fonts.drawCentred(graphics, this.loginMessage.isEmpty() ? "\u8bf7\u7528\u7f51\u6613\u4e91\u97f3\u4e50 App \u626b\u7801" : this.loginMessage, (float)x + 118.0f, this.qrY() + 144 + 16, -6645083, false);
        int colour = this.refreshHovered(mouseX, mouseY) ? -855307 : -6645083;
        String label = "\u5237\u65b0\u4e8c\u7ef4\u7801";
        float contentW = 16 + Fonts.width(label);
        float startX = (float)x + 118.0f - contentW / 2.0f;
        Fonts.icon(graphics, MusicIcons.REFRESH, startX + 5.0f, y + 264 - 25, 10.0f, colour);
        Fonts.draw(graphics, label, startX + 16.0f, y + 264 - 29, colour, false);
    }

    private void coverSurface(class_332 graphics, class_2960 texture, int x, int y, int size) {
        this.coverSurface(graphics, texture, x, y, size, y, y + size);
    }

    private void coverSurface(class_332 graphics, class_2960 texture, int x, int y, int size, float clipTop, float clipBottom) {
        if (texture != null) {
            RoundedRect.texture(graphics, texture, x, y, size, 4.0f, clipTop, clipBottom);
            return;
        }
        float top = Math.max((float)y, clipTop);
        float bottom = Math.min((float)(y + size), clipBottom);
        if (bottom - top <= 1.0f) {
            return;
        }
        RoundedRect.fill(graphics, x, top, size, bottom - top, 4.0f, -14803418);
    }

    private void coverContent(class_332 graphics, class_2960 texture, int x, int y, int size) {
        if (texture != null) {
            return;
        }
        Fonts.icon(graphics, MusicIcons.MUSIC_NOTE, (float)x + (float)size / 2.0f, (float)y + (float)size / 2.0f, (float)size * 0.34f, -10855834);
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        int index;
        this.layout();
        double mouseX = event.comp_4798();
        double mouseY = event.comp_4799();
        if (this.loginOpen) {
            return this.loginClick(mouseX, mouseY);
        }
        if (!this.hovered(mouseX, mouseY, this.panelX, this.panelY, this.panelW, this.panelH)) {
            this.method_25419();
            return true;
        }
        if (mouseY >= (double)this.playerTop()) {
            return this.playerClick(mouseX, mouseY);
        }
        if (mouseX < (double)this.contentX()) {
            for (int i = 0; i < Tab.ALL.length; ++i) {
                if (!this.hovered(mouseX, mouseY, this.panelX, this.tabY(i), 140, 26)) continue;
                this.selectTab(Tab.ALL[i]);
                return true;
            }
            if (this.hovered(mouseX, mouseY, this.panelX, this.accountY(), 140, 32)) {
                if (this.login.isLoggedIn()) {
                    this.logout();
                } else {
                    this.openLogin();
                }
                return true;
            }
            return true;
        }
        if (this.hovered(mouseX, mouseY, this.fieldX(), this.fieldY(), this.fieldW(), 26)) {
            this.searchFocused = true;
            this.caretBlinkStart = System.currentTimeMillis();
            return true;
        }
        this.searchFocused = false;
        if (this.hovered(mouseX, mouseY, this.lyricsToggleX(), this.toggleY(), 26, 26)) {
            this.config.desktopLyrics = !this.config.desktopLyrics;
            this.config.save();
            return true;
        }
        if (this.hovered(mouseX, mouseY, this.miniToggleX(), this.toggleY(), 26, 26)) {
            this.config.miniPlayer = !this.config.miniPlayer;
            this.config.save();
            return true;
        }
        if (mouseY >= (double)this.listTop() && mouseY < (double)this.playerTop() && (index = (int)((mouseY - (double)this.listTop() + (double)this.scroll) / 46.0)) >= 0 && index < this.results.size()) {
            if (this.heartHovered(mouseX, mouseY, this.rowY(index))) {
                this.toggleFavourite(index);
                return true;
            }
            int ircX = this.hearts() ? this.heartX() - 52 : this.panelRight() - 14 - 32;
            this.service.setQueue(new ArrayList<NeteaseSong>(this.results), index);
            this.stationLive = this.tab == Tab.FM;
            return true;
        }
        return true;
    }

    private boolean playerClick(double mouseX, double mouseY) {
        float centreY = this.transportCentreY();
        int top = this.playerTop();
        if (this.hovered(mouseX, mouseY, this.seekX() - 4, top - 4, this.seekW() + 8, 12)) {
            this.draggingSeek = true;
            this.seekTo(mouseX);
            return true;
        }
        float centreX = this.transportCentreX();
        if (this.hovered(mouseX, mouseY, (int)(centreX - 15.0f), (int)((centreY = this.transportCentreY()) - 15.0f), 30, 30)) {
            if (this.service.isPaused()) {
                this.service.resume();
            } else {
                this.service.pause();
            }
            return true;
        }
        if (this.hovered(mouseX, mouseY, (int)(centreX - 53.0f), (int)(centreY - 13.0f), 26, 26)) {
            this.service.prev();
            return true;
        }
        if (this.hovered(mouseX, mouseY, (int)(centreX + 27.0f), (int)(centreY - 13.0f), 26, 26)) {
            this.service.next();
            return true;
        }
        if (this.hovered(mouseX, mouseY, (int)(centreX - 89.0f), (int)(centreY - 13.0f), 26, 26)) {
            this.service.setPlayMode(this.service.getPlayMode() == MusicPlayerService.PlayMode.LOOP_ONE ? MusicPlayerService.PlayMode.QUEUE : MusicPlayerService.PlayMode.LOOP_ONE);
            return true;
        }
        if (this.hovered(mouseX, mouseY, this.volumeX() - 4, (int)centreY - 8, 68, 16)) {
            this.draggingVolume = true;
            this.setVolume(mouseX);
            return true;
        }
        return true;
    }

    private boolean loginClick(double mouseX, double mouseY) {
        int y;
        int x = this.loginCardX();
        if (this.hovered(mouseX, mouseY, x + 236 - 36, (y = this.loginCardY()) + 10, 26, 26) || !this.hovered(mouseX, mouseY, x, y, 236, 264)) {
            this.closeLogin();
            return true;
        }
        if (this.refreshHovered(mouseX, mouseY)) {
            this.openLogin();
            return true;
        }
        return true;
    }

    public boolean method_25403(class_11909 event, double dragX, double dragY) {
        this.layout();
        if (this.draggingSeek) {
            this.seekTo(event.comp_4798());
            return true;
        }
        if (this.draggingVolume) {
            this.setVolume(event.comp_4798());
            return true;
        }
        return super.method_25403(event, dragX, dragY);
    }

    public boolean method_25406(class_11909 event) {
        this.draggingSeek = false;
        this.draggingVolume = false;
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.layout();
        int visible = this.playerTop() - this.listTop();
        float max = Math.max(0, this.results.size() * 46 - visible);
        this.scroll = Math.max(0.0f, Math.min(max, this.scroll - (float)scrollY * 46.0f));
        return true;
    }

    public boolean method_25400(class_11905 event) {
        if (!this.searchFocused || !event.method_74227()) {
            return false;
        }
        this.query = this.query + event.method_74226();
        this.caretBlinkStart = System.currentTimeMillis();
        return true;
    }

    public boolean method_25404(class_11908 event) {
        int key = event.comp_4795();
        if (this.loginOpen && key == 256) {
            this.closeLogin();
            return true;
        }
        if (this.searchFocused) {
            if (key == 259 && !this.query.isEmpty()) {
                this.query = this.query.substring(0, this.query.offsetByCodePoints(this.query.length(), -1));
                this.caretBlinkStart = System.currentTimeMillis();
                return true;
            }
            if (key == 257 || key == 335) {
                this.search();
                return true;
            }
            if (key == 256) {
                this.searchFocused = false;
                return true;
            }
        }
        return super.method_25404(event);
    }

    public void method_25419() {
        this.config.lastQuery = this.query;
        this.config.save();
        this.closeLogin();
        super.method_25419();
    }

    private void seekTo(double mouseX) {
        NeteaseSong song = this.service.getCurrentSong();
        if (song == null || song.durationMs() <= 0L) {
            return;
        }
        float ratio = (float)Math.max(0.0, Math.min(1.0, (mouseX - (double)this.seekX()) / (double)this.seekW()));
        this.service.seekTo((long)((float)song.durationMs() * ratio));
    }

    private void setVolume(double mouseX) {
        float volume = (float)Math.max(0.0, Math.min(1.0, (mouseX - (double)this.volumeX()) / 60.0));
        this.service.setVolume01(volume);
        this.config.volume01 = volume;
    }

    private void toggleFavourite(int index) {
        boolean dropped;
        NeteaseSong song = this.results.get(index);
        boolean liked = !this.service.isLiked(song.id());
        boolean bl = dropped = !liked && this.tab == Tab.LIKED;
        if (dropped) {
            this.results.remove(index);
        }
        this.service.setLiked(song.id(), liked, ok -> this.field_22787.execute(() -> {
            if (ok.booleanValue()) {
                return;
            }
            this.status = "\u6536\u85cf\u5931\u8d25";
            if (dropped && this.tab == Tab.LIKED && index <= this.results.size()) {
                this.results.add(index, song);
            }
        }));
    }

    private void search() {
        if (this.query.isBlank() || this.loading) {
            return;
        }
        this.tab = Tab.EXPLORE;
        this.loading = true;
        this.status = "";
        this.config.pushSearch(this.query);
        String keywords = this.query;
        CompletableFuture.runAsync(() -> {
            try {
                List<NeteaseSong> found = this.service.api().search(keywords, 50, 0);
                this.field_22787.execute(() -> {
                    this.loading = false;
                    if (this.tab != Tab.EXPLORE) {
                        return;
                    }
                    this.results.clear();
                    this.results.addAll(found);
                    this.scroll = 0.0f;
                    this.status = found.isEmpty() ? "\u6ca1\u6709\u7ed3\u679c" : found.size() + " \u9996";
                });
            }
            catch (Throwable t) {
                this.field_22787.execute(() -> {
                    this.loading = false;
                    this.status = "\u641c\u7d22\u5931\u8d25";
                });
            }
        });
    }

    private void selectTab(Tab next) {
        boolean changed = this.tab != next;
        this.tab = next;
        if (changed) {
            this.scroll = 0.0f;
            if (next != Tab.EXPLORE) {
                this.results.clear();
            }
        }
        if (!changed && !this.results.isEmpty()) {
            return;
        }
        switch (next.ordinal()) {
            case 0: {
                break;
            }
            case 1: {
                this.loadTab(Tab.DAILY, () -> this.service.api().dailyRecommendSongs());
                break;
            }
            case 2: {
                this.showStation();
                break;
            }
            case 3: {
                this.loadTab(Tab.PODCAST, () -> this.service.api().subscribedDjPrograms(60));
                break;
            }
            case 4: {
                this.loadTab(Tab.LIKED, () -> this.service.api().getUserLikedSongs(0L, 200));
            }
        }
    }

    private void loadTab(Tab target, Fetch fetch) {
        if (this.loading) {
            return;
        }
        if (target.needsLogin && !this.login.isLoggedIn()) {
            this.status = "\u9700\u8981\u767b\u5f55";
            return;
        }
        this.loading = true;
        this.status = "";
        CompletableFuture.runAsync(() -> {
            try {
                List<NeteaseSong> found = fetch.get();
                this.field_22787.execute(() -> {
                    this.loading = false;
                    if (this.tab != target) {
                        return;
                    }
                    this.results.clear();
                    this.results.addAll(found);
                    this.scroll = 0.0f;
                    this.status = found.isEmpty() ? "" : found.size() + " \u9996";
                });
            }
            catch (Throwable t) {
                this.field_22787.execute(() -> {
                    this.loading = false;
                    if (this.tab == target) {
                        this.status = "\u52a0\u8f7d\u5931\u8d25";
                    }
                });
            }
        });
    }

    private void showStation() {
        if (this.station.isEmpty()) {
            this.startStation();
            return;
        }
        this.results.addAll(this.station);
        this.status = this.station.size() + " \u9996";
    }

    private void startStation() {
        if (this.loading) {
            return;
        }
        if (!this.login.isLoggedIn()) {
            this.status = "\u9700\u8981\u767b\u5f55";
            return;
        }
        this.loading = true;
        this.status = "";
        CompletableFuture.runAsync(() -> {
            try {
                List<NeteaseSong> batch = this.service.api().personalFm();
                this.field_22787.execute(() -> {
                    this.loading = false;
                    if (this.tab != Tab.FM) {
                        return;
                    }
                    this.station.clear();
                    this.station.addAll(batch);
                    this.results.clear();
                    this.results.addAll(batch);
                    this.scroll = 0.0f;
                    this.fmRetryAt = 0L;
                    if (batch.isEmpty()) {
                        return;
                    }
                    this.service.setQueue(new ArrayList<NeteaseSong>(this.station), 0);
                    this.stationLive = true;
                    this.status = "\u7535\u53f0\u64ad\u653e\u4e2d";
                });
            }
            catch (Throwable t) {
                this.field_22787.execute(() -> {
                    this.loading = false;
                    if (this.tab == Tab.FM) {
                        this.status = "\u7535\u53f0\u52a0\u8f7d\u5931\u8d25";
                    }
                });
            }
        });
    }

    private void topUpStation() {
        if (!this.stationLive || this.fmFetching || this.station.isEmpty()) {
            return;
        }
        if (this.service.queueRemaining() > 1) {
            return;
        }
        if (System.currentTimeMillis() < this.fmRetryAt) {
            return;
        }
        this.fmFetching = true;
        CompletableFuture.runAsync(() -> {
            List<NeteaseSong> batch;
            try {
                batch = this.service.api().personalFm();
            }
            catch (Throwable t) {
                this.field_22787.execute(() -> {
                    this.fmRetryAt = System.currentTimeMillis() + 10000L;
                    this.fmFetching = false;
                });
                return;
            }
            List<NeteaseSong> next = batch;
            this.field_22787.execute(() -> {
                this.fmFetching = false;
                if (next.isEmpty()) {
                    this.fmRetryAt = System.currentTimeMillis() + 10000L;
                    return;
                }
                this.station.addAll(next);
                this.service.appendQueue(next);
                if (this.tab == Tab.FM) {
                    this.results.addAll(next);
                }
            });
        });
    }

    private void openLogin() {
        this.loginOpen = true;
        this.loginMessage = "";
        this.releaseQr();
        this.login.reset();
        ((CompletableFuture)this.login.fetchUnikey().thenAccept(key -> this.field_22787.execute(() -> {
            this.loginUnikey = key;
            this.buildQrTexture((String)key);
            this.login.startPolling((String)key, new NeteaseLoginManager.LoginCallback(){

                @Override
                public void onStateChange(NeteaseLoginManager.LoginState state, String message) {
                    MusicPlayerScreen.this.field_22787.execute(() -> {
                        MusicPlayerScreen.this.loginMessage = message == null ? "" : message;
                    });
                }

                @Override
                public void onSuccess(Map<String, String> cookies) {
                    MusicPlayerScreen.this.field_22787.execute(() -> {
                        MusicPlayerScreen.this.service.api().setAuthCookies(cookies);
                        MusicPlayerScreen.this.loginMessage = "\u767b\u5f55\u6210\u529f";
                        MusicPlayerScreen.this.closeLogin();
                    });
                }
            });
        }))).exceptionally(t -> {
            this.field_22787.execute(() -> {
                this.loginMessage = "\u83b7\u53d6\u4e8c\u7ef4\u7801\u5931\u8d25";
            });
            return null;
        });
    }

    private void buildQrTexture(String unikey) {
        BufferedImage image = this.login.generateQrCode(unikey);
        if (image == null) {
            this.loginMessage = "\u4e8c\u7ef4\u7801\u751f\u6210\u5931\u8d25";
            return;
        }
        int w = image.getWidth();
        int h = image.getHeight();
        class_1011 native0 = new class_1011(w, h, false);
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int rgb = image.getRGB(x, y);
                int r = rgb >> 16 & 0xFF;
                int g = rgb >> 8 & 0xFF;
                int b = rgb & 0xFF;
                native0.method_61941(x, y, 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
        class_2960 id = class_2960.method_60655((String)"lalahack", (String)"music/login_qr");
        class_1043 texture = new class_1043(() -> ((class_2960)id).toString(), native0);
        this.field_22787.method_1531().method_4616(id, (class_1044)texture);
        this.qrTexture = id;
    }

    private void closeLogin() {
        this.loginOpen = false;
        this.login.stopPolling();
        this.releaseQr();
    }

    private void releaseQr() {
        if (this.qrTexture == null) {
            return;
        }
        this.field_22787.method_1531().method_4615(this.qrTexture);
        this.qrTexture = null;
    }

    private void logout() {
        this.login.reset();
        this.service.api().clearAuthCookies();
        this.station.clear();
        this.stationLive = false;
        if (this.tab.needsLogin) {
            this.results.clear();
            this.status = "";
        }
    }

    private boolean hovered(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= (double)x && mouseX < (double)(x + w) && mouseY >= (double)y && mouseY < (double)(y + h);
    }

    private boolean rowHovered(double mouseX, double mouseY, int y) {
        return this.hovered(mouseX, mouseY, this.contentX(), y, this.panelW - 140, 46) && mouseY >= (double)this.listTop() && mouseY < (double)this.playerTop();
    }

    private boolean rowPlaying(NeteaseSong song) {
        return this.frameSong != null && this.frameSong.id() == song.id();
    }

    private boolean hearts() {
        return this.login.isLoggedIn();
    }

    private boolean heartHovered(double mouseX, double mouseY, int y) {
        return this.hearts() && this.hovered(mouseX, mouseY, this.heartX() - 10, y + 13, 20, 20);
    }

    private boolean refreshHovered(double mouseX, double mouseY) {
        return this.hovered(mouseX, mouseY, this.loginCardX() + 70, this.loginCardY() + 264 - 38, 96, 26);
    }

    private static String formatTime(long ms) {
        if (ms <= 0L) {
            return "0:00";
        }
        long total = ms / 1000L;
        return total / 60L + ":" + String.format("%02d", total % 60L);
    }

    private static enum Tab {
        EXPLORE(MusicIcons.EXPLORE, "\u63a2\u7d22", false, "\u8f93\u5165\u5173\u952e\u8bcd\u540e\u56de\u8f66\u641c\u7d22"),
        DAILY(MusicIcons.TODAY, "\u6bcf\u65e5\u63a8\u8350", true, "\u4eca\u5929\u6ca1\u6709\u63a8\u8350"),
        FM(MusicIcons.BROADCAST, "\u79c1\u4eba\u6f2b\u6e38", true, "\u7535\u53f0\u6ca1\u6709\u8fd4\u56de\u6b4c\u66f2"),
        PODCAST(MusicIcons.PODCASTS, "\u64ad\u5ba2", true, "\u6ca1\u6709\u8ba2\u9605\u7684\u64ad\u5ba2"),
        LIKED(MusicIcons.FAVOURITE, "\u6211\u559c\u6b22", true, "\u6536\u85cf\u662f\u7a7a\u7684");

        static final Tab[] ALL;
        final String icon;
        final String label;
        final boolean needsLogin;
        final String empty;

        private Tab(String icon, String label, boolean needsLogin, String empty) {
            this.icon = icon;
            this.label = label;
            this.needsLogin = needsLogin;
            this.empty = empty;
        }

        static {
            ALL = Tab.values();
        }
    }

    private static interface Fetch {
        public List<NeteaseSong> get() throws Exception;
    }
}


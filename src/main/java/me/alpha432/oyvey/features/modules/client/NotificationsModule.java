/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Font
 *  io.github.humbleui.skija.FontMetrics
 *  net.minecraft.class_1041
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_2708
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.client;

import bichi.event.system.Subscribe;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMetrics;
import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.ClientEvent;
import me.alpha432.oyvey.event.impl.entity.DeathEvent;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.TextUtil;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.font.FontRenderer;
import me.alpha432.oyvey.util.font.HudIcons;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.render.skia.SkiaFonts;
import me.alpha432.oyvey.util.render.skia.SkiaRuntime;
import me.alpha432.oyvey.util.render.skia.SkiaTextGlow;
import net.minecraft.class_1041;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2708;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import org.joml.Vector2f;

public class NotificationsModule
extends HudModule {
    public static NotificationsModule INSTANCE;
    private static final String MODULE_FORMAT = "{gray} %s %s%s";
    private static final float RECT_WIDTH = 1.5f;
    private static final int FIXED_RECT_WIDTH = 1;
    public final Setting<Mode> mode = this.mode("Mode", Mode.Both);
    public final Setting<Double> cardRadius = this.num("CardRadius", Double.valueOf(3.0), Double.valueOf(0.0), Double.valueOf(16.0), 0.5);
    public final Setting<Boolean> blur = this.bool("Blur", true);
    public final Setting<Integer> blurRadius = this.num("BlurRadius", 6, 1, 20);
    public final Setting<Integer> blurStrength = this.num("BlurStrength", 100, 0, 100);
    public final Setting<Color> backgroundColor = this.color("BackgroundColor", 16, 16, 20, 69);
    public final Setting<Boolean> moduleToggle = this.bool("ModuleToggle", true);
    public final Setting<Double> toggleDuration = this.num("ToggleDuration", Double.valueOf(1.0), Double.valueOf(0.5), Double.valueOf(5.0), 0.1);
    public final Setting<Color> enableRectColor = this.color("EnableRect", 67, 233, 221, 255);
    public final Setting<Color> disableRectColor = this.color("DisableRect", 255, 60, 80, 255);
    public final Setting<Color> enableTextColor = this.color("EnableText", 148, 222, 216, 255);
    public final Setting<Color> disableTextColor = this.color("DisableText", 255, 136, 136, 255);
    public final Setting<Boolean> popCounter = this.bool("PopCounter", true);
    public final Setting<Double> popDuration = this.num("PopDuration", Double.valueOf(3.0), Double.valueOf(0.5), Double.valueOf(10.0), 0.1);
    public final Setting<Color> popRectColor = this.color("PopRect", 255, 170, 0, 255);
    public final Setting<Color> popTextColor = this.color("PopText", 255, 215, 0, 255);
    public final Setting<Boolean> lagBack = this.bool("LagBack", true);
    public final Setting<Double> lagDuration = this.num("LagDuration", Double.valueOf(2.0), Double.valueOf(0.5), Double.valueOf(10.0), 0.1);
    public final Setting<Color> lagRectColor = this.color("LagRect", 255, 30, 30, 255);
    public final Setting<Color> lagTextColor = this.color("LagText", 255, 100, 100, 255);
    private final List<Notification> notifications = new CopyOnWriteArrayList<Notification>();
    private long lastRenderTime = System.currentTimeMillis();

    public NotificationsModule() {
        super("Notifications", "Displays advanced visual notifications.", 130.0f, 25.0f);
        this.pos.setValueNoEvent(new Vector2f(1.0f, 0.7818519f));
        INSTANCE = this;
        this.blurRadius.setVisibility(v -> this.blur.getValue());
        this.blurStrength.setVisibility(v -> this.blur.getValue());
        this.cardRadius.setVisibility(v -> this.mode.getValue() == Mode.Modern);
        this.toggleDuration.setParent(this.moduleToggle);
        this.enableRectColor.setParent(this.moduleToggle);
        this.disableRectColor.setParent(this.moduleToggle);
        this.enableTextColor.setParent(this.moduleToggle);
        this.disableTextColor.setParent(this.moduleToggle);
        this.toggleDuration.setVisibility(v -> this.moduleToggle.getValue());
        this.enableRectColor.setVisibility(v -> this.moduleToggle.getValue());
        this.disableRectColor.setVisibility(v -> this.moduleToggle.getValue());
        this.enableTextColor.setVisibility(v -> this.moduleToggle.getValue());
        this.disableTextColor.setVisibility(v -> this.moduleToggle.getValue());
        this.popDuration.setParent(this.popCounter);
        this.popRectColor.setParent(this.popCounter);
        this.popTextColor.setParent(this.popCounter);
        this.popDuration.setVisibility(v -> this.popCounter.getValue());
        this.popRectColor.setVisibility(v -> this.popCounter.getValue());
        this.popTextColor.setVisibility(v -> this.popCounter.getValue());
        this.lagDuration.setParent(this.lagBack);
        this.lagRectColor.setParent(this.lagBack);
        this.lagTextColor.setParent(this.lagBack);
        this.lagDuration.setVisibility(v -> this.lagBack.getValue());
        this.lagRectColor.setVisibility(v -> this.lagBack.getValue());
        this.lagTextColor.setVisibility(v -> this.lagBack.getValue());
    }

    @Override
    public Module.Category getCategory() {
        return Module.Category.CLIENT;
    }

    @Override
    protected boolean isRightAligned() {
        return true;
    }

    @Subscribe
    public void onClient(ClientEvent event) {
        if (!this.moduleToggle.getValue().booleanValue() || event.getType() != ClientEvent.Type.TOGGLE_MODULE || event.getFeature() instanceof ClickGuiModule || event.getFeature() == this) {
            return;
        }
        boolean state = event.getFeature().isEnabled();
        String name = event.getFeature().getName();
        mc.execute(() -> {
            if (this.mode.getValue() != Mode.Hud) {
                ChatUtil.sendMessage((class_2561)TextUtil.text(MODULE_FORMAT, name, state ? "{green}" : "{red}", state ? "on" : "off"), SimpleSignature.from(name));
            }
            if (this.mode.getValue() == Mode.Hud || this.mode.getValue() == Mode.Both || this.mode.getValue() == Mode.Modern) {
                long duration = Math.round(this.toggleDuration.getValue() * 1000.0);
                int rectColor = state ? this.enableRectColor.getValue().getRGB() : this.disableRectColor.getValue().getRGB();
                int textColor = state ? this.enableTextColor.getValue().getRGB() : this.disableTextColor.getValue().getRGB();
                String msg = state ? "Module is now enabled" : "Module is now disabled";
                String icon = state ? HudIcons.CHECK : HudIcons.CLOSE;
                this.pushOrUpdate("mod_" + name, icon, name, msg, -1, rectColor, textColor, duration, false);
            }
        });
    }

    @Subscribe
    public void onTotem(TotemEvent event) {
        if (!this.popCounter.getValue().booleanValue() || NotificationsModule.nullCheck()) {
            return;
        }
        class_1657 player = event.getPlayer();
        if (player == null) {
            return;
        }
        if (this.mode.getValue() != Mode.Chat) {
            int pops = OyVey.popManager == null ? 1 : OyVey.popManager.getPop(player);
            String name = player.method_5477().getString();
            String uuid = player.method_5667().toString();
            String title = "PopCounter";
            String msg = name + " has popped " + pops + (pops == 1 ? " totem!" : " totems!");
            long duration = Math.round(this.popDuration.getValue() * 1000.0);
            mc.execute(() -> this.pushOrUpdate("pop_" + uuid, HudIcons.STAR, title, msg, pops, this.popRectColor.getValue().getRGB(), this.popTextColor.getValue().getRGB(), duration, true));
        }
    }

    @Subscribe
    public void onPlayerDeath(DeathEvent event) {
        if (!this.popCounter.getValue().booleanValue() || NotificationsModule.nullCheck()) {
            return;
        }
        class_1309 class_13092 = event.getEntity();
        if (class_13092 instanceof class_1657) {
            class_1657 player = (class_1657)class_13092;
            if (this.mode.getValue() != Mode.Chat) {
                int pops = OyVey.popManager == null ? 0 : OyVey.popManager.getPop(player);
                String name = player.method_5477().getString();
                String uuid = player.method_5667().toString();
                String title = "DeathCounter";
                String msg = pops == 0 ? name + " died." : name + " died after popping " + pops + (pops == 1 ? " totem." : " totems.");
                long duration = Math.round(this.popDuration.getValue() * 1000.0);
                mc.execute(() -> this.pushOrUpdate("pop_" + uuid, HudIcons.PERSON, title, msg, pops, this.disableRectColor.getValue().getRGB(), this.disableTextColor.getValue().getRGB(), duration, true));
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        if (!this.lagBack.getValue().booleanValue() || NotificationsModule.nullCheck()) {
            return;
        }
        if (event.getPacket() instanceof class_2708 && this.mode.getValue() != Mode.Chat) {
            String title = "LagBack";
            String message = "Server forcefully corrected your position.";
            long duration = Math.round(this.lagDuration.getValue() * 1000.0);
            mc.execute(() -> this.pushOrUpdate("lagback", HudIcons.WIFI_OFF, title, message, -1, this.lagRectColor.getValue().getRGB(), this.lagTextColor.getValue().getRGB(), duration, true));
        }
    }

    private void pushOrUpdate(String id, String icon, String title, String fullMessage, int popCount, int rectColor, int textColor, long durationMs, boolean isFixedWidth) {
        long now = System.currentTimeMillis();
        for (Notification n : this.notifications) {
            if (!n.id.equals(id)) continue;
            if (popCount != -1 && n.currentPopCount != popCount) {
                n.prevPopCount = n.currentPopCount;
                n.currentPopCount = popCount;
                n.flipProgress = 0.0f;
                n.message = fullMessage;
            } else {
                n.message = fullMessage;
            }
            n.icon = icon;
            n.rectColor = rectColor;
            n.textColor = textColor;
            n.endTime = now + durationMs;
            n.fixedWidth = isFixedWidth;
            return;
        }
        Notification fresh = new Notification(id, icon, title, fullMessage, rectColor, textColor, now, durationMs);
        fresh.fixedWidth = isFixedWidth;
        if (popCount != -1) {
            fresh.currentPopCount = popCount;
            fresh.prevPopCount = popCount;
        }
        this.notifications.add(0, fresh);
        if (this.notifications.size() > 8) {
            this.notifications.remove(this.notifications.size() - 1);
        }
    }

    @Override
    protected void render(Render2DEvent event) {
        if (NotificationsModule.nullCheck()) {
            return;
        }
        class_332 graphics = event.getContext();
        if (graphics == null) {
            return;
        }
        float cardHeight = 27.0f;
        long nowMs = System.currentTimeMillis();
        float delta = Math.min(0.1f, Math.max(0.001f, (float)(nowMs - this.lastRenderTime) / 1000.0f));
        this.lastRenderTime = nowMs;
        if (this.notifications.isEmpty() && NotificationsModule.mc.field_1755 instanceof HudEditorScreen) {
            this.setWidth(130.0f);
            this.setHeight(cardHeight);
            super.render(event);
            float previewX = this.getX() + this.getWidth() - 130.0f;
            float previewY = this.getY();
            int bg = this.backgroundColor.getValue().getRGB();
            if (this.mode.getValue() == Mode.Modern) {
                this.renderModernCard(event, graphics, previewX, previewY, 130.0f, cardHeight, HudIcons.TUNE, "Notification", "Preview", this.enableRectColor.getValue().getRGB(), -1, 1.0f);
            } else {
                graphics.method_25294((int)previewX, (int)previewY, (int)(previewX + 130.0f), (int)(previewY + cardHeight), bg);
                graphics.method_25294((int)previewX, (int)previewY, (int)(previewX + 1.5f), (int)(previewY + cardHeight), this.enableRectColor.getValue().getRGB());
                this.drawString(graphics, "Notification [Preview]", previewX + 1.5f + 6.0f, previewY + 8.0f, -1);
            }
            return;
        }
        if (this.notifications.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        this.notifications.removeIf(n -> now >= n.endTime + 220L);
        boolean modern = this.mode.getValue() == Mode.Modern && SkiaRuntime.isAvailable();
        float maxCardW = 125.0f;
        for (Notification n2 : this.notifications) {
            float cardW = modern ? this.modernCardWidth(n2) : this.legacyCardWidth(n2);
            maxCardW = Math.max(maxCardW, cardW);
        }
        this.setWidth(maxCardW);
        super.render(event);
        float rightEdge = this.getX() + this.getWidth();
        float anchorY = this.getY();
        float yOffset = 0.0f;
        for (Notification n3 : this.notifications) {
            float animProgress;
            long elapsedSinceStart = now - n3.startTime;
            long remainingTime = n3.endTime - now;
            long animTime = 200L;
            if (elapsedSinceStart < animTime) {
                float p = (float)elapsedSinceStart / (float)animTime;
                animProgress = 1.0f - (float)Math.pow(1.0 - (double)p, 3.0);
            } else if (remainingTime < 0L) {
                float p = (float)(-remainingTime) / 220.0f;
                animProgress = 1.0f - class_3532.method_15363((float)p, (float)0.0f, (float)1.0f);
            } else {
                animProgress = 1.0f;
            }
            float cardWidth = modern ? this.modernCardWidth(n3) : this.legacyCardWidth(n3);
            float cardRight = rightEdge + (1.0f - animProgress) * (cardWidth + 15.0f);
            float x = cardRight - cardWidth;
            float y = anchorY - yOffset;
            if (modern) {
                float remaining = class_3532.method_15363((float)((float)remainingTime / (float)Math.max(1L, n3.endTime - n3.startTime)), (float)0.0f, (float)1.0f);
                this.renderModernCard(event, graphics, x, y, cardWidth, cardHeight, n3.icon, n3.title, n3.message, n3.rectColor, n3.textColor, remaining);
            } else {
                float rw;
                int bg = this.backgroundColor.getValue().getRGB();
                if (this.blur.getValue().booleanValue()) {
                    StrinovaBlur.drawRect(graphics, this.blurRadius.getValue(), (int)x, (int)y, (int)cardWidth, (int)cardHeight, bg, (float)this.blurStrength.getValue().intValue() / 100.0f);
                } else {
                    graphics.method_25294((int)x, (int)y, (int)(x + cardWidth), (int)(y + cardHeight), bg);
                }
                float f = rw = n3.fixedWidth ? 1.0f : 1.5f;
                if (n3.fixedWidth) {
                    int rectLeft = (int)x;
                    int rectRight = rectLeft + 1;
                    graphics.method_25294(rectLeft, (int)y, rectRight, (int)(y + cardHeight), n3.rectColor);
                } else {
                    graphics.method_25294((int)x, (int)y, (int)(x + 1.5f), (int)(y + cardHeight), n3.rectColor);
                }
                float textX = x + rw + 5.0f;
                this.drawString(graphics, n3.title, textX, y + 3.0f, -1);
                if (n3.currentPopCount != -1 && n3.message.contains(String.valueOf(n3.currentPopCount))) {
                    if (n3.flipProgress < 1.0f) {
                        n3.flipProgress = Math.min(1.0f, n3.flipProgress + delta * 6.0f);
                    }
                    String numStr = String.valueOf(n3.currentPopCount);
                    int numIdx = n3.message.indexOf(numStr);
                    String prefix = n3.message.substring(0, numIdx);
                    String suffix = n3.message.substring(numIdx + numStr.length());
                    float curX = textX;
                    this.drawString(graphics, prefix, curX, y + 13.0f, n3.textColor);
                    curX += this.getStringWidth(prefix);
                    if (n3.flipProgress < 1.0f && n3.prevPopCount > 0 && n3.prevPopCount != n3.currentPopCount) {
                        float oldY = y + 13.0f + n3.flipProgress * 7.0f;
                        int oldAlpha = Math.round(255.0f * (1.0f - n3.flipProgress));
                        this.drawString(graphics, String.valueOf(n3.prevPopCount), curX, oldY, NotificationsModule.withAlpha(n3.textColor, oldAlpha));
                        float newY = y + 13.0f - (1.0f - n3.flipProgress) * 7.0f;
                        int newAlpha = Math.round(255.0f * n3.flipProgress);
                        this.drawString(graphics, numStr, curX, newY, NotificationsModule.withAlpha(n3.textColor, newAlpha));
                    } else {
                        this.drawString(graphics, numStr, curX, y + 13.0f, n3.textColor);
                    }
                    this.drawString(graphics, suffix, curX += this.getStringWidth(numStr), y + 13.0f, n3.textColor);
                } else {
                    this.drawString(graphics, n3.message, textX, y + 13.0f, n3.textColor);
                }
            }
            yOffset += (cardHeight + 4.0f) * animProgress;
        }
        this.setHeight(Math.max(cardHeight, yOffset));
    }

    private float legacyCardWidth(Notification n) {
        float rw = n.fixedWidth ? 1.0f : 1.5f;
        return Math.max(125.0f, Math.max(this.getStringWidth(n.title), this.getStringWidth(n.message)) + 18.0f + rw);
    }

    private void renderModernCard(Render2DEvent event, class_332 graphics, float x, float y, float cardWidth, float cardHeight, String icon, String title, String message, int accentColor, int textColor, float remainingFraction) {
        class_1041 window = mc.method_22683();
        float scale = (float)window.method_4489() / (float)window.method_4486();
        if (scale <= 0.0f) {
            return;
        }
        float invScale = 1.0f / scale;
        Font textFont = SkiaFonts.font(scale);
        float corner = this.cardRadius.getValue().floatValue();
        int bgArgb = this.backgroundColor.getValue().getRGB();
        if (this.blur.getValue().booleanValue()) {
            StrinovaBlur.drawRoundedRectCorners(graphics, this.blurRadius.getValue(), x, y, cardWidth, cardHeight, corner, corner, corner, corner, bgArgb);
        } else {
            RoundedRect.fillCorners(graphics, x, y, cardWidth, cardHeight, corner, corner, corner, corner, bgArgb);
        }
        float lineHeight = FontRenderUtil.height();
        float iconGui = lineHeight * 1.55f;
        float iconPad = 5.0f;
        float iconBox = 0.0f;
        Font iconFont = null;
        float iconW = 0.0f;
        if (icon != null) {
            iconFont = SkiaFonts.iconFontAt(Math.max(6, Math.round(iconGui * scale)));
            FontMetrics iconMetrics = iconFont.getMetrics();
            iconBox = (iconMetrics.getDescent() - iconMetrics.getAscent()) * invScale;
            iconW = iconFont.measureTextWidth(icon) * invScale;
        }
        float titleW = textFont.measureTextWidth(title) * invScale;
        float messageW = textFont.measureTextWidth(message) * invScale;
        float textX = x + 6.0f + (icon != null ? iconW + 5.0f : 0.0f);
        float titleTop = y + 3.0f;
        float messageTop = y + 3.0f + lineHeight + 1.5f;
        if (icon != null) {
            float iconTop = y + (cardHeight - 2.0f - iconBox) * 0.5f;
            SkiaTextGlow.drawText(graphics, iconFont, icon, x + iconPad, iconTop, accentColor, accentColor, 2.5f, 0.9f, scale, "icon");
        }
        SkiaTextGlow.drawText(graphics, title, textX, titleTop, -1, -1, 2.0f, 0.7f, scale);
        SkiaTextGlow.drawText(graphics, message, textX, messageTop, textColor, textColor, 2.0f, 0.7f, scale);
        float lineWidth = Math.max(1.0f, (cardWidth - 8.0f) * remainingFraction);
        graphics.method_25294((int)(x + 4.0f), (int)(y + cardHeight - 2.0f), (int)(x + 4.0f + lineWidth), (int)(y + cardHeight - 1.0f), NotificationsModule.withAlpha(accentColor, 220));
    }

    private float modernCardWidth(Notification n) {
        class_1041 window = mc.method_22683();
        float scale = (float)window.method_4489() / (float)window.method_4486();
        if (scale <= 0.0f) {
            return 125.0f;
        }
        Font font = SkiaFonts.font(scale);
        float invScale = 1.0f / scale;
        float titleW = font.measureTextWidth(n.title) * invScale;
        float messageW = font.measureTextWidth(n.message) * invScale;
        float iconW = n.icon == null ? 0.0f : SkiaFonts.iconFontAt(Math.max(6, Math.round((float)FontRenderUtil.height() * 1.55f * scale))).measureTextWidth(n.icon) * invScale;
        return Math.max(120.0f, 6.0f + iconW + (iconW > 0.0f ? 5.0f : 0.0f) + Math.max(titleW, messageW) + 8.0f);
    }

    private void drawString(class_332 graphics, String text, float x, float y, int color) {
        if (OyVey.fontManager != null && !OyVey.fontManager.useMinecraftFont()) {
            FontRenderer fr = OyVey.fontManager.renderer();
            fr.draw(graphics, text, (int)x, (int)(y + OyVey.fontManager.offset()), color, true);
            return;
        }
        graphics.method_51433(NotificationsModule.mc.field_1772, text, (int)x, (int)y, color, true);
    }

    private float getStringWidth(String text) {
        if (OyVey.fontManager != null && !OyVey.fontManager.useMinecraftFont()) {
            return OyVey.fontManager.renderer().width(text);
        }
        return NotificationsModule.mc.field_1772.method_1727(text);
    }

    private static int withAlpha(int rgb, int alpha) {
        return rgb & 0xFFFFFF | class_3532.method_15340((int)alpha, (int)0, (int)255) << 24;
    }

    public static enum Mode {
        Chat,
        Hud,
        Both,
        Modern;

    }

    private static class Notification {
        final String id;
        String icon;
        final String title;
        String message;
        int rectColor;
        int textColor;
        final long startTime;
        long endTime;
        boolean fixedWidth = false;
        int currentPopCount = -1;
        int prevPopCount = -1;
        float flipProgress = 1.0f;

        Notification(String id, String icon, String title, String message, int rectColor, int textColor, long now, long durationMs) {
            this.id = id;
            this.icon = icon;
            this.title = title;
            this.message = message;
            this.rectColor = rectColor;
            this.textColor = textColor;
            this.startTime = now;
            this.endTime = now + durationMs;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2663
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Quaternionfc
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2663;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Quaternionfc;

public class PopChamsModule
extends Module {
    public final Setting<ModelMode> modelMode = this.mode("Model", ModelMode.BOX);
    public final Setting<ColorMode> colorMode = this.mode("ColorMode", ColorMode.CUSTOM);
    public final Setting<Color> fillColor = this.color("FillColor", new Color(106, 175, 213, 60));
    public final Setting<Color> outlineColor = this.color("OutlineColor", new Color(121, 193, 222, 255));
    public final Setting<Boolean> filled = this.bool("Filled", true);
    public final Setting<Boolean> outline = this.bool("Outline", true);
    public final Setting<Float> lineWidth = this.num("LineWidth", Float.valueOf(1.5f), Float.valueOf(0.5f), Float.valueOf(5.0f), Float.valueOf(0.1f));
    public final Setting<Double> riseSpeed = this.num("Rise", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(5.0), 0.1);
    public final Setting<Long> duration = this.num("Duration", Long.valueOf(1500L), Long.valueOf(400L), Long.valueOf(4000L), 100L);
    public final Setting<Double> scaleExpand = this.num("ScaleExpand", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(0.5), 0.01);
    public final Setting<Boolean> self = this.bool("Self", true);
    public final Setting<Boolean> selfChams = this.bool("SelfChams", false);
    public final Setting<Boolean> selfTips = this.bool("SelfTips", true);
    public final Setting<Boolean> selfNotify = this.bool("SelfNotify", true);
    public final Setting<Color> notifyColor = this.color("NotifyColor", 255, 92, 92, 255);
    public final Setting<Double> notifyDuration = this.num("NotifyDuration", Double.valueOf(2600.0), Double.valueOf(600.0), Double.valueOf(8000.0), 100.0);
    public final Setting<Boolean> selfSound = this.bool("SelfSound", true);
    public final Setting<Double> soundVolume = this.num("SoundVolume", Double.valueOf(0.8), Double.valueOf(0.1), Double.valueOf(2.0), 0.1);
    public final Setting<Boolean> selfVignette = this.bool("SelfVignette", true);
    public final Setting<Color> vignetteColor = this.color("VignetteColor", 255, 35, 35, 105);
    public final Setting<Double> vignetteWidth = this.num("VignetteWidth", Double.valueOf(55.0), Double.valueOf(10.0), Double.valueOf(200.0), 5.0);
    public final Setting<Double> vignetteDuration = this.num("VignetteDuration", Double.valueOf(700.0), Double.valueOf(100.0), Double.valueOf(3000.0), 50.0);
    public final Setting<Boolean> vignettePulse = this.bool("VignettePulse", true);
    public final Setting<Integer> maxGhosts = this.num("MaxGhosts", 6, 1, 20);
    public final Setting<Boolean> test = this.bool("Test", false);
    private static final int CARD_BACKGROUND_RGB = 0x101014;
    private final List<PopGhost> ghosts = new CopyOnWriteArrayList<PopGhost>();
    private final Map<Integer, Long> lastPopTimes = new ConcurrentHashMap<Integer, Long>();
    private volatile long selfPopAt = 0L;
    private volatile int selfPopCount = 0;

    public PopChamsModule() {
        super("PopChams", "Spawns ascending holographic souls on totem pop, with chat, card, sound and screen-edge alerts for your own pops.", Module.Category.RENDER);
        this.fillColor.setVisibility(v -> this.colorMode.getValue() == ColorMode.CUSTOM);
        this.outlineColor.setVisibility(v -> this.colorMode.getValue() == ColorMode.CUSTOM);
        this.lineWidth.setVisibility(v -> this.outline.getValue());
        this.selfChams.setParent(this.self);
        this.selfTips.setParent(this.self);
        this.selfNotify.setParent(this.self);
        this.notifyColor.setParent(this.selfNotify);
        this.notifyDuration.setParent(this.selfNotify);
        this.selfSound.setParent(this.self);
        this.soundVolume.setParent(this.selfSound);
        this.selfVignette.setParent(this.self);
        this.vignetteColor.setParent(this.selfVignette);
        this.vignetteWidth.setParent(this.selfVignette);
        this.vignetteDuration.setParent(this.selfVignette);
        this.vignettePulse.setParent(this.selfVignette);
        this.self.setExpanded(true);
        this.selfNotify.setExpanded(true);
        this.selfSound.setExpanded(true);
        this.selfVignette.setExpanded(true);
    }

    @Override
    public void onDisable() {
        this.clearAll();
    }

    @Override
    public void onUnload() {
        this.clearAll();
    }

    private void clearAll() {
        this.ghosts.clear();
        this.lastPopTimes.clear();
        this.selfPopAt = 0L;
        this.selfPopCount = 0;
    }

    @Override
    public void onTick() {
        if (PopChamsModule.nullCheck()) {
            if (!this.ghosts.isEmpty() || !this.lastPopTimes.isEmpty() || this.selfPopAt != 0L) {
                this.clearAll();
            }
            return;
        }
        if (this.test.getValue().booleanValue()) {
            this.test.setValue(false);
            this.spawnGhost((class_1657)PopChamsModule.mc.field_1724);
        }
        long now = System.currentTimeMillis();
        this.lastPopTimes.entrySet().removeIf(entry -> now - (Long)entry.getValue() > 5000L);
    }

    @Subscribe
    public void onTotem(TotemEvent event) {
        if (PopChamsModule.nullCheck()) {
            return;
        }
        class_1657 player = event.getPlayer();
        if (player == null) {
            return;
        }
        this.handlePop(player);
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_1297 entity;
        class_2663 packet;
        if (PopChamsModule.nullCheck()) {
            return;
        }
        class_2596<?> class_25962 = event.getPacket();
        if (class_25962 instanceof class_2663 && (packet = (class_2663)class_25962).method_11470() == 35 && (entity = packet.method_11469((class_1937)PopChamsModule.mc.field_1687)) instanceof class_1657) {
            class_1657 player = (class_1657)entity;
            this.handlePop(player);
        }
    }

    private void handlePop(class_1657 player) {
        boolean isSelf;
        boolean bl = isSelf = player == PopChamsModule.mc.field_1724;
        if (isSelf && !this.self.getValue().booleanValue()) {
            return;
        }
        long now = System.currentTimeMillis();
        Long lastTime = this.lastPopTimes.get(player.method_5628());
        if (lastTime != null && now - lastTime < 50L) {
            return;
        }
        this.lastPopTimes.put(player.method_5628(), now);
        if (!isSelf || this.selfChams.getValue().booleanValue()) {
            this.spawnGhost(player);
        }
        if (isSelf) {
            this.onSelfPop(player);
        }
    }

    private void onSelfPop(class_1657 player) {
        int pops;
        this.selfPopCount = pops = OyVey.popManager == null ? 1 : OyVey.popManager.getPop(player);
        this.selfPopAt = System.currentTimeMillis();
        if (this.selfTips.getValue().booleanValue()) {
            mc.execute(() -> ChatUtil.sendMessage((class_2561)class_2561.method_43470((String)("\u4f60\u7206\u56fe\u817e\u4e86 \u00d7" + pops + "\uff08\u5269 " + this.countTotems() + " \u4e2a\uff09")), SimpleSignature.from("PopChams")));
        }
        if (this.selfSound.getValue().booleanValue()) {
            float volume = this.soundVolume.getValue().floatValue();
            mc.execute(() -> mc.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)class_3417.field_14931, (float)1.2f, (float)volume)));
        }
    }

    private void spawnGhost(class_1657 player) {
        while (this.ghosts.size() >= this.maxGhosts.getValue()) {
            this.ghosts.remove(0);
        }
        this.ghosts.add(new PopGhost(player.method_23317(), player.method_23318(), player.method_23321(), player.field_6283, player.method_5791(), player.method_36455(), this.duration.getValue()));
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (PopChamsModule.nullCheck() || this.ghosts.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        this.ghosts.removeIf(ghost -> now - ghost.spawnTime >= ghost.lifetime);
        if (this.ghosts.isEmpty()) {
            return;
        }
        class_4587 poseStack = event.getMatrix();
        class_243 cam = PopChamsModule.mc.field_1773.method_19418().method_71156();
        for (PopGhost ghost2 : this.ghosts) {
            long elapsed = now - ghost2.spawnTime;
            float progress = (float)elapsed / (float)ghost2.lifetime;
            float alphaFactor = Math.max(0.0f, 1.0f - progress);
            double rise = Math.sin((double)progress * Math.PI * 0.5) * this.riseSpeed.getValue();
            float scale = 1.0f + progress * this.scaleExpand.getValue().floatValue();
            double gx = ghost2.x;
            double gy = ghost2.y + rise;
            double gz = ghost2.z;
            Color fillC = PopChamsModule.withAlpha(this.resolveColor(now, ghost2.spawnTime, true), alphaFactor);
            Color lineC = PopChamsModule.withAlpha(this.resolveColor(now, ghost2.spawnTime, false), alphaFactor);
            if (fillC.getAlpha() <= 2 && lineC.getAlpha() <= 2) continue;
            poseStack.method_22903();
            poseStack.method_22904(gx - cam.field_1352, gy - cam.field_1351, gz - cam.field_1350);
            poseStack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-ghost2.bodyYaw));
            poseStack.method_22905(scale, scale, scale);
            poseStack.method_22904(-(gx - cam.field_1352), -(gy - cam.field_1351), -(gz - cam.field_1350));
            if (this.modelMode.getValue() == ModelMode.BOX) {
                class_238 fullBox = new class_238(gx - 0.35, gy, gz - 0.35, gx + 0.35, gy + 1.85, gz + 0.35);
                this.renderBox(poseStack, fullBox, fillC, lineC);
            } else {
                this.renderMannequin(poseStack, gx, gy, gz, ghost2, fillC, lineC);
            }
            poseStack.method_22909();
        }
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (this.selfPopAt == 0L || !this.self.getValue().booleanValue() || PopChamsModule.nullCheck()) {
            return;
        }
        class_332 graphics = event.getContext();
        if (graphics == null) {
            return;
        }
        this.renderSelfVignette(graphics);
        this.renderSelfCard(graphics);
    }

    private void renderSelfVignette(class_332 graphics) {
        if (!this.selfVignette.getValue().booleanValue()) {
            return;
        }
        long durationMs = Math.round(this.vignetteDuration.getValue());
        long elapsed = System.currentTimeMillis() - this.selfPopAt;
        if (elapsed < 0L || elapsed >= durationMs) {
            return;
        }
        float progress = (float)elapsed / (float)durationMs;
        float fade = (float)Math.pow(1.0f - progress, 1.6);
        float pulse = this.vignettePulse.getValue() != false ? 0.82f + 0.18f * (float)Math.sin((double)progress * Math.PI * 4.0) : 1.0f;
        Color base = this.vignetteColor.getValue();
        int alpha = Math.round((float)base.getAlpha() * fade * pulse);
        if (alpha <= 2) {
            return;
        }
        int width = mc.method_22683().method_4486();
        int height = mc.method_22683().method_4502();
        float edge = Math.min(this.vignetteWidth.getValue().floatValue(), (float)Math.min(width, height) * 0.35f);
        Color solid = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
        Color clear = new Color(base.getRed(), base.getGreen(), base.getBlue(), 0);
        RenderUtil.verticalGradient(graphics, 0.0f, 0.0f, (float)width, edge, solid, clear);
        RenderUtil.verticalGradient(graphics, 0.0f, (float)height - edge, (float)width, (float)height, clear, solid);
        RenderUtil.horizontalGradient(graphics, 0.0f, edge, edge, (float)height - edge, solid, clear);
        RenderUtil.horizontalGradient(graphics, (float)width - edge, edge, (float)width, (float)height - edge, clear, solid);
    }

    private void renderSelfCard(class_332 graphics) {
        if (!this.selfNotify.getValue().booleanValue()) {
            return;
        }
        long durationMs = Math.round(this.notifyDuration.getValue());
        long elapsed = System.currentTimeMillis() - this.selfPopAt;
        if (elapsed < 0L || elapsed >= durationMs + 240L) {
            return;
        }
        String title = "\u81ea\u8eab\u7206\u56fe\u817e";
        String detail = "\u5df2\u7206 \u00d7" + this.selfPopCount + "   \u5269\u4f59 " + this.countTotems() + " \u4e2a";
        float lineHeight = FontRenderUtil.height();
        float cardWidth = Math.max(132.0f, (float)Math.max(FontRenderUtil.width(title), FontRenderUtil.width(detail)) + 16.0f);
        float cardHeight = lineHeight * 2.0f + 11.0f;
        long remaining = durationMs - elapsed;
        float fade = remaining < 260L ? Math.max(0.0f, (float)remaining / 260.0f) : 1.0f;
        float slide = 1.0f - (float)Math.pow(1.0f - Math.min(1.0f, (float)elapsed / 170.0f), 3.0);
        int screenWidth = mc.method_22683().method_4486();
        int screenHeight = mc.method_22683().method_4502();
        float x = (float)screenWidth - cardWidth - 8.0f + (1.0f - slide) * (cardWidth + 14.0f);
        float y = (float)screenHeight * 0.3f;
        Color accent = this.notifyColor.getValue();
        int accentArgb = PopChamsModule.withAlpha(accent.getRGB(), Math.round((float)accent.getAlpha() * fade));
        int background = PopChamsModule.withAlpha(0x101014, Math.round(185.0f * fade));
        int titleColor = PopChamsModule.withAlpha(0xFFFFFF, Math.round(255.0f * fade));
        graphics.method_25294((int)x, (int)y, (int)(x + cardWidth), (int)(y + cardHeight), background);
        graphics.method_25294((int)x, (int)y, (int)x + 2, (int)(y + cardHeight), accentArgb);
        FontRenderUtil.draw(graphics, title, (double)(x + 8.0f), (double)(y + 3.0f), titleColor, true);
        FontRenderUtil.draw(graphics, detail, (double)(x + 8.0f), (double)(y + 4.0f + lineHeight), accentArgb, true);
    }

    private int countTotems() {
        if (PopChamsModule.nullCheck()) {
            return 0;
        }
        int count = 0;
        class_1799 offhand = PopChamsModule.mc.field_1724.method_6079();
        if (offhand.method_31574(class_1802.field_8288)) {
            count += offhand.method_7947();
        }
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = PopChamsModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8288)) continue;
            count += stack.method_7947();
        }
        return count;
    }

    private void renderMannequin(class_4587 poseStack, double gx, double gy, double gz, PopGhost ghost, Color fillC, Color lineC) {
        class_238 torso = new class_238(gx - 0.22, gy + 0.72, gz - 0.12, gx + 0.22, gy + 1.42, gz + 0.12);
        this.renderBox(poseStack, torso, fillC, lineC);
        class_238 leftArm = new class_238(gx - 0.34, gy + 0.72, gz - 0.1, gx - 0.22, gy + 1.4, gz + 0.1);
        class_238 rightArm = new class_238(gx + 0.22, gy + 0.72, gz - 0.1, gx + 0.34, gy + 1.4, gz + 0.1);
        this.renderBox(poseStack, leftArm, fillC, lineC);
        this.renderBox(poseStack, rightArm, fillC, lineC);
        class_238 leftLeg = new class_238(gx - 0.21, gy, gz - 0.1, gx - 0.01, gy + 0.72, gz + 0.1);
        class_238 rightLeg = new class_238(gx + 0.01, gy, gz - 0.1, gx + 0.21, gy + 0.72, gz + 0.1);
        this.renderBox(poseStack, leftLeg, fillC, lineC);
        this.renderBox(poseStack, rightLeg, fillC, lineC);
        class_243 cam = PopChamsModule.mc.field_1773.method_19418().method_71156();
        poseStack.method_22903();
        poseStack.method_22904(gx - cam.field_1352, gy + 1.42 - cam.field_1351, gz - cam.field_1350);
        poseStack.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-(ghost.headYaw - ghost.bodyYaw)));
        poseStack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(ghost.pitch));
        poseStack.method_22904(-(gx - cam.field_1352), -(gy + 1.42 - cam.field_1351), -(gz - cam.field_1350));
        class_238 head = new class_238(gx - 0.24, gy + 1.42, gz - 0.24, gx + 0.24, gy + 1.9, gz + 0.24);
        this.renderBox(poseStack, head, fillC, lineC);
        poseStack.method_22909();
    }

    private void renderBox(class_4587 poseStack, class_238 box, Color fill, Color outlineCol) {
        if (this.filled.getValue().booleanValue() && fill.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(poseStack, box, fill);
        }
        if (this.outline.getValue().booleanValue() && outlineCol.getAlpha() > 0) {
            RenderUtil.drawBox(poseStack, box, outlineCol, this.lineWidth.getValue().floatValue());
        }
    }

    private Color resolveColor(long now, long seed, boolean isFill) {
        Color base = isFill ? this.fillColor.getValue() : this.outlineColor.getValue();
        return switch (this.colorMode.getValue().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> base;
            case 1 -> {
                float hue = (float)((double)((now + seed) % 4000L) / 4000.0);
                int rgb = Color.HSBtoRGB(hue, 0.75f, 1.0f);
                yield new Color(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, base.getAlpha());
            }
            case 2 -> {
                double speed = 2500.0;
                float hue = (float)((double)((now + seed) % (long)((int)speed)) / speed);
                if (hue > 0.5f) {
                    hue = 1.0f - hue;
                }
                int rgb = Color.HSBtoRGB(hue += 0.5f, 0.65f, 1.0f);
                yield new Color(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, base.getAlpha());
            }
        };
    }

    private static Color withAlpha(Color color, float factor) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, Math.round((float)color.getAlpha() * factor))));
    }

    private static int withAlpha(int rgb, int alpha) {
        return Math.max(0, Math.min(255, alpha)) << 24 | rgb & 0xFFFFFF;
    }

    public static enum ModelMode {
        MANNEQUIN,
        BOX;

    }

    public static enum ColorMode {
        CUSTOM,
        RAINBOW,
        ASTOLFO;

    }

    private static class PopGhost {
        final double x;
        final double y;
        final double z;
        final float bodyYaw;
        final float headYaw;
        final float pitch;
        final long spawnTime;
        final long lifetime;

        PopGhost(double x, double y, double z, float bodyYaw, float headYaw, float pitch, long lifetime) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.bodyYaw = bodyYaw;
            this.headYaw = headYaw;
            this.pitch = pitch;
            this.spawnTime = System.currentTimeMillis();
            this.lifetime = lifetime;
        }
    }
}


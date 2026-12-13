/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.github.humbleui.skija.Font
 *  net.minecraft.class_1041
 *  net.minecraft.class_10799
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_124
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1844
 *  net.minecraft.class_2561
 *  net.minecraft.class_2708
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_6880
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import io.github.humbleui.skija.Font;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.concurrent.ThreadLocalRandom;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.DeathEvent;
import me.alpha432.oyvey.event.impl.entity.EntitySpawnEvent;
import me.alpha432.oyvey.event.impl.entity.RemoveEntityEvent;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RoundedRect;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import me.alpha432.oyvey.util.render.skia.SkiaFonts;
import me.alpha432.oyvey.util.render.skia.SkiaRuntime;
import me.alpha432.oyvey.util.render.skia.SkiaTextGlow;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_124;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_2561;
import net.minecraft.class_2708;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public class TipsModule
extends Module {
    private static final class_2960 WARNING_ICON = class_2960.method_60655((String)"lalahack", (String)"textures/healthwarn/warning.png");
    private static final int ORIGINAL_ICON_SIZE = 32;
    private static final long SOUND_COOLDOWN = 1000L;
    private static final int WARNING_COLOR = new Color(255, 30, 30).getRGB();
    private static final class_3414 ARMOR_WARN_SOUND = class_3414.method_47908((class_2960)class_2960.method_60655((String)"lalahack", (String)"armorwarn"));
    private static final class_1304[] ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    public static TipsModule INSTANCE;
    public final Setting<Boolean> animation = this.bool("Animation", true);
    public final Setting<Boolean> visualRange = this.bool("VisualRange", false);
    public final Setting<Boolean> friends = this.bool("Friends", false);
    public final Setting<Boolean> popCounter = this.bool("PopCounter", true);
    public final Setting<Boolean> deathCoords = this.bool("DeathCoords", true);
    public final Setting<Boolean> serverLag = this.bool("ServerLag", true);
    public final Setting<Boolean> lagBack = this.bool("LagBack", true);
    public final Setting<Boolean> potion = this.bool("Potion", true);
    public final Setting<PotionStyle> potionStyle = this.mode("PotionStyle", PotionStyle.MODERN);
    public final Setting<Boolean> potionBlur = this.bool("PotionBlur", true);
    public final Setting<Double> potionRadius = this.num("PotionRadius", Double.valueOf(5.0), Double.valueOf(0.0), Double.valueOf(16.0), 0.5);
    public final Setting<Integer> potionBgAlpha = this.num("PotionBgAlpha", 120, 0, 255);
    public final Setting<Color> starColor = this.color("StarColor", 85, 255, 231, 255);
    public final Setting<Double> fillTime = this.num("FillTime", Double.valueOf(20.0), Double.valueOf(1.0), Double.valueOf(60.0), 1.0);
    public final Setting<Boolean> resistanceLevelCheck = this.bool("ResistanceLevelCheck", true);
    public final Setting<Double> yOffset = this.num("YOffset", Double.valueOf(-113.0), Double.valueOf(-200.0), Double.valueOf(200.0), 1.0);
    public final Setting<Boolean> healthWarn = this.bool("HealthWarn", true);
    public final Setting<Double> minHealth = this.num("MinHealth", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(20.0), 1.0);
    public final Setting<Double> xPos = this.num("XPos", Double.valueOf(469.0), Double.valueOf(0.0), Double.valueOf(1000.0), 1.0);
    public final Setting<Double> yPos = this.num("YPos", Double.valueOf(378.0), Double.valueOf(0.0), Double.valueOf(1000.0), 1.0);
    public final Setting<Boolean> hwPlaySound = this.bool("HWPlaySound", false);
    public final Setting<Boolean> blinkEffect = this.bool("BlinkEffect", true);
    public final Setting<Boolean> showHealthText = this.bool("ShowHealthText", true);
    public final Setting<Boolean> shadowText = this.bool("ShadowText", true);
    public final Setting<Double> iconSize = this.num("IconSize", Double.valueOf(32.0), Double.valueOf(16.0), Double.valueOf(64.0), 1.0);
    public final Setting<Boolean> armorWarn = this.bool("ArmorWarn", true);
    public final Setting<Double> armorThreshold = this.num("ArmorThreshold", Double.valueOf(20.0), Double.valueOf(1.0), Double.valueOf(100.0), 1.0);
    public final Setting<Boolean> armorSound = this.bool("ArmorSound", false);
    public final Setting<Double> soundStrength = this.num("SoundStrength", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(2.0), 0.1);
    public final Setting<Double> textOffset = this.num("TextOffset", Double.valueOf(-122.0), Double.valueOf(-200.0), Double.valueOf(200.0), 1.0);
    public final Setting<Boolean> armorFade = this.bool("ArmorFade", true);
    public final Setting<Double> fadeSpeed = this.num("FadeSpeed", Double.valueOf(8.0), Double.valueOf(1.0), Double.valueOf(20.0), 0.5);
    private final DecimalFormat decimalFormat = new DecimalFormat("0.0");
    private final Timer lagTimer = new Timer();
    private final Timer lagBackTimer = new Timer();
    private final Timer armorSoundTimer = new Timer();
    private int resistancePotions;
    private long lastSoundTime;
    private boolean wasArmorLow;
    private float animatedStarFill = -1.0f;
    private float animatedCountX = -1.0f;
    private int lastPotionCount = -1;
    private int prevPotionCount = -1;
    private float countFlipProgress = 1.0f;
    private float armorWarnProgress = 0.0f;
    private long lastRenderTime = System.currentTimeMillis();

    public TipsModule() {
        super("Tips", "Shows visual-range, combat, potion, and connection tips with smooth animations.", Module.Category.MISC);
        INSTANCE = this;
        this.friends.setParent(this.visualRange);
        this.resistanceLevelCheck.setParent(this.potion);
        this.yOffset.setParent(this.potion);
        this.potionStyle.setVisibility(v -> this.potion.getValue());
        this.potionBlur.setVisibility(v -> this.potion.getValue() != false && this.potionStyle.getValue() == PotionStyle.MODERN);
        this.potionRadius.setVisibility(v -> this.potion.getValue() != false && this.potionStyle.getValue() == PotionStyle.MODERN);
        this.potionBgAlpha.setVisibility(v -> this.potion.getValue() != false && this.potionStyle.getValue() == PotionStyle.MODERN);
        this.starColor.setVisibility(v -> this.potion.getValue() != false && this.potionStyle.getValue() == PotionStyle.MODERN);
        this.fillTime.setVisibility(v -> this.potion.getValue() != false && this.potionStyle.getValue() == PotionStyle.MODERN);
        this.minHealth.setParent(this.healthWarn);
        this.xPos.setParent(this.healthWarn);
        this.yPos.setParent(this.healthWarn);
        this.hwPlaySound.setParent(this.healthWarn);
        this.blinkEffect.setParent(this.healthWarn);
        this.showHealthText.setParent(this.healthWarn);
        this.shadowText.setParent(this.healthWarn);
        this.iconSize.setParent(this.healthWarn);
        this.armorThreshold.setParent(this.armorWarn);
        this.armorSound.setParent(this.armorWarn);
        this.soundStrength.setParent(this.armorSound);
        this.textOffset.setParent(this.armorWarn);
        this.armorFade.setParent(this.armorWarn);
        this.fadeSpeed.setParent(this.armorFade);
        this.lagTimer.reset();
        this.lagBackTimer.reset();
        this.armorSoundTimer.reset();
    }

    @Override
    public void onDisable() {
        this.wasArmorLow = false;
        this.animatedCountX = -1.0f;
        this.countFlipProgress = 1.0f;
        this.armorWarnProgress = 0.0f;
        this.animatedStarFill = -1.0f;
    }

    @Override
    public void onTick() {
        long now;
        if (TipsModule.nullCheck()) {
            return;
        }
        if (this.potion.getValue().booleanValue()) {
            int currentPotCount = this.getPotionCount((class_6880<class_1291>)class_1294.field_5907);
            if (this.lastPotionCount == -1) {
                this.lastPotionCount = currentPotCount;
                this.prevPotionCount = currentPotCount;
            } else if (currentPotCount != this.lastPotionCount) {
                if (currentPotCount < this.lastPotionCount) {
                    this.prevPotionCount = this.lastPotionCount;
                    this.countFlipProgress = 0.0f;
                } else {
                    this.prevPotionCount = currentPotCount;
                    this.countFlipProgress = 1.0f;
                }
                this.lastPotionCount = currentPotCount;
            }
            this.resistancePotions = currentPotCount;
        }
        boolean currentArmorLow = this.isArmorLow();
        if (this.armorWarn.getValue().booleanValue() && this.armorSound.getValue().booleanValue() && currentArmorLow && (!this.wasArmorLow || this.armorSoundTimer.passedMs(12000L))) {
            this.playArmorWarnSound();
            this.armorSoundTimer.reset();
        }
        this.wasArmorLow = currentArmorLow;
        if (!this.healthWarn.getValue().booleanValue()) {
            return;
        }
        float health = TipsModule.mc.field_1724.method_6032() + TipsModule.mc.field_1724.method_6067();
        if (health <= this.minHealth.getValue().floatValue() && this.hwPlaySound.getValue().booleanValue() && (now = System.currentTimeMillis()) - this.lastSoundTime > 1000L) {
            TipsModule.mc.field_1687.method_55116((class_1297)TipsModule.mc.field_1724, class_3417.field_15115, class_3419.field_15248, 1.0f, 1.0f);
            this.lastSoundTime = now;
        }
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        this.lagTimer.reset();
        if (event.getPacket() instanceof class_2708) {
            this.lagBackTimer.reset();
        }
    }

    @Subscribe
    public void onEntitySpawn(EntitySpawnEvent event) {
        boolean isFriend;
        class_1657 player;
        class_1297 class_12972;
        if (!this.visualRange.getValue().booleanValue() || !((class_12972 = event.getEntity()) instanceof class_1657) || (player = (class_1657)class_12972) == TipsModule.mc.field_1724 || player.method_5476() == null) {
            return;
        }
        boolean bl = isFriend = OyVey.friendManager != null && OyVey.friendManager.isFriend(player.method_5476().getString());
        if (isFriend && !this.friends.getValue().booleanValue()) {
            return;
        }
        this.sendMessage((class_2561)class_2561.method_43473().method_10852((class_2561)class_2561.method_43470((String)player.method_5476().getString()).method_27692(isFriend ? class_124.field_1075 : class_124.field_1068)).method_10852((class_2561)class_2561.method_43470((String)" entered your visual range.").method_27692(class_124.field_1068)), player.method_5628() + 777);
        this.playVisualRangeSound();
    }

    @Subscribe
    public void onEntityRemove(RemoveEntityEvent event) {
        boolean isFriend;
        class_1657 player;
        class_1297 class_12972;
        if (!this.visualRange.getValue().booleanValue() || !((class_12972 = event.getEntity()) instanceof class_1657) || (player = (class_1657)class_12972) == TipsModule.mc.field_1724 || player.method_5476() == null) {
            return;
        }
        boolean bl = isFriend = OyVey.friendManager != null && OyVey.friendManager.isFriend(player.method_5476().getString());
        if (isFriend && !this.friends.getValue().booleanValue()) {
            return;
        }
        this.sendMessage((class_2561)class_2561.method_43473().method_10852((class_2561)class_2561.method_43470((String)player.method_5476().getString()).method_27692(isFriend ? class_124.field_1075 : class_124.field_1068)).method_10852((class_2561)class_2561.method_43470((String)" left your visual range.").method_27692(class_124.field_1068)), player.method_5628() + 777);
        this.playVisualRangeSound();
    }

    @Subscribe
    public void onPlayerDeath(DeathEvent event) {
        class_1309 class_13092 = event.getEntity();
        if (!(class_13092 instanceof class_1657)) {
            return;
        }
        class_1657 player = (class_1657)class_13092;
        if (this.popCounter.getValue().booleanValue()) {
            int pops = OyVey.popManager == null ? 0 : OyVey.popManager.getPop(player);
            this.sendMessage((class_2561)this.deathMessage(player, pops), player.method_5628());
        }
        if (this.deathCoords.getValue().booleanValue() && player == TipsModule.mc.field_1724) {
            this.sendMessage((class_2561)class_2561.method_43470((String)("You died at " + player.method_31477() + ", " + player.method_31478() + ", " + player.method_31479())).method_27692(class_124.field_1079), ThreadLocalRandom.current().nextInt());
        }
    }

    @Subscribe
    public void onTotem(TotemEvent event) {
        if (!this.popCounter.getValue().booleanValue()) {
            return;
        }
        class_1657 player = event.getPlayer();
        int pops = OyVey.popManager == null ? 1 : OyVey.popManager.getPop(player);
        this.sendMessage((class_2561)this.totemMessage(player, pops), player.method_5628());
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        String text;
        if (TipsModule.nullCheck()) {
            return;
        }
        long now = System.currentTimeMillis();
        float delta = Math.min(0.1f, Math.max(0.001f, (float)(now - this.lastRenderTime) / 1000.0f));
        this.lastRenderTime = now;
        class_332 context = event.getContext();
        int width = mc.method_22683().method_4486();
        int height = mc.method_22683().method_4502();
        if (this.serverLag.getValue().booleanValue() && this.lagTimer.passedMs(1000L)) {
            text = "Server not responding (" + this.decimalFormat.format((double)this.lagTimer.getPassedTimeMs() / 1000.0) + "s)";
            context.method_51433(TipsModule.mc.field_1772, text, width / 2 - TipsModule.mc.field_1772.method_1727(text) / 2, 19, WARNING_COLOR, true);
        }
        if (this.lagBack.getValue().booleanValue() && !this.lagBackTimer.passedMs(1000L)) {
            text = "Lagback (" + this.decimalFormat.format((double)(1500L - this.lagBackTimer.getPassedTimeMs()) / 1000.0) + "s)";
            context.method_51433(TipsModule.mc.field_1772, text, width / 2 - TipsModule.mc.field_1772.method_1727(text) / 2, 28, WARNING_COLOR, true);
        }
        if (this.potion.getValue().booleanValue()) {
            this.renderPotionHUD(context, width, height, delta);
        }
        this.renderArmorWarn(context, width, height, delta);
        if (!this.healthWarn.getValue().booleanValue()) {
            return;
        }
        float health = TipsModule.mc.field_1724.method_6032() + TipsModule.mc.field_1724.method_6067();
        if (health <= this.minHealth.getValue().floatValue()) {
            this.drawWarningIcon(context, this.xPos.getValue().intValue(), this.yPos.getValue().intValue(), health);
        }
    }

    private void renderPotionHUD(class_332 context, int width, int height, float delta) {
        int suffixW;
        int baseY = height / 2 + 9 - this.yOffset.getValue().intValue();
        if (this.potionStyle.getValue() == PotionStyle.MODERN && SkiaRuntime.isAvailable()) {
            this.renderPotionModern(context, width, baseY, delta);
            return;
        }
        if (!this.animation.getValue().booleanValue()) {
            class_5250 potionText = this.buildPotionText();
            context.method_51439(TipsModule.mc.field_1772, (class_2561)potionText, width / 2 - TipsModule.mc.field_1772.method_27525((class_5348)potionText) / 2, baseY, -1, true);
            return;
        }
        if (this.countFlipProgress < 1.0f) {
            this.countFlipProgress = Math.min(1.0f, this.countFlipProgress + delta * 6.0f);
        }
        String countStr = Integer.toString(this.resistancePotions);
        int countW = this.resistancePotions > 0 ? TipsModule.mc.field_1772.method_1727(countStr) : 0;
        class_5250 suffix = this.buildSuffixText(this.resistancePotions > 0);
        int n = suffixW = suffix != null ? TipsModule.mc.field_1772.method_27525((class_5348)suffix) : 0;
        if (countW == 0 && suffixW == 0) {
            return;
        }
        float targetCountX = countW > 0 && suffixW > 0 ? (float)width / 2.0f - (float)(countW + suffixW) / 2.0f : (countW > 0 ? (float)width / 2.0f - (float)countW / 2.0f : (float)width / 2.0f - (float)suffixW / 2.0f);
        this.animatedCountX = this.animatedCountX < 0.0f ? targetCountX : TipsModule.lerp(this.animatedCountX, targetCountX, Math.min(1.0f, delta * 12.0f));
        if (this.resistancePotions > 0) {
            int yellowRgb = 0xFFFF55;
            if (this.countFlipProgress < 1.0f && this.prevPotionCount > 0) {
                float oldY = (float)baseY + this.countFlipProgress * 7.0f;
                int oldAlpha = Math.round(255.0f * (1.0f - this.countFlipProgress));
                context.method_51433(TipsModule.mc.field_1772, Integer.toString(this.prevPotionCount), (int)this.animatedCountX, (int)oldY, TipsModule.withAlpha(yellowRgb, oldAlpha), true);
                float newY = (float)baseY - (1.0f - this.countFlipProgress) * 7.0f;
                int newAlpha = Math.round(255.0f * this.countFlipProgress);
                context.method_51433(TipsModule.mc.field_1772, countStr, (int)this.animatedCountX, (int)newY, TipsModule.withAlpha(yellowRgb, newAlpha), true);
            } else {
                context.method_51433(TipsModule.mc.field_1772, countStr, (int)this.animatedCountX, baseY, TipsModule.withAlpha(yellowRgb, 255), true);
            }
        }
        if (suffix != null) {
            float suffixX = countW > 0 ? this.animatedCountX + (float)countW : this.animatedCountX;
            context.method_51439(TipsModule.mc.field_1772, (class_2561)suffix, (int)suffixX, baseY, -1, true);
        }
    }

    private void renderArmorWarn(class_332 context, int width, int height, float delta) {
        boolean isLow;
        boolean bl = isLow = this.armorWarn.getValue() != false && this.isArmorLow();
        if (this.animation.getValue().booleanValue() && this.armorFade.getValue().booleanValue()) {
            float speed = this.fadeSpeed.getValue().floatValue();
            this.armorWarnProgress = isLow ? Math.min(1.0f, this.armorWarnProgress + delta * speed) : Math.max(0.0f, this.armorWarnProgress - delta * speed);
        } else {
            float f = this.armorWarnProgress = isLow ? 1.0f : 0.0f;
        }
        if (this.armorWarnProgress > 0.001f) {
            String warnText = "Warning: Armor Durability Low!";
            float textWidth = FontRenderUtil.width(warnText);
            float targetX = ((float)width - textWidth) / 2.0f;
            float y = (float)height - 55.0f + this.textOffset.getValue().floatValue();
            float slideOffset = this.animation.getValue() != false ? (1.0f - this.armorWarnProgress) * -24.0f : 0.0f;
            float renderX = targetX + slideOffset;
            int alpha = Math.round(255.0f * this.armorWarnProgress);
            int color = TipsModule.withAlpha(WARNING_COLOR, alpha);
            FontRenderUtil.draw(context, warnText, (double)renderX, (double)y, color, true);
        }
    }

    private void renderPotionModern(class_332 context, int width, float centerY, float delta) {
        block7: {
            try {
                int resistanceSeconds;
                class_1041 window = mc.method_22683();
                float scale = (float)window.method_4489() / (float)window.method_4486();
                if (scale <= 0.0f) {
                    return;
                }
                float invScale = 1.0f / scale;
                Font font = SkiaFonts.font(scale);
                int count = this.resistancePotions;
                class_1293 resistance = TipsModule.mc.field_1724.method_6112(class_1294.field_5907);
                int n = resistanceSeconds = resistance != null && (this.resistanceLevelCheck.getValue() == false || resistance.method_5578() > 0) ? resistance.method_5584() / 20 + 1 : -1;
                if (count <= 0 && resistanceSeconds < 0) {
                    this.animatedStarFill = -1.0f;
                    return;
                }
                float targetFill = 0.0f;
                if (resistance != null) {
                    targetFill = Math.min(1.0f, (float)resistance.method_5584() / 20.0f / this.fillTime.getValue().floatValue());
                }
                this.animatedStarFill = this.animatedStarFill < 0.0f ? 0.0f : this.animatedStarFill + (targetFill - this.animatedStarFill) * Math.min(1.0f, delta * 8.0f);
                String countText = Integer.toString(count);
                Object timeText = resistanceSeconds >= 0 ? resistanceSeconds + "s" : "--";
                float lineHeight = FontRenderUtil.height();
                float padY = 3.0f;
                float panelH = lineHeight * 2.0f + padY * 2.0f;
                float starRadius = lineHeight * 1.05f;
                float padL = 4.0f;
                float padR = 8.0f;
                float gap = 4.0f;
                float countW = font.measureTextWidth(countText) * invScale;
                float timeW = font.measureTextWidth((String)timeText) * invScale;
                float panelW = padL + starRadius * 2.0f + gap + Math.max(countW, timeW) + padR;
                float panelX = (float)width / 2.0f - panelW / 2.0f;
                float panelY = centerY - panelH / 2.0f;
                int star = this.starColor.getValue().getRGB();
                int track = TipsModule.withAlpha(star, 70);
                int blue = -11184641;
                int bgArgb = class_3532.method_15340((int)this.potionBgAlpha.getValue(), (int)0, (int)255) << 24;
                float radius = this.potionRadius.getValue().floatValue();
                if (this.potionBlur.getValue().booleanValue()) {
                    StrinovaBlur.drawRoundedRectCorners(context, 6, panelX, panelY, panelW, panelH, radius, radius, radius, radius, bgArgb);
                } else {
                    RoundedRect.fillCorners(context, panelX, panelY, panelW, panelH, radius, radius, radius, radius, bgArgb);
                }
                float starCenterX = panelX + padL + starRadius;
                float starCenterY = panelY + panelH / 2.0f;
                SkiaTextGlow.drawStarProgress(context, starCenterX, starCenterY, starRadius, this.animatedStarFill, star, track, star, 2.5f, 0.8f, scale);
                float textX = panelX + padL + starRadius * 2.0f + gap;
                float lineH = (panelH - padY * 2.0f) / 2.0f;
                float top1 = panelY + padY;
                float top2 = top1 + lineH;
                float fontOffset = OyVey.fontManager != null ? OyVey.fontManager.offset() : 0.0f;
                SkiaTextGlow.drawText(context, countText, textX, SkiaTextGlow.glyphTop(font, scale, top1, lineH, fontOffset), this.yellow(), this.yellow(), 2.5f, 0.9f, scale);
                SkiaTextGlow.drawText(context, (String)timeText, textX, SkiaTextGlow.glyphTop(font, scale, top2, lineH, fontOffset), blue, blue, 2.5f, 0.7f, scale);
            }
            catch (Throwable t) {
                if (OyVey.LOGGER == null) break block7;
                OyVey.LOGGER.debug("Tips modern potion render failed", t);
            }
        }
    }

    private int yellow() {
        Color star = this.starColor.getValue();
        int r = Math.min(255, star.getRed() + 64);
        int g = Math.min(255, star.getGreen() + 64);
        int b = Math.min(255, star.getBlue() + 64);
        return star.getAlpha() << 24 | r << 16 | g << 8 | b;
    }

    private class_5250 buildSuffixText(boolean hasLeadingSpace) {
        class_1293 speed;
        class_1293 strength;
        class_5250 result = class_2561.method_43473();
        boolean hasEntry = false;
        class_1293 resistance = TipsModule.mc.field_1724.method_6112(class_1294.field_5907);
        if (!(resistance == null || this.resistanceLevelCheck.getValue().booleanValue() && resistance.method_5578() <= 0)) {
            if (hasLeadingSpace || hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(resistance.method_5584() / 20 + 1)).method_27692(class_124.field_1078));
            hasEntry = true;
        }
        if ((strength = TipsModule.mc.field_1724.method_6112(class_1294.field_5910)) != null) {
            if (hasLeadingSpace || hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(strength.method_5584() / 20 + 1)).method_27692(class_124.field_1079));
            hasEntry = true;
        }
        if ((speed = TipsModule.mc.field_1724.method_6112(class_1294.field_5904)) != null) {
            if (hasLeadingSpace || hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(speed.method_5584() / 20 + 1)).method_27692(class_124.field_1075));
            hasEntry = true;
        }
        return hasEntry ? result : null;
    }

    private boolean isArmorLow() {
        if (TipsModule.mc.field_1724 == null) {
            return false;
        }
        for (class_1304 slot : ARMOR_SLOTS) {
            int currentDamage;
            int maxDamage;
            int percent;
            class_1799 stack = TipsModule.mc.field_1724.method_6118(slot);
            if (stack.method_7960() || !stack.method_7963() || (percent = Math.round((float)((maxDamage = stack.method_7936()) - (currentDamage = stack.method_7919())) * 100.0f / (float)maxDamage)) > this.armorThreshold.getValue().intValue()) continue;
            return true;
        }
        return false;
    }

    private void playArmorWarnSound() {
        try {
            float volume = this.soundStrength.getValue().floatValue();
            mc.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)ARMOR_WARN_SOUND, (float)1.0f, (float)volume));
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private class_5250 buildPotionText() {
        class_1293 speed;
        class_1293 strength;
        class_1293 resistance;
        class_5250 result = class_2561.method_43473();
        boolean hasEntry = false;
        if (this.resistancePotions > 0) {
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(this.resistancePotions)).method_27692(class_124.field_1054));
            hasEntry = true;
        }
        if (!((resistance = TipsModule.mc.field_1724.method_6112(class_1294.field_5907)) == null || this.resistanceLevelCheck.getValue().booleanValue() && resistance.method_5578() <= 0)) {
            if (hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(resistance.method_5584() / 20 + 1)).method_27692(class_124.field_1078));
            hasEntry = true;
        }
        if ((strength = TipsModule.mc.field_1724.method_6112(class_1294.field_5910)) != null) {
            if (hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(strength.method_5584() / 20 + 1)).method_27692(class_124.field_1079));
            hasEntry = true;
        }
        if ((speed = TipsModule.mc.field_1724.method_6112(class_1294.field_5904)) != null) {
            if (hasEntry) {
                result.method_27693(" ");
            }
            result.method_10852((class_2561)class_2561.method_43470((String)Integer.toString(speed.method_5584() / 20 + 1)).method_27692(class_124.field_1075));
        }
        return result;
    }

    private int getPotionCount(class_6880<class_1291> targetEffect) {
        int count = 0;
        for (int slot = 35; slot >= 0; --slot) {
            class_1799 stack = TipsModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8436)) continue;
            class_1844 contents = (class_1844)stack.method_58695(class_9334.field_49651, (Object)class_1844.field_49274);
            for (class_1293 effect : contents.method_57397()) {
                if (effect.method_5579() != targetEffect) continue;
                count += stack.method_7947();
            }
        }
        return count;
    }

    private void drawWarningIcon(class_332 context, int x, int y, float currentHealth) {
        int size = this.iconSize.getValue().intValue();
        try {
            context.method_25302(class_10799.field_56883, WARNING_ICON, x, y, 0.0f, 0.0f, size, size, 32, 32, 32, 32);
            if (this.blinkEffect.getValue().booleanValue() && System.currentTimeMillis() % 1000L < 500L) {
                context.method_73198(x, y, size, size, 0x40FF0000);
            }
            if (this.showHealthText.getValue().booleanValue()) {
                String text = String.format("%.1f", Float.valueOf(currentHealth));
                int textX = x + size / 2 - TipsModule.mc.field_1772.method_1727(text) / 2;
                context.method_51433(TipsModule.mc.field_1772, text, textX, y + size + 3, TipsModule.getHealthColor(currentHealth, this.minHealth.getValue().floatValue()), this.shadowText.getValue().booleanValue());
            }
        }
        catch (Exception ignored) {
            context.method_25294(x, y, x + size, y + size, -2130771968);
            context.method_73198(x, y, size, size, -65536);
            context.method_51433(TipsModule.mc.field_1772, "!", x + size / 2 - 3, y + size / 2 - 4, -65536, true);
        }
    }

    private void playVisualRangeSound() {
        if (!TipsModule.nullCheck()) {
            TipsModule.mc.field_1687.method_55116((class_1297)TipsModule.mc.field_1724, class_3417.field_14627, class_3419.field_15248, 100.0f, 1.9f);
        }
    }

    private class_5250 deathMessage(class_1657 player, int pops) {
        class_5250 message = TipsModule.white(player == TipsModule.mc.field_1724 ? "You" : player.method_5477().getString());
        if (pops == 0) {
            return TipsModule.appendReset(message, " died.");
        }
        TipsModule.appendReset(message, " died after popping ");
        message.method_10852((class_2561)TipsModule.white(Integer.toString(pops)));
        return TipsModule.appendReset(message, pops == 1 ? " totem." : " totems.");
    }

    private class_5250 totemMessage(class_1657 player, int pops) {
        boolean self = player == TipsModule.mc.field_1724;
        class_5250 message = TipsModule.white(self ? "You" : player.method_5477().getString());
        TipsModule.appendReset(message, self || pops == 1 ? " popped " : " has popped ");
        message.method_10852((class_2561)TipsModule.white(Integer.toString(pops)));
        if (self) {
            return TipsModule.appendReset(message, " totem.");
        }
        return TipsModule.appendReset(message, " totems.");
    }

    private static class_5250 white(String text) {
        return class_2561.method_43470((String)text).method_27692(class_124.field_1068);
    }

    private static class_5250 appendReset(class_5250 component, String text) {
        component.method_10852((class_2561)class_2561.method_43470((String)text).method_27692(class_124.field_1068));
        return component;
    }

    private void sendMessage(String message, int id) {
        this.sendMessage((class_2561)class_2561.method_43470((String)message), id);
    }

    private void sendMessage(class_2561 message, int id) {
        mc.execute(() -> {
            if (!TipsModule.nullCheck()) {
                ChatUtil.sendMessage(message, SimpleSignature.fromInt(id));
            }
        });
    }

    private static int getHealthColor(float currentHealth, float minHealthThreshold) {
        if (minHealthThreshold <= 0.0f || currentHealth / minHealthThreshold <= 0.5f) {
            return -65536;
        }
        if (currentHealth / minHealthThreshold <= 0.75f) {
            return -23296;
        }
        if (currentHealth / minHealthThreshold <= 1.0f) {
            return -256;
        }
        return -16711936;
    }

    private static float lerp(float from, float to, float delta) {
        return from + (to - from) * delta;
    }

    private static int withAlpha(int rgb, int alpha) {
        return rgb & 0xFFFFFF | class_3532.method_15340((int)alpha, (int)0, (int)255) << 24;
    }

    public static enum PotionStyle {
        LEGACY,
        MODERN;

    }
}


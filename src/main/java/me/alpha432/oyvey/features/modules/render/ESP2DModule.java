/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1429
 *  net.minecraft.class_1542
 *  net.minecraft.class_1588
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_243
 *  net.minecraft.class_332
 *  net.minecraft.class_3532
 *  org.joml.Matrix4f
 *  org.joml.Vector4f
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderer;
import me.alpha432.oyvey.util.render.BillboardProjection;
import me.alpha432.oyvey.util.render.ProjectionUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class ESP2DModule
extends Module {
    public static ESP2DModule INSTANCE;
    public final Setting<BoxMode> boxMode = this.mode("BoxMode", BoxMode.Corners);
    public final Setting<ColorMode> colorMode = this.mode("ColorMode", ColorMode.Custom);
    public final Setting<Color> boxColor = this.color("BoxColor", 255, 255, 255, 255);
    public final Setting<Double> widthScale = this.num("WidthScale", Double.valueOf(1.85), Double.valueOf(0.8), Double.valueOf(2.0), 0.05);
    public final Setting<Boolean> healthBar = this.bool("HealthBar", true);
    public final Setting<HpBarMode> hpBarMode = this.mode("HpBarMode", HpBarMode.Line);
    public final Setting<Boolean> healthNumber = this.bool("HealthNumber", true);
    public final Setting<HpTextMode> hpMode = this.mode("HpMode", HpTextMode.Health);
    public final Setting<Boolean> tags = this.bool("Tags", false);
    public final Setting<Boolean> tagsBG = this.bool("TagsBackground", true);
    public final Setting<Boolean> friendColor = this.bool("FriendColor", true);
    public final Setting<Boolean> armorItems = this.bool("ArmorItems", true);
    public final Setting<Boolean> armorDur = this.bool("ArmorDurability", true);
    public final Setting<Boolean> itemTags = this.bool("ItemTags", false);
    public final Setting<Boolean> self = this.bool("Self", false);
    public final Setting<Boolean> players = this.bool("Players", true);
    public final Setting<Boolean> monsters = this.bool("Monsters", false);
    public final Setting<Boolean> animals = this.bool("Animals", false);
    public final Setting<Boolean> droppedItems = this.bool("Items", false);
    private static final DecimalFormat DF;
    private static final class_1304[] ARMOR_SLOTS;
    private static final String[] PERCENTAGES;
    private final BillboardProjection projector = new BillboardProjection();
    private final Vector4f projectedBounds = new Vector4f();
    private int frameColor;

    public ESP2DModule() {
        super("ESP2D", "High-performance 2D ESP with screen projection.", Module.Category.RENDER);
        INSTANCE = this;
        this.configureVisibility();
    }

    private void configureVisibility() {
        this.boxColor.setVisibility(v -> this.colorMode.getValue() == ColorMode.Custom);
        this.hpBarMode.setVisibility(v -> this.healthBar.getValue());
        this.healthNumber.setVisibility(v -> this.healthBar.getValue());
        this.hpMode.setVisibility(v -> this.healthBar.getValue() != false && this.healthNumber.getValue() != false);
        this.tagsBG.setVisibility(v -> this.tags.getValue());
        this.armorDur.setVisibility(v -> this.armorItems.getValue());
    }

    @Override
    @Subscribe
    public void onRender2D(Render2DEvent event) {
        boolean playersOnly;
        if (ESP2DModule.nullCheck() || ESP2DModule.mc.field_1687 == null) {
            return;
        }
        class_332 graphics = event.getContext();
        if (graphics == null) {
            return;
        }
        float tickDelta = event.getDelta();
        Matrix4f mvpMatrix = ProjectionUtil.getMVPMatrix();
        class_243 camera = ESP2DModule.mc.field_1773.method_19418().method_71156();
        float screenWidth = mc.method_22683().method_4489() / mc.method_22683().method_4495();
        float screenHeight = mc.method_22683().method_4506() / mc.method_22683().method_4495();
        float scale = this.widthScale.getValue().floatValue();
        this.frameColor = this.colorMode.getValue() == ColorMode.Rainbow ? Color.HSBtoRGB((float)(System.currentTimeMillis() % 4000L) / 4000.0f, 0.8f, 1.0f) : this.boxColor.getValue().getRGB();
        boolean bl = playersOnly = this.monsters.getValue() == false && this.animals.getValue() == false && this.droppedItems.getValue() == false;
        if (playersOnly && !this.players.getValue().booleanValue() && !this.self.getValue().booleanValue()) {
            return;
        }
        for (class_1297 entity : playersOnly ? ESP2DModule.mc.field_1687.method_18456() : ESP2DModule.mc.field_1687.method_18112()) {
            if (!this.isValidEntity(entity) || !this.projector.project(mvpMatrix, class_3532.method_16436((double)tickDelta, (double)entity.field_6014, (double)entity.method_23317()) - camera.field_1352, class_3532.method_16436((double)tickDelta, (double)entity.field_6036, (double)entity.method_23318()) - camera.field_1351, class_3532.method_16436((double)tickDelta, (double)entity.field_5969, (double)entity.method_23321()) - camera.field_1350, entity.method_17681(), entity.method_17682(), scale, screenWidth, screenHeight, this.projectedBounds)) continue;
            Vector4f screenBounds = this.projectedBounds;
            if (!this.tags.getValue().booleanValue() && !this.itemTags.getValue().booleanValue() && !BillboardProjection.intersectsScreen(screenBounds, screenWidth, screenHeight, 96.0f)) continue;
            float left = screenBounds.x;
            float top = screenBounds.y;
            float right = screenBounds.z;
            float bottom = screenBounds.w;
            float height = bottom - top;
            if (height < 6.0f) continue;
            int primaryColor = this.getEntityColor(entity);
            this.drawBoxOutline(graphics, left, top, right, bottom, primaryColor);
            if (entity instanceof class_1309) {
                class_1309 living = (class_1309)entity;
                float hp = living.method_6032();
                float maxHp = living.method_6063();
                if (this.healthBar.getValue().booleanValue()) {
                    this.drawHealthBar(graphics, left, top, bottom, hp, maxHp);
                }
                if (this.tags.getValue().booleanValue()) {
                    this.drawNameTags(graphics, living, left, top, right);
                }
                if (this.armorItems.getValue().booleanValue() && living instanceof class_1657) {
                    class_1657 player = (class_1657)living;
                    this.drawArmor(graphics, player, right, top, bottom);
                }
                if (!this.itemTags.getValue().booleanValue()) continue;
                this.drawHeldItems(graphics, living, left, bottom, right);
                continue;
            }
            if (!(entity instanceof class_1542)) continue;
            class_1542 itemEntity = (class_1542)entity;
            if (!this.tags.getValue().booleanValue()) continue;
            String itemName = itemEntity.method_6983().method_7964().getString() + " x" + itemEntity.method_6983().method_7947();
            float textWidth = this.getStringWidth(itemName);
            float centerX = (left + right) / 2.0f;
            this.drawString(graphics, itemName, centerX - textWidth / 2.0f, top - 10.0f, -1);
        }
    }

    private void drawBoxOutline(class_332 graphics, float left, float top, float right, float bottom, int color) {
        float h = bottom - top;
        int black = -1442840576;
        if (this.boxMode.getValue() == BoxMode.Box) {
            if (h > 40.0f) {
                this.drawRect(graphics, left - 1.0f, top - 1.0f, right + 1.0f, top, black);
                this.drawRect(graphics, left - 1.0f, bottom, right + 1.0f, bottom + 1.0f, black);
                this.drawRect(graphics, left - 1.0f, top, left, bottom, black);
                this.drawRect(graphics, right, top, right + 1.0f, bottom, black);
            }
            this.drawRect(graphics, left, top, right, top + 1.0f, color);
            this.drawRect(graphics, left, bottom - 1.0f, right, bottom, color);
            this.drawRect(graphics, left, top + 1.0f, left + 1.0f, bottom - 1.0f, color);
            this.drawRect(graphics, right - 1.0f, top + 1.0f, right, bottom - 1.0f, color);
        } else {
            float cw = Math.max(3.0f, (right - left) / 4.0f);
            float ch = Math.max(3.0f, (bottom - top) / 4.0f);
            this.drawRect(graphics, left, top, left + cw, top + 1.0f, color);
            this.drawRect(graphics, left, top, left + 1.0f, top + ch, color);
            this.drawRect(graphics, right - cw, top, right, top + 1.0f, color);
            this.drawRect(graphics, right - 1.0f, top, right, top + ch, color);
            this.drawRect(graphics, left, bottom - 1.0f, left + cw, bottom, color);
            this.drawRect(graphics, left, bottom - ch, left + 1.0f, bottom, color);
            this.drawRect(graphics, right - cw, bottom - 1.0f, right, bottom, color);
            this.drawRect(graphics, right - 1.0f, bottom - ch, right, bottom, color);
        }
    }

    private void drawHealthBar(class_332 graphics, float left, float top, float bottom, float hp, float maxHp) {
        float height = bottom - top;
        float percent = class_3532.method_15363((float)(hp / maxHp), (float)0.0f, (float)1.0f);
        float barHeight = height * percent;
        int hpColor = this.getHealthColor(percent);
        float barWidth = height < 50.0f ? 1.0f : 1.5f;
        float barRight = left - 2.0f;
        float barLeft = barRight - barWidth;
        this.drawRect(graphics, barLeft - 0.5f, top - 0.5f, barRight + 0.5f, bottom + 0.5f, -2013265920);
        if (this.hpBarMode.getValue() == HpBarMode.Line) {
            this.drawRect(graphics, barLeft, bottom - barHeight, barRight, bottom, hpColor);
        } else {
            float segmentGap = height / 10.0f;
            for (int i = 0; i < 10; ++i) {
                float segBottom = bottom - segmentGap * (float)i;
                float segTop = segBottom - segmentGap + 0.5f;
                if (!(hp / maxHp >= (float)(i + 1) / 10.0f)) continue;
                this.drawRect(graphics, barLeft, segTop, barRight, segBottom, hpColor);
            }
        }
        if (this.healthNumber.getValue().booleanValue() && height > 25.0f) {
            String text = this.hpMode.getValue() == HpTextMode.Health ? DF.format(hp) : PERCENTAGES[(int)(percent * 100.0f)];
            float textWidth = this.getStringWidth(text);
            float numX = barLeft - 2.0f - textWidth;
            float numY = bottom - barHeight - 4.0f;
            this.drawString(graphics, text, numX, numY, -1);
        }
    }

    private void drawNameTags(class_332 graphics, class_1309 living, float left, float top, float right) {
        Object name = living.method_5477().getString();
        if (this.friendColor.getValue().booleanValue() && living instanceof class_1657) {
            class_1657 player = (class_1657)living;
            if (OyVey.friendManager != null && OyVey.friendManager.isFriend(player)) {
                name = "\u00a7b" + (String)name;
            }
        }
        float textWidth = this.getStringWidth((String)name);
        float centerX = left + (right - left) / 2.0f;
        float textX = centerX - textWidth / 2.0f;
        float textY = top - 11.0f;
        if (this.tagsBG.getValue().booleanValue()) {
            this.drawRect(graphics, textX - 2.0f, textY - 2.0f, textX + textWidth + 2.0f, textY + 9.0f, -2013265920);
        }
        this.drawString(graphics, (String)name, textX, textY, -1);
    }

    private void drawArmor(class_332 graphics, class_1657 player, float right, float top, float bottom) {
        float boxHeight = bottom - top;
        float scale = class_3532.method_15363((float)(boxHeight / 90.0f), (float)0.35f, (float)0.75f);
        float itemStep = 16.0f * scale;
        float curY = top;
        for (class_1304 slot : ARMOR_SLOTS) {
            class_1799 stack = player.method_6118(slot);
            if (stack.method_7960()) continue;
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate(right + 2.0f, curY);
            graphics.method_51448().scale(scale, scale);
            graphics.method_51427(stack, 0, 0);
            graphics.method_51448().popMatrix();
            if (this.armorDur.getValue().booleanValue() && stack.method_7963() && boxHeight > 40.0f) {
                int maxDamage = stack.method_7936();
                int curDamage = maxDamage - stack.method_7919();
                int durPercent = (int)((float)curDamage / (float)maxDamage * 100.0f);
                String durText = PERCENTAGES[class_3532.method_15340((int)durPercent, (int)0, (int)100)];
                this.drawString(graphics, durText, right + 4.0f + itemStep, curY + itemStep / 4.0f, this.getHealthColor((float)durPercent / 100.0f));
            }
            curY += itemStep + 1.0f;
        }
    }

    private void drawHeldItems(class_332 graphics, class_1309 living, float left, float bottom, float right) {
        float w;
        class_1799 main = living.method_6047();
        class_1799 off = living.method_6079();
        String mainName = main.method_7960() ? "" : main.method_7964().getString();
        String offName = off.method_7960() ? "" : off.method_7964().getString();
        float textY = bottom + 2.0f;
        float centerX = left + (right - left) / 2.0f;
        if (!mainName.isEmpty()) {
            w = this.getStringWidth(mainName);
            this.drawString(graphics, mainName, centerX - w / 2.0f, textY, -1);
            textY += 9.0f;
        }
        if (!offName.isEmpty()) {
            w = this.getStringWidth(offName);
            this.drawString(graphics, offName, centerX - w / 2.0f, textY, -1);
        }
    }

    private void drawRect(class_332 graphics, float x1, float y1, float x2, float y2, int color) {
        RenderUtil.rect(graphics, x1, y1, x2, y2, color);
    }

    private void drawString(class_332 graphics, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) {
            return;
        }
        if (OyVey.fontManager != null && !OyVey.fontManager.useMinecraftFont()) {
            FontRenderer fr = OyVey.fontManager.renderer();
            fr.draw(graphics, text, (int)x, (int)(y + OyVey.fontManager.offset()), color, true);
            return;
        }
        graphics.method_51433(ESP2DModule.mc.field_1772, text, (int)x, (int)y, color, true);
    }

    private float getStringWidth(String text) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        if (OyVey.fontManager != null && !OyVey.fontManager.useMinecraftFont()) {
            return OyVey.fontManager.renderer().width(text);
        }
        return ESP2DModule.mc.field_1772.method_1727(text);
    }

    private boolean isValidEntity(class_1297 entity) {
        if (entity == null || !entity.method_5805()) {
            return false;
        }
        if (entity == ESP2DModule.mc.field_1724) {
            return this.self.getValue() != false && !ESP2DModule.mc.field_1690.method_31044().method_31034();
        }
        if (entity instanceof class_1657) {
            return this.players.getValue();
        }
        if (entity instanceof class_1588) {
            return this.monsters.getValue();
        }
        if (entity instanceof class_1429) {
            return this.animals.getValue();
        }
        if (entity instanceof class_1542) {
            return this.droppedItems.getValue();
        }
        return false;
    }

    private int getEntityColor(class_1297 entity) {
        if (entity instanceof class_1657) {
            class_1657 player = (class_1657)entity;
            if (OyVey.friendManager != null && OyVey.friendManager.isFriend(player)) {
                return -16718337;
            }
        }
        return this.frameColor;
    }

    private int getHealthColor(float percent) {
        return Color.HSBtoRGB(Math.max(0.0f, percent) * 0.33f, 0.9f, 1.0f);
    }

    static {
        DF = new DecimalFormat("0.0");
        ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
        PERCENTAGES = new String[101];
        for (int i = 0; i <= 100; ++i) {
            ESP2DModule.PERCENTAGES[i] = i + "%";
        }
    }

    public static enum BoxMode {
        Box,
        Corners;

    }

    public static enum ColorMode {
        Custom,
        Rainbow;

    }

    public static enum HpBarMode {
        Dot,
        Line;

    }

    public static enum HpTextMode {
        Health,
        Percent;

    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_1297
 *  net.minecraft.class_1495
 *  net.minecraft.class_1500
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1923
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2586
 *  net.minecraft.class_2595
 *  net.minecraft.class_2611
 *  net.minecraft.class_2627
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_4587$class_4665
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_1297;
import net.minecraft.class_1495;
import net.minecraft.class_1500;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2611;
import net.minecraft.class_2627;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public class TracersModule
extends Module {
    public final Setting<Boolean> item = this.bool("Item", false);
    public final Setting<Color> itemColor = this.color("ItemColor", 255, 255, 255, 100);
    public final Setting<Boolean> player = this.bool("Player", true);
    public final Setting<Color> playerColor = this.color("PlayerColor", 255, 255, 255, 100);
    public final Setting<Boolean> chest = this.bool("Chest", false);
    public final Setting<Color> chestColor = this.color("ChestColor", 255, 255, 255, 100);
    public final Setting<Boolean> enderChest = this.bool("EnderChest", false);
    public final Setting<Color> enderChestColor = this.color("EnderChestColor", 255, 100, 255, 100);
    public final Setting<Boolean> shulkerBox = this.bool("ShulkerBox", false);
    public final Setting<Color> shulkerBoxColor = this.color("ShulkerBoxColor", 15, 255, 255, 100);
    public final Setting<Boolean> donkey = this.bool("Donkey", true);
    public final Setting<Color> donkeyColor = this.color("DonkeyColor", 139, 90, 43, 100);
    public final Setting<Boolean> netherPortal = this.bool("NetherPortal", true);
    public final Setting<Color> netherPortalColor = this.color("NetherPortalColor", 150, 50, 250, 100);
    private final Set<class_2338> portals = new HashSet<class_2338>();
    private int lastScanAge = -1;

    public TracersModule() {
        super("Tracers", "Draws lines to nearby items, players and storage", Module.Category.RENDER);
        this.itemColor.setParent(this.item);
        this.itemColor.setVisibility(v -> this.item.getValue() != false && this.item.isExpanded());
        this.playerColor.setParent(this.player);
        this.playerColor.setVisibility(v -> this.player.getValue() != false && this.player.isExpanded());
        this.chestColor.setParent(this.chest);
        this.chestColor.setVisibility(v -> this.chest.getValue() != false && this.chest.isExpanded());
        this.enderChestColor.setParent(this.enderChest);
        this.enderChestColor.setVisibility(v -> this.enderChest.getValue() != false && this.enderChest.isExpanded());
        this.shulkerBoxColor.setParent(this.shulkerBox);
        this.shulkerBoxColor.setVisibility(v -> this.shulkerBox.getValue() != false && this.shulkerBox.isExpanded());
        this.donkeyColor.setParent(this.donkey);
        this.donkeyColor.setVisibility(v -> this.donkey.getValue() != false && this.donkey.isExpanded());
        this.netherPortalColor.setParent(this.netherPortal);
        this.netherPortalColor.setVisibility(v -> this.netherPortal.getValue() != false && this.netherPortal.isExpanded());
    }

    @Override
    @Subscribe
    @Oa7hExclude
    public void onRender3D(Render3DEvent event) {
        if (TracersModule.nullCheck()) {
            return;
        }
        TracersModule.mc.field_1690.method_42448().method_41748(false);
        if (this.item.getValue().booleanValue() || this.player.getValue().booleanValue() || this.donkey.getValue().booleanValue()) {
            for (class_1297 entity : TracersModule.mc.field_1687.method_18112()) {
                if (entity instanceof class_1542 && this.item.getValue().booleanValue()) {
                    this.drawLine(event, entity.method_73189(), this.itemColor.getValue());
                    continue;
                }
                if (entity instanceof class_1657 && this.player.getValue().booleanValue() && entity != TracersModule.mc.field_1724) {
                    this.drawLine(event, entity.method_73189(), this.playerColor.getValue());
                    continue;
                }
                if (!(entity instanceof class_1495) && !(entity instanceof class_1500) || !this.donkey.getValue().booleanValue()) continue;
                this.drawLine(event, entity.method_73189(), this.donkeyColor.getValue());
            }
        }
        for (class_2586 blockEntity : this.tileEntities()) {
            if (blockEntity instanceof class_2595 && this.chest.getValue().booleanValue()) {
                this.drawLine(event, class_243.method_24953((class_2382)blockEntity.method_11016()), this.chestColor.getValue());
                continue;
            }
            if (blockEntity instanceof class_2611 && this.enderChest.getValue().booleanValue()) {
                this.drawLine(event, class_243.method_24953((class_2382)blockEntity.method_11016()), this.enderChestColor.getValue());
                continue;
            }
            if (!(blockEntity instanceof class_2627) || !this.shulkerBox.getValue().booleanValue()) continue;
            this.drawLine(event, class_243.method_24953((class_2382)blockEntity.method_11016()), this.shulkerBoxColor.getValue());
        }
        if (this.netherPortal.getValue().booleanValue()) {
            if (TracersModule.mc.field_1724.field_6012 % 40 == 0 && TracersModule.mc.field_1724.field_6012 != this.lastScanAge) {
                this.lastScanAge = TracersModule.mc.field_1724.field_6012;
                this.portals.clear();
                class_2338 playerPos = TracersModule.mc.field_1724.method_24515();
                int r = 32;
                for (int x = -r; x <= r; ++x) {
                    for (int y = -r; y <= r; ++y) {
                        for (int z = -r; z <= r; ++z) {
                            class_2338 pos = playerPos.method_10069(x, y, z);
                            if (!TracersModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10316)) continue;
                            this.portals.add(pos.method_10062());
                        }
                    }
                }
            }
            for (class_2338 pos : this.portals) {
                this.drawLine(event, class_243.method_24953((class_2382)pos), this.netherPortalColor.getValue());
            }
        }
    }

    @Oa7hExclude
    private Set<class_2586> tileEntities() {
        HashSet<class_2586> result = new HashSet<class_2586>();
        int radius = Math.max(2, Math.min(TracersModule.mc.field_1690.method_38521(), 32));
        class_1923 center = TracersModule.mc.field_1724.method_31476();
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                class_2818 chunk = TracersModule.mc.field_1687.method_2935().method_2857(center.field_9181 + dx, center.field_9180 + dz, class_2806.field_12803, false);
                if (chunk == null || chunk.method_12223()) continue;
                result.addAll(chunk.method_12214().values());
            }
        }
        return result;
    }

    @Oa7hExclude
    private void drawLine(Render3DEvent event, class_243 pos, Color color) {
        float delta = event.getDelta();
        class_243 camera = TracersModule.mc.method_1561().field_4686.method_71156();
        class_243 start = camera.method_1019(class_243.method_1030((float)TracersModule.mc.field_1724.method_61414(delta), (float)TracersModule.mc.field_1724.method_61415(delta)).method_1021(0.2));
        class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27377, class_290.field_63455);
        class_4587.class_4665 pose = event.getMatrix().method_23760();
        int argb = color.getRGB();
        float nx = (float)(start.field_1352 - pos.field_1352);
        float ny = (float)(start.field_1351 - pos.field_1351);
        float nz = (float)(start.field_1350 - pos.field_1350);
        buffer.method_56824(pose, (float)(pos.field_1352 - camera.field_1352), (float)(pos.field_1351 - camera.field_1351), (float)(pos.field_1350 - camera.field_1350)).method_39415(argb).method_60831(pose, nx, ny, nz).method_75298(1.0f);
        buffer.method_56824(pose, (float)(start.field_1352 - camera.field_1352), (float)(start.field_1351 - camera.field_1351), (float)(start.field_1350 - camera.field_1350)).method_39415(argb).method_60831(pose, nx, ny, nz).method_75298(1.0f);
        Layers.lines().method_60895(buffer.method_60800());
    }
}


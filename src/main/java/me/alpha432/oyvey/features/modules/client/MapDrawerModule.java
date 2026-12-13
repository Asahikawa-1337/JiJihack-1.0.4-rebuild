/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1268
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  org.joml.Matrix4fc
 */
package me.alpha432.oyvey.features.modules.client;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.render.Layers;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1268;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import org.joml.Matrix4fc;

public final class MapDrawerModule
extends Module {
    public static MapDrawerModule INSTANCE;
    private static final Path MAP_DIRECTORY;
    private static final int MAX_PIXELS = 0x400000;
    private static final int PREVIEW_ALPHA = 72;
    public final Setting<String> mapName = this.str("MapName", "");
    public final Setting<BuildMode> buildMode = this.mode("BuildMode", BuildMode.WOOL);
    public final Setting<Boolean> colorPump = this.bool("ColorPump", true);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<Integer> placeDelay = this.num("PlaceDelay", 49, 0, 2000);
    public final Setting<Integer> previewRange = this.num("PreviewRange", 256, 16, 256);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", true);
    public final Setting<Integer> blocksPerTick = this.num("BlocksPerTick", 6, 1, 20);
    public final Setting<Boolean> chatNotice = this.bool("ChatNotice", true);
    public final Setting<Boolean> crosshairScanner = this.bool("CrosshairScanner", true);
    private MapPattern pattern;
    private String loadedName = "";
    private boolean lastColorPumpState = true;
    private class_2338 lockedAnchor;
    private class_2350 lockedFacing;
    private boolean building;
    private long nextPlaceAt;
    private boolean missingReported;
    private String lastMissingBlock = "";
    private long lastRangeWarning = 0L;
    private int totalBlocksCount = 0;
    private int currentBuiltCount = 0;
    private int ticksSinceLastCount = 0;

    public MapDrawerModule() {
        super("MapDrawer", "Previews and places image maps on a horizontal ground plane.", Module.Category.CLIENT);
        INSTANCE = this;
    }

    private BuildMode getSafeMode() {
        if (this.buildMode == null || this.buildMode.getValue() == null) {
            try {
                this.buildMode.setValue(BuildMode.WOOL);
            }
            catch (Exception exception) {
                // empty catch block
            }
            return BuildMode.WOOL;
        }
        return this.buildMode.getValue();
    }

    private void chat(String message) {
        if (!this.chatNotice.getValue().booleanValue() || MapDrawerModule.mc.field_1724 == null || MapDrawerModule.mc.field_1705 == null) {
            return;
        }
        MapDrawerModule.mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)("\u00a78[\u00a7bMapDrawer\u00a78] \u00a7r" + message)));
    }

    private void chatWarn(String message) {
        if (!this.chatNotice.getValue().booleanValue() || MapDrawerModule.mc.field_1724 == null || MapDrawerModule.mc.field_1705 == null) {
            return;
        }
        MapDrawerModule.mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)("\u00a78[\u00a7bMapDrawer\u00a78] \u00a7c" + message)));
    }

    @Override
    public void onEnable() {
        this.building = false;
        this.nextPlaceAt = 0L;
        this.pattern = null;
        this.loadedName = "";
        this.lastColorPumpState = this.colorPump.getValue();
        this.missingReported = false;
        this.lastMissingBlock = "";
        this.lastRangeWarning = 0L;
        this.totalBlocksCount = 0;
        this.currentBuiltCount = 0;
        this.ticksSinceLastCount = 0;
        this.getSafeMode();
        try {
            Files.createDirectories(MAP_DIRECTORY, new FileAttribute[0]);
        }
        catch (IOException e) {
            OyVey.LOGGER.debug("Failed to create MapDrawer directory {}", (Object)MAP_DIRECTORY, (Object)e);
        }
    }

    @Override
    public void onDisable() {
        this.building = false;
        this.pattern = null;
        this.loadedName = "";
        this.lockedAnchor = null;
        this.lockedFacing = null;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Override
    public String getDisplayInfo() {
        if (this.building) {
            return "Paint " + this.currentBuiltCount + "/" + this.totalBlocksCount;
        }
        return this.pattern == null ? null : (this.lockedAnchor == null ? "Preview" : "Locked");
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        class_2338 target;
        if (MapDrawerModule.nullCheck()) {
            return;
        }
        this.ensurePattern();
        if (!this.building || this.pattern == null || this.lockedAnchor == null) {
            return;
        }
        ++this.ticksSinceLastCount;
        if (this.ticksSinceLastCount >= 20) {
            this.ticksSinceLastCount = 0;
            this.updateProgress();
        }
        if (System.currentTimeMillis() < this.nextPlaceAt) {
            return;
        }
        int limit = this.resolveRotateMode() == AntiCheatModule.RotateMode.NONE ? this.blocksPerTick.getValue() : 1;
        int placed = 0;
        ArrayList<class_2338> placedThisTick = new ArrayList<class_2338>();
        for (int i = 0; i < limit && (target = this.findNearestWorkableTarget(placedThisTick)) != null; ++i) {
            class_2248 targetBlock = this.getTargetBlockByPos(target);
            if (targetBlock == null) continue;
            if (!this.hasBlockInInventory(targetBlock)) {
                String blockName = targetBlock.method_9518().getString();
                if (blockName.equals(this.lastMissingBlock)) break;
                this.lastMissingBlock = blockName;
                this.chatWarn("\u80cc\u5305\u7f3a\u5c11\u65b9\u5757: \u00a7e" + blockName + " \u00a7c! \u5efa\u9020\u6682\u505c\u7b49\u5f85\u8865\u8d27...");
                break;
            }
            this.lastMissingBlock = "";
            class_2350 support = this.findSupport(target);
            if (support == null) continue;
            placedThisTick.add(target);
            class_243 hit = InteractionUtil.getPlaceHitVec(target, support);
            class_2338 actionTarget = target;
            Runnable action = () -> this.place(actionTarget, support, targetBlock);
            AntiCheatModule.RotateMode resolvedRotation = this.resolveRotateMode();
            switch (resolvedRotation) {
                case C06: {
                    OyVey.rotationManager.rotateC06(Angles.pos(hit), 20, action);
                    break;
                }
                case SMOOTH: 
                case ONTICK: {
                    OyVey.rotationManager.sync(Angles.pos(hit), 20, action, resolvedRotation, this, () -> this.building && this.isCurrent(actionTarget));
                    break;
                }
                case NONE: {
                    action.run();
                }
            }
            ++placed;
        }
        if (placed > 0) {
            this.nextPlaceAt = System.currentTimeMillis() + (long)this.placeDelay.getValue().intValue();
        }
    }

    private boolean hasBlockInInventory(class_2248 block) {
        if (block == null || MapDrawerModule.mc.field_1724 == null) {
            return false;
        }
        for (int i = 0; i < MapDrawerModule.mc.field_1724.method_31548().method_5439(); ++i) {
            class_1747 bi;
            class_1792 class_17922;
            class_1799 stack = MapDrawerModule.mc.field_1724.method_31548().method_5438(i);
            if (stack == null || !((class_17922 = stack.method_7909()) instanceof class_1747) || (bi = (class_1747)class_17922).method_7711() != block) continue;
            return true;
        }
        return false;
    }

    private class_2338 findNearestWorkableTarget(List<class_2338> excludeList) {
        if (MapDrawerModule.mc.field_1724 == null || this.pattern == null || this.lockedAnchor == null) {
            return null;
        }
        class_243 playerEye = MapDrawerModule.mc.field_1724.method_33571();
        class_2338 closestReachable = null;
        double closestDistSq = Double.MAX_VALUE;
        class_2338 closestGlobalUnbuilt = null;
        double globalClosestDistSq = Double.MAX_VALUE;
        for (MapPixel pixel : this.pattern.blocks()) {
            class_2338 target = this.pixelPosition(this.lockedAnchor, this.lockedFacing, pixel.x(), pixel.y());
            if (excludeList.contains(target)) continue;
            class_2248 targetBlock = this.getTargetBlock(pixel);
            if (MapDrawerModule.mc.field_1687.method_8320(target).method_26204() == targetBlock || !MapDrawerModule.mc.field_1687.method_8320(target).method_45474()) continue;
            double distSq = playerEye.method_1025(class_243.method_24953((class_2382)target));
            if (distSq < globalClosestDistSq) {
                globalClosestDistSq = distSq;
                closestGlobalUnbuilt = target;
            }
            if (!(distSq <= 25.0) || !(distSq < closestDistSq)) continue;
            closestDistSq = distSq;
            closestReachable = target;
        }
        if (closestReachable != null) {
            return closestReachable;
        }
        if (closestGlobalUnbuilt != null) {
            long now = System.currentTimeMillis();
            if (now - this.lastRangeWarning > 3000L) {
                this.lastRangeWarning = now;
                double realDist = Math.sqrt(globalClosestDistSq);
                this.chat("\u00a7e\u7b49\u5f85\u4e2d... \u8ddd\u79bb\u4e0b\u4e00\u4e2a\u672a\u5efa\u65b9\u5757\u592a\u8fdc (\u7ea6 " + String.format("%.1f", realDist) + "\u683c)\u3002\u8bf7\u671d\u7740\u672a\u94fa\u8bbe\u7684\u5730\u65b9\u8d70\uff01");
            }
            return null;
        }
        if (this.building) {
            this.building = false;
            this.chat("\u00a7a\ud83c\udf89 \u606d\u559c\uff01\u6574\u5e45\u5730\u56fe\u753b\u5df2 100% \u5b8c\u7f8e\u5efa\u9020\u5b8c\u6bd5\uff01\u5171\u5b8c\u6210 \u00a7e" + this.totalBlocksCount + "\u00a7a \u4e2a\u65b9\u5757\u3002");
        }
        return null;
    }

    private class_2248 getTargetBlockByPos(class_2338 target) {
        if (this.pattern == null || this.lockedAnchor == null) {
            return null;
        }
        class_2350 right = this.lockedFacing.method_10170();
        int relX = (target.method_10263() - this.lockedAnchor.method_10263()) * right.method_10148() + (target.method_10260() - this.lockedAnchor.method_10260()) * right.method_10165();
        int relY = (target.method_10263() - this.lockedAnchor.method_10263()) * this.lockedFacing.method_10148() + (target.method_10260() - this.lockedAnchor.method_10260()) * this.lockedFacing.method_10165();
        int xInPattern = relX + this.pattern.width() / 2;
        int yInPattern = relY;
        if (xInPattern < 0 || xInPattern >= this.pattern.width() || yInPattern < 0 || yInPattern >= this.pattern.height()) {
            return null;
        }
        MapPixel pixel = this.pattern.pixels().get(yInPattern * this.pattern.width() + xInPattern);
        return this.getTargetBlock(pixel);
    }

    private void updateProgress() {
        if (this.pattern == null || this.lockedAnchor == null) {
            return;
        }
        int built = 0;
        for (MapPixel pixel : this.pattern.blocks()) {
            class_2338 target = this.pixelPosition(this.lockedAnchor, this.lockedFacing, pixel.x(), pixel.y());
            class_2248 targetBlock = this.getTargetBlock(pixel);
            if (MapDrawerModule.mc.field_1687.method_8320(target).method_26204() != targetBlock) continue;
            ++built;
        }
        this.currentBuiltCount = built;
        this.totalBlocksCount = this.pattern.blocks().size();
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        class_2248 targetBlock;
        class_2338 targetedPos;
        if (MapDrawerModule.nullCheck()) {
            return;
        }
        this.ensurePattern();
        if (this.pattern == null) {
            return;
        }
        class_2338 anchor = this.lockedAnchor;
        class_2350 facing = this.lockedFacing;
        if (anchor == null || facing == null) {
            anchor = this.previewAnchor();
            facing = this.previewFacing();
        }
        if (anchor == null || facing == null) {
            return;
        }
        this.renderPreview(event.getMatrix(), anchor, facing);
        if (this.crosshairScanner.getValue().booleanValue() && MapDrawerModule.mc.field_1724 != null && (targetedPos = this.getTargetedMapBlock()) != null && (targetBlock = this.getTargetBlockByPos(targetedPos)) != null) {
            String nameWithColor = this.getFormattedBlockName(targetBlock);
            MapDrawerModule.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)("\u00a7b[\u7784\u51c6\u5730\u56fe\u753b] \u00a7f\u9700\u8981\u653e\u7f6e: " + nameWithColor)), true);
            this.renderTargetHighlight(event.getMatrix(), targetedPos);
        }
    }

    private class_2338 getTargetedMapBlock() {
        class_2248 targetBlock;
        if (MapDrawerModule.mc.field_1724 == null || this.pattern == null || this.lockedAnchor == null) {
            return null;
        }
        class_243 eye = MapDrawerModule.mc.field_1724.method_33571();
        class_243 look = MapDrawerModule.mc.field_1724.method_5828(1.0f).method_1029();
        if (Math.abs(look.field_1351) < 0.01) {
            return null;
        }
        double targetY = this.lockedAnchor.method_10264();
        double t = (targetY + 0.5 - eye.field_1351) / look.field_1351;
        if (t < 0.0 || t > 10.0) {
            return null;
        }
        class_243 intersect = eye.method_1019(look.method_1021(t));
        class_2338 hitPos = class_2338.method_49637((double)intersect.field_1352, (double)targetY, (double)intersect.field_1350);
        if (this.isPosInMapBounds(hitPos) && (targetBlock = this.getTargetBlockByPos(hitPos)) != null && MapDrawerModule.mc.field_1687.method_8320(hitPos).method_26204() != targetBlock) {
            return hitPos;
        }
        return null;
    }

    private boolean isPosInMapBounds(class_2338 pos) {
        if (this.pattern == null || this.lockedAnchor == null) {
            return false;
        }
        class_2350 right = this.lockedFacing.method_10170();
        int dx = pos.method_10263() - this.lockedAnchor.method_10263();
        int dz = pos.method_10260() - this.lockedAnchor.method_10260();
        int relX = dx * right.method_10148() + dz * right.method_10165();
        int relY = dx * this.lockedFacing.method_10148() + dz * this.lockedFacing.method_10165();
        int xInPattern = relX + this.pattern.width() / 2;
        int yInPattern = relY;
        if (xInPattern < 0 || xInPattern >= this.pattern.width() || yInPattern < 0 || yInPattern >= this.pattern.height()) {
            return false;
        }
        MapPixel pixel = this.pattern.pixels().get(yInPattern * this.pattern.width() + xInPattern);
        return pixel.occupied();
    }

    private void renderTargetHighlight(class_4587 stack, class_2338 pos) {
        class_243 camera = MapDrawerModule.mc.field_1773.method_19418().method_71156();
        double x = (double)pos.method_10263() - camera.field_1352;
        double y = (double)pos.method_10264() - camera.field_1351;
        double z = (double)pos.method_10260() - camera.field_1350;
        class_4587.class_4665 pose = stack.method_23760();
        class_287 builder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        int color = 1526689280;
        float minX = (float)x - 0.005f;
        float maxX = (float)(x + 1.0) + 0.005f;
        float minY = (float)y - 0.005f;
        float maxY = (float)(y + 1.0) + 0.005f;
        float minZ = (float)z - 0.005f;
        float maxZ = (float)(z + 1.0) + 0.005f;
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, minY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), minX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, minZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, maxY, maxZ).method_39415(color);
        builder.method_22918((Matrix4fc)pose.method_23761(), maxX, minY, maxZ).method_39415(color);
        Layers.quads(true).method_60895(builder.method_60800());
    }

    private String getFormattedBlockName(class_2248 block) {
        if (block == null) {
            return "\u672a\u77e5\u65b9\u5757";
        }
        if (block == class_2246.field_10446) {
            return "\u00a7f\u767d\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10095) {
            return "\u00a76\u6a59\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10215) {
            return "\u00a7d\u54c1\u7ea2\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10294) {
            return "\u00a7b\u6de1\u84dd\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10490) {
            return "\u00a7e\u9ec4\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10028) {
            return "\u00a7a\u9ec4\u7eff\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10459) {
            return "\u00a7d\u7c89\u7ea2\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10423) {
            return "\u00a78\u7070\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10222) {
            return "\u00a77\u6de1\u7070\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10619) {
            return "\u00a73\u9752\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10259) {
            return "\u00a75\u7d2b\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10514) {
            return "\u00a79\u84dd\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10113) {
            return "\u00a76\u68d5\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10170) {
            return "\u00a72\u7eff\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10314) {
            return "\u00a7c\u7ea2\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10146) {
            return "\u00a70\u9ed1\u8272\u7f8a\u6bdb";
        }
        if (block == class_2246.field_10611) {
            return "\u00a7f\u767d\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10184) {
            return "\u00a76\u6a59\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10015) {
            return "\u00a7d\u54c1\u7ea2\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10325) {
            return "\u00a7b\u6de1\u84dd\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10143) {
            return "\u00a7e\u9ec4\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10014) {
            return "\u00a7a\u9ec4\u7eff\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10444) {
            return "\u00a7d\u7c89\u7ea2\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10349) {
            return "\u00a78\u7070\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10590) {
            return "\u00a77\u6de1\u7070\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10235) {
            return "\u00a73\u9752\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10570) {
            return "\u00a75\u7d2b\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10409) {
            return "\u00a79\u84dd\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10123) {
            return "\u00a76\u68d5\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10526) {
            return "\u00a72\u7eff\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10328) {
            return "\u00a7c\u7ea2\u8272\u9676\u74e6";
        }
        if (block == class_2246.field_10626) {
            return "\u00a70\u9ed1\u8272\u9676\u74e6";
        }
        return block.method_9518().getString();
    }

    private void renderPreview(class_4587 stack, class_2338 anchor, class_2350 facing) {
        class_243 camera = MapDrawerModule.mc.field_1773.method_19418().method_71156();
        class_2350 right = facing.method_10170();
        int range = this.previewRange.getValue();
        double relativeRight = (camera.field_1352 - (double)anchor.method_10263()) * (double)right.method_10148() + (camera.field_1350 - (double)anchor.method_10260()) * (double)right.method_10165();
        double relativeForward = (camera.field_1352 - (double)anchor.method_10263()) * (double)facing.method_10148() + (camera.field_1350 - (double)anchor.method_10260()) * (double)facing.method_10165();
        int centerX = this.pattern.width() / 2;
        int minX = Math.max(0, (int)Math.floor(relativeRight - (double)range) + centerX);
        int maxX = Math.min(this.pattern.width() - 1, (int)Math.ceil(relativeRight + (double)range) + centerX);
        int minY = Math.max(0, (int)Math.floor(relativeForward - (double)range));
        int maxY = Math.min(this.pattern.height() - 1, (int)Math.ceil(relativeForward + (double)range));
        if (minX > maxX || minY > maxY) {
            return;
        }
        class_4587.class_4665 pose = stack.method_23760();
        class_287 builder = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
        boolean hasVertices = false;
        double cameraX = camera.field_1352;
        double cameraY = camera.field_1351;
        double cameraZ = camera.field_1350;
        double topY = (double)anchor.method_10264() + 0.999 - cameraY;
        int width = this.pattern.width();
        for (int y = minY; y <= maxY; ++y) {
            int rowStart = y * width;
            for (int x = minX; x <= maxX; ++x) {
                double worldZ;
                double dz;
                MapPixel pixel = this.pattern.pixels().get(rowStart + x);
                if (!pixel.occupied()) continue;
                int centeredX = x - centerX;
                double worldX = anchor.method_10263() + right.method_10148() * centeredX + facing.method_10148() * y;
                double dx = worldX + 0.5 - cameraX;
                if (dx * dx + (dz = (worldZ = (double)(anchor.method_10260() + right.method_10165() * centeredX + facing.method_10165() * y)) + 0.5 - cameraZ) * dz > (double)range * (double)range) continue;
                int color = 0x48000000 | pixel.red() << 16 | pixel.green() << 8 | pixel.blue();
                float minWorldX = (float)(worldX - cameraX);
                float maxWorldX = minWorldX + 1.0f;
                float minWorldZ = (float)(worldZ - cameraZ);
                float maxWorldZ = minWorldZ + 1.0f;
                builder.method_22918((Matrix4fc)pose.method_23761(), minWorldX, (float)topY, minWorldZ).method_39415(color);
                builder.method_22918((Matrix4fc)pose.method_23761(), minWorldX, (float)topY, maxWorldZ).method_39415(color);
                builder.method_22918((Matrix4fc)pose.method_23761(), maxWorldX, (float)topY, maxWorldZ).method_39415(color);
                builder.method_22918((Matrix4fc)pose.method_23761(), maxWorldX, (float)topY, minWorldZ).method_39415(color);
                hasVertices = true;
            }
        }
        if (hasVertices) {
            Layers.quads(true).method_60895(builder.method_60800());
        }
    }

    private class_2248 getTargetBlock(MapPixel pixel) {
        if (this.getSafeMode() == BuildMode.WOOL) {
            return pixel.woolBlock();
        }
        return pixel.terracottaBlock();
    }

    public boolean lockPosition() {
        this.ensurePattern();
        if (this.pattern == null || MapDrawerModule.nullCheck()) {
            return false;
        }
        this.lockedAnchor = this.previewAnchor();
        this.lockedFacing = this.previewFacing();
        this.chat("\u00a77\u5df2\u9501\u5b9a\u5efa\u9020\u539f\u70b9: \u00a7f" + this.lockedAnchor.method_23854() + " \u00a77\u671d\u5411: \u00a7f" + String.valueOf(this.lockedFacing));
        this.updateProgress();
        return this.lockedAnchor != null && this.lockedFacing != null;
    }

    public void unlockPosition() {
        this.lockedAnchor = null;
        this.lockedFacing = null;
        this.building = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        this.chat("\u00a77\u5df2\u89e3\u9501\u539f\u70b9\uff0c\u9884\u89c8\u6846\u8ddf\u968f\u89c6\u89d2\u3002");
    }

    public boolean startBuilding() {
        this.ensurePattern();
        if (this.pattern == null || MapDrawerModule.nullCheck()) {
            this.chatWarn("\u672a\u52a0\u8f7d\u4efb\u4f55\u5730\u56fe\u6587\u4ef6\uff0c\u8bf7\u68c0\u67e5 MapName \u8bbe\u7f6e\uff01");
            return false;
        }
        if (this.lockedAnchor == null && !this.lockPosition()) {
            return false;
        }
        this.building = true;
        this.nextPlaceAt = 0L;
        this.lastMissingBlock = "";
        this.updateProgress();
        this.chat("\u00a7a\u5f00\u59cb\u5237\u6f06! \u6a21\u5f0f: \u00a7e" + String.valueOf((Object)this.getSafeMode()) + "\u00a7a, \u5f53\u524d\u8fdb\u5ea6: \u00a7e" + this.currentBuiltCount + "/" + this.totalBlocksCount);
        return true;
    }

    public void stopBuilding() {
        this.building = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
        this.chat("\u00a7c\u5efa\u9020\u5df2\u624b\u52a8\u7ec8\u6b62\u3002");
    }

    public boolean isBuilding() {
        return this.building;
    }

    private void ensurePattern() {
        String requested = this.mapName.getValue() == null ? "" : this.mapName.getValue().trim();
        boolean currentPumpState = this.colorPump.getValue();
        if (requested.equals(this.loadedName) && currentPumpState == this.lastColorPumpState) {
            return;
        }
        this.pattern = null;
        this.loadedName = requested;
        this.lastColorPumpState = currentPumpState;
        this.lockedAnchor = null;
        this.lockedFacing = null;
        this.building = false;
        this.missingReported = false;
        if (requested.isEmpty()) {
            return;
        }
        Path path = MAP_DIRECTORY.resolve(requested + ".map").normalize();
        if (!path.startsWith(MAP_DIRECTORY) || !Files.isRegularFile(path, new LinkOption[0])) {
            this.reportMissing(requested);
            return;
        }
        try {
            this.pattern = MapPattern.read(path, currentPumpState);
            if (this.pattern.width() * this.pattern.height() > 0x400000) {
                throw new IOException("map is too large");
            }
            this.totalBlocksCount = this.pattern.blocks().size();
            this.chat("\u00a7a\u6210\u529f\u8f7d\u5165\u5730\u56fe: \u00a7f" + requested + " \u00a77(" + this.pattern.width() + "x" + this.pattern.height() + ", \u6709\u6548\u65b9\u5757: " + this.totalBlocksCount + ")");
        }
        catch (Exception e) {
            OyVey.LOGGER.debug("Failed to read MapDrawer map {}", (Object)path, (Object)e);
            this.reportMissing(requested);
        }
    }

    private void reportMissing(String name) {
        if (this.missingReported) {
            return;
        }
        this.missingReported = true;
        this.chatWarn("\u627e\u4e0d\u5230\u5730\u56fe\u6587\u4ef6: " + name + ".map (\u8def\u5f84: .minecraft/lalahack/maps/)");
    }

    private class_2338 previewAnchor() {
        if (MapDrawerModule.mc.field_1724 == null) {
            return null;
        }
        class_2350 direction = this.previewFacing();
        return MapDrawerModule.mc.field_1724.method_24515().method_10079(direction, 3);
    }

    private class_2350 previewFacing() {
        if (MapDrawerModule.mc.field_1724 == null) {
            return class_2350.field_11043;
        }
        return class_2350.method_10150((double)MapDrawerModule.mc.field_1724.method_36454());
    }

    private class_2338 pixelPosition(class_2338 anchor, class_2350 facing, int x, int y) {
        class_2350 right = facing.method_10170();
        int centeredX = x - this.pattern.width() / 2;
        return anchor.method_10079(right, centeredX).method_10079(facing, y);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void place(class_2338 target, class_2350 support, class_2248 targetBlock) {
        if (!this.building || !this.isCurrent(target)) {
            return;
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null) {
            return;
        }
        SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> {
            class_1747 item;
            class_1792 patt0$temp;
            return stack != null && (patt0$temp = stack.method_7909()) instanceof class_1747 && (item = (class_1747)patt0$temp).method_7711() == targetBlock;
        }, mode, this);
        if (!lease.isUsable()) {
            return;
        }
        try {
            InteractionUtil.place(target, false, class_1268.field_5808, this.packetPlace.getValue(), support);
        }
        finally {
            OyVey.switchManager.revert(lease);
        }
    }

    private boolean isCurrent(class_2338 target) {
        return this.building && this.lockedAnchor != null && MapDrawerModule.mc.field_1687.method_8320(target).method_45474();
    }

    private class_2350 findSupport(class_2338 target) {
        if (InteractionUtil.getPlaceSide(target, class_2350.field_11033, 6.0) != null) {
            return class_2350.field_11033;
        }
        return InteractionUtil.getPlaceSide(target, 6.0);
    }

    private AntiCheatModule.RotateMode resolveRotateMode() {
        RotateMode mode = this.rotateMode.getValue();
        if (mode != RotateMode.DEFAULT) {
            return mode.toClientMode();
        }
        return AntiCheatModule.globalRotateMode();
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        SwitchMode mode = this.switchMode.getValue();
        if (mode != SwitchMode.DEFAULT) {
            return mode.toClientMode();
        }
        return AntiCheatModule.globalSwitchMode();
    }

    private static double[] rgbToLab(int r, int g, int b) {
        double rPercent = (double)r / 255.0;
        double gPercent = (double)g / 255.0;
        double bPercent = (double)b / 255.0;
        rPercent = rPercent > 0.04045 ? Math.pow((rPercent + 0.055) / 1.055, 2.4) : rPercent / 12.92;
        gPercent = gPercent > 0.04045 ? Math.pow((gPercent + 0.055) / 1.055, 2.4) : gPercent / 12.92;
        bPercent = bPercent > 0.04045 ? Math.pow((bPercent + 0.055) / 1.055, 2.4) : bPercent / 12.92;
        double x = (rPercent *= 100.0) * 0.4124 + (gPercent *= 100.0) * 0.3576 + (bPercent *= 100.0) * 0.1805;
        double y = rPercent * 0.2126 + gPercent * 0.7152 + bPercent * 0.0722;
        double z = rPercent * 0.0193 + gPercent * 0.1192 + bPercent * 0.9505;
        double varX = x / 95.047;
        double varY = y / 100.0;
        double varZ = z / 108.883;
        varX = varX > 0.008856 ? Math.pow(varX, 0.3333333333333333) : 7.787 * varX + 0.13793103448275862;
        varY = varY > 0.008856 ? Math.pow(varY, 0.3333333333333333) : 7.787 * varY + 0.13793103448275862;
        varZ = varZ > 0.008856 ? Math.pow(varZ, 0.3333333333333333) : 7.787 * varZ + 0.13793103448275862;
        double L = 116.0 * varY - 16.0;
        double A = 500.0 * (varX - varY);
        double B = 200.0 * (varY - varZ);
        return new double[]{L, A, B};
    }

    private static double ciede2000(double L1, double a1, double b1, double L2, double a2, double b2) {
        double h2Prime;
        double avgL = (L1 + L2) / 2.0;
        double c1 = Math.sqrt(a1 * a1 + b1 * b1);
        double c2 = Math.sqrt(a2 * a2 + b2 * b2);
        double avgC = (c1 + c2) / 2.0;
        double g = 0.5 * (1.0 - Math.sqrt(Math.pow(avgC, 7.0) / (Math.pow(avgC, 7.0) + Math.pow(25.0, 7.0))));
        double a1Prime = a1 * (1.0 + g);
        double a2Prime = a2 * (1.0 + g);
        double c1Prime = Math.sqrt(a1Prime * a1Prime + b1 * b1);
        double c2Prime = Math.sqrt(a2Prime * a2Prime + b2 * b2);
        double avgCPrime = (c1Prime + c2Prime) / 2.0;
        double h1Prime = Math.toDegrees(Math.atan2(b1, a1Prime));
        if (h1Prime < 0.0) {
            h1Prime += 360.0;
        }
        if ((h2Prime = Math.toDegrees(Math.atan2(b2, a2Prime))) < 0.0) {
            h2Prime += 360.0;
        }
        double avgHPrime = Math.abs(h1Prime - h2Prime) > 180.0 ? (h1Prime + h2Prime + 360.0) / 2.0 : (h1Prime + h2Prime) / 2.0;
        double t = 1.0 - 0.17 * Math.cos(Math.toRadians(avgHPrime - 30.0)) + 0.24 * Math.cos(Math.toRadians(2.0 * avgHPrime)) + 0.32 * Math.cos(Math.toRadians(3.0 * avgHPrime + 6.0)) - 0.2 * Math.cos(Math.toRadians(4.0 * avgHPrime - 63.0));
        double deltaHPrime = h2Prime - h1Prime;
        if (Math.abs(deltaHPrime) > 180.0) {
            deltaHPrime = h2Prime <= h1Prime ? (deltaHPrime += 360.0) : (deltaHPrime -= 360.0);
        }
        double deltaLPrime = L2 - L1;
        double deltaCPrime = c2Prime - c1Prime;
        double deltaBigHPrime = 2.0 * Math.sqrt(c1Prime * c2Prime) * Math.sin(Math.toRadians(deltaHPrime / 2.0));
        double kl = 3.0;
        double kc = 1.0;
        double kh = 1.0;
        double sl = 1.0 + 0.015 * Math.pow(avgL - 50.0, 2.0) / Math.sqrt(20.0 + Math.pow(avgL - 50.0, 2.0));
        double sc = 1.0 + 0.045 * avgCPrime;
        double sh = 1.0 + 0.015 * avgCPrime * t;
        double deltaTheta = 30.0 * Math.exp(-Math.pow((avgHPrime - 275.0) / 25.0, 2.0));
        double rc = 2.0 * Math.sqrt(Math.pow(avgCPrime, 7.0) / (Math.pow(avgCPrime, 7.0) + Math.pow(25.0, 7.0)));
        double rt = -Math.sin(Math.toRadians(2.0 * deltaTheta)) * rc;
        return Math.sqrt(Math.pow(deltaLPrime / (kl * sl), 2.0) + Math.pow(deltaCPrime / (kc * sc), 2.0) + Math.pow(deltaBigHPrime / (kh * sh), 2.0) + rt * (deltaCPrime / (kc * sc)) * (deltaBigHPrime / (kh * sh)));
    }

    private static WoolColor getClosestWoolStatic(double r, double g, double b) {
        double[] targetLab = MapDrawerModule.rgbToLab((int)r, (int)g, (int)b);
        WoolColor closest = WoolColor.WHITE;
        double minDist = Double.MAX_VALUE;
        for (WoolColor wc : WoolColor.values()) {
            double dist = MapDrawerModule.ciede2000(targetLab[0], targetLab[1], targetLab[2], wc.L, wc.A, wc.B);
            if (!(dist < minDist)) continue;
            minDist = dist;
            closest = wc;
        }
        return closest;
    }

    private static TerracottaColor getClosestTerracottaStatic(double r, double g, double b) {
        double[] targetLab = MapDrawerModule.rgbToLab((int)r, (int)g, (int)b);
        TerracottaColor closest = TerracottaColor.WHITE;
        double minDist = Double.MAX_VALUE;
        for (TerracottaColor tc : TerracottaColor.values()) {
            double dist = MapDrawerModule.ciede2000(targetLab[0], targetLab[1], targetLab[2], tc.L, tc.A, tc.B);
            if (!(dist < minDist)) continue;
            minDist = dist;
            closest = tc;
        }
        return closest;
    }

    private static int[] pumpColor(int r, int g, int b) {
        int min;
        int max = Math.max(r, Math.max(g, b));
        int delta = max - (min = Math.min(r, Math.min(g, b)));
        if (delta < 8) {
            return new int[]{r, g, b};
        }
        double saturation = (double)delta / (double)max;
        double brightness = (double)max / 255.0;
        if (brightness > 0.6 && saturation < 0.35) {
            double factor = 1.8;
            int pr = (int)Math.max(0.0, Math.min(255.0, (double)max - (double)(max - r) * factor));
            int pg = (int)Math.max(0.0, Math.min(255.0, (double)max - (double)(max - g) * factor));
            int pb = (int)Math.max(0.0, Math.min(255.0, (double)max - (double)(max - b) * factor));
            return new int[]{pr, pg, pb};
        }
        return new int[]{r, g, b};
    }

    private static double[][] cloneArray(double[][] src) {
        double[][] dst = new double[src.length][];
        for (int i = 0; i < src.length; ++i) {
            dst[i] = (double[])src[i].clone();
        }
        return dst;
    }

    private static void diffuse(double[][] r, double[][] g, double[][] b, int x, int y, int w, int h, double er, double eg, double eb) {
        MapDrawerModule.addError(r, g, b, x + 1, y, w, h, er * 7.0 / 16.0, eg * 7.0 / 16.0, eb * 7.0 / 16.0);
        MapDrawerModule.addError(r, g, b, x - 1, y + 1, w, h, er * 3.0 / 16.0, eg * 3.0 / 16.0, eb * 3.0 / 16.0);
        MapDrawerModule.addError(r, g, b, x, y + 1, w, h, er * 5.0 / 16.0, eg * 5.0 / 16.0, eb * 5.0 / 16.0);
        MapDrawerModule.addError(r, g, b, x + 1, y + 1, w, h, er * 1.0 / 16.0, eg * 1.0 / 16.0, eb * 1.0 / 16.0);
    }

    private static void addError(double[][] r, double[][] g, double[][] b, int x, int y, int w, int h, double er, double eg, double eb) {
        if (x >= 0 && x < w && y >= 0 && y < h) {
            double[] dArray = r[y];
            int n = x;
            dArray[n] = dArray[n] + er;
            double[] dArray2 = g[y];
            int n2 = x;
            dArray2[n2] = dArray2[n2] + eg;
            double[] dArray3 = b[y];
            int n3 = x;
            dArray3[n3] = dArray3[n3] + eb;
        }
    }

    static {
        MAP_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("maps");
    }

    public static enum BuildMode {
        WOOL,
        TERRACOTTA;

    }

    public static enum SwitchMode {
        DEFAULT,
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;


        AntiCheatModule.SwitchMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.SwitchMode.NORMAL;
                case 3 -> AntiCheatModule.SwitchMode.SILENT;
                case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
                case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
            };
        }
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.RotateMode.SMOOTH;
                case 3 -> AntiCheatModule.RotateMode.ONTICK;
                case 4 -> AntiCheatModule.RotateMode.C06;
                case 0, 1 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }

    private record MapPattern(int width, int height, List<MapPixel> pixels, List<MapPixel> blocks) {
        static MapPattern read(Path path, boolean useColorPump) throws IOException {
            List<String> lines = Files.readAllLines(path);
            if (lines.size() < 2 || !"MAPDRAWER 1".equals(lines.get(0).trim())) {
                throw new IOException("invalid header");
            }
            String[] size = lines.get(1).trim().split("\\s+");
            if (size.length != 2) {
                throw new IOException("invalid dimensions");
            }
            int width = Integer.parseInt(size[0]);
            int height = Integer.parseInt(size[1]);
            if (width < 1 || height < 1 || width > 2048 || height > 2048 || (long)width * (long)height > 0x400000L || lines.size() != height + 2) {
                throw new IOException("invalid dimensions");
            }
            double[][] rGrid = new double[height][width];
            double[][] gGrid = new double[height][width];
            double[][] bGrid = new double[height][width];
            boolean[][] occupied = new boolean[height][width];
            for (int y = 0; y < height; ++y) {
                String[] values = lines.get(y + 2).trim().split("\\s+");
                if (values.length != width) {
                    throw new IOException("invalid row");
                }
                for (int x = 0; x < width; ++x) {
                    long argb = Long.parseLong(values[x], 16);
                    int alpha = (int)(argb >>> 24 & 0xFFL);
                    rGrid[y][x] = argb >>> 16 & 0xFFL;
                    gGrid[y][x] = argb >>> 8 & 0xFFL;
                    bGrid[y][x] = argb & 0xFFL;
                    occupied[y][x] = alpha >= 16;
                }
            }
            class_2248[][] woolBlocks = new class_2248[height][width];
            double[][] rWool = MapDrawerModule.cloneArray(rGrid);
            double[][] gWool = MapDrawerModule.cloneArray(gGrid);
            double[][] bWool = MapDrawerModule.cloneArray(bGrid);
            for (int y = 0; y < height; ++y) {
                for (int x = 0; x < width; ++x) {
                    int[] nArray;
                    if (!occupied[y][x]) continue;
                    double pr = Math.max(0.0, Math.min(255.0, rWool[y][x]));
                    double pg = Math.max(0.0, Math.min(255.0, gWool[y][x]));
                    double pb = Math.max(0.0, Math.min(255.0, bWool[y][x]));
                    if (useColorPump) {
                        nArray = MapDrawerModule.pumpColor((int)pr, (int)pg, (int)pb);
                    } else {
                        int[] nArray2 = new int[3];
                        nArray2[0] = (int)pr;
                        nArray2[1] = (int)pg;
                        nArray = nArray2;
                        nArray2[2] = (int)pb;
                    }
                    int[] pumped = nArray;
                    WoolColor match = MapDrawerModule.getClosestWoolStatic(pumped[0], pumped[1], pumped[2]);
                    woolBlocks[y][x] = match.block;
                    double errR = pr - (double)match.r;
                    double errG = pg - (double)match.g;
                    double errB = pb - (double)match.b;
                    MapDrawerModule.diffuse(rWool, gWool, bWool, x, y, width, height, errR, errG, errB);
                }
            }
            class_2248[][] terracottaBlocks = new class_2248[height][width];
            double[][] rTerra = MapDrawerModule.cloneArray(rGrid);
            double[][] gTerra = MapDrawerModule.cloneArray(gGrid);
            double[][] bTerra = MapDrawerModule.cloneArray(bGrid);
            for (int y = 0; y < height; ++y) {
                for (int x = 0; x < width; ++x) {
                    int[] nArray;
                    if (!occupied[y][x]) continue;
                    double pr = Math.max(0.0, Math.min(255.0, rTerra[y][x]));
                    double pg = Math.max(0.0, Math.min(255.0, gTerra[y][x]));
                    double pb = Math.max(0.0, Math.min(255.0, bTerra[y][x]));
                    if (useColorPump) {
                        nArray = MapDrawerModule.pumpColor((int)pr, (int)pg, (int)pb);
                    } else {
                        int[] nArray3 = new int[3];
                        nArray3[0] = (int)pr;
                        nArray3[1] = (int)pg;
                        nArray = nArray3;
                        nArray3[2] = (int)pb;
                    }
                    int[] pumped = nArray;
                    TerracottaColor match = MapDrawerModule.getClosestTerracottaStatic(pumped[0], pumped[1], pumped[2]);
                    terracottaBlocks[y][x] = match.block;
                    double errR = pr - (double)match.r;
                    double errG = pg - (double)match.g;
                    double errB = pb - (double)match.b;
                    MapDrawerModule.diffuse(rTerra, gTerra, bTerra, x, y, width, height, errR, errG, errB);
                }
            }
            ArrayList<MapPixel> pixels = new ArrayList<MapPixel>(width * height);
            for (int y = 0; y < height; ++y) {
                for (int x = 0; x < width; ++x) {
                    pixels.add(new MapPixel(x, y, (int)rGrid[y][x], (int)gGrid[y][x], (int)bGrid[y][x], occupied[y][x], woolBlocks[y][x], terracottaBlocks[y][x]));
                }
            }
            List<MapPixel> blocks = pixels.stream().filter(MapPixel::occupied).sorted(Comparator.comparingInt(MapPixel::y).thenComparingInt(MapPixel::x)).toList();
            return new MapPattern(width, height, pixels, blocks);
        }
    }

    private record MapPixel(int x, int y, int red, int green, int blue, boolean occupied, class_2248 woolBlock, class_2248 terracottaBlock) {
    }

    private static enum WoolColor {
        WHITE(class_2246.field_10446, 233, 233, 233),
        ORANGE(class_2246.field_10095, 240, 118, 19),
        MAGENTA(class_2246.field_10215, 189, 68, 179),
        LIGHT_BLUE(class_2246.field_10294, 58, 175, 217),
        YELLOW(class_2246.field_10490, 248, 197, 39),
        LIME(class_2246.field_10028, 112, 185, 25),
        PINK(class_2246.field_10459, 237, 141, 172),
        GRAY(class_2246.field_10423, 62, 68, 71),
        LIGHT_GRAY(class_2246.field_10222, 142, 142, 134),
        CYAN(class_2246.field_10619, 21, 137, 145),
        PURPLE(class_2246.field_10259, 121, 42, 172),
        BLUE(class_2246.field_10514, 53, 57, 157),
        BROWN(class_2246.field_10113, 114, 71, 40),
        GREEN(class_2246.field_10170, 84, 109, 27),
        RED(class_2246.field_10314, 161, 39, 34),
        BLACK(class_2246.field_10146, 20, 21, 25);

        final class_2248 block;
        final int r;
        final int g;
        final int b;
        final double L;
        final double A;
        final double B;

        private WoolColor(class_2248 block, int r, int g, int b) {
            this.block = block;
            this.r = r;
            this.g = g;
            this.b = b;
            double[] lab = MapDrawerModule.rgbToLab(r, g, b);
            this.L = lab[0];
            this.A = lab[1];
            this.B = lab[2];
        }
    }

    private static enum TerracottaColor {
        WHITE(class_2246.field_10611, 209, 178, 161),
        ORANGE(class_2246.field_10184, 161, 83, 37),
        MAGENTA(class_2246.field_10015, 149, 88, 108),
        LIGHT_BLUE(class_2246.field_10325, 113, 108, 137),
        YELLOW(class_2246.field_10143, 186, 133, 35),
        LIME(class_2246.field_10014, 103, 117, 52),
        PINK(class_2246.field_10444, 161, 78, 78),
        GRAY(class_2246.field_10349, 57, 42, 36),
        LIGHT_GRAY(class_2246.field_10590, 135, 106, 97),
        CYAN(class_2246.field_10235, 86, 91, 91),
        PURPLE(class_2246.field_10570, 122, 69, 85),
        BLUE(class_2246.field_10409, 74, 59, 91),
        BROWN(class_2246.field_10123, 77, 51, 35),
        GREEN(class_2246.field_10526, 76, 83, 42),
        RED(class_2246.field_10328, 142, 60, 46),
        BLACK(class_2246.field_10626, 37, 22, 16);

        final class_2248 block;
        final int r;
        final int g;
        final int b;
        final double L;
        final double A;
        final double B;

        private TerracottaColor(class_2248 block, int r, int g, int b) {
            this.block = block;
            this.r = r;
            this.g = g;
            this.b = b;
            double[] lab = MapDrawerModule.rgbToLab(r, g, b);
            this.L = lab[0];
            this.A = lab[1];
            this.B = lab[2];
        }
    }
}


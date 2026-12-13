/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2824
 *  net.minecraft.class_2879
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2824;
import net.minecraft.class_2879;

public class SelfTrapModule
extends Module {
    public static final int ROTATION_PRIORITY = 750;
    public static SelfTrapModule INSTANCE;
    public final Setting<Boolean> head = this.bool("Head", true);
    public final Setting<Boolean> chest = this.bool("Chest", true);
    public final Setting<Boolean> feet = this.bool("Feet", true);
    public final Setting<Boolean> center = this.bool("Center", true);
    public final Setting<Boolean> helper = this.bool("Helper", true);
    public final Setting<Boolean> breakCrystal = this.bool("BreakCrystal", true);
    public final Setting<Double> range = this.num("Range", Double.valueOf(5.0), Double.valueOf(2.0), Double.valueOf(6.0), 0.1);
    public final Setting<Double> delay = this.num("Delay", Double.valueOf(50.0), Double.valueOf(0.0), Double.valueOf(500.0), 10.0);
    public final Setting<Integer> blocksPerTick = this.num("BPT", 4, 1, 10);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", true);
    public final Setting<Boolean> autoDisable = this.bool("AutoDisable", true);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.SMOOTH);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("SwingMode", SwingMode.PACKET);
    public final Setting<Boolean> render = this.bool("Render", true);
    public final Setting<Color> fillColor = this.color("FillColor", new Color(0, 150, 255, 60));
    public final Setting<Color> outlineColor = this.color("OutlineColor", new Color(0, 180, 255, 200));
    private final Timer placeTimer = new Timer();
    private final Set<class_2338> renderBlocks = new LinkedHashSet<class_2338>();
    private final Set<class_2338> pendingRotations = new LinkedHashSet<class_2338>();

    public SelfTrapModule() {
        super("SelfTrap", "Encases you in obsidian using real helper placements and auto-center.", Module.Category.COMBAT);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        this.renderBlocks.clear();
        this.pendingRotations.clear();
        this.placeTimer.reset();
        if (SelfTrapModule.nullCheck()) {
            return;
        }
        if (this.center.getValue().booleanValue()) {
            class_2338 blockPos = SelfTrapModule.mc.field_1724.method_24515();
            SelfTrapModule.mc.field_1724.method_5814((double)blockPos.method_10263() + 0.5, SelfTrapModule.mc.field_1724.method_23318(), (double)blockPos.method_10260() + 0.5);
        }
    }

    @Override
    public void onDisable() {
        this.renderBlocks.clear();
        this.pendingRotations.clear();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (SelfTrapModule.nullCheck() || SelfTrapModule.mc.field_1761 == null) {
            return;
        }
        if (!this.placeTimer.passedMs(this.delay.getValue().longValue())) {
            return;
        }
        class_2338 playerPos = SelfTrapModule.mc.field_1724.method_24515();
        List<class_2338> targets = this.getTrapTargets(playerPos);
        if (targets.isEmpty()) {
            if (this.autoDisable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        this.renderBlocks.clear();
        this.renderBlocks.addAll(targets);
        int placed = 0;
        for (class_2338 target : targets) {
            if (placed >= this.blocksPerTick.getValue()) break;
            if (!this.place(target)) continue;
            ++placed;
        }
        if (placed > 0) {
            this.placeTimer.reset();
        }
    }

    private List<class_2338> getTrapTargets(class_2338 playerPos) {
        class_2338 pos;
        class_2338 pos2;
        ArrayList<class_2338> list = new ArrayList<class_2338>();
        if (this.feet.getValue().booleanValue()) {
            for (class_2350 dir : class_2350.class_2353.field_11062) {
                pos2 = playerPos.method_10093(dir);
                if (!this.isReplaceable(pos2)) continue;
                list.add(pos2);
            }
        }
        if (this.chest.getValue().booleanValue()) {
            for (class_2350 dir : class_2350.class_2353.field_11062) {
                pos2 = playerPos.method_10084().method_10093(dir);
                if (!this.isReplaceable(pos2)) continue;
                list.add(pos2);
            }
        }
        if (this.head.getValue().booleanValue() && this.isReplaceable(pos = playerPos.method_10086(2))) {
            list.add(pos);
        }
        return list;
    }

    private boolean place(class_2338 target) {
        if (!this.pendingRotations.add(target)) {
            return false;
        }
        class_2338 placeTarget = target;
        class_2350 support = this.findSupport(placeTarget);
        if (support == null) {
            if (!this.helper.getValue().booleanValue()) {
                this.pendingRotations.remove(target);
                return false;
            }
            placeTarget = InteractionUtil.findHelperPosition(target);
            if (placeTarget == null) {
                this.pendingRotations.remove(target);
                return false;
            }
            support = this.findSupport(placeTarget);
            if (support == null) {
                this.pendingRotations.remove(target);
                return false;
            }
        }
        class_243 hit = placeTarget.method_10093(support).method_46558().method_1031((double)(-support.method_10148()) * 0.5, (double)(-support.method_10164()) * 0.5, (double)(-support.method_10165()) * 0.5);
        class_2338 finalPlaceTarget = placeTarget;
        class_2350 finalSupport = support;
        Runnable action = () -> {
            try {
                this.placeNow(finalPlaceTarget, finalSupport);
            }
            finally {
                this.pendingRotations.remove(target);
            }
        };
        switch (this.resolveRotateMode().ordinal()) {
            case 4: {
                OyVey.rotationManager.rotateC06(Angles.pos(hit), 750, action);
                break;
            }
            case 2: 
            case 3: {
                OyVey.rotationManager.sync(Angles.pos(hit), 750, action, this.resolveRotateMode().toClientMode(), this, () -> this.isReplaceable(finalPlaceTarget));
                break;
            }
            case 0: 
            case 1: {
                action.run();
            }
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void placeNow(class_2338 target, class_2350 support) {
        if (SelfTrapModule.nullCheck() || !this.isReplaceable(target)) {
            return;
        }
        if (this.breakCrystal.getValue().booleanValue()) {
            this.clearCrystalAt(target);
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null || !OyVey.switchManager.switchTo(this::isAllowedBlock, mode)) {
            return;
        }
        try {
            if (InteractionUtil.place(target, false, class_1268.field_5808, this.packetPlace.getValue(), support)) {
                this.swing(class_1268.field_5808);
            }
        }
        finally {
            OyVey.switchManager.revert();
        }
    }

    private void clearCrystalAt(class_2338 pos) {
        if (SelfTrapModule.mc.field_1687 == null || SelfTrapModule.mc.field_1724 == null) {
            return;
        }
        class_238 box = new class_238(pos);
        for (class_1511 crystal : SelfTrapModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805)) {
            SelfTrapModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)crystal, (boolean)SelfTrapModule.mc.field_1724.method_5715()));
            this.swing(class_1268.field_5808);
        }
    }

    private class_2350 findSupport(class_2338 target) {
        return InteractionUtil.getPlaceSide(target, this.range.getValue());
    }

    private boolean isReplaceable(class_2338 pos) {
        if (SelfTrapModule.mc.field_1687 == null) {
            return false;
        }
        return SelfTrapModule.mc.field_1687.method_8320(pos).method_45474();
    }

    private boolean isAllowedBlock(class_1799 stack) {
        class_1792 class_17922;
        if (stack == null || !((class_17922 = stack.method_7909()) instanceof class_1747)) {
            return false;
        }
        class_1747 item = (class_1747)class_17922;
        return item.method_7711() == class_2246.field_10540 || item.method_7711() == class_2246.field_22423 || item.method_7711() == class_2246.field_10443 || item.method_7711() == class_2246.field_38420;
    }

    private RotateMode resolveRotateMode() {
        if (this.rotateMode.getValue() != RotateMode.DEFAULT) {
            return this.rotateMode.getValue();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        if (settings == null) {
            return RotateMode.NONE;
        }
        return switch (settings.rotateMode.getValue()) {
            default -> throw new MatchException(null, null);
            case AntiCheatModule.RotateMode.SMOOTH -> RotateMode.SMOOTH;
            case AntiCheatModule.RotateMode.ONTICK -> RotateMode.ONTICK;
            case AntiCheatModule.RotateMode.C06 -> RotateMode.C06;
            case AntiCheatModule.RotateMode.NONE -> RotateMode.NONE;
        };
    }

    private AntiCheatModule.SwitchMode resolveSwitchMode() {
        if (this.switchMode.getValue() != SwitchMode.DEFAULT) {
            return this.switchMode.getValue().toClientMode();
        }
        AntiCheatModule settings = AntiCheatModule.getInstance();
        return settings == null ? AntiCheatModule.SwitchMode.NONE : settings.switchMode.getValue();
    }

    private void swing(class_1268 hand) {
        if (SelfTrapModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                SelfTrapModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                SelfTrapModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (SelfTrapModule.mc.field_1724.field_3944 == null) break;
                SelfTrapModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                SelfTrapModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    @Override
    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.render.getValue().booleanValue() || this.renderBlocks.isEmpty() || SelfTrapModule.mc.field_1687 == null) {
            return;
        }
        for (class_2338 pos : this.renderBlocks) {
            class_238 aabb = new class_238(pos);
            RenderUtil.drawBoxFilled(event.getMatrix(), aabb, this.fillColor.getValue());
            RenderUtil.drawBox(event.getMatrix(), aabb, this.outlineColor.getValue(), 1.5f);
        }
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.RotateMode.SMOOTH;
                case 3 -> AntiCheatModule.RotateMode.ONTICK;
                case 4 -> AntiCheatModule.RotateMode.C06;
                case 0, 1 -> AntiCheatModule.RotateMode.NONE;
            };
        }
    }

    public static enum SwitchMode {
        DEFAULT,
        NONE,
        NORMAL,
        SILENT,
        INVENTORY;


        private AntiCheatModule.SwitchMode toClientMode() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 2 -> AntiCheatModule.SwitchMode.NORMAL;
                case 3 -> AntiCheatModule.SwitchMode.SILENT;
                case 4 -> AntiCheatModule.SwitchMode.INVENTORY;
                case 0, 1 -> AntiCheatModule.SwitchMode.NONE;
            };
        }
    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }
}


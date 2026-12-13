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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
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
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class SurroundModule
extends Module {
    public static final int ROTATION_PRIORITY = 700;
    public final Setting<Boolean> center = this.bool("Center", false);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", false);
    public final Setting<Boolean> breakCrystal = this.bool("BreakCrystal", true);
    public final Setting<DisableMode> disable = this.mode("Disable", DisableMode.JUMP);
    public final Setting<Long> timeout = this.num("Timeout", 0L, 0L, 500L);
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    private final Timer timer = new Timer();
    private final Set<class_2338> positions = new LinkedHashSet<class_2338>();
    private final Set<class_2338> pendingRotations = new LinkedHashSet<class_2338>();
    private double startY = Double.NaN;

    public SurroundModule() {
        super("Surround", "Places blocks around the player.", Module.Category.COMBAT);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 700 : 0;
    }

    @Override
    public void onEnable() {
        this.timer.reset();
        this.positions.clear();
        this.pendingRotations.clear();
        if (SurroundModule.nullCheck()) {
            return;
        }
        this.startY = SurroundModule.mc.field_1724.method_23318();
        if (this.center.getValue().booleanValue()) {
            class_2338 blockPos = SurroundModule.mc.field_1724.method_24515();
            SurroundModule.mc.field_1724.method_5814((double)blockPos.method_10263() + 0.5, SurroundModule.mc.field_1724.method_23318(), (double)blockPos.method_10260() + 0.5);
        }
    }

    @Override
    public void onDisable() {
        this.positions.clear();
        this.pendingRotations.clear();
        this.startY = Double.NaN;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (SurroundModule.nullCheck() || SurroundModule.mc.field_1761 == null) {
            return;
        }
        if (this.disable.getValue() == DisableMode.MOVE && !Double.isNaN(this.startY) && Math.abs(SurroundModule.mc.field_1724.method_23318() - this.startY) > 0.01) {
            this.disable();
            return;
        }
        if (this.disable.getValue() == DisableMode.JUMP && !Double.isNaN(this.startY) && SurroundModule.mc.field_1724.method_23318() > this.startY + 0.01) {
            this.disable();
            return;
        }
        if (this.timeout.getValue() > 0L && this.timer.passedMs(this.timeout.getValue())) {
            this.disable();
            return;
        }
        int slot = this.findBlockSlot();
        if (slot < 0) {
            return;
        }
        this.positions.clear();
        Set<class_2338> occupied = this.getOccupiedPositions();
        for (class_2338 occupiedPos : occupied) {
            for (class_2350 direction : class_2350.class_2353.field_11062) {
                class_2338 target = occupiedPos.method_10093(direction);
                if (occupied.contains(target) || !this.isReplaceable(target)) continue;
                this.positions.add(target);
            }
        }
        if (this.positions.isEmpty()) {
            this.pendingRotations.clear();
            if (OyVey.rotationManager != null) {
                OyVey.rotationManager.cancel(this);
            }
            return;
        }
        for (class_2338 target : new ArrayList<class_2338>(this.positions)) {
            this.place(target);
        }
    }

    private void place(final class_2338 target) {
        if (!this.pendingRotations.add(target)) {
            return;
        }
        class_2338 placeTarget = target;
        class_2350 support = this.findSupport(placeTarget);
        if (support == null) {
            placeTarget = InteractionUtil.findHelperPosition(target);
            if (placeTarget == null) {
                this.pendingRotations.remove(target);
                return;
            }
            support = this.findSupport(placeTarget);
            if (support == null) {
                this.pendingRotations.remove(target);
                return;
            }
        }
        class_243 hit = placeTarget.method_10093(support).method_46558().method_1031((double)(-support.method_10148()) * 0.5, (double)(-support.method_10164()) * 0.5, (double)(-support.method_10165()) * 0.5);
        final class_2338 finalPlaceTarget = placeTarget;
        final class_2350 finalSupport = support;
        Runnable action = new Runnable(){
            final /* synthetic */ SurroundModule this$0;
            {
                this.this$0 = SurroundModule.this;
            }

            @Override
            public void run() {
                try {
                    this.this$0.placeNow(finalPlaceTarget, finalSupport);
                }
                finally {
                    this.this$0.pendingRotations.remove(target);
                }
            }
        };
        switch (this.resolveRotateMode().ordinal()) {
            case 4: {
                OyVey.rotationManager.rotateC06(Angles.pos(hit), 700, action);
                break;
            }
            case 2: 
            case 3: {
                OyVey.rotationManager.sync(Angles.pos(hit), 700, action, this.resolveRotateMode().toClientMode(), this, new BooleanSupplier(){
                    final /* synthetic */ SurroundModule this$0;
                    {
                        this.this$0 = SurroundModule.this;
                    }

                    @Override
                    public boolean getAsBoolean() {
                        return this.this$0.isReplaceable(finalPlaceTarget);
                    }
                });
                break;
            }
            case 0: 
            case 1: {
                action.run();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void placeNow(class_2338 target, class_2350 support) {
        if (SurroundModule.nullCheck() || !this.isReplaceable(target)) {
            return;
        }
        if (this.breakCrystal.getValue().booleanValue()) {
            this.clearCrystalAt(target);
        }
        AntiCheatModule.SwitchMode mode = this.resolveSwitchMode();
        if (OyVey.switchManager == null || !OyVey.switchManager.switchTo(new Predicate<class_1799>(){

            @Override
            public boolean test(class_1799 stack) {
                return SurroundModule.this.isAllowedBlock(stack);
            }
        }, mode)) {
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
        if (SurroundModule.mc.field_1687 == null || SurroundModule.mc.field_1724 == null) {
            return;
        }
        class_238 box = new class_238(pos);
        for (class_1511 crystal : SurroundModule.mc.field_1687.method_8390(class_1511.class, box, class_1297::method_5805)) {
            SurroundModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)crystal, (boolean)SurroundModule.mc.field_1724.method_5715()));
            this.swing(class_1268.field_5808);
        }
    }

    private class_2350 findSupport(class_2338 target) {
        return InteractionUtil.getPlaceSide(target, 6.0);
    }

    private boolean isReplaceable(class_2338 pos) {
        return SurroundModule.mc.field_1687.method_8320(pos).method_45474();
    }

    private int findBlockSlot() {
        for (int slot = 0; slot < 36; ++slot) {
            if (!this.isAllowedBlock(SurroundModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return slot;
        }
        return -1;
    }

    private Set<class_2338> getOccupiedPositions() {
        LinkedHashSet<class_2338> occupied = new LinkedHashSet<class_2338>();
        class_238 box = SurroundModule.mc.field_1724.method_5829();
        int minX = (int)Math.floor(box.field_1323 + 1.0E-4);
        int maxX = (int)Math.floor(box.field_1320 - 1.0E-4);
        int minZ = (int)Math.floor(box.field_1321 + 1.0E-4);
        int maxZ = (int)Math.floor(box.field_1324 - 1.0E-4);
        int y = SurroundModule.mc.field_1724.method_24515().method_10264();
        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                occupied.add(new class_2338(x, y, z));
            }
        }
        if (occupied.isEmpty()) {
            occupied.add(SurroundModule.mc.field_1724.method_24515());
        }
        return occupied;
    }

    private boolean isAllowedBlock(class_1799 stack) {
        class_1792 class_17922;
        if (stack == null || !((class_17922 = stack.method_7909()) instanceof class_1747)) {
            return false;
        }
        class_1747 item = (class_1747)class_17922;
        return item.method_7711() == class_2246.field_10540 || item.method_7711() == class_2246.field_22423 || item.method_7711() == class_2246.field_10443 || item.method_7711() == class_2246.field_47336 || item.method_7711() == class_2246.field_38420 || item.method_7711() == class_2246.field_9987;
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
        if (SurroundModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                SurroundModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                SurroundModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (SurroundModule.mc.field_1724.field_3944 == null) break;
                SurroundModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                SurroundModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    public static enum DisableMode {
        NONE,
        MOVE,
        JUMP;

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


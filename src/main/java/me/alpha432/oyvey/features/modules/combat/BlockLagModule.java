/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1511
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1665
 *  net.minecraft.class_1683
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1922
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_2596
 *  net.minecraft.class_2680
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_2828$class_2831
 *  net.minecraft.class_2879
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3965
 *  net.minecraft.class_4050
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.MoveEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1683;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2828;
import net.minecraft.class_2879;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3965;
import net.minecraft.class_4050;

public class BlockLagModule
extends Module {
    public static final int ROTATION_PRIORITY = 800;
    public final Setting<RotateMode> rotateMode = this.mode("RotateMode", RotateMode.NONE);
    public final Setting<SwitchMode> switchMode = this.mode("SwitchMode", SwitchMode.INVENTORY);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<LagBackMode> lagMode = this.mode("LagMode", LagBackMode.SMART);
    public final Setting<LagBackMode> aboveLagMode = this.mode("MoveLagMode", LagBackMode.SMART);
    public final Setting<Boolean> disable = this.bool("Disable", true);
    public final Setting<Boolean> jumpDisable = this.bool("JumpDisable", true);
    public final Setting<Long> delay = this.num("Delay", 500L, 0L, 1000L);
    public final Setting<Long> webTime = this.num("WebTime", 0L, 0L, 500L);
    public final Setting<Boolean> enderChest = this.bool("EnderChest", true);
    public final Setting<Double> cuiCanHeight = this.num("CuiCanHeight", Double.valueOf(-2.5), Double.valueOf(-10.0), Double.valueOf(10.0), 0.1);
    public final Setting<Boolean> antiLag = this.bool("AntiLag", false);
    public final Setting<Boolean> single = this.bool("SingleBlock", false);
    public final Setting<Boolean> detectMine = this.bool("DetectMining", false);
    public final Setting<Boolean> headFill = this.bool("HeadFill", true);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", true);
    public final Setting<Boolean> down = this.bool("Down", true);
    public final Setting<Boolean> noSelfPos = this.bool("NoSelfPos", false);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", false);
    public final Setting<Boolean> sound = this.bool("Sound", true);
    public final Setting<Integer> blocksPer = this.num("BlocksPer", 4, 1, 4);
    public final Setting<Boolean> breakCrystal = this.bool("Break", true);
    public final Setting<Boolean> wait = this.bool("Wait", true);
    public final Setting<Boolean> fakeMove = this.bool("FakeMove", true);
    public final Setting<Boolean> center = this.bool("AllowCenter", true);
    public final Setting<Double> preCorrect = this.num("PreCorrect", Double.valueOf(0.617), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Double> moveDis = this.num("MoveDis", Double.valueOf(0.255), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Double> moveDis2 = this.num("MoveDis2", Double.valueOf(0.16), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Double> moveCorrect2 = this.num("Correct", Double.valueOf(0.106), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Double> yOffset = this.num("YOffset", Double.valueOf(0.032), Double.valueOf(0.0), Double.valueOf(1.0), 0.001);
    public final Setting<Double> smartX = this.num("SmartXZ", Double.valueOf(2.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> smartUp = this.num("SmartUp", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> smartDown = this.num("SmartDown", Double.valueOf(0.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    public final Setting<Double> smartDistance = this.num("SmartDistance", Double.valueOf(7.0), Double.valueOf(0.0), Double.valueOf(10.0), 0.1);
    private final Timer timer = new Timer();
    private final Timer webTimer = new Timer();
    private final List<class_2338> placeQueue = new ArrayList<class_2338>();
    private boolean placing;
    private boolean above;
    private boolean switched;
    private boolean disableNextTick;
    private int movementLockTicks;

    public BlockLagModule() {
        super("BlockLag", "ForeverHack Burrow port.", Module.Category.COMBAT);
        this.jumpDisable.setVisibility(value -> this.disable.getValue() == false);
        this.delay.setVisibility(value -> this.disable.getValue() == false);
        this.wait.setVisibility(value -> this.disable.getValue());
        this.center.setParent(this.fakeMove);
        this.preCorrect.setParent(this.fakeMove);
        this.moveDis.setParent(this.fakeMove);
        this.moveDis2.setParent(this.fakeMove);
        this.moveCorrect2.setParent(this.fakeMove);
        this.yOffset.setParent(this.fakeMove);
        this.smartX.setVisibility(value -> this.usesSmartLag());
        this.smartUp.setVisibility(value -> this.usesSmartLag());
        this.smartDown.setVisibility(value -> this.usesSmartLag());
        this.smartDistance.setVisibility(value -> this.usesSmartLag());
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 800 : 0;
    }

    @Override
    public void onEnable() {
        this.placeQueue.clear();
        this.placing = false;
        this.switched = false;
        this.disableNextTick = false;
        this.movementLockTicks = 0;
    }

    @Override
    public void onDisable() {
        this.placeQueue.clear();
        this.placing = false;
        this.disableNextTick = false;
        this.movementLockTicks = 0;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        this.revertSwitch();
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (this.disableNextTick) {
            this.disable();
            return;
        }
        if (this.movementLockTicks > 0) {
            --this.movementLockTicks;
        }
        if (BlockLagModule.nullCheck() || BlockLagModule.mc.field_1761 == null || this.placing) {
            return;
        }
        if (!this.disable.getValue().booleanValue() && this.jumpDisable.getValue().booleanValue() && BlockLagModule.mc.field_1690.field_1903.method_1434()) {
            this.disable();
            return;
        }
        if (this.isInWeb()) {
            this.webTimer.reset();
            return;
        }
        if (this.usingPause.getValue().booleanValue() && BlockLagModule.mc.field_1724.method_6115()) {
            return;
        }
        if (!this.webTimer.passedMs(this.webTime.getValue())) {
            return;
        }
        if (!this.disable.getValue().booleanValue() && !this.timer.passedMs(this.delay.getValue())) {
            return;
        }
        if (!BlockLagModule.mc.field_1724.method_24828()) {
            return;
        }
        if (this.antiLag.getValue().booleanValue() && !this.hasCollision(BlockLagModule.mc.field_1724.method_24515().method_10074())) {
            return;
        }
        if (this.single.getValue().booleanValue() && this.isInsideBlock()) {
            if (this.disable.getValue().booleanValue()) {
                this.disable();
            }
            return;
        }
        this.beginBurrow();
    }

    @Subscribe
    public void onMove(MoveEvent event) {
        if (this.placing || this.movementLockTicks > 0) {
            event.setX(0.0);
            event.setZ(0.0);
        }
    }

    private void beginBurrow() {
        if (!this.hasUsableBlock()) {
            this.disable();
            return;
        }
        double offset = this.single.getValue() != false ? 0.0 : 0.3;
        class_2338 pos1 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() + 0.5, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos2 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() + 0.5, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos3 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() + 0.5, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 pos4 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() + 0.5, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 pos5 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() + 1.5, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos6 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() + 1.5, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos7 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() + 1.5, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 pos8 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() + 1.5, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 pos9 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() - 1.0, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos10 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() - 1.0, BlockLagModule.mc.field_1724.method_23321() + offset);
        class_2338 pos11 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + offset, BlockLagModule.mc.field_1724.method_23318() - 1.0, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 pos12 = BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() - offset, BlockLagModule.mc.field_1724.method_23318() - 1.0, BlockLagModule.mc.field_1724.method_23321() - offset);
        class_2338 playerPos = BlockLagModule.mc.field_1724.method_24515();
        boolean fillHead = false;
        if (!(this.canPlace(pos1) || this.canPlace(pos2) || this.canPlace(pos3) || this.canPlace(pos4))) {
            boolean downBlocked;
            boolean headBlocked = this.headFill.getValue() == false || !this.canPlace(pos5) && !this.canPlace(pos6) && !this.canPlace(pos7) && !this.canPlace(pos8);
            boolean bl = downBlocked = this.down.getValue() == false || !this.canPlace(pos9) && !this.canPlace(pos10) && !this.canPlace(pos11) && !this.canPlace(pos12);
            if (headBlocked && downBlocked) {
                if (!this.wait.getValue().booleanValue() && this.disable.getValue().booleanValue()) {
                    this.disable();
                }
                return;
            }
            fillHead = !headBlocked;
        }
        this.attackCrystals(pos1);
        this.attackCrystals(pos2);
        this.attackCrystals(pos3);
        this.attackCrystals(pos4);
        this.above = false;
        class_2338 headPos = playerPos.method_10086(2);
        if (!(fillHead || this.isCrawling() || this.isTrapped(headPos) || this.isTrapped(headPos.method_10078()) || this.isTrapped(headPos.method_10067()) || this.isTrapped(headPos.method_10072()) || this.isTrapped(headPos.method_10095()) || this.isTrapped(headPos.method_10078().method_10095()) || this.isTrapped(headPos.method_10067().method_10095()) || this.isTrapped(headPos.method_10078().method_10072()) || this.isTrapped(headPos.method_10067().method_10072()))) {
            this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 0.4199999868869781, BlockLagModule.mc.field_1724.method_23321());
            this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 0.7531999805212017, BlockLagModule.mc.field_1724.method_23321());
            this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 0.9999957640154541, BlockLagModule.mc.field_1724.method_23321());
            this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.1661092609382138, BlockLagModule.mc.field_1724.method_23321());
        } else {
            this.above = true;
            if (!this.fakeMove.getValue().booleanValue()) {
                if (!this.wait.getValue().booleanValue() && this.disable.getValue().booleanValue()) {
                    this.disable();
                }
                return;
            }
            if (!this.fakeMove()) {
                return;
            }
        }
        if (OyVey.switchManager == null || !OyVey.switchManager.switchTo(this::isBurrowBlock, this.resolveSwitchMode())) {
            return;
        }
        this.switched = OyVey.switchManager.isSwitched();
        BlockLagModule.mc.field_1724.method_18800(0.0, BlockLagModule.mc.field_1724.method_18798().field_1351, 0.0);
        this.timer.reset();
        this.placeQueue.clear();
        this.placeQueue.add(playerPos);
        this.placeQueue.add(pos1);
        this.placeQueue.add(pos2);
        this.placeQueue.add(pos3);
        this.placeQueue.add(pos4);
        if (this.down.getValue().booleanValue()) {
            this.placeQueue.add(pos9);
            this.placeQueue.add(pos10);
            this.placeQueue.add(pos11);
            this.placeQueue.add(pos12);
        }
        if (this.headFill.getValue().booleanValue() && this.above) {
            this.placeQueue.add(pos5);
            this.placeQueue.add(pos6);
            this.placeQueue.add(pos7);
            this.placeQueue.add(pos8);
        }
        this.placing = true;
        this.executeAfterRotation();
    }

    private void executeAfterRotation() {
        if (!this.isEnabled() || BlockLagModule.nullCheck()) {
            return;
        }
        Runnable batch = this::placeBatch;
        RotateMode mode = this.resolveRotateMode();
        Angles down = new Angles(BlockLagModule.mc.field_1724.method_36454(), 90.0f);
        switch (mode.ordinal()) {
            case 4: {
                OyVey.rotationManager.rotateC06(down, 800, batch);
                break;
            }
            case 2: 
            case 3: {
                OyVey.rotationManager.sync(down, 800, batch, mode.toClientMode(), this, () -> this.isEnabled() && this.placing);
                break;
            }
            case 0: 
            case 1: {
                batch.run();
            }
        }
    }

    private void placeBatch() {
        if (!this.isEnabled() || BlockLagModule.nullCheck()) {
            return;
        }
        int progress = 0;
        HashSet<class_2338> attempted = new HashSet<class_2338>();
        for (class_2338 target : this.placeQueue) {
            class_2350 support;
            if (progress >= this.blocksPer.getValue() || !attempted.add(target) || !this.canPlace(target) || (support = InteractionUtil.getPlaceSide(target, 6.0)) == null) continue;
            ++progress;
            if (this.sound.getValue().booleanValue()) {
                BlockLagModule.mc.field_1687.method_45446(target, class_3417.field_14574, class_3419.field_15245, 1.0f, 0.8f, false);
            }
            InteractionUtil.placeInSelf(target, class_1268.field_5808, this.packetPlace.getValue(), support);
        }
        this.finishBurrow();
    }

    private void finishBurrow() {
        if (!this.placing) {
            return;
        }
        this.placing = false;
        this.revertSwitch();
        this.sendLagBack(this.above ? this.aboveLagMode.getValue() : this.lagMode.getValue());
        this.movementLockTicks = 1;
        this.disableNextTick = this.disable.getValue();
    }

    private void sendLagBack(LagBackMode mode) {
        switch (mode.ordinal()) {
            case 0: {
                this.sendSmartLag();
                break;
            }
            case 1: {
                for (int i = 0; i < 20; ++i) {
                    this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1337.0, BlockLagModule.mc.field_1724.method_23321());
                }
                break;
            }
            case 2: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 2.3400880035762786, BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 4: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() - this.cuiCanHeight.getValue(), BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 3: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), -70.0, BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 5: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), -7.0, BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 6: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.9, BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 7: {
                BlockLagModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2831(-180.0f, -90.0f, false, BlockLagModule.mc.field_1724.field_5976));
                BlockLagModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2831(180.0f, 90.0f, false, BlockLagModule.mc.field_1724.field_5976));
                break;
            }
            case 8: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.16610926093821, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.170005801788139, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.2426308013947485, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 2.3400880035762786, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 2.640088003576279, BlockLagModule.mc.field_1724.method_23321());
                break;
            }
            case 9: {
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.1001, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.0605, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.0802, BlockLagModule.mc.field_1724.method_23321());
                this.sendPos(BlockLagModule.mc.field_1724.method_23317(), BlockLagModule.mc.field_1724.method_23318() + 1.1127, BlockLagModule.mc.field_1724.method_23321());
            }
        }
    }

    private void sendSmartLag() {
        class_2338 best = null;
        double bestDistance = Double.MAX_VALUE;
        for (double x = BlockLagModule.mc.field_1724.method_23317() - this.smartX.getValue(); x < BlockLagModule.mc.field_1724.method_23317() + this.smartX.getValue(); x += 1.0) {
            for (double z = BlockLagModule.mc.field_1724.method_23321() - this.smartX.getValue(); z < BlockLagModule.mc.field_1724.method_23321() + this.smartX.getValue(); z += 1.0) {
                for (double y = BlockLagModule.mc.field_1724.method_23318() - this.smartDown.getValue(); y < BlockLagModule.mc.field_1724.method_23318() + this.smartUp.getValue(); y += 1.0) {
                    class_2338 candidate = BlockLagModule.blockPos(x, y, z);
                    double distance = BlockLagModule.mc.field_1724.method_5707(candidate.method_46558());
                    double distanceFromFloor = BlockLagModule.mc.field_1724.method_5707(candidate.method_46558().method_1031(0.0, -0.5, 0.0));
                    if (!this.canMove(candidate) || !(distanceFromFloor >= this.smartDistance.getValue() * this.smartDistance.getValue()) || !(distance < bestDistance)) continue;
                    best = candidate;
                    bestDistance = distance;
                }
            }
        }
        if (best != null) {
            this.sendPos((double)best.method_10263() + 0.5, best.method_10264(), (double)best.method_10260() + 0.5);
        }
    }

    private boolean fakeMove() {
        ArrayList<class_2338> nearby = new ArrayList<class_2338>();
        for (double x : new double[]{1.0, 0.0, -1.0}) {
            for (double z : new double[]{1.0, 0.0, -1.0}) {
                nearby.add(BlockLagModule.blockPos(BlockLagModule.mc.field_1724.method_23317() + x, BlockLagModule.mc.field_1724.method_23318(), BlockLagModule.mc.field_1724.method_23321() + z));
            }
        }
        java.util.Iterator<class_2338> object = nearby.iterator();
        while (object.hasNext()) {
            class_2338 pos2 = (class_2338)object.next();
            if (!this.intersectsPlayer(pos2) || BlockLagModule.mc.field_1687.method_8320(pos2).method_45474() || this.headFill.getValue().booleanValue() && BlockLagModule.mc.field_1687.method_8320(pos2.method_10084()).method_45474()) continue;
            this.gotoPos(pos2);
            return true;
        }
        class_2338 target = this.nearest(nearby, pos -> !pos.equals((Object)BlockLagModule.mc.field_1724.method_24515()) && this.intersectsPlayer((class_2338)pos) && this.canMove((class_2338)pos));
        if (target != null) {
            this.gotoPos(target);
            return true;
        }
        target = this.nearest(nearby, pos -> !pos.equals((Object)BlockLagModule.mc.field_1724.method_24515()) && this.intersectsPlayer((class_2338)pos));
        if (target != null) {
            this.gotoPos(target);
            return true;
        }
        if (!this.center.getValue().booleanValue()) {
            return false;
        }
        List<class_2338> cardinal = List.of(BlockLagModule.mc.field_1724.method_24515().method_10078(), BlockLagModule.mc.field_1724.method_24515().method_10067(), BlockLagModule.mc.field_1724.method_24515().method_10095(), BlockLagModule.mc.field_1724.method_24515().method_10072());
        target = this.nearest(cardinal, this::canMove);
        if (target != null) {
            this.gotoPos(target);
            return true;
        }
        if (!this.wait.getValue().booleanValue() && this.disable.getValue().booleanValue()) {
            this.disable();
        }
        return false;
    }

    private class_2338 nearest(List<class_2338> positions, Predicate<class_2338> predicate) {
        class_2338 target = null;
        double distance = Double.MAX_VALUE;
        for (class_2338 pos : positions) {
            double current;
            if (!predicate.test(pos) || !((current = BlockLagModule.mc.field_1724.method_73189().method_1022(pos.method_46558().method_1031(0.0, -0.5, 0.0))) < distance)) continue;
            target = pos;
            distance = current;
        }
        return target;
    }

    private void gotoPos(class_2338 target) {
        double targetX = (double)target.method_10263() + 0.5;
        double targetZ = (double)target.method_10260() + 0.5;
        double x = BlockLagModule.mc.field_1724.method_23317();
        double z = BlockLagModule.mc.field_1724.method_23321();
        double y = BlockLagModule.mc.field_1724.method_23318() + this.yOffset.getValue();
        x = this.moveTowards(x, targetX, this.preCorrect.getValue(), false, y, z, true);
        z = this.moveTowards(z, targetZ, this.preCorrect.getValue(), false, y, x, false);
        x = this.moveTowards(x, targetX, this.moveDis.getValue(), true, y, z, true);
        z = this.moveTowards(z, targetZ, this.moveDis.getValue(), true, y, x, false);
        x = this.moveTowards(x, targetX, this.moveDis2.getValue(), true, y, z, true);
        z = this.moveTowards(z, targetZ, this.moveDis2.getValue(), true, y, x, false);
        x = this.moveTowards(x, targetX, this.moveCorrect2.getValue(), false, y, z, true);
        z = this.moveTowards(z, targetZ, this.moveCorrect2.getValue(), false, y, x, false);
    }

    private double moveTowards(double value, double target, double step, boolean repeat, double y, double other, boolean xAxis) {
        if (step <= 0.0) {
            return value;
        }
        while (Math.abs(value - target) >= step) {
            value += value > target ? -step : step;
            if (xAxis) {
                this.sendPos(value, y, other);
            } else {
                this.sendPos(other, y, value);
            }
            if (repeat) continue;
            break;
        }
        return value;
    }

    private boolean canPlace(class_2338 pos) {
        if (this.noSelfPos.getValue().booleanValue() && pos.equals((Object)BlockLagModule.mc.field_1724.method_24515())) {
            return false;
        }
        if (InteractionUtil.getPlaceSide(pos, 6.0) == null || !BlockLagModule.mc.field_1687.method_8320(pos).method_45474()) {
            return false;
        }
        if (this.detectMine.getValue().booleanValue() && this.isMining(pos)) {
            return false;
        }
        return !this.hasBlockingEntity(pos);
    }

    private boolean hasBlockingEntity(class_2338 pos) {
        for (class_1297 entity : BlockLagModule.mc.field_1687.method_8390(class_1297.class, new class_238(pos), class_1297::method_5805)) {
            if (entity == BlockLagModule.mc.field_1724 || entity instanceof class_1542 || entity instanceof class_1303 || entity instanceof class_1683 || entity instanceof class_1665 || entity instanceof class_1511 && this.breakCrystal.getValue().booleanValue()) continue;
            return true;
        }
        return false;
    }

    private void attackCrystals(class_2338 pos) {
        if (!this.breakCrystal.getValue().booleanValue()) {
            return;
        }
        for (class_1511 crystal : BlockLagModule.mc.field_1687.method_8390(class_1511.class, new class_238(pos), class_1297::method_5805)) {
            if (!(BlockLagModule.mc.field_1724.method_5858((class_1297)crystal) <= 36.0)) continue;
            BlockLagModule.mc.field_1761.method_2918((class_1657)BlockLagModule.mc.field_1724, (class_1297)crystal);
            this.swing(class_1268.field_5808);
        }
    }

    private boolean isBurrowBlock(class_1799 stack) {
        class_1792 class_17922 = stack.method_7909();
        if (!(class_17922 instanceof class_1747)) {
            return false;
        }
        class_1747 item = (class_1747)class_17922;
        return item.method_7711() == class_2246.field_10540 || this.enderChest.getValue() != false && item.method_7711() == class_2246.field_10443;
    }

    private boolean hasUsableBlock() {
        if (this.isBurrowBlock(BlockLagModule.mc.field_1724.method_31548().method_5438(BlockLagModule.mc.field_1724.method_31548().method_67532()))) {
            return true;
        }
        return switch (this.resolveSwitchMode()) {
            default -> throw new MatchException(null, null);
            case AntiCheatModule.SwitchMode.INVENTORY -> this.containsBlock(36);
            case AntiCheatModule.SwitchMode.NORMAL, AntiCheatModule.SwitchMode.SILENT -> this.containsBlock(9);
            case AntiCheatModule.SwitchMode.NONE -> false;
        };
    }

    private boolean containsBlock(int slots) {
        for (int slot = 0; slot < slots; ++slot) {
            if (!this.isBurrowBlock(BlockLagModule.mc.field_1724.method_31548().method_5438(slot))) continue;
            return true;
        }
        return false;
    }

    private boolean usesSmartLag() {
        return this.lagMode.getValue() == LagBackMode.SMART || this.aboveLagMode.getValue() == LagBackMode.SMART;
    }

    private boolean canMove(class_2338 pos) {
        return BlockLagModule.mc.field_1687.method_8320(pos).method_26215() && BlockLagModule.mc.field_1687.method_8320(pos.method_10084()).method_26215();
    }

    private boolean isTrapped(class_2338 pos) {
        return (this.hasCollision(pos) || BlockLagModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343)) && this.intersectsPlayer(pos.method_10087(2));
    }

    private boolean isInWeb() {
        class_238 box = BlockLagModule.mc.field_1724.method_5829();
        class_2338 min = BlockLagModule.blockPos(box.field_1323, box.field_1322, box.field_1321);
        class_2338 max = BlockLagModule.blockPos(box.field_1320, box.field_1325, box.field_1324);
        for (class_2338 pos : class_2338.method_10097((class_2338)min, (class_2338)max)) {
            if (!BlockLagModule.mc.field_1687.method_8320(pos).method_27852(class_2246.field_10343)) continue;
            return true;
        }
        return false;
    }

    private boolean isInsideBlock() {
        return BlockLagModule.mc.field_1687.method_20812((class_1297)BlockLagModule.mc.field_1724, BlockLagModule.mc.field_1724.method_5829()).iterator().hasNext();
    }

    private boolean isMining(class_2338 pos) {
        class_3965 hit;
        class_239 class_2392;
        return BlockLagModule.mc.field_1690.field_1886.method_1434() && (class_2392 = BlockLagModule.mc.field_1765) instanceof class_3965 && (hit = (class_3965)class_2392).method_17777().equals((Object)pos);
    }

    private boolean isCrawling() {
        return BlockLagModule.mc.field_1724.method_18376() == class_4050.field_18079 && !BlockLagModule.mc.field_1724.method_5799();
    }

    private boolean hasCollision(class_2338 pos) {
        class_2680 state = BlockLagModule.mc.field_1687.method_8320(pos);
        return !state.method_26220((class_1922)BlockLagModule.mc.field_1687, pos).method_1110();
    }

    private boolean intersectsPlayer(class_2338 pos) {
        return BlockLagModule.mc.field_1724.method_5829().method_994(new class_238(pos));
    }

    private void sendPos(double x, double y, double z) {
        BlockLagModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(x, y, z, false, BlockLagModule.mc.field_1724.field_5976));
    }

    private void revertSwitch() {
        if (this.switched && OyVey.switchManager != null) {
            OyVey.switchManager.revert();
        }
        this.switched = false;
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
        if (BlockLagModule.mc.field_1724 == null) {
            return;
        }
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                BlockLagModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                BlockLagModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                if (BlockLagModule.mc.field_1724.field_3944 == null) break;
                BlockLagModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                BlockLagModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    private static class_2338 blockPos(double x, double y, double z) {
        return class_2338.method_49637((double)x, (double)y, (double)z);
    }

    public static enum RotateMode {
        DEFAULT,
        NONE,
        SMOOTH,
        ONTICK,
        C06;


        private AntiCheatModule.RotateMode toClientMode() {
            return this == SMOOTH ? AntiCheatModule.RotateMode.SMOOTH : AntiCheatModule.RotateMode.ONTICK;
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

    public static enum LagBackMode {
        SMART,
        INVALID,
        TROLL_HACK,
        TO_VOID,
        CUI_CAN,
        TO_VOID_2,
        NORMAL,
        ROTATION,
        FLY,
        GLIDE;

    }
}


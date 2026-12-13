/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1528
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import java.util.HashSet;
import java.util.Set;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.InteractionUtil;
import me.alpha432.oyvey.util.models.Angles;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1528;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;

public class AutoWitherModule
extends Module {
    public final Setting<Integer> placeDelay = this.num("PlaceDelay", 150, 0, 1000);
    public final Setting<Integer> scanRadius = this.num("ScanRadius", 5, 2, 8);
    public final Setting<Integer> buildTimeout = this.num("BuildTimeout", 10, 3, 60);
    public final Setting<Boolean> autoName = this.bool("AutoNameTag", true);
    public final Setting<Integer> waitEntityTimeout = this.num("WaitEntityTimeout", 3500, 500, 5000);
    public final Setting<Boolean> packetPlace = this.bool("PacketPlace", false);
    public final Setting<AntiCheatModule.SwitchMode> switchMode = this.mode("SwitchMode", AntiCheatModule.SwitchMode.NORMAL);
    public final Setting<AntiCheatModule.RotateMode> rotateMode = this.mode("RotateMode", AntiCheatModule.RotateMode.NONE);
    public final Setting<Boolean> chatNotice = this.bool("ChatNotice", true);
    private State currentState = State.IDLE;
    private WitherBlueprint blueprint = null;
    private final Set<class_2338> failedBases = new HashSet<class_2338>();
    private long buildStartTime = 0L;
    private long nextActionAt = 0L;
    private long namingTimeout = 0L;
    private boolean isWaitingForRotation = false;

    public AutoWitherModule() {
        super("AutoWither", "Builds a wither with strict verification, timeout aborting, and auto-naming.", Module.Category.MISC);
    }

    @Override
    public void onEnable() {
        this.failedBases.clear();
        this.resetState();
    }

    @Override
    public void onDisable() {
        this.resetState();
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    private void resetState() {
        this.currentState = State.IDLE;
        this.blueprint = null;
        this.buildStartTime = 0L;
        this.nextActionAt = 0L;
        this.isWaitingForRotation = false;
    }

    @Override
    public String getDisplayInfo() {
        return switch (this.currentState.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> "Body...";
            case 2 -> "Heads...";
            case 3 -> "Naming...";
            case 0 -> "Waiting";
        };
    }

    private void chat(String message) {
        if (!this.chatNotice.getValue().booleanValue() || AutoWitherModule.mc.field_1724 == null) {
            return;
        }
        AutoWitherModule.mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)("\u00a78[\u00a7cAutoWither\u00a78] \u00a7f" + message)));
    }

    private String getItemName(class_1792 item) {
        if (item == class_1802.field_8067) {
            return "\u00a76\u7075\u9b42\u6c99";
        }
        if (item == class_1802.field_8791) {
            return "\u00a78\u51cb\u96f6\u9ab7\u9ac5\u5934";
        }
        if (item == class_1802.field_8448) {
            return "\u00a7b\u547d\u540d\u724c";
        }
        return "\u00a77\u672a\u77e5\u7269\u54c1";
    }

    private boolean hasItemInInventory(class_1792 item) {
        if (item == null || AutoWitherModule.mc.field_1724 == null) {
            return false;
        }
        for (int i = 0; i < AutoWitherModule.mc.field_1724.method_31548().method_5439(); ++i) {
            class_1799 stack = AutoWitherModule.mc.field_1724.method_31548().method_5438(i);
            if (stack == null || stack.method_7909() != item) continue;
            return true;
        }
        return false;
    }

    private class_2350 findSupport(class_2338 target) {
        if (InteractionUtil.getPlaceSide(target, class_2350.field_11033, 6.0) != null) {
            return class_2350.field_11033;
        }
        return InteractionUtil.getPlaceSide(target, 6.0);
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoWitherModule.nullCheck() || AutoWitherModule.mc.field_1724 == null || AutoWitherModule.mc.field_1687 == null) {
            return;
        }
        if (this.isWaitingForRotation) {
            return;
        }
        switch (this.currentState.ordinal()) {
            case 0: {
                this.scanForBase();
                break;
            }
            case 1: {
                this.processBody();
                break;
            }
            case 2: {
                this.processHeads();
                break;
            }
            case 3: {
                this.processNaming();
            }
        }
    }

    private boolean checkBuildTimeout() {
        if (this.blueprint != null && System.currentTimeMillis() - this.buildStartTime > (long)this.buildTimeout.getValue().intValue() * 1000L) {
            this.chat("\u00a7c\u5efa\u9020\u5df2\u8d85\u8fc7 " + String.valueOf(this.buildTimeout.getValue()) + " \u79d2\u672a\u5b8c\u6210\uff0c\u5df2\u653e\u5f03\u8be5\u5e95\u5ea7\u5e76\u62c9\u9ed1\uff01");
            this.failedBases.add(this.blueprint.base);
            this.resetState();
            return true;
        }
        return false;
    }

    private void processBody() {
        if (this.checkBuildTimeout()) {
            return;
        }
        if (System.currentTimeMillis() < this.nextActionAt || this.blueprint == null) {
            return;
        }
        if (this.needsPlace(this.blueprint.centerBody)) {
            this.tryPlaceBlock(this.blueprint.centerBody, class_1802.field_8067);
            return;
        }
        if (this.needsPlace(this.blueprint.leftBody)) {
            this.tryPlaceBlock(this.blueprint.leftBody, class_1802.field_8067);
            return;
        }
        if (this.needsPlace(this.blueprint.rightBody)) {
            this.tryPlaceBlock(this.blueprint.rightBody, class_1802.field_8067);
            return;
        }
        this.currentState = State.BUILDING_HEADS;
    }

    private void processHeads() {
        if (this.checkBuildTimeout()) {
            return;
        }
        if (System.currentTimeMillis() < this.nextActionAt || this.blueprint == null) {
            return;
        }
        if (this.needsPlace(this.blueprint.centerBody)) {
            if (this.autoName.getValue().booleanValue()) {
                this.currentState = State.WAITING_FOR_WITHER;
                this.namingTimeout = System.currentTimeMillis() + (long)this.waitEntityTimeout.getValue().intValue();
                this.chat("\u00a7e\u65b9\u5757\u574d\u584c\uff0c\u51cb\u96f6\u9635\u6cd5\u6fc0\u6d3b\uff01\u5bfb\u627e\u5b9e\u4f53\u4e2d...");
            } else {
                this.chat("\u00a7a\u51cb\u96f6\u53ec\u5524\u6210\u529f\uff01");
                this.resetState();
            }
            return;
        }
        if (this.needsPlace(this.blueprint.centerHead)) {
            this.tryPlaceBlock(this.blueprint.centerHead, class_1802.field_8791);
            return;
        }
        if (this.needsPlace(this.blueprint.leftHead)) {
            this.tryPlaceBlock(this.blueprint.leftHead, class_1802.field_8791);
            return;
        }
        if (this.needsPlace(this.blueprint.rightHead)) {
            this.tryPlaceBlock(this.blueprint.rightHead, class_1802.field_8791);
            return;
        }
    }

    private boolean needsPlace(class_2338 pos) {
        return AutoWitherModule.mc.field_1687.method_8320(pos).method_45474();
    }

    private void tryPlaceBlock(class_2338 pos, class_1792 itemRequired) {
        if (!this.hasItemInInventory(itemRequired)) {
            this.chat("\u00a7c\u80cc\u5305\u7f3a\u5c11: " + this.getItemName(itemRequired) + "\u00a7c\uff0c\u6682\u505c\u5e76\u7b49\u5f85...");
            return;
        }
        class_2350 support = this.findSupport(pos);
        if (support == null) {
            return;
        }
        class_243 hit = InteractionUtil.getPlaceHitVec(pos, support);
        this.isWaitingForRotation = true;
        Runnable action = () -> {
            try {
                if (OyVey.switchManager == null) {
                    return;
                }
                SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack != null && stack.method_7909() == itemRequired, this.switchMode.getValue(), this);
                if (!lease.isUsable()) {
                    return;
                }
                try {
                    InteractionUtil.place(pos, false, class_1268.field_5808, this.packetPlace.getValue(), support);
                    this.nextActionAt = System.currentTimeMillis() + (long)this.placeDelay.getValue().intValue();
                }
                finally {
                    OyVey.switchManager.revert(lease);
                }
            }
            finally {
                this.isWaitingForRotation = false;
            }
        };
        switch (this.rotateMode.getValue()) {
            case C06: {
                OyVey.rotationManager.rotateC06(Angles.pos(hit), 20, action);
                break;
            }
            case SMOOTH: 
            case ONTICK: {
                OyVey.rotationManager.sync(Angles.pos(hit), 20, action, this.rotateMode.getValue(), this, () -> this.currentState == State.BUILDING_BODY || this.currentState == State.BUILDING_HEADS);
                break;
            }
            case NONE: {
                action.run();
            }
        }
    }

    private void processNaming() {
        if (System.currentTimeMillis() > this.namingTimeout) {
            this.chat("\u00a7c\u8d85\u65f6\u672a\u627e\u5230\u51cb\u96f6\u5b9e\u4f53\uff0c\u5df2\u7ed3\u675f\u5f53\u524d\u4efb\u52a1\u3002");
            this.resetState();
            return;
        }
        if (this.blueprint == null) {
            return;
        }
        class_1528 targetWither = null;
        class_238 box = new class_238(this.blueprint.centerHead).method_1014(5.0);
        for (class_1297 entity : AutoWitherModule.mc.field_1687.method_8335(null, box)) {
            class_1528 wither;
            if (!(entity instanceof class_1528)) continue;
            targetWither = wither = (class_1528)entity;
            break;
        }
        if (targetWither != null) {
            if (!this.hasItemInInventory(class_1802.field_8448)) {
                this.chat("\u00a7e\u6ca1\u6709\u627e\u5230\u547d\u540d\u724c\uff01\u5df2\u8df3\u8fc7\u547d\u540d\u3002");
                this.resetState();
                return;
            }
            class_243 hit = targetWither.method_5829().method_1005();
            this.isWaitingForRotation = true;
            class_1528 finalTarget = targetWither;
            Runnable action = () -> {
                try {
                    if (OyVey.switchManager == null || AutoWitherModule.mc.field_1724 == null || AutoWitherModule.mc.field_1761 == null) {
                        return;
                    }
                    SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack != null && stack.method_7909() == class_1802.field_8448, this.switchMode.getValue(), this);
                    if (!lease.isUsable()) {
                        return;
                    }
                    try {
                        AutoWitherModule.mc.field_1761.method_2905((class_1657)AutoWitherModule.mc.field_1724, (class_1297)finalTarget, class_1268.field_5808);
                        AutoWitherModule.mc.field_1724.method_6104(class_1268.field_5808);
                        this.chat("\u00a7a\ud83c\udf89 \u6210\u529f\u53ec\u5524\u5e76\u547d\u540d\u4e86\u51cb\u96f6\uff01\u51c6\u5907\u8fce\u63a5\u4e0b\u4e00\u53ea\u3002");
                        this.resetState();
                    }
                    finally {
                        OyVey.switchManager.revert(lease);
                    }
                }
                finally {
                    this.isWaitingForRotation = false;
                }
            };
            switch (this.rotateMode.getValue()) {
                case C06: {
                    OyVey.rotationManager.rotateC06(Angles.pos(hit), 20, action);
                    break;
                }
                case SMOOTH: 
                case ONTICK: {
                    OyVey.rotationManager.sync(Angles.pos(hit), 20, action, this.rotateMode.getValue(), this, () -> this.currentState == State.WAITING_FOR_WITHER);
                    break;
                }
                case NONE: {
                    action.run();
                }
            }
        }
    }

    private void scanForBase() {
        if (AutoWitherModule.mc.field_1724 == null || AutoWitherModule.mc.field_1687 == null) {
            return;
        }
        class_2338 playerPos = AutoWitherModule.mc.field_1724.method_24515();
        int r = this.scanRadius.getValue();
        for (int x = -r; x <= r; ++x) {
            for (int y = -r; y <= r; ++y) {
                for (int z = -r; z <= r; ++z) {
                    class_2350.class_2351 axis;
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    if (this.failedBases.contains(pos) || AutoWitherModule.mc.field_1687.method_8320(pos).method_26204() != class_2246.field_10114 || (axis = this.findValidWitherAxis(pos)) == null) continue;
                    this.createBlueprint(pos, axis);
                    return;
                }
            }
        }
    }

    private class_2350.class_2351 findValidWitherAxis(class_2338 base) {
        if (AutoWitherModule.mc.field_1687 == null) {
            return null;
        }
        class_2338 topCenter = base.method_10084();
        if (!this.needsPlace(topCenter)) {
            return null;
        }
        if (!this.needsPlace(topCenter.method_10084())) {
            return null;
        }
        class_2338 xArm1 = topCenter.method_10078();
        class_2338 xArm2 = topCenter.method_10067();
        if (this.needsPlace(xArm1) && this.needsPlace(xArm2) && this.needsPlace(xArm1.method_10084()) && this.needsPlace(xArm2.method_10084())) {
            return class_2350.class_2351.field_11048;
        }
        class_2338 zArm1 = topCenter.method_10072();
        class_2338 zArm2 = topCenter.method_10095();
        if (this.needsPlace(zArm1) && this.needsPlace(zArm2) && this.needsPlace(zArm1.method_10084()) && this.needsPlace(zArm2.method_10084())) {
            return class_2350.class_2351.field_11051;
        }
        return null;
    }

    private void createBlueprint(class_2338 base, class_2350.class_2351 axis) {
        this.resetState();
        this.chat("\u00a7b\u9501\u5b9a\u9635\u773c\uff0c\u5f00\u59cb\u653e\u7f6e\u8eaf\u5e72...");
        class_2338 centerBody = base.method_10084();
        class_2338 leftBody = axis == class_2350.class_2351.field_11048 ? centerBody.method_10078() : centerBody.method_10072();
        class_2338 rightBody = axis == class_2350.class_2351.field_11048 ? centerBody.method_10067() : centerBody.method_10095();
        this.blueprint = new WitherBlueprint(base, centerBody, leftBody, rightBody, centerBody.method_10084(), leftBody.method_10084(), rightBody.method_10084());
        this.buildStartTime = System.currentTimeMillis();
        this.currentState = State.BUILDING_BODY;
    }

    private static enum State {
        IDLE,
        BUILDING_BODY,
        BUILDING_HEADS,
        WAITING_FOR_WITHER;

    }

    private static class WitherBlueprint {
        final class_2338 base;
        final class_2338 centerBody;
        final class_2338 leftBody;
        final class_2338 rightBody;
        final class_2338 centerHead;
        final class_2338 leftHead;
        final class_2338 rightHead;

        WitherBlueprint(class_2338 base, class_2338 centerBody, class_2338 leftBody, class_2338 rightBody, class_2338 centerHead, class_2338 leftHead, class_2338 rightHead) {
            this.base = base;
            this.centerBody = centerBody;
            this.leftBody = leftBody;
            this.rightBody = rightBody;
            this.centerHead = centerHead;
            this.leftHead = leftHead;
            this.rightHead = rightHead;
        }
    }
}


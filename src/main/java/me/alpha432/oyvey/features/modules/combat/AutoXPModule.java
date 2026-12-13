/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_2596
 *  net.minecraft.class_2879
 *  net.minecraft.class_2886
 *  net.minecraft.class_408
 *  net.minecraft.class_429
 *  net.minecraft.class_433
 *  net.minecraft.class_490
 *  net.minecraft.class_5321
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.util.EnchantmentUtil;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.models.Timer;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_2596;
import net.minecraft.class_2879;
import net.minecraft.class_2886;
import net.minecraft.class_408;
import net.minecraft.class_429;
import net.minecraft.class_433;
import net.minecraft.class_490;
import net.minecraft.class_5321;

public final class AutoXPModule
extends Module {
    public static final int ROTATION_PRIORITY = 950;
    public static AutoXPModule INSTANCE;
    public final Setting<Boolean> autoMode = this.bool("AutoMode", true);
    public final Setting<Integer> minDurability = this.num("MinDurability", 50, 1, 99);
    public final Setting<Integer> maxDurability = this.num("MaxDurability", 82, 2, 100);
    public final Setting<Boolean> rotation = this.bool("Rotation", true);
    public final Setting<Boolean> instant = this.bool("Instant", false);
    public final Setting<Boolean> onlyBroken = this.bool("OnlyBroken", true);
    public final Setting<Integer> delay = this.num("Delay", 1, 0, 5);
    public final Setting<Boolean> inventorySwap = this.bool("InventorySwap", true);
    public final Setting<SwingMode> swingMode = this.mode("Swing", SwingMode.PACKET);
    public final Setting<Boolean> usingPause = this.bool("UsingPause", false);
    public final Setting<Boolean> onlyGround = this.bool("OnlyGround", false);
    public final Setting<Boolean> autoDisable = this.bool("AutoDisable", false);
    private final Timer delayTimer = new Timer();
    private boolean throwing;
    private boolean isRepairing;
    private int exp;

    public AutoXPModule() {
        super("AutoXP", "Automatically throws XP bottles to repair mending armor.", Module.Category.COMBAT);
        INSTANCE = this;
        this.minDurability.setParent(this.autoMode);
        this.maxDurability.setParent(this.autoMode);
        this.instant.setParent(this.rotation);
        this.onlyBroken.setVisibility(v -> this.autoMode.getValue() == false);
        this.autoDisable.setVisibility(v -> this.autoMode.getValue() == false);
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == TickEvent.Pre.class ? 950 : 0;
    }

    @Override
    public void onEnable() {
        this.throwing = false;
        this.isRepairing = false;
        if (AutoXPModule.nullCheck()) {
            return;
        }
        this.exp = this.countExperienceBottles();
    }

    @Override
    public void onDisable() {
        this.throwing = false;
        this.isRepairing = false;
        if (OyVey.rotationManager != null) {
            OyVey.rotationManager.cancel(this);
        }
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoXPModule.nullCheck()) {
            return;
        }
        this.exp = this.countExperienceBottles();
        this.updateAutoModeState();
        this.throwing = this.checkThrow();
        if (!this.inventorySwap.getValue().booleanValue() || this.isInventoryContext()) {
            if (this.canThrowNow()) {
                this.exp = Math.max(0, this.exp - 1);
                this.throwExperience();
            }
            if (!this.autoMode.getValue().booleanValue() && this.autoDisable.getValue().booleanValue() && !this.throwing) {
                this.disable();
            }
        }
    }

    private void updateAutoModeState() {
        if (!this.autoMode.getValue().booleanValue()) {
            return;
        }
        int lowest = this.getLowestMendingArmorDurability();
        if (!this.isRepairing) {
            if (lowest <= this.minDurability.getValue()) {
                this.isRepairing = true;
            }
        } else if (lowest >= this.maxDurability.getValue() || lowest == 100) {
            this.isRepairing = false;
        }
    }

    private int getLowestMendingArmorDurability() {
        int lowest = 100;
        boolean hasArmor = false;
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 armor = AutoXPModule.mc.field_1724.method_6118(slot);
            if (armor.method_7960() || !armor.method_7963() || !EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9101, armor)) continue;
            hasArmor = true;
            int percent = AutoXPModule.durabilityPercent(armor);
            if (percent >= lowest) continue;
            lowest = percent;
        }
        return hasArmor ? lowest : 100;
    }

    private void throwExperience() {
        float yaw = AutoXPModule.mc.field_1724.method_36454();
        if (!this.rotation.getValue().booleanValue()) {
            this.throwExperience(yaw, AutoXPModule.mc.field_1724.method_36455());
            return;
        }
        Angles down = new Angles(yaw, 88.0f);
        Runnable action = () -> {
            if (this.canThrowNow()) {
                this.throwExperience(yaw, 88.0f);
            }
        };
        if (OyVey.rotationManager == null) {
            action.run();
        } else if (this.instant.getValue().booleanValue()) {
            OyVey.rotationManager.rotateC06(down, 950, action);
        } else {
            OyVey.rotationManager.sync(down, 950, action, AntiCheatModule.globalRotateMode(), this, this::canThrowNow);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void throwExperience(float yaw, float pitch) {
        if (AutoXPModule.nullCheck() || AutoXPModule.mc.field_1724.field_3944 == null) {
            return;
        }
        SwitchManager.Lease lease = this.acquireExperienceBottle();
        if (lease == null || !lease.isUsable()) {
            return;
        }
        try {
            AutoXPModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2886(class_1268.field_5808, 0, yaw, pitch));
            this.swing(class_1268.field_5808);
            this.delayTimer.reset();
        }
        finally {
            if (OyVey.switchManager != null) {
                OyVey.switchManager.revert(lease);
            }
        }
    }

    private SwitchManager.Lease acquireExperienceBottle() {
        SwitchManager.Lease lease;
        if (OyVey.switchManager == null) {
            return null;
        }
        if (this.inventorySwap.getValue().booleanValue() && this.findExperienceBottle(0, 36) != -1 && (lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8287), AntiCheatModule.SwitchMode.INVENTORY, this)).isUsable()) {
            return lease;
        }
        if (this.findExperienceBottle(0, 9) != -1) {
            return OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_8287), AntiCheatModule.SwitchMode.SILENT, this);
        }
        return null;
    }

    private boolean checkThrow() {
        boolean hasBottle;
        if (!this.isEnabled() || AutoXPModule.nullCheck()) {
            return false;
        }
        if (AutoXPModule.mc.field_1755 != null) {
            return false;
        }
        if (this.usingPause.getValue().booleanValue() && AutoXPModule.mc.field_1724.method_6115()) {
            return false;
        }
        boolean bl = hasBottle = this.findExperienceBottle(0, 9) != -1 || this.inventorySwap.getValue() != false && this.findExperienceBottle(0, 36) != -1;
        if (!hasBottle) {
            if (this.autoMode.getValue().booleanValue()) {
                this.isRepairing = false;
            }
            return false;
        }
        if (this.autoMode.getValue().booleanValue()) {
            return this.isRepairing;
        }
        if (!this.onlyBroken.getValue().booleanValue()) {
            return true;
        }
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 armor = AutoXPModule.mc.field_1724.method_6118(slot);
            if (armor.method_7960() || AutoXPModule.durabilityPercent(armor) >= 100 || !EnchantmentUtil.has((class_5321<class_1887>)class_1893.field_9101, armor)) continue;
            return true;
        }
        return false;
    }

    private boolean canThrowNow() {
        return this.isEnabled() && this.checkThrow() && this.delayTimer.passedMs((long)this.delay.getValue().intValue() * 20L) && (this.onlyGround.getValue() == false || AutoXPModule.mc.field_1724.method_24828());
    }

    private boolean isInventoryContext() {
        return AutoXPModule.mc.field_1755 == null || AutoXPModule.mc.field_1755 instanceof class_429 || AutoXPModule.mc.field_1755 instanceof class_408 || AutoXPModule.mc.field_1755 instanceof class_490 || AutoXPModule.mc.field_1755 instanceof OyVeyGui || AutoXPModule.mc.field_1755 instanceof class_433;
    }

    private int countExperienceBottles() {
        if (AutoXPModule.mc.field_1724 == null) {
            return 0;
        }
        int count = AutoXPModule.mc.field_1724.method_6079().method_31574(class_1802.field_8287) ? AutoXPModule.mc.field_1724.method_6079().method_7947() : 0;
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = AutoXPModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8287)) continue;
            count += stack.method_7947();
        }
        return count;
    }

    private int findExperienceBottle(int from, int to) {
        if (AutoXPModule.mc.field_1724 == null) {
            return -1;
        }
        for (int slot = from; slot < to; ++slot) {
            if (!AutoXPModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8287)) continue;
            return slot;
        }
        return -1;
    }

    private static int durabilityPercent(class_1799 stack) {
        if (!stack.method_7963() || stack.method_7936() <= 0) {
            return 100;
        }
        if (stack.method_7919() == stack.method_7936()) {
            return 100;
        }
        return (int)((double)(stack.method_7936() - stack.method_7919()) / Math.max(0.1, (double)stack.method_7936()) * 100.0);
    }

    private void swing(class_1268 hand) {
        switch (this.swingMode.getValue().ordinal()) {
            case 4: {
                break;
            }
            case 1: {
                AutoXPModule.mc.field_1724.method_6104(class_1268.field_5808);
                break;
            }
            case 2: {
                AutoXPModule.mc.field_1724.method_6104(class_1268.field_5810);
                break;
            }
            case 3: {
                AutoXPModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(hand));
                break;
            }
            case 0: {
                AutoXPModule.mc.field_1724.method_6104(hand);
            }
        }
    }

    @Override
    public String getInfo() {
        if (this.autoMode.getValue().booleanValue()) {
            return this.isRepairing ? "Mending" : "Idle";
        }
        return String.valueOf(this.exp);
    }

    @Override
    public String getDisplayInfo() {
        return this.getInfo();
    }

    public boolean isThrow() {
        return this.throwing;
    }

    public static enum SwingMode {
        AUTO,
        MAIN,
        OFF,
        PACKET,
        NONE;

    }
}


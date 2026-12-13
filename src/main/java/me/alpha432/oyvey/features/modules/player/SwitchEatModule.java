/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_1268
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2739
 *  net.minecraft.class_2940
 *  net.minecraft.class_2943
 *  net.minecraft.class_2945$class_7834
 *  net.minecraft.class_3489
 */
package me.alpha432.oyvey.features.modules.player;

import bichi.event.system.Subscribe;
import java.lang.reflect.Field;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2739;
import net.minecraft.class_2940;
import net.minecraft.class_2943;
import net.minecraft.class_2945;
import net.minecraft.class_3489;

public class SwitchEatModule
extends Module {
    public static SwitchEatModule INSTANCE;
    public final Setting<Boolean> sword = this.bool("Sword", true);
    public final Setting<Boolean> mace = this.bool("Mace", true);
    public final Setting<Boolean> pickAxe = this.bool("PickAxe", true);
    public final Setting<Boolean> crystal = this.bool("Crystal", true);
    public final Setting<Boolean> totem = this.bool("Totem", true);
    public final Setting<Boolean> antiFakeEat = this.bool("AntiFakeEat", false);
    private int originalSlot = -1;
    private boolean switched;
    private int eatingSlot = -1;
    private int initialAppleCount = -1;
    private long lastEatFinishTime = 0L;
    private static int LIVING_FLAGS_ID;

    public SwitchEatModule() {
        super("SwitchEat", "Temporarily switches selected combat tools to a golden apple with precise Anti-Fake-Eat.", Module.Category.PLAYER);
        INSTANCE = this;
    }

    @Override
    public void onTick() {
        if (SwitchEatModule.nullCheck()) {
            this.restore();
            return;
        }
        if (this.switched) {
            if (SwitchEatModule.mc.field_1724.method_6115() && SwitchEatModule.mc.field_1724.method_6048() >= 31) {
                this.lastEatFinishTime = System.currentTimeMillis();
            }
            this.updateActiveSwitch();
        }
    }

    @Override
    public void onDisable() {
        this.restore();
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_2739 dataPacket;
        if (!(this.isEnabled() && this.antiFakeEat.getValue().booleanValue() && this.switched && SwitchEatModule.mc.field_1724 != null)) {
            return;
        }
        if (!SwitchEatModule.mc.field_1724.method_6115()) {
            return;
        }
        class_2596<?> packet = event.getPacket();
        if (packet instanceof class_2739 && (dataPacket = (class_2739)packet).comp_1127() == SwitchEatModule.mc.field_1724.method_5628()) {
            for (class_2945.class_7834 item : dataPacket.comp_1128()) {
                class_1799 stack;
                Byte flags;
                boolean serverUsingItem;
                Object object;
                if (item.comp_1115() != LIVING_FLAGS_ID || !((object = item.comp_1117()) instanceof Byte) || (serverUsingItem = ((flags = (Byte)object) & 1) != 0) || !SwitchEatModule.mc.field_1724.method_6115()) continue;
                if (System.currentTimeMillis() - this.lastEatFinishTime < 1000L) {
                    return;
                }
                int currentCount = 0;
                if (this.eatingSlot >= 0 && this.eatingSlot < 9 && SwitchEatModule.isGoldenApple(stack = SwitchEatModule.mc.field_1724.method_31548().method_5438(this.eatingSlot))) {
                    currentCount = stack.method_7947();
                }
                if (this.initialAppleCount > 0 && currentCount < this.initialAppleCount) {
                    this.initialAppleCount = currentCount;
                    return;
                }
                int usedTicks = SwitchEatModule.mc.field_1724.method_6048();
                if (usedTicks >= 28) continue;
                this.triggerFakeEatRestart();
                return;
            }
        }
    }

    private void triggerFakeEatRestart() {
        if (!this.switched || SwitchEatModule.mc.field_1724 == null) {
            return;
        }
        mc.execute(() -> {
            if (SwitchEatModule.mc.field_1724 == null) {
                return;
            }
            if (SwitchEatModule.mc.field_1705 != null && SwitchEatModule.mc.field_1705.method_1743() != null) {
                SwitchEatModule.mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)"Detected FakeEat!\uff01\uff01  Restart\uff01").method_27692(class_124.field_1061));
            }
            SwitchEatModule.mc.field_1724.method_6021();
            SwitchEatModule.mc.field_1752 = 0;
            if (!SwitchEatModule.mc.field_1690.field_1904.method_1434()) {
                this.restore();
            }
        });
    }

    public static boolean isEating() {
        return INSTANCE != null && INSTANCE.isEnabled() && SwitchEatModule.INSTANCE.switched;
    }

    public static boolean tryStartEating() {
        SwitchEatModule module = INSTANCE;
        return module != null && module.isEnabled() && module.startEating();
    }

    private boolean startEating() {
        if (SwitchEatModule.nullCheck() || SwitchEatModule.mc.field_1761 == null || SwitchEatModule.mc.field_1761.method_2923() || SwitchEatModule.mc.field_1724.method_3144()) {
            return false;
        }
        if (this.switched || SwitchEatModule.isGoldenApple(SwitchEatModule.mc.field_1724.method_6079()) || !this.canSwitchFrom(SwitchEatModule.mc.field_1724.method_6047())) {
            return false;
        }
        int appleSlot = SwitchEatModule.findGoldenApple();
        if (appleSlot == -1) {
            return false;
        }
        this.originalSlot = SwitchEatModule.mc.field_1724.method_31548().method_67532();
        this.switched = true;
        this.eatingSlot = appleSlot;
        this.initialAppleCount = SwitchEatModule.mc.field_1724.method_31548().method_5438(appleSlot).method_7947();
        this.selectSlot(appleSlot);
        SwitchEatModule.mc.field_1752 = 4;
        SwitchEatModule.mc.field_1761.method_2919((class_1657)SwitchEatModule.mc.field_1724, class_1268.field_5808);
        return true;
    }

    private void updateActiveSwitch() {
        if (!SwitchEatModule.mc.field_1690.field_1904.method_1434()) {
            this.restore();
            return;
        }
        if (SwitchEatModule.isGoldenApple(SwitchEatModule.mc.field_1724.method_6047())) {
            return;
        }
        int appleSlot = SwitchEatModule.findGoldenApple();
        if (appleSlot == -1) {
            this.restore();
        } else {
            this.selectSlot(appleSlot);
            this.eatingSlot = appleSlot;
            this.initialAppleCount = SwitchEatModule.mc.field_1724.method_31548().method_5438(appleSlot).method_7947();
        }
    }

    private boolean canSwitchFrom(class_1799 stack) {
        return this.sword.getValue() != false && stack.method_31573(class_3489.field_42611) || this.mace.getValue() != false && stack.method_31574(class_1802.field_49814) || this.pickAxe.getValue() != false && stack.method_31573(class_3489.field_42614) || this.crystal.getValue() != false && stack.method_31574(class_1802.field_8301) || this.totem.getValue() != false && stack.method_31574(class_1802.field_8288);
    }

    public static int findGoldenApple() {
        int slot;
        if (SwitchEatModule.mc.field_1724 == null) {
            return -1;
        }
        for (slot = 0; slot < 9; ++slot) {
            class_1799 stack = SwitchEatModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8367)) continue;
            return slot;
        }
        for (slot = 0; slot < 9; ++slot) {
            if (!SwitchEatModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8463)) continue;
            return slot;
        }
        return -1;
    }

    public static boolean isGoldenApple(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return false;
        }
        return stack.method_31574(class_1802.field_8367) || stack.method_31574(class_1802.field_8463);
    }

    public void selectSlot(int slot) {
        if (SwitchEatModule.mc.field_1724.method_31548().method_67532() == slot) {
            return;
        }
        SwitchEatModule.mc.field_1724.method_31548().method_61496(slot);
        if (SwitchEatModule.mc.field_1761 != null) {
            SwitchEatModule.mc.field_1761.method_2911();
        }
    }

    public void restore() {
        if (!this.switched) {
            return;
        }
        if (SwitchEatModule.mc.field_1724 != null && this.originalSlot >= 0) {
            this.selectSlot(this.originalSlot);
        }
        this.originalSlot = -1;
        this.switched = false;
        this.eatingSlot = -1;
        this.initialAppleCount = -1;
    }

    static {
        LIVING_FLAGS_ID = -1;
        try {
            for (Field f : class_1309.class.getDeclaredFields()) {
                if (f.getType() != class_2940.class) continue;
                f.setAccessible(true);
                class_2940 accessor = (class_2940)f.get(null);
                if (accessor == null || accessor.comp_2328() != class_2943.field_13319) continue;
                LIVING_FLAGS_ID = accessor.comp_2327();
                break;
            }
        }
        catch (Throwable ignored) {
            LIVING_FLAGS_ID = 8;
        }
    }
}


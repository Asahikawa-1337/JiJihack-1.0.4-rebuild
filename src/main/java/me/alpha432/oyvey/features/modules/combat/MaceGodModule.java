/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_2596
 *  net.minecraft.class_2824
 *  net.minecraft.class_2828$class_2829
 *  net.minecraft.class_2879
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.SwitchManager;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2596;
import net.minecraft.class_2824;
import net.minecraft.class_2828;
import net.minecraft.class_2879;

public class MaceGodModule
extends Module {
    public static MaceGodModule INSTANCE;
    public final Setting<Integer> apt = this.num("APT", 3, 1, 20);
    public final Setting<Double> attackRange = this.num("AttackRange", Double.valueOf(7.5), Double.valueOf(1.0), Double.valueOf(20.0), 0.1);
    public final Setting<Double> attackDelay = this.num("AttackDelay", Double.valueOf(1800.0), Double.valueOf(0.0), Double.valueOf(2000.0), 10.0);
    public final Setting<Boolean> switchBypass = this.bool("SwitchBypass", true);
    public final Setting<Double> absorptionHeight = this.num("AbsorptionHeight", Double.valueOf(64.0), Double.valueOf(1.0), Double.valueOf(500.0), 1.0);
    public final Setting<Double> normalHeight = this.num("NormalHeight", Double.valueOf(40.0), Double.valueOf(1.0), Double.valueOf(500.0), 1.0);
    public final Setting<Boolean> stepDrop = this.bool("StepDrop", false);
    public final Setting<Double> stepHeight = this.num("StepHeight", Double.valueOf(28.0), Double.valueOf(1.0), Double.valueOf(100.0), 1.0);
    private long lastAttackTime = 0L;

    public MaceGodModule() {
        super("MaceGod", "Pure packet sequence Mace instant smash.", Module.Category.COMBAT);
        INSTANCE = this;
        this.stepHeight.setVisibility(v -> this.stepDrop.getValue());
    }

    @Override
    public void onEnable() {
        this.lastAttackTime = 0L;
    }

    @Override
    public void onDisable() {
        this.lastAttackTime = 0L;
        if (OyVey.switchManager != null) {
            OyVey.switchManager.revertOwned(this);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (MaceGodModule.nullCheck() || MaceGodModule.mc.field_1724.field_3944 == null) {
            return;
        }
        if (System.currentTimeMillis() - this.lastAttackTime < this.attackDelay.getValue().longValue()) {
            return;
        }
        class_1297 target = this.findTarget();
        if (target == null) {
            return;
        }
        if (this.switchBypass.getValue().booleanValue() && OyVey.switchManager != null) {
            SwitchManager.Lease lease = OyVey.switchManager.switchToOwned(stack -> stack.method_31574(class_1802.field_49814), AntiCheatModule.SwitchMode.INVENTORY, this);
            if (lease.isUsable()) {
                try {
                    this.executeAttackSequence(target);
                    this.lastAttackTime = System.currentTimeMillis();
                }
                finally {
                    OyVey.switchManager.revert(lease);
                }
            }
        } else if (MaceGodModule.mc.field_1724.method_6047().method_31574(class_1802.field_49814)) {
            this.executeAttackSequence(target);
            this.lastAttackTime = System.currentTimeMillis();
        }
    }

    private void executeAttackSequence(class_1297 target) {
        double px = MaceGodModule.mc.field_1724.method_23317();
        double py = MaceGodModule.mc.field_1724.method_23318();
        double pz = MaceGodModule.mc.field_1724.method_23321();
        boolean collision = MaceGodModule.mc.field_1724.field_5976;
        double totalDrop = this.hasAbsorption(target) ? this.absorptionHeight.getValue() : this.normalHeight.getValue();
        int loops = this.apt.getValue();
        for (int i = 0; i < loops; ++i) {
            if (this.stepDrop.getValue().booleanValue()) {
                double step;
                for (double h = step = Math.max(1.0, this.stepHeight.getValue()); h < totalDrop; h += step) {
                    double currentStepY = py - h;
                    for (int j = 0; j < 4; ++j) {
                        MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(px, currentStepY, pz, false, collision));
                    }
                }
                double finalDropY = py - totalDrop;
                for (int j = 0; j < 4; ++j) {
                    MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(px, finalDropY, pz, false, collision));
                }
            } else {
                double dropY = py - totalDrop;
                for (int j = 0; j < 4; ++j) {
                    MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(px, dropY, pz, false, collision));
                }
            }
            MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2828.class_2829(px, py, pz, false, collision));
            MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)class_2824.method_34206((class_1297)target, (boolean)MaceGodModule.mc.field_1724.method_5715()));
            MaceGodModule.mc.field_1724.field_3944.method_52787((class_2596)new class_2879(class_1268.field_5808));
        }
    }

    private boolean hasAbsorption(class_1297 target) {
        if (target instanceof class_1309) {
            class_1309 living = (class_1309)target;
            return living.method_6067() > 0.0f || living.method_6059(class_1294.field_5898);
        }
        return false;
    }

    private class_1297 findTarget() {
        double rangeSq = this.attackRange.getValue() * this.attackRange.getValue();
        class_1657 closest = null;
        double minDistance = Double.MAX_VALUE;
        for (class_1657 p : MaceGodModule.mc.field_1687.method_18456()) {
            double dist;
            if (p == MaceGodModule.mc.field_1724 || !p.method_5805() || p.method_7325() || p.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !((dist = MaceGodModule.mc.field_1724.method_5858((class_1297)p)) <= rangeSq) || !(dist < minDistance)) continue;
            minDistance = dist;
            closest = p;
        }
        return closest;
    }
}


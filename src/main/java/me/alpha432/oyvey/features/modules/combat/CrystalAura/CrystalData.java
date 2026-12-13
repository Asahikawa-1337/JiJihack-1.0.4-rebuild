/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.features.modules.combat.CrystalAura;

import net.minecraft.class_1309;
import net.minecraft.class_243;

public class CrystalData<T> {
    private T value;
    private class_243 crystalVec;
    private class_1309 target;
    private double damageToTarget;
    private double damageToPlayer;
    private final long startTime = System.currentTimeMillis();
    private boolean active = true;

    public CrystalData(T value, class_243 crystalVec, class_1309 target, double damageToTarget, double damageToPlayer) {
        this.value = value;
        this.crystalVec = crystalVec;
        this.target = target;
        this.damageToTarget = damageToTarget;
        this.damageToPlayer = damageToPlayer;
    }

    public T getValue() {
        return this.value;
    }

    public class_243 getCrystalVec() {
        return this.crystalVec;
    }

    public class_1309 getTarget() {
        return this.target;
    }

    public double getDamageToTarget() {
        return this.damageToTarget;
    }

    public double getDamageToPlayer() {
        return this.damageToPlayer;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setInactive() {
        this.active = false;
    }

    public void setDamageToTarget(double damageToTarget) {
        this.damageToTarget = damageToTarget;
    }

    public void setDamageToPlayer(double damageToPlayer) {
        this.damageToPlayer = damageToPlayer;
    }

    public static class Immediate<T>
    extends CrystalData<T> {
        private final String tag;

        public Immediate(String tag, T value, class_243 crystalVec, class_1309 target, float damageToTarget, float damageToPlayer) {
            super(value, crystalVec, target, damageToTarget, damageToPlayer);
            this.tag = tag;
        }

        public String getTag() {
            return this.tag;
        }
    }
}


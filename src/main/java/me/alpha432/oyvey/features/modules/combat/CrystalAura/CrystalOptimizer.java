/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.features.modules.combat.CrystalAura;

import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

public class CrystalOptimizer {
    private final Set<Integer> deadCrystals = new ConcurrentSkipListSet<Integer>();

    public boolean isDead(int id) {
        return this.deadCrystals.contains(id);
    }

    public void setDead(int id) {
        this.deadCrystals.add(id);
    }

    public void clear() {
        this.deadCrystals.clear();
    }
}


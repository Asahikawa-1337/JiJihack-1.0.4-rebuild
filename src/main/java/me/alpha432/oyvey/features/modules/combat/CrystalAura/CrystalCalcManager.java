/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.features.modules.combat.CrystalAura;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.AutoCrystalDamage;
import me.alpha432.oyvey.features.modules.combat.CrystalAura.CrystalData;
import me.alpha432.oyvey.features.modules.combat.CrystalAuraModule;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_310;

public class CrystalCalcManager {
    private final CrystalAuraModule module;
    private final List<CrystalData<?>> results = new CopyOnWriteArrayList();
    private boolean isCalculating = false;

    public CrystalCalcManager(CrystalAuraModule module) {
        this.module = module;
    }

    public void runCalc() {
        if (this.isCalculating) {
            return;
        }
        this.isCalculating = true;
        ArrayList<class_1657> targets = new ArrayList<class_1657>();
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null || mc.field_1724 == null) {
            this.isCalculating = false;
            return;
        }
        for (class_1657 player : mc.field_1687.method_18456()) {
            if (player == mc.field_1724 || !player.method_5805() || !(mc.field_1724.method_5858((class_1297)player) <= this.module.targetRange.getValue() * this.module.targetRange.getValue())) continue;
            targets.add(player);
        }
        if (targets.isEmpty()) {
            this.results.clear();
            this.isCalculating = false;
            return;
        }
        CompletableFuture.runAsync(() -> {
            ArrayList<CrystalData<?>> tempResults = new ArrayList<>();
            for (class_1297 entity : mc.field_1687.method_8390(class_1511.class, mc.field_1724.method_5829().method_1014(this.module.breakRange.getValue().doubleValue()), class_1297::method_5805)) {
                float selfDamage;
                if (this.module.optimizer.isDead(entity.method_5628()) || (double)(selfDamage = AutoCrystalDamage.calculateEntity((class_1937)mc.field_1687, (class_1297)mc.field_1724, entity.method_73189(), Set.of(), false)) > this.module.maxSelfDamage.getValue()) continue;
                for (class_1657 target : targets) {
                    float damage = AutoCrystalDamage.calculateEntity((class_1937)mc.field_1687, (class_1297)target, entity.method_73189(), Set.of(), false);
                    if (!((double)damage >= this.module.minDamage.getValue())) continue;
                    tempResults.add(new CrystalData<class_1297>(entity, entity.method_73189(), (class_1309)target, damage, selfDamage));
                }
            }
            class_2338 playerPos = mc.field_1724.method_24515();
            int radius = (int)Math.ceil(this.module.placeRange.getValue());
            for (int x = -radius; x <= radius; ++x) {
                for (int y = -radius; y <= radius; ++y) {
                    for (int z = -radius; z <= radius; ++z) {
                        class_243 crystalVec;
                        float selfDamage;
                        class_2338 pos = playerPos.method_10069(x, y, z);
                        if (mc.field_1724.method_33571().method_1025(class_243.method_24953((class_2382)pos)) > this.module.placeRange.getValue() * this.module.placeRange.getValue() || !this.module.canUseOnBlock(pos) || (double)(selfDamage = AutoCrystalDamage.calculateEntity((class_1937)mc.field_1687, (class_1297)mc.field_1724, crystalVec = new class_243((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 1.0, (double)pos.method_10260() + 0.5), Set.of(), false)) > this.module.maxSelfDamage.getValue()) continue;
                        for (class_1657 target : targets) {
                            float damage = AutoCrystalDamage.calculateEntity((class_1937)mc.field_1687, (class_1297)target, crystalVec, Set.of(), false);
                            if (!((double)damage >= this.module.minDamage.getValue())) continue;
                            tempResults.add(new CrystalData<class_2338>(pos, crystalVec, (class_1309)target, damage, selfDamage));
                        }
                    }
                }
            }
            this.results.clear();
            this.results.addAll(tempResults);
            this.isCalculating = false;
        });
    }

    public List<CrystalData<class_1297>> getEntityResults() {
        ArrayList<CrystalData<class_1297>> list = new ArrayList<CrystalData<class_1297>>();
        for (CrystalData<?> data : this.results) {
            if (!(data.getValue() instanceof class_1297)) continue;
            list.add((CrystalData<class_1297>)(CrystalData<?>)data);
        }
        return list;
    }

    public List<CrystalData<class_2338>> getBaseResults() {
        ArrayList<CrystalData<class_2338>> list = new ArrayList<CrystalData<class_2338>>();
        for (CrystalData<?> data : this.results) {
            if (!(data.getValue() instanceof class_2338)) continue;
            list.add((CrystalData<class_2338>)(CrystalData<?>)data);
        }
        return list;
    }

    public List<CrystalData<class_2338>> getBasePlacements() {
        ArrayList<CrystalData<class_2338>> list = new ArrayList<CrystalData<class_2338>>();
        for (CrystalData<class_2338> data : this.getBaseResults()) {
            if (!this.module.canUseOnBlock(data.getValue())) continue;
            list.add(data);
        }
        return list;
    }
}


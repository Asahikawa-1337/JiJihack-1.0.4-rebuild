/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 *  net.minecraft.class_1267
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1893
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_3532
 *  net.minecraft.class_3965
 *  net.minecraft.class_5134
 *  net.minecraft.class_6880
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import net.minecraft.class_1267;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_6880;

public final class AutoCrystalDamage {
    public static final float BLAST_PROOF_RESISTANCE = 600.0f;
    public static final float POWER = 6.0f;
    public static final double RADIUS = 12.0;

    private AutoCrystalDamage() {
    }

    public static class_2338 getFirstCollision(class_1937 level, class_243 start, class_243 end, class_2338 assumedObsidian) {
        if (level == null || start == null || end == null) {
            return null;
        }
        class_3965 result = (class_3965)class_1922.method_17744((class_243)start, (class_243)end, level, (getter, pos) -> {
            class_2338 immutablePos = pos.method_10062();
            class_2680 state = assumedObsidian != null && assumedObsidian.equals((Object)immutablePos) ? class_2246.field_10540.method_9564() : getter.method_8320(immutablePos);
            class_265 shape = state.method_26220((class_1922)getter, immutablePos);
            if (shape.method_1110()) {
                return null;
            }
            return shape.method_1092(start, end, immutablePos);
        }, ignored -> null);
        return result != null && result.method_17783() != class_239.class_240.field_1333 ? result.method_17777().method_10062() : null;
    }

    public static float calculateNoResistance(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable) {
        return AutoCrystalDamage.calculateInternal(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, false, null, false, assumedObsidian == null ? Set.of() : Set.of(assumedObsidian), true);
    }

    public static float calculate(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable) {
        return AutoCrystalDamage.calculate(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, true, assumedObsidian == null ? Set.of() : Set.of(assumedObsidian));
    }

    public static float calculate(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable, boolean truncate) {
        return AutoCrystalDamage.calculate(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, truncate, null, false, assumedObsidian == null ? Set.of() : Set.of(assumedObsidian));
    }

    public static float calculate(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable, boolean truncate, Set<class_2338> minedPositions) {
        return AutoCrystalDamage.calculate(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, truncate, minedPositions, false, assumedObsidian == null ? Set.of() : Set.of(assumedObsidian));
    }

    public static float calculate(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable, boolean truncate, Set<class_2338> minedPositions, boolean terrain) {
        return AutoCrystalDamage.calculate(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, truncate, minedPositions, terrain, assumedObsidian == null ? Set.of() : Set.of(assumedObsidian));
    }

    public static float calculate(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable, boolean truncate, Set<class_2338> minedPositions, boolean terrain, Set<class_2338> virtualBlocks) {
        return AutoCrystalDamage.calculateInternal(level, target, predictedBox, explosion, assumedObsidian, ignoreBreakable, truncate, minedPositions, terrain, virtualBlocks, false);
    }

    private static float calculateInternal(class_1937 level, class_1309 target, class_238 predictedBox, class_243 explosion, class_2338 assumedObsidian, boolean ignoreBreakable, boolean truncate, Set<class_2338> minedPositions, boolean terrain, Set<class_2338> virtualBlocks, boolean ignoreResistance) {
        class_1657 player;
        if (level == null || target == null || predictedBox == null || explosion == null) {
            return 0.0f;
        }
        if (target instanceof class_1657 && ((player = (class_1657)target).method_68878() || player.method_7325())) {
            return 0.0f;
        }
        class_243 entityFeet = new class_243((predictedBox.field_1323 + predictedBox.field_1320) * 0.5, predictedBox.field_1322, (predictedBox.field_1321 + predictedBox.field_1324) * 0.5);
        double distanceSqr = explosion.method_1025(entityFeet);
        if (distanceSqr > 144.0) {
            return 0.0f;
        }
        double distance = Math.sqrt(distanceSqr);
        float exposure = AutoCrystalDamage.exposure(level, explosion, predictedBox, assumedObsidian, ignoreBreakable, minedPositions, terrain, virtualBlocks);
        if (exposure <= 0.0f) {
            return 0.0f;
        }
        double impact = (1.0 - distance / 12.0) * (double)exposure;
        double raw = (impact * impact + impact) * 0.5 * 7.0 * 12.0 + 1.0;
        float damage = truncate ? (float)((int)raw) : (float)raw;
        return AutoCrystalDamage.applyReductions(level.method_8407(), damage, target, ignoreResistance);
    }

    public static float calculateEntity(class_1937 level, class_1297 target, class_243 explosion, Set<class_2338> minedPositions, boolean terrain) {
        if (level == null || target == null || explosion == null) {
            return 0.0f;
        }
        if (level.method_8407() == class_1267.field_5801) {
            return 0.0f;
        }
        class_243 entityFeet = target.method_73189();
        double distanceSqr = explosion.method_1025(entityFeet);
        if (distanceSqr > 144.0) {
            return 0.0f;
        }
        double distance = Math.sqrt(distanceSqr);
        float exposure = AutoCrystalDamage.exposure(level, explosion, target.method_5829(), null, false, minedPositions, terrain, Set.of());
        if (exposure <= 0.0f) {
            return 0.0f;
        }
        double impact = (1.0 - distance / 12.0) * (double)exposure;
        double raw = (impact * impact + impact) * 0.5 * 7.0 * 12.0 + 1.0;
        return Math.max(0.0f, (float)((int)raw));
    }

    private static float exposure(class_1937 level, class_243 explosion, class_238 box, class_2338 assumedObsidian, boolean ignoreBreakable, Set<class_2338> minedPositions, boolean terrain, Set<class_2338> virtualBlocks) {
        double d = 1.0 / ((box.field_1320 - box.field_1323) * 2.0 + 1.0);
        double e = 1.0 / ((box.field_1325 - box.field_1322) * 2.0 + 1.0);
        double f = 1.0 / ((box.field_1324 - box.field_1321) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        if (d < 0.0 || e < 0.0 || f < 0.0) {
            return 0.0f;
        }
        int visible = 0;
        int total = 0;
        for (double k = 0.0; k <= 1.0; k += d) {
            for (double l = 0.0; l <= 1.0; l += e) {
                for (double m = 0.0; m <= 1.0; m += f) {
                    double z;
                    double y;
                    double x = class_3532.method_16436((double)k, (double)box.field_1323, (double)box.field_1320) + g;
                    class_243 rayPoint = new class_243(x, y = class_3532.method_16436((double)l, (double)(box.field_1322 + 0.01), (double)box.field_1325), z = class_3532.method_16436((double)m, (double)box.field_1321, (double)box.field_1324) + h);
                    if (AutoCrystalDamage.raycastVisible(level, rayPoint, explosion, assumedObsidian, ignoreBreakable, minedPositions, terrain, virtualBlocks)) {
                        ++visible;
                    }
                    ++total;
                }
            }
        }
        return total == 0 ? 0.0f : (float)visible / (float)total;
    }

    private static boolean raycastVisible(class_1937 level, class_243 start, class_243 end, class_2338 assumedObsidian, boolean ignoreBreakable, Set<class_2338> minedPositions, boolean terrain, Set<class_2338> virtualBlocks) {
        class_3965 result = (class_3965)class_1922.method_17744((class_243)start, (class_243)end, level, (getter, pos) -> {
            class_2338 immutablePos = pos.method_10062();
            class_2680 state = virtualBlocks != null && virtualBlocks.contains(immutablePos) || assumedObsidian != null && assumedObsidian.equals((Object)immutablePos) ? class_2246.field_10540.method_9564() : getter.method_8320(immutablePos);
            class_265 shape = state.method_26220((class_1922)getter, immutablePos);
            if (shape.method_1110()) {
                return null;
            }
            return shape.method_1092(start, end, immutablePos);
        }, ignored -> null);
        if (result == null || result.method_17783() == class_239.class_240.field_1333) {
            return true;
        }
        class_2338 hit = result.method_17777();
        if (minedPositions != null && minedPositions.contains(hit)) {
            return true;
        }
        class_2680 state = level.method_8320(hit);
        if (terrain && state.method_26204().method_9520() < 35.0f) {
            return true;
        }
        return ignoreBreakable && state.method_26204().method_9520() < 600.0f;
    }

    private static float applyReductions(class_1267 difficulty, float damage, class_1309 target, boolean ignoreResistance) {
        int reduction;
        class_1293 resistance;
        if (difficulty == class_1267.field_5801) {
            return 0.0f;
        }
        if (target instanceof class_1657) {
            if (difficulty == class_1267.field_5805) {
                damage = Math.min(damage * 0.5f + 1.0f, damage);
            } else if (difficulty == class_1267.field_5807) {
                damage *= 1.5f;
            }
        }
        float armor = target.method_6096();
        float toughness = (float)target.method_45325(class_5134.field_23725);
        float i = 2.0f + toughness / 4.0f;
        float j = class_3532.method_15363((float)(armor - damage / i), (float)(armor * 0.2f), (float)20.0f);
        damage *= 1.0f - j / 25.0f;
        if (!ignoreResistance && (resistance = target.method_6112(class_1294.field_5907)) != null && (damage = Math.max(damage * (float)(25 - (reduction = (resistance.method_5578() + 1) * 5)) / 25.0f, 0.0f)) <= 0.0f) {
            return 0.0f;
        }
        int protection = 0;
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 stack = target.method_6118(slot);
            if (stack.method_7960()) continue;
            for (Object2IntMap.Entry entry : stack.method_58657().method_57539()) {
                if (((class_6880)entry.getKey()).method_40225(class_1893.field_9107)) {
                    protection += entry.getIntValue() * 2;
                    continue;
                }
                if (!((class_6880)entry.getKey()).method_40225(class_1893.field_9111)) continue;
                protection += entry.getIntValue();
            }
        }
        float clampedProtection = class_3532.method_15363((float)protection, (float)0.0f, (float)20.0f);
        return Math.max(damage *= 1.0f - clampedProtection / 25.0f, 0.0f);
    }
}


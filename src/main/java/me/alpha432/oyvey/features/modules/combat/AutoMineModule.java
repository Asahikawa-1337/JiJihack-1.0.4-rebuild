/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1511
 *  net.minecraft.class_1531
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_2374
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2533
 *  net.minecraft.class_2680
 */
package me.alpha432.oyvey.features.modules.combat;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.combat.AutoCevModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1511;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;

public class AutoMineModule
extends Module {
    public static final List<class_2248> HARD = List.of(class_2246.field_10540, class_2246.field_10443, class_2246.field_22108, class_2246.field_22423, class_2246.field_23152, class_2246.field_22109, class_2246.field_10535, class_2246.field_10105, class_2246.field_10414);
    public static AutoMineModule INSTANCE;
    public final Setting<Double> targetRange = this.num("TargetRange", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(8.0), 0.1);
    public final Setting<Double> range = this.num("Range", Double.valueOf(6.0), Double.valueOf(0.0), Double.valueOf(8.0), 0.1);
    public final Setting<Boolean> burrow = this.bool("Burrow", true);
    public final Setting<Boolean> head = this.bool("Head", false);
    public final Setting<Boolean> face = this.bool("Face", true);
    public final Setting<Boolean> down = this.bool("Down", false);
    public final Setting<Boolean> web = this.bool("Web", true);
    public final Setting<Boolean> surround = this.bool("Surround", true);
    public final Setting<Boolean> priorityOwn = this.bool("PriorityOwn", true);
    public final Setting<Boolean> forceDouble = this.bool("ForceDouble", true);

    public AutoMineModule() {
        super("AutoCity", "Break Enemy's burrow or surround.", Module.Category.COMBAT);
        INSTANCE = this;
    }

    @Subscribe
    public void onPreTick(TickEvent.Pre event) {
        if (AutoMineModule.nullCheck() || SpeedMineModule.INSTANCE == null || !SpeedMineModule.INSTANCE.isEnabled()) {
            return;
        }
        if (AutoCevModule.INSTANCE != null && AutoCevModule.INSTANCE.isEnabled()) {
            return;
        }
        if (this.priorityOwn.getValue().booleanValue() && SpeedMineModule.INSTANCE.shouldPauseForManualTarget()) {
            return;
        }
        class_1657 target = this.closestTarget();
        if (target == null) {
            return;
        }
        this.doBreak(target);
    }

    private void doBreak(class_1657 player) {
        boolean hasSecond;
        class_2338 currentBreak = SpeedMineModule.getBreakPos();
        class_2338 secondBreak = SpeedMineModule.secondPos;
        boolean hasMain = currentBreak != null && !AutoMineModule.mc.field_1687.method_8320(currentBreak).method_26215();
        boolean bl = hasSecond = secondBreak != null && !AutoMineModule.mc.field_1687.method_8320(secondBreak).method_26215() && !secondBreak.equals((Object)currentBreak);
        if (hasMain && hasSecond) {
            return;
        }
        boolean currentIsValidWeakness = false;
        if (hasMain) {
            double[] yOffset = new double[]{-0.8, 0.3, 1.1};
            double[] xzOffset = new double[]{0.3, -0.3};
            for (class_1657 enemy : this.enemies()) {
                for (double y : yOffset) {
                    boolean allowWeb = y != -0.8 && y != 0.3;
                    block2: for (double x : xzOffset) {
                        for (double z : xzOffset) {
                            class_2338 offsetPos = class_2338.method_49637((double)(enemy.method_23317() + x), (double)(enemy.method_23318() + y), (double)(enemy.method_23321() + z));
                            if (!offsetPos.equals((Object)currentBreak) || !this.isValidBlock(offsetPos, allowWeb)) continue;
                            currentIsValidWeakness = true;
                            continue block2;
                        }
                    }
                }
            }
        }
        if (!this.forceDouble.getValue().booleanValue() && currentIsValidWeakness) {
            return;
        }
        double[] xzOffset = new double[]{0.3, -0.3};
        ArrayList<Float> yList = new ArrayList<Float>();
        if (this.down.getValue().booleanValue()) {
            yList.add(Float.valueOf(-0.8f));
        }
        if (this.head.getValue().booleanValue()) {
            yList.add(Float.valueOf(2.3f));
        }
        if (this.burrow.getValue().booleanValue()) {
            yList.add(Float.valueOf(0.3f));
        }
        if (this.face.getValue().booleanValue()) {
            yList.add(Float.valueOf(1.1f));
        }
        Iterator<Float> iterator = yList.iterator();
        while (iterator.hasNext()) {
            float y = ((Float)iterator.next()).floatValue();
            boolean allowWeb = y != -0.8f && y != 0.3f;
            for (double offset : xzOffset) {
                class_2338 offsetPos = class_2338.method_49637((double)(player.method_23317() + offset), (double)(player.method_23318() + (double)y), (double)(player.method_23321() + offset));
                if (!this.canBreak(offsetPos, allowWeb)) continue;
                SpeedMineModule.INSTANCE.mine(offsetPos);
                return;
            }
        }
        iterator = yList.iterator();
        while (iterator.hasNext()) {
            float y = ((Float)iterator.next()).floatValue();
            boolean allowWeb = y != -0.8f && y != 0.3f;
            for (double offset1 : xzOffset) {
                for (double offset2 : xzOffset) {
                    class_2338 offsetPos = class_2338.method_49637((double)(player.method_23317() + offset2), (double)(player.method_23318() + (double)y), (double)(player.method_23321() + offset1));
                    if (!this.canBreak(offsetPos, allowWeb)) continue;
                    SpeedMineModule.INSTANCE.mine(offsetPos);
                    return;
                }
            }
        }
        if (this.surround.getValue().booleanValue()) {
            class_2338 feetPos = player.method_24515();
            for (class_2350 i : class_2350.class_2353.field_11062) {
                class_2338 sidePos = feetPos.method_10093(i);
                if (!(AutoMineModule.mc.field_1724.method_33571().method_1022(class_243.method_24953((class_2382)sidePos)) <= this.range.getValue()) || !AutoMineModule.mc.field_1687.method_8320(sidePos).method_26215() && !sidePos.equals((Object)currentBreak) || !this.canPlaceCrystal(sidePos, false) || sidePos.equals((Object)secondBreak)) continue;
                return;
            }
            ArrayList<class_2338> list = new ArrayList<class_2338>();
            for (class_2350 ix : class_2350.class_2353.field_11062) {
                class_2338 sidePos = feetPos.method_10093(ix);
                if (!(AutoMineModule.mc.field_1724.method_33571().method_1022(class_243.method_24953((class_2382)sidePos)) <= this.range.getValue()) || !this.canBreak(sidePos, true) || !this.canPlaceCrystal(sidePos, true) || this.isSurroundPos(sidePos)) continue;
                list.add(sidePos);
            }
            class_2338 best;
            if (!list.isEmpty()) {
                best = list.stream().min(Comparator.comparingDouble(p -> p.method_19770((class_2374)AutoMineModule.mc.field_1724.method_33571()))).orElse(null);
                if (best != null) {
                    SpeedMineModule.INSTANCE.mine((class_2338)best);
                    return;
                }
            } else {
                Iterator<class_2350> directions = class_2350.class_2353.field_11062.iterator();
                while (directions.hasNext()) {
                    class_2350 ixx = directions.next();
                    class_2338 sidePos = feetPos.method_10093(ixx);
                    if (!(AutoMineModule.mc.field_1724.method_33571().method_1022(class_243.method_24953((class_2382)sidePos)) <= this.range.getValue()) || !this.canBreak(sidePos, true) || !this.canPlaceCrystal(sidePos, false)) continue;
                    list.add(sidePos);
                }
                if (!list.isEmpty() && (best = (class_2338)list.stream().min(Comparator.comparingDouble(p -> p.method_19770((class_2374)AutoMineModule.mc.field_1724.method_33571()))).orElse(null)) != null) {
                    SpeedMineModule.INSTANCE.mine((class_2338)best);
                }
            }
        }
    }

    private boolean canBreak(class_2338 pos, boolean allowWeb) {
        if (pos == null) {
            return false;
        }
        class_2680 state = AutoMineModule.mc.field_1687.method_8320(pos);
        if (state.method_26204() instanceof class_2533 && pos.equals((Object)SpeedMineModule.getBreakPos())) {
            return false;
        }
        if (pos.equals((Object)SpeedMineModule.getBreakPos())) {
            return false;
        }
        if (pos.equals((Object)SpeedMineModule.secondPos)) {
            return false;
        }
        return this.isValidBlock(pos, allowWeb) && SpeedMineModule.INSTANCE.getClickSideStrict(pos) != null;
    }

    private boolean isValidBlock(class_2338 pos, boolean allowWeb) {
        if (AutoMineModule.mc.field_1724.method_33571().method_1022(class_243.method_24953((class_2382)pos)) > SpeedMineModule.INSTANCE.range.getValue()) {
            return false;
        }
        if (SpeedMineModule.INSTANCE.getClickSideStrict(pos) == null) {
            return false;
        }
        class_2248 block = AutoMineModule.mc.field_1687.method_8320(pos).method_26204();
        if (HARD.contains(block)) {
            return true;
        }
        return allowWeb && this.web.getValue() != false && block == class_2246.field_10343;
    }

    public boolean canPlaceCrystal(class_2338 pos, boolean requireSolidBase) {
        class_2338 belowPos = pos.method_10074();
        class_2248 baseBlock = AutoMineModule.mc.field_1687.method_8320(belowPos).method_26204();
        if (requireSolidBase && baseBlock != class_2246.field_9987 && baseBlock != class_2246.field_10540) {
            return false;
        }
        if (AutoMineModule.mc.field_1687.method_8320(pos.method_10084()).method_26215()) {
            return this.noEntityBlockCrystal(pos) && this.noEntityBlockCrystal(pos.method_10084());
        }
        return this.noEntityBlockCrystal(pos);
    }

    private boolean noEntityBlockCrystal(class_2338 pos) {
        for (class_1297 entity : AutoMineModule.mc.field_1687.method_8390(class_1297.class, new class_238(pos), class_1297::method_5805)) {
            if (entity instanceof class_1542 || entity instanceof class_1303 || entity instanceof class_1511 || entity instanceof class_1531) continue;
            return false;
        }
        return true;
    }

    private boolean isSurroundPos(class_2338 pos) {
        class_2338 self = class_2338.method_49637((double)AutoMineModule.mc.field_1724.method_23317(), (double)(AutoMineModule.mc.field_1724.method_23318() + 0.5), (double)AutoMineModule.mc.field_1724.method_23321());
        for (class_2350 i : class_2350.class_2353.field_11062) {
            if (!self.method_10093(i).equals((Object)pos)) continue;
            return true;
        }
        return false;
    }

    private class_1657 closestTarget() {
        class_1657 closest = null;
        double closestDistance = this.targetRange.getValue();
        for (class_1657 player : this.enemies()) {
            double distance = AutoMineModule.mc.field_1724.method_5739((class_1297)player);
            if (!(distance < closestDistance)) continue;
            closest = player;
            closestDistance = distance;
        }
        return closest;
    }

    private List<class_1657> enemies() {
        ArrayList<class_1657> list = new ArrayList<class_1657>();
        double maxDistSq = this.targetRange.getValue() * this.targetRange.getValue();
        for (class_1657 player : AutoMineModule.mc.field_1687.method_18456()) {
            if (player == AutoMineModule.mc.field_1724 || !player.method_5805() || player.method_7325() || player.method_68878() || OyVey.friendManager != null && OyVey.friendManager.isFriend(player) || !(AutoMineModule.mc.field_1724.method_5858((class_1297)player) <= maxDistSq)) continue;
            list.add(player);
        }
        return list;
    }
}


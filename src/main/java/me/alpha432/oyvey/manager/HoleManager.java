/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  org.jetbrains.annotations.Nullable
 */
package me.alpha432.oyvey.manager;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.movement.HoleSnapModule;
import me.alpha432.oyvey.features.modules.movement.TeleportModule;
import me.alpha432.oyvey.features.modules.render.HoleESPModule;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import org.jetbrains.annotations.Nullable;

public class HoleManager
extends Feature {
    private static final int RANGE = 15;
    private final List<Hole> holes = new ArrayList<Hole>();
    private final class_2338.class_2339 pos = new class_2338.class_2339();

    public HoleManager() {
        EVENT_BUS.register(this);
    }

    @Subscribe
    private void onTick(TickEvent.Pre event) {
        this.holes.clear();
        if (HoleManager.mc.field_1724 == null || HoleManager.mc.field_1687 == null) {
            return;
        }
        if (!this.anyConsumerEnabled()) {
            return;
        }
        double px = HoleManager.mc.field_1724.method_23317();
        double py = HoleManager.mc.field_1724.method_23318();
        double pz = HoleManager.mc.field_1724.method_23321();
        for (int x = -15; x <= 15; ++x) {
            for (int y = -15; y < 15; ++y) {
                for (int z = -15; z <= 15; ++z) {
                    this.pos.method_10102(px + (double)x, py + (double)y, pz + (double)z);
                    Hole hole = this.getHole((class_2338)this.pos);
                    if (hole == null) continue;
                    this.holes.add(hole);
                }
            }
        }
    }

    private boolean anyConsumerEnabled() {
        if (OyVey.moduleManager == null) {
            return true;
        }
        return this.isModEnabled(HoleESPModule.class) || this.isModEnabled(HoleSnapModule.class) || this.isModEnabled(TeleportModule.class);
    }

    private boolean isModEnabled(Class<? extends Module> type) {
        Module module = OyVey.moduleManager.getModuleByClass(type);
        return module != null && module.isEnabled();
    }

    public boolean isEnterable(class_2338 pos) {
        if (HoleManager.mc.field_1724 == null || HoleManager.mc.field_1687 == null) {
            return false;
        }
        if (!HoleManager.mc.field_1687.method_8320(pos).method_26215()) {
            return false;
        }
        for (int up = 1; up <= 3; ++up) {
            if (HoleManager.mc.field_1687.method_8320(pos.method_10086(up)).method_26215()) continue;
            return false;
        }
        int playerY = HoleManager.mc.field_1724.method_24515().method_10264();
        if (playerY - 1 > pos.method_10264() && !HoleManager.mc.field_1687.method_8320(pos.method_10086(4)).method_26215()) {
            return false;
        }
        return playerY - 2 <= pos.method_10264() || HoleManager.mc.field_1687.method_8320(pos.method_10086(5)).method_26215();
    }

    @Nullable
    public Hole getHole(class_2338 pos) {
        if (HoleManager.mc.field_1687.method_8320(pos).method_26204() != class_2246.field_10124) {
            return null;
        }
        HoleType type = this.classify(pos, 1, 1);
        if (type != null) {
            return new Hole(pos.method_10062(), type, 1, 1);
        }
        for (class_2350 direction : new class_2350[]{class_2350.field_11034, class_2350.field_11035}) {
            if (HoleManager.mc.field_1687.method_8320(pos.method_10093(direction)).method_26204() != class_2246.field_10124 || (type = this.classify(pos, direction.method_10148() == 0 ? 1 : 2, direction.method_10165() == 0 ? 1 : 2)) == null) continue;
            return new Hole(pos.method_10062(), type, direction.method_10148() == 0 ? 1 : 2, direction.method_10165() == 0 ? 1 : 2);
        }
        return null;
    }

    private HoleType classify(class_2338 origin, int width, int depth) {
        boolean safe = true;
        for (int x = 0; x < width; ++x) {
            for (int z = 0; z < depth; ++z) {
                class_2338 p = origin.method_10069(x, 0, z);
                class_2248 bottomBlock = HoleManager.mc.field_1687.method_8320(p.method_10074()).method_26204();
                if (bottomBlock != class_2246.field_10540 && bottomBlock != class_2246.field_9987) {
                    return null;
                }
                if (!HoleManager.mc.field_1687.method_8320(p.method_10084()).method_26215()) {
                    return null;
                }
                if (HoleManager.mc.field_1687.method_8320(p).method_26204() != class_2246.field_10124) {
                    return null;
                }
                if (bottomBlock == class_2246.field_10540) {
                    safe = false;
                }
                for (class_2350 direction : class_2350.class_2353.field_11062) {
                    class_2338 side = p.method_10093(direction);
                    if (side.method_10263() >= origin.method_10263() && side.method_10263() < origin.method_10263() + width && side.method_10260() >= origin.method_10260() && side.method_10260() < origin.method_10260() + depth) continue;
                    class_2248 block = HoleManager.mc.field_1687.method_8320(side).method_26204();
                    if (block == class_2246.field_10540) {
                        safe = false;
                        continue;
                    }
                    if (block == class_2246.field_9987) continue;
                    return null;
                }
            }
        }
        if (width == 2 && depth == 2) {
            return safe ? HoleType.WIDE_SAFE : HoleType.WIDE_UNSAFE;
        }
        if (width == 2 || depth == 2) {
            return safe ? HoleType.LONG_SAFE : HoleType.LONG_UNSAFE;
        }
        return safe ? HoleType.SAFE : HoleType.UNSAFE;
    }

    public List<Hole> getHoles() {
        return this.holes;
    }

    public boolean isHole(class_2338 pos) {
        return this.holes.stream().anyMatch(hole -> hole.pos().equals((Object)pos));
    }

    public record Hole(class_2338 pos, HoleType holeType, int width, int depth) {
        public Hole(class_2338 pos, HoleType holeType) {
            this(pos, holeType, 1, 1);
        }
    }

    public static enum HoleType {
        SAFE,
        UNSAFE,
        LONG_SAFE,
        LONG_UNSAFE,
        WIDE_SAFE,
        WIDE_UNSAFE;

    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.features.modules.combat.CrystalAura;

import net.minecraft.class_1268;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;

public class PlaceInteraction {
    private final class_2338 pos;
    private final class_2248 block;
    private final class_2350 direction;
    private final class_1268 hand;

    public PlaceInteraction(class_2338 pos, class_2248 block, class_2350 direction, class_1268 hand) {
        this.pos = pos;
        this.block = block;
        this.direction = direction;
        this.hand = hand;
    }

    public class_2338 getPos() {
        return this.pos;
    }

    public class_2338 getInteractPos() {
        return this.pos.method_10093(this.direction.method_10153());
    }

    public class_243 getInteractVec() {
        return class_243.method_24953((class_2382)this.getInteractPos()).method_1031((double)this.direction.method_10148() * 0.5, (double)this.direction.method_10164() * 0.5, (double)this.direction.method_10165() * 0.5);
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlaceInteraction)) {
            return false;
        }
        PlaceInteraction that = (PlaceInteraction)o;
        return this.pos.equals((Object)that.pos);
    }

    public int hashCode() {
        return this.pos.hashCode();
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 */
package me.alpha432.oyvey.event.impl.entity;

import me.alpha432.oyvey.event.Event;
import net.minecraft.class_1297;

public class RemoveEntityEvent
extends Event {
    private final class_1297 entity;
    private final class_1297.class_5529 removalReason;

    public RemoveEntityEvent(class_1297 entity, class_1297.class_5529 removalReason) {
        this.entity = entity;
        this.removalReason = removalReason;
    }

    public class_1297 getEntity() {
        return this.entity;
    }

    public class_1297.class_5529 getRemovalReason() {
        return this.removalReason;
    }
}


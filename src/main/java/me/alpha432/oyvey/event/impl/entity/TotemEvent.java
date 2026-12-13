/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 */
package me.alpha432.oyvey.event.impl.entity;

import me.alpha432.oyvey.event.Event;
import net.minecraft.class_1657;

public class TotemEvent
extends Event {
    private final class_1657 player;

    public TotemEvent(class_1657 player) {
        this.player = player;
    }

    public class_1657 getPlayer() {
        return this.player;
    }
}


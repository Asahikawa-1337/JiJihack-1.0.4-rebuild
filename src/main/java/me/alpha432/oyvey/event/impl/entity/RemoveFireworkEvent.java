/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1671
 */
package me.alpha432.oyvey.event.impl.entity;

import me.alpha432.oyvey.event.Event;
import net.minecraft.class_1671;

public class RemoveFireworkEvent
extends Event {
    public final class_1671 rocket;

    public RemoveFireworkEvent(class_1671 rocket) {
        this.rocket = rocket;
    }
}


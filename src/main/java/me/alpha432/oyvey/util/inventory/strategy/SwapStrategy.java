/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.inventory.strategy;

import me.alpha432.oyvey.util.inventory.Result;

public interface SwapStrategy {
    public boolean swap(Result var1);

    public boolean swapBack(int var1, Result var2);
}


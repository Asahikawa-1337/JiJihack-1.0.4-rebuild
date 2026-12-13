/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.util.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;

public final class IasAccountCompat {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("ias");
    private static volatile long lastInterceptAt;

    private IasAccountCompat() {
    }

    public static boolean isLoaded() {
        return LOADED;
    }

    public static String currentAccountName() {
        class_310 minecraft = class_310.method_1551();
        return minecraft.method_1548() == null ? "" : minecraft.method_1548().method_1676();
    }

    public static void markIntercepted() {
        lastInterceptAt = System.currentTimeMillis();
    }

    public static boolean isInterceptActive() {
        return System.currentTimeMillis() - lastInterceptAt < 1000L;
    }
}


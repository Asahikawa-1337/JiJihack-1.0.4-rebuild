/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.util.render;

import net.minecraft.class_332;

public class ScissorUtil {
    private static int X_1;
    private static int Y_1;
    private static int X_2;
    private static int Y_2;
    private static int depth;

    public static void enable(class_332 context, int x1, int y1, int x2, int y2) {
        context.method_44379(x1, y1, x2, y2);
        ++depth;
        X_1 = x1;
        Y_1 = y1;
        X_2 = x2;
        Y_2 = y2;
    }

    public static void disable(class_332 context) {
        if (depth <= 0) {
            return;
        }
        context.method_44380();
        --depth;
    }

    public static void enable(class_332 context) {
        context.method_44379(X_1, Y_1, X_2, Y_2);
        ++depth;
    }

    public static boolean isEnabled() {
        return depth > 0;
    }
}


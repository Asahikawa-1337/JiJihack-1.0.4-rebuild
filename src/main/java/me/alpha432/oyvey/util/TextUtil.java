/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  dev.cattyn.catformat.CatFormat
 *  dev.cattyn.catformat.fabric.FabricCatFormat
 *  net.minecraft.class_5250
 */
package me.alpha432.oyvey.util;

import dev.cattyn.catformat.CatFormat;
import dev.cattyn.catformat.fabric.FabricCatFormat;
import me.alpha432.oyvey.OyVey;
import net.minecraft.class_5250;

public final class TextUtil {
    private static CatFormat<class_5250> formatter;

    private TextUtil() {
        throw new AssertionError((Object)"Can't create an instance of utility class");
    }

    public static void init() {
        if (formatter != null) {
            throw new IllegalStateException("Formatter is already initialized");
        }
        formatter = new FabricCatFormat(true);
        TextUtil.initColors();
    }

    public static class_5250 text(String content, Object ... obj) {
        if (obj == null || obj.length == 0) {
            return (class_5250)formatter.format(content);
        }
        return (class_5250)formatter.format(content, obj);
    }

    public static CatFormat<class_5250> getFormatter() {
        return formatter;
    }

    private static void initColors() {
        formatter.add("global", () -> OyVey.colorManager.getColorAsInt());
    }
}


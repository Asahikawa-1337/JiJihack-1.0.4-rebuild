/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util;

import java.lang.reflect.Field;
import sun.misc.Unsafe;

public class UnsafeUtil {
    public static final Unsafe UNSAFE;

    public static void setField(Object object, String fieldName, Object value) {
        if (UNSAFE == null || object == null) {
            return;
        }
        try {
            Field field = object.getClass().getDeclaredField(fieldName);
            long offset = UNSAFE.objectFieldOffset(field);
            UNSAFE.putObject(object, offset, value);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    static {
        Unsafe unsafeInstance = null;
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            unsafeInstance = (Unsafe)field.get(null);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        UNSAFE = unsafeInstance;
    }
}


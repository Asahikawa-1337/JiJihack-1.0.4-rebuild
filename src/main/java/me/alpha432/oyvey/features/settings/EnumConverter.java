/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Converter
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package me.alpha432.oyvey.features.settings;

import com.google.common.base.Converter;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class EnumConverter<T extends Enum<T>>
extends Converter<T, JsonElement> {
    private final Class<T> clazz;

    public EnumConverter(Class<T> clazz) {
        this.clazz = clazz;
    }

    public static <T extends Enum<?>> int currentEnum(T clazz) {
        if (clazz == null) {
            return -1;
        }
        for (int i = 0; i < ((Enum[])clazz.getDeclaringClass().getEnumConstants()).length; ++i) {
            Enum e = ((Enum[])clazz.getDeclaringClass().getEnumConstants())[i];
            if (!e.name().equalsIgnoreCase(clazz.name())) continue;
            return i;
        }
        return -1;
    }

    public static <T extends Enum<?>> T increaseEnum(T clazz) {
        if (clazz == null) {
            return null;
        }
        int index = EnumConverter.currentEnum(clazz);
        for (int i = 0; i < ((Enum[])clazz.getDeclaringClass().getEnumConstants()).length; ++i) {
            Enum e = ((Enum[])clazz.getDeclaringClass().getEnumConstants())[i];
            if (i != index + 1) continue;
            return (T)e;
        }
        return (T)((Enum[])clazz.getDeclaringClass().getEnumConstants())[0];
    }

    public static <T extends Enum<?>> String getProperName(T clazz) {
        if (clazz == null) {
            return "None";
        }
        return Character.toUpperCase(clazz.name().charAt(0)) + clazz.name().toLowerCase().substring(1);
    }

    public JsonElement doForward(Enum anEnum) {
        return new JsonPrimitive(anEnum == null ? "None" : anEnum.toString());
    }

    public T doBackward(JsonElement jsonElement) {
        try {
            return Enum.valueOf(this.clazz, jsonElement.getAsString());
        }
        catch (Exception e) {
            Enum[] constants = (Enum[])this.clazz.getEnumConstants();
            return (T)(constants != null && constants.length > 0 ? constants[0] : null);
        }
    }
}


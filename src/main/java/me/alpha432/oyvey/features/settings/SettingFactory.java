/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.settings;

import java.awt.Color;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import org.joml.Vector2f;

public interface SettingFactory {
    public <T extends Setting<?>> T register(T var1);

    default public Setting<Boolean> bool(String name, boolean value) {
        return this.register(new Setting<Boolean>(name, value));
    }

    default public Setting<Boolean> bool(String name, boolean value, String description) {
        return this.register(new Setting<Boolean>(name, Boolean.valueOf(value), description));
    }

    default public <T extends Number> Setting<T> num(String name, T value, T min, T max) {
        return this.register(new Setting<T>(name, value, min, max));
    }

    default public <T extends Number> Setting<T> num(String name, T value, T min, T max, String description) {
        return this.register(new Setting<T>(name, value, min, max, description));
    }

    default public <T extends Number> Setting<T> num(String name, T value, T min, T max, T step) {
        return this.register(new Setting<T>(name, value, min, max, step));
    }

    default public Setting<String> str(String name, String value) {
        return this.register(new Setting<String>(name, value));
    }

    default public Setting<String> str(String name, String value, String description) {
        return this.register(new Setting<String>(name, value, description));
    }

    default public <T extends Enum<?>> Setting<T> mode(String name, T value) {
        return this.register(new Setting<T>(name, value));
    }

    default public <T extends Enum<?>> Setting<T> mode(String name, T value, String description) {
        return this.register(new Setting<T>(name, value, description));
    }

    default public Setting<Bind> key(String name, Bind bind) {
        return this.register(new Setting<Bind>(name, bind));
    }

    default public Setting<Bind> key(String name, Bind bind, String description) {
        return this.register(new Setting<Bind>(name, bind, description));
    }

    default public Setting<Color> color(String name, Color value) {
        return this.register(new Setting<Color>(name, value));
    }

    default public Setting<Color> color(String name, Color value, String description) {
        return this.register(new Setting<Color>(name, value, description));
    }

    default public Setting<Color> color(String name, int r, int g, int b, int a) {
        return this.register(new Setting<Color>(name, new Color(r, g, b, a)));
    }

    default public Setting<Color> color(String name, int r, int g, int b, int a, String description) {
        return this.register(new Setting<Color>(name, new Color(r, g, b, a), description));
    }

    default public Setting<Vector2f> vec2f(String name, Vector2f value) {
        return this.register(new Setting<Vector2f>(name, value));
    }

    default public Setting<Vector2f> vec2f(String name, Vector2f value, String description) {
        return this.register(new Setting<Vector2f>(name, value, description));
    }

    default public Setting<Vector2f> vec2f(String name, float x, float y) {
        return this.register(new Setting<Vector2f>(name, new Vector2f(x, y)));
    }

    default public Setting<Vector2f> vec2f(String name, float x, float y, String description) {
        return this.register(new Setting<Vector2f>(name, new Vector2f(x, y), description));
    }
}


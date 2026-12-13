/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Converter
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.class_11908
 *  net.minecraft.class_3675
 *  org.lwjgl.glfw.GLFW
 */
package me.alpha432.oyvey.features.settings;

import com.google.common.base.Converter;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_11908;
import net.minecraft.class_3675;
import org.lwjgl.glfw.GLFW;

public class Bind
implements Util {
    private int key;

    public Bind(int key) {
        this.key = key;
    }

    public static Bind keyboard(int key) {
        return new Bind(key);
    }

    public static Bind mouse(int key) {
        return new Bind(-key - 2);
    }

    public static Bind none() {
        return new Bind(-1);
    }

    public int getKey() {
        return this.key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public boolean isEmpty() {
        return this.key == -1;
    }

    public boolean isMouse() {
        return this.key < -1;
    }

    public String toString() {
        if (this.isEmpty()) {
            return "None";
        }
        if (this.key < -1) {
            return "Mouse " + (-this.key - 1);
        }
        return this.capitalise(class_3675.method_15985((class_11908)new class_11908(this.key, 0, 0)).method_1441().replace("key.keyboard.", ""));
    }

    public boolean isDown() {
        if (this.isEmpty()) {
            return false;
        }
        if (this.key < -1) {
            return GLFW.glfwGetMouseButton((long)mc.method_22683().method_4490(), (int)(-this.key - 2)) == 1;
        }
        return GLFW.glfwGetKey((long)mc.method_22683().method_4490(), (int)this.getKey()) == 1;
    }

    private String capitalise(String str) {
        if (str.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(str.charAt(0)) + (str.length() != 1 ? str.substring(1).toLowerCase() : "");
    }

    public static class BindConverter
    extends Converter<Bind, JsonElement> {
        public JsonElement doForward(Bind bind) {
            return new JsonPrimitive(bind.toString());
        }

        public Bind doBackward(JsonElement jsonElement) {
            String s = jsonElement.getAsString();
            if (s.equalsIgnoreCase("None")) {
                return Bind.none();
            }
            if (s.toLowerCase().startsWith("mouse ")) {
                try {
                    return new Bind(-Integer.parseInt(s.substring(6)) - 1);
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            int key = -1;
            try {
                key = class_3675.method_15981((String)("key.keyboard" + s)).method_1444();
            }
            catch (Exception exception) {
                // empty catch block
            }
            if (key == 0) {
                return Bind.none();
            }
            return new Bind(key);
        }
    }
}


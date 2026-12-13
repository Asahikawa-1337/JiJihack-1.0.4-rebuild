/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_408
 *  org.lwjgl.glfw.GLFW
 */
package me.alpha432.oyvey.features.modules.movement;

import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_408;
import org.lwjgl.glfw.GLFW;

public class InvMoveModule
extends Module {
    public final Setting<Boolean> inventory = this.bool("Inventory", true);

    public InvMoveModule() {
        super("InvMove", "Allows movement while in inventory", Module.Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (InvMoveModule.mc.field_1755 == null || InvMoveModule.mc.field_1755 instanceof class_408 || !this.inventory.getValue().booleanValue()) {
            return;
        }
        long window = mc.method_22683().method_4490();
        InvMoveModule.mc.field_1690.field_1894.method_23481(GLFW.glfwGetKey((long)window, (int)87) == 1);
        InvMoveModule.mc.field_1690.field_1881.method_23481(GLFW.glfwGetKey((long)window, (int)83) == 1);
        InvMoveModule.mc.field_1690.field_1913.method_23481(GLFW.glfwGetKey((long)window, (int)65) == 1);
        InvMoveModule.mc.field_1690.field_1849.method_23481(GLFW.glfwGetKey((long)window, (int)68) == 1);
        InvMoveModule.mc.field_1690.field_1903.method_23481(GLFW.glfwGetKey((long)window, (int)32) == 1);
        InvMoveModule.mc.field_1690.field_1867.method_23481(GLFW.glfwGetKey((long)window, (int)341) == 1);
    }
}


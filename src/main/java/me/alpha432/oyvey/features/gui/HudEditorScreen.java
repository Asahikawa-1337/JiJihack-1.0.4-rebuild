/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package me.alpha432.oyvey.features.gui;

import java.util.ArrayList;
import java.util.Comparator;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.ModuleButton;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.HudModule;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class HudEditorScreen
extends class_437 {
    private static HudEditorScreen INSTANCE;
    private final ArrayList<Widget> components = new ArrayList();
    public HudModule currentDragging;
    public boolean anyHover;

    private HudEditorScreen() {
        super((class_2561)class_2561.method_43470((String)"oyvey-hudeditor"));
        this.load();
    }

    private void load() {
        Widget hud = new Widget("Hud", 50, 50, true);
        for (Module module : OyVey.moduleManager.getModules()) {
            if (module.getCategory() != Module.Category.HUD || module.hidden) continue;
            hud.addButton(new ModuleButton(module));
        }
        this.components.add(hud);
        this.components.forEach(component -> component.getItems().sort(Comparator.comparing(Feature::getName)));
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        Item.context = context;
        this.anyHover = false;
        this.components.forEach(component -> component.drawScreen(context, mouseX, mouseY, delta));
    }

    public boolean method_25402(class_11909 click, boolean doubled) {
        this.components.forEach(component -> component.mouseClicked((int)click.comp_4798(), (int)click.comp_4799(), click.method_74245()));
        return super.method_25402(click, doubled);
    }

    public boolean method_25406(class_11909 click) {
        this.components.forEach(component -> component.mouseReleased((int)click.comp_4798(), (int)click.comp_4799(), click.method_74245()));
        return super.method_25406(click);
    }

    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0.0) {
            this.components.forEach(component -> component.setY(component.getY() - 10));
        } else if (verticalAmount > 0.0) {
            this.components.forEach(component -> component.setY(component.getY() + 10));
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean method_25404(class_11908 input) {
        for (Widget component : this.components) {
            if (!component.onKeyPressed(input.method_74228())) continue;
            return true;
        }
        return super.method_25404(input);
    }

    public boolean method_25400(class_11905 input) {
        this.components.forEach(component -> component.onKeyTyped(input.method_74226(), input.comp_4794()));
        return super.method_25400(input);
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
    }

    public ArrayList<Widget> getComponents() {
        return this.components;
    }

    public static HudEditorScreen getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HudEditorScreen();
        }
        return INSTANCE;
    }
}


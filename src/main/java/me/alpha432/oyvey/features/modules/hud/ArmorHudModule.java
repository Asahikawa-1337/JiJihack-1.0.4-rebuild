/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import org.joml.Vector2f;

public final class ArmorHudModule
extends HudModule {
    private static final class_1304[] SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    public final Setting<Boolean> durability = this.bool("Durability", true);
    public final Setting<Boolean> shadow = this.bool("Shadow", true);

    public ArmorHudModule() {
        super("Armor", "Displays worn armor and durability.", 80.0f, 26.0f);
        this.pos.setValueNoEvent(new Vector2f(0.515625f, 0.8785186f));
    }

    @Override
    protected void render(Render2DEvent event) {
        this.setWidth(80.0f);
        this.setHeight(this.durability.getValue() != false ? 26.0f : 18.0f);
        super.render(event);
        if (ArmorHudModule.nullCheck()) {
            return;
        }
        int x = (int)this.getX();
        int y = (int)this.getY();
        for (int index = 0; index < SLOTS.length; ++index) {
            class_1799 stack = ArmorHudModule.mc.field_1724.method_6118(SLOTS[index]);
            if (stack.method_7960()) continue;
            int itemX = x + index * 20;
            event.getContext().method_51427(stack, itemX, y);
            event.getContext().method_51431(ArmorHudModule.mc.field_1772, stack, itemX, y);
            if (!this.durability.getValue().booleanValue() || !stack.method_7963()) continue;
            int percent = Math.round((float)(stack.method_7936() - stack.method_7919()) * 100.0f / (float)stack.method_7936());
            float hue = Math.max(0.0f, Math.min(1.0f, (float)percent / 100.0f)) / 3.0f;
            int color = Color.HSBtoRGB(hue, 0.92f, 1.0f) | 0xFF000000;
            FontRenderUtil.draw(event.getContext(), percent + "%", (double)itemX, (double)((float)y + 17.0f), color, (boolean)this.shadow.getValue());
        }
    }
}


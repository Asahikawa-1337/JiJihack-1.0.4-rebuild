/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1723
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import net.minecraft.class_1723;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import org.joml.Vector2f;

public final class TotemHudModule
extends HudModule {
    public TotemHudModule() {
        super("Totem", "Displays the number of totems in inventory, offhand and crafting grid.", 18.0f, 18.0f);
        this.pos.setValueNoEvent(new Vector2f(0.490625f, 0.8962963f));
    }

    @Override
    protected void render(Render2DEvent event) {
        this.setWidth(18.0f);
        this.setHeight(18.0f);
        super.render(event);
        if (TotemHudModule.nullCheck()) {
            return;
        }
        int x = (int)this.getX();
        int y = (int)this.getY();
        class_1799 icon = new class_1799((class_1935)class_1802.field_8288);
        event.getContext().method_51427(icon, x, y);
        String amount = Integer.toString(this.countTotems());
        float textX = (float)x + 19.0f - (float)FontRenderUtil.width(amount);
        float textY = (float)y + 11.0f;
        FontRenderUtil.draw(event.getContext(), amount, (double)textX, (double)textY, -1, true);
    }

    private int countTotems() {
        int count = 0;
        class_1799 offhand = TotemHudModule.mc.field_1724.method_6079();
        if (offhand.method_31574(class_1802.field_8288)) {
            count += offhand.method_7947();
        }
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = TotemHudModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8288)) continue;
            count += stack.method_7947();
        }
        class_1723 menu = TotemHudModule.mc.field_1724.field_7498;
        for (int slot = 1; slot <= 4; ++slot) {
            class_1799 stack = menu.method_7611(slot).method_7677();
            if (!stack.method_31574(class_1802.field_8288)) continue;
            count += stack.method_7947();
        }
        return count;
    }
}


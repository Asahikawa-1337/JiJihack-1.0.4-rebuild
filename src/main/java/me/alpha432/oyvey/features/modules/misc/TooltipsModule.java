/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_22
 *  net.minecraft.class_2480
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_9209
 *  net.minecraft.class_9288
 *  net.minecraft.class_9334
 */
package me.alpha432.oyvey.features.modules.misc;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_10799;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_22;
import net.minecraft.class_2480;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_9209;
import net.minecraft.class_9288;
import net.minecraft.class_9334;

public class TooltipsModule
extends Module {
    public static TooltipsModule INSTANCE;
    public final Setting<Boolean> shulkers = this.register(new Setting<Boolean>("Shulkers", Boolean.valueOf(true), "Show the 3x9 inventory preview when hovering a shulker box."));
    public final Setting<Boolean> maps = this.register(new Setting<Boolean>("Maps", Boolean.valueOf(true), "Show a 128x128 map preview when hovering a filled map."));
    public final Setting<Boolean> shulkerSpy = this.register(new Setting<Boolean>("ShulkerSpy", Boolean.valueOf(true), "Show the contents of shulker boxes held by nearby players."));
    public final Setting<Boolean> own = this.register(new Setting<Boolean>("Own", Boolean.valueOf(true), "Include your own held shulker box in ShulkerSpy."));
    public final Setting<Double> range = this.register(new Setting<Double>("Range", 8.0, 2.0, 32.0, "Maximum distance used by ShulkerSpy."));

    public TooltipsModule() {
        super("ToolTips", "Earthhack item tooltip controls", Module.Category.MISC);
        INSTANCE = this;
    }

    @Override
    public void onRender2D(Render2DEvent event) {
        if (TooltipsModule.nullCheck() || !this.shulkerSpy.getValue().booleanValue()) {
            return;
        }
        int x = 5;
        int y = mc.method_22683().method_4502() / 2;
        for (class_1657 player : TooltipsModule.mc.field_1687.method_18456()) {
            class_9288 contents;
            class_1799 stack;
            if (player == TooltipsModule.mc.field_1724 && !this.own.getValue().booleanValue() || (double)player.method_5739((class_1297)TooltipsModule.mc.field_1724) > this.range.getValue() || (stack = this.findShulker(player)).method_7960() || (contents = (class_9288)stack.method_58694(class_9334.field_49622)) == null) continue;
            event.getContext().method_51433(TooltipsModule.mc.field_1772, player.method_5477().getString() + "'s Shulker:", x, y, -1, true);
            y += 10;
            for (class_1799 item : contents.method_59714()) {
                event.getContext().method_51433(TooltipsModule.mc.field_1772, "  " + item.method_7947() + "x " + item.method_7964().getString(), x, y, -5592406, true);
                y += 10;
            }
            y += 4;
        }
    }

    public static boolean renderHoveredShulker(class_332 graphics, class_1799 stack, int mouseX, int mouseY) {
        TooltipsModule module = INSTANCE;
        if (!(module != null && module.isEnabled() && module.shulkers.getValue().booleanValue() && TooltipsModule.isShulker(stack))) {
            return false;
        }
        class_9288 contents = (class_9288)stack.method_58694(class_9334.field_49622);
        int x = mouseX + 12;
        int y = mouseY + 12;
        int width = 170;
        int height = 61;
        graphics.method_25294(x - 3, y - 13, x + width, y + height, -535818224);
        graphics.method_73198(x - 3, y - 13, width + 3, height + 13, -8367873);
        graphics.method_51439(TooltipsModule.mc.field_1772, stack.method_7964(), x, y - 10, -1, true);
        int index = 0;
        if (contents != null) {
            for (class_1799 item : contents.method_59714()) {
                int ix = x + index % 9 * 18;
                int iy = y + index / 9 * 18;
                graphics.method_51427(item, ix, iy);
                graphics.method_51431(TooltipsModule.mc.field_1772, item, ix, iy);
                if (++index < 27) continue;
                break;
            }
        }
        return true;
    }

    public static void renderMapPreview(class_332 graphics, class_1799 stack, int mouseX, int mouseY) {
        TooltipsModule module = INSTANCE;
        if (!(module != null && module.isEnabled() && module.maps.getValue().booleanValue() && stack.method_31574(class_1802.field_8204) && TooltipsModule.mc.field_1687 != null)) {
            return;
        }
        class_9209 mapId = (class_9209)stack.method_58694(class_9334.field_49646);
        if (mapId == null) {
            return;
        }
        class_22 mapData = TooltipsModule.mc.field_1687.method_17891(mapId);
        if (mapData == null) {
            return;
        }
        class_2960 texture = mc.method_61963().method_62624(mapId, mapData);
        int x = Math.min(mouseX + 12, mc.method_22683().method_4486() - 132);
        int y = Math.min(mouseY + 12, mc.method_22683().method_4502() - 132);
        graphics.method_25294(x - 3, y - 3, x + 131, y + 131, -535818224);
        graphics.method_73198(x - 3, y - 3, 134, 134, -8367873);
        graphics.method_25302(class_10799.field_56883, texture, x, y, 0.0f, 0.0f, 128, 128, 128, 128, 128, 128);
    }

    private class_1799 findShulker(class_1657 player) {
        class_1799 main = player.method_5998(class_1268.field_5808);
        if (TooltipsModule.isShulker(main)) {
            return main;
        }
        class_1799 off = player.method_5998(class_1268.field_5810);
        return TooltipsModule.isShulker(off) ? off : class_1799.field_8037;
    }

    private static boolean isShulker(class_1799 stack) {
        class_1747 item;
        class_1792 class_17922;
        return !stack.method_7960() && (class_17922 = stack.method_7909()) instanceof class_1747 && (item = (class_1747)class_17922).method_7711() instanceof class_2480;
    }
}


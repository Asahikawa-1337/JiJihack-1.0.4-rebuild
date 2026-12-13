/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 *  net.minecraft.class_10055
 *  net.minecraft.class_10444
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1887
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327$class_6415
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_5481
 *  net.minecraft.class_640
 *  net.minecraft.class_6880
 *  net.minecraft.class_7833
 *  net.minecraft.class_811
 *  net.minecraft.class_9064
 *  org.joml.Quaternionfc
 */
package bichi.handler;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.render.NametagsModule;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.util.font.FontRenderer;
import me.alpha432.oyvey.util.render.NametagTextQueue;
import net.minecraft.class_10055;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import net.minecraft.class_640;
import net.minecraft.class_6880;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import net.minecraft.class_9064;
import org.joml.Quaternionfc;

public final class RenderHandler {
    private RenderHandler() {
    }

    public static Object handleHeartType(Object originalType) {
        NoRenderModule module = NoRenderModule.getInstance();
        if (module == null || !NoRenderModule.option(module.witherHearts) || !(originalType instanceof Enum)) {
            return originalType;
        }
        Enum original = (Enum)originalType;
        if (!"WITHERED".equals(original.name())) {
            return originalType;
        }
        Object[] constants = original.getDeclaringClass().getEnumConstants();
        if (constants == null) {
            return originalType;
        }
        for (Object constant : constants) {
            Enum enumConstant;
            if (!(constant instanceof Enum) || !"NORMAL".equals((enumConstant = (Enum)constant).name())) continue;
            return constant;
        }
        return originalType;
    }

    public static boolean handleNametag(class_10055 state, class_4587 pose, class_11659 collector, class_12075 cameraState) {
        NametagsModule module = NametagsModule.INSTANCE;
        class_310 mc = class_310.method_1551();
        if (module == null || !module.isEnabled() || mc.field_1687 == null) {
            return false;
        }
        class_1297 entity = mc.field_1687.method_8469(state.field_53528);
        if (!(entity instanceof class_1657)) {
            return false;
        }
        class_1657 player = (class_1657)entity;
        if (!RenderHandler.shouldRender(module, mc, player, state) || NametagTextQueue.skipShadowPass()) {
            return true;
        }
        class_243 attachment = state.field_53338;
        if (attachment == null) {
            attachment = player.method_56072().method_55675(class_9064.field_47745, 0, player.method_61415(1.0f));
        }
        if (attachment == null) {
            attachment = new class_243(0.0, (double)player.method_17682(), 0.0);
        }
        pose.method_22903();
        pose.method_22904(attachment.field_1352, attachment.field_1351 + 0.5, attachment.field_1350);
        if (module.vertical.getValue().booleanValue()) {
            pose.method_22907((Quaternionfc)cameraState.field_63081);
        } else {
            pose.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(-mc.field_1773.method_19418().method_19330()));
        }
        float distance = (float)Math.sqrt(Math.max(0.0, state.field_53332));
        float earthhackScale = distance <= 8.0f ? 0.0245f : 0.0018f + 0.003f * distance;
        float finalScale = earthhackScale * module.scale.getValue().floatValue();
        pose.method_22905(finalScale, -finalScale, finalScale);
        class_2561 label = RenderHandler.construct(module, mc, player);
        RenderHandler.submitText(module, mc, pose, collector, label, 0.0f, state.field_61820, true);
        if (module.items.getValue().booleanValue()) {
            RenderHandler.submitItems(module, mc, pose, collector, player, state.field_61820);
        }
        pose.method_22909();
        return true;
    }

    private static boolean shouldRender(NametagsModule module, class_310 mc, class_1657 player, class_10055 state) {
        if (!module.dead.getValue().booleanValue() && !player.method_5805()) {
            return false;
        }
        if (player == mc.field_1724) {
            if (!module.self.getValue().booleanValue()) {
                return false;
            }
            if (mc.field_1690.method_31044().method_31034()) {
                return false;
            }
        }
        return state.field_53332 <= 1.6777216E7;
    }

    private static class_2561 construct(NametagsModule module, class_310 mc, class_1657 player) {
        String playerName;
        Integer ping = null;
        if (module.other.getValue().booleanValue() && module.latency.getValue().booleanValue()) {
            class_640 info;
            class_640 class_6402 = info = mc.method_1562() == null ? null : mc.method_1562().method_2871(player.method_5667());
            if (info != null) {
                ping = info.method_2959();
            }
        }
        int pops = 0;
        if (module.other.getValue().booleanValue() && module.totems.getValue().booleanValue() && OyVey.popManager != null) {
            pops = OyVey.popManager.getPop(player);
        }
        class_5250 result = class_2561.method_43473();
        if (module.other.getValue().booleanValue() && module.gamemode.getValue().booleanValue()) {
            RenderHandler.append(result, RenderHandler.gameMode(player) + " ", -5592406);
        }
        if (RenderHandler.isCatGirl(playerName = player.method_7334().name())) {
            RenderHandler.append(result, "[\u732b\u5a18] ", -43521);
        }
        RenderHandler.append(result, playerName, RenderHandler.nameColor(module, player));
        if (!module.other.getValue().booleanValue()) {
            return result;
        }
        if (module.health.getValue().booleanValue()) {
            float value = player.method_6032() + player.method_6067();
            RenderHandler.append(result, " " + RenderHandler.format(value), RenderHandler.healthColor(value));
        }
        if (module.latency.getValue().booleanValue() && ping != null) {
            RenderHandler.append(result, " " + ping + "ms", RenderHandler.latencyColor(ping));
        }
        if (module.totems.getValue().booleanValue() && pops > 0) {
            RenderHandler.append(result, " -" + pops, RenderHandler.totemColor(pops));
        }
        return result;
    }

    private static void submitItems(NametagsModule module, class_310 mc, class_4587 pose, class_11659 collector, class_1657 player, int light) {
        List<class_1799> stacks = RenderHandler.stacks(module, player);
        if (stacks.isEmpty()) {
            return;
        }
        float cellWidth = RenderHandler.itemCellWidth(module, mc);
        float startX = (float)(-stacks.size()) * cellWidth * 0.5f;
        float itemY = -19.0f;
        for (int index = 0; index < stacks.size(); ++index) {
            class_1799 stack = stacks.get(index);
            float x = startX + (float)index * cellWidth + (cellWidth - 16.0f) * 0.5f;
            RenderHandler.submitItem(mc, pose, collector, player, stack, x, itemY);
            RenderHandler.submitItemText(module, mc, pose, collector, stack, x, itemY, light);
        }
        if (module.name.getValue().booleanValue() && !player.method_6047().method_7960()) {
            RenderHandler.submitText(module, mc, pose, collector, player.method_6047().method_7964(), itemY - 12.0f, light, false);
        }
    }

    private static List<class_1799> stacks(NametagsModule module, class_1657 player) {
        ArrayList<class_1799> result = new ArrayList<class_1799>(6);
        if (module.hands.getValue().booleanValue() && !player.method_6047().method_7960()) {
            result.add(player.method_6047());
        }
        RenderHandler.addIfPresent(result, player.method_6118(class_1304.field_6169));
        RenderHandler.addIfPresent(result, player.method_6118(class_1304.field_6174));
        RenderHandler.addIfPresent(result, player.method_6118(class_1304.field_6172));
        RenderHandler.addIfPresent(result, player.method_6118(class_1304.field_6166));
        if (module.hands.getValue().booleanValue() && !player.method_6079().method_7960()) {
            result.add(player.method_6079());
        }
        return result;
    }

    private static float itemCellWidth(NametagsModule module, class_310 mc) {
        int textWidth;
        int n = textWidth = module.durability.getValue() != false ? Math.round(RenderHandler.durabilityWidth(mc, "100%")) : 0;
        if (module.durability.getValue().booleanValue() && module.bar.getValue().booleanValue()) {
            textWidth = Math.max(textWidth, Math.round(RenderHandler.durabilityWidth(mc, "[#############]")));
        }
        return Math.max(16.0f, (float)textWidth + 4.0f);
    }

    private static void submitItem(class_310 mc, class_4587 pose, class_11659 collector, class_1657 player, class_1799 stack, float x, float y) {
        class_10444 itemState = new class_10444();
        mc.method_65386().method_65597(itemState, stack, class_811.field_4317, (class_1309)player);
        pose.method_22903();
        pose.method_46416(x + 8.0f, y + 8.0f, 0.0f);
        pose.method_22905(16.0f, -16.0f, 16.0f);
        itemState.method_65604(pose, collector, 0xF000F0, class_4608.field_21444, 0);
        pose.method_22909();
    }

    private static void submitItemText(NametagsModule module, class_310 mc, class_4587 pose, class_11659 collector, class_1799 stack, float x, float y, int light) {
        if (stack.method_7947() > 1) {
            RenderHandler.submitText(module, mc, pose, collector, (class_2561)class_2561.method_43470((String)Integer.toString(stack.method_7947())), x + 8.0f, y + 8.0f, light, false);
        }
        if (module.durability.getValue().booleanValue() && stack.method_7963()) {
            int remaining = Math.max(0, stack.method_7936() - stack.method_7919());
            int percent = Math.round((float)remaining * 100.0f / (float)Math.max(1, stack.method_7936()));
            int color = RenderHandler.durabilityColor(percent);
            String text = percent + "%";
            RenderHandler.submitDurabilityText(module, mc, pose, collector, text, x + 8.0f - RenderHandler.durabilityWidth(mc, text) * 0.5f, y - 8.0f, light, color);
            if (module.bar.getValue().booleanValue()) {
                int filled = Math.max(0, Math.min(13, Math.round((float)percent * 13.0f / 100.0f)));
                String bar = "[" + "#".repeat(filled) + "-".repeat(13 - filled) + "]";
                RenderHandler.submitDurabilityText(module, mc, pose, collector, bar, x + 8.0f - RenderHandler.durabilityWidth(mc, bar) * 0.5f, y + 15.0f, light, color);
            }
        }
        if (!module.enchants.getValue().booleanValue()) {
            return;
        }
        List<class_2561> enchantmentLines = RenderHandler.enchantmentLines(stack);
        for (int line = 0; line < enchantmentLines.size(); ++line) {
            RenderHandler.submitText(module, mc, pose, collector, enchantmentLines.get(line), x + 2.0f, y - 10.0f - (float)line * 5.0f, light, false);
        }
    }

    private static void submitDurabilityText(NametagsModule module, class_310 mc, class_4587 pose, class_11659 collector, String text, float x, float y, int light, int color) {
        if (OyVey.fontManager == null) {
            RenderHandler.submitText(module, mc, pose, collector, RenderHandler.colored(text, color), x, y, light, false);
            return;
        }
        FontRenderer renderer = OyVey.fontManager.worldRenderer();
        pose.method_22903();
        pose.method_46416(x, y, 0.0f);
        float scale = 0.25f;
        pose.method_22905(scale, scale, 1.0f);
        renderer.submitWorldText(NametagTextQueue.pose(pose), NametagTextQueue.collector(collector), text, 0.0f, 0.0f, color, false);
        pose.method_22909();
    }

    private static void submitText(NametagsModule module, class_310 mc, class_4587 pose, class_11659 collector, class_2561 text, float y, int light, boolean decorate) {
        int width = mc.field_1772.method_27525((class_5348)text);
        RenderHandler.submitText(module, mc, pose, collector, text, (float)(-width) / 2.0f, y, light, decorate);
    }

    private static void submitText(NametagsModule module, class_310 mc, class_4587 pose, class_11659 collector, class_2561 text, float x, float y, int light, boolean decorate) {
        int outlineColor;
        class_5481 sequence = text.method_30937();
        pose = NametagTextQueue.pose(pose);
        collector = NametagTextQueue.collector(collector);
        collector.method_73478(pose, x, y, sequence, decorate && module.shadow.getValue() != false, class_327.class_6415.field_33994, light, -1, decorate ? module.background.getValue().getRGB() : 0, 0);
        if (!decorate) {
            return;
        }
        Color outlineValue = module.outline.getValue();
        int outlineAlpha = Math.round((float)outlineValue.getAlpha() * Math.min(1.0f, module.outlineWidth.getValue().floatValue()));
        int n = outlineColor = outlineAlpha == 0 ? 0 : outlineAlpha << 24 | outlineValue.getRGB() & 0xFFFFFF;
        if (outlineColor == 0) {
            return;
        }
        int extraRadius = Math.max(0, Math.round(module.outlineWidth.getValue().floatValue() - 1.0f));
        for (int offsetX = -extraRadius; offsetX <= extraRadius; ++offsetX) {
            for (int offsetY = -extraRadius; offsetY <= extraRadius; ++offsetY) {
                collector.method_73478(pose, x + (float)offsetX, y + (float)offsetY, sequence, false, class_327.class_6415.field_33994, light, -1, 0, outlineColor);
            }
        }
    }

    private static List<class_2561> enchantmentLines(class_1799 stack) {
        ArrayList<class_2561> result = new ArrayList<class_2561>();
        if (stack.method_58657().method_57543()) {
            return result;
        }
        int line = 0;
        for (Object2IntMap.Entry enchantment : stack.method_58657().method_57539()) {
            if (line >= 4) {
                result.add((class_2561)class_2561.method_43470((String)"..."));
                break;
            }
            result.add((class_2561)class_2561.method_43470((String)RenderHandler.compactEnchantment((class_6880<class_1887>)((class_6880)enchantment.getKey()), enchantment.getIntValue())));
            ++line;
        }
        return result;
    }

    private static void append(class_5250 destination, String text, int color) {
        destination.method_10852(RenderHandler.colored(text, color));
    }

    private static class_2561 colored(String text, int color) {
        return class_2561.method_43470((String)text).method_27694(style -> style.method_36139(color & 0xFFFFFF));
    }

    private static String gameMode(class_1657 player) {
        if (player.method_68878()) {
            return "[C]";
        }
        return player.method_7325() ? "[SP]" : "[S]";
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(value));
    }

    public static boolean isCatGirl(String name) {
        return "DPisGOD".equalsIgnoreCase(name);
    }

    private static int nameColor(NametagsModule module, class_1657 player) {
        if (RenderHandler.isCatGirl(player.method_7334().name())) {
            return -43521;
        }
        return OyVey.friendManager != null && OyVey.friendManager.isFriend(player) ? module.friendColor.getValue().getRGB() : module.playerColor.getValue().getRGB();
    }

    private static int healthColor(float health) {
        float normalized = Math.max(0.0f, Math.min(1.0f, health / 20.0f));
        return Color.HSBtoRGB(normalized / 3.0f, 0.9f, 1.0f) | 0xFF000000;
    }

    private static int latencyColor(int latency) {
        return latency < 100 ? -11141291 : (latency < 300 ? -171 : -43691);
    }

    private static int totemColor(int pops) {
        return pops <= 5 ? -11141291 : (pops <= 10 ? -22016 : -43691);
    }

    private static int durabilityColor(int percent) {
        float hue = Math.max(0.0f, Math.min(1.0f, (float)percent / 100.0f)) / 3.0f;
        return Color.HSBtoRGB(hue, 1.0f, 1.0f) | 0xFF000000;
    }

    private static String compactEnchantment(class_6880<class_1887> enchantment, int level) {
        String name = ((class_1887)enchantment.comp_349()).comp_2686().getString();
        StringBuilder initials = new StringBuilder(3);
        for (String part : name.split("\\s+")) {
            if (!part.isEmpty()) {
                initials.append(part.charAt(0));
            }
            if (initials.length() >= 3) break;
        }
        if (initials.length() == 0) {
            initials.append(name, 0, Math.min(3, name.length()));
        }
        return String.valueOf(initials) + Integer.toString(level);
    }

    private static float durabilityWidth(class_310 mc, String text) {
        return OyVey.fontManager == null ? (float)mc.field_1772.method_1727(text) : (float)OyVey.fontManager.worldRenderer().width(text) / 4.0f;
    }

    private static void addIfPresent(List<class_1799> stacks, class_1799 stack) {
        if (!stack.method_7960()) {
            stacks.add(stack);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_332
 *  net.minecraft.class_640
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.lang.invoke.CallSite;
import java.util.ArrayList;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_332;
import net.minecraft.class_640;
import org.joml.Vector2f;

public final class PvpInfoHudModule
extends HudModule {
    public static PvpInfoHudModule INSTANCE;
    public final Setting<Mode> mode = this.mode("Mode", Mode.VERTICAL);
    public final Setting<Boolean> showHtr = this.bool("HTR", true);
    public final Setting<Boolean> showPlr = this.bool("PLR", true);
    public final Setting<Boolean> showPing = this.bool("Ping", true);
    public final Setting<Boolean> showTotem = this.bool("Totem", true);
    public final Setting<Boolean> showLby = this.bool("LBY", true);

    public PvpInfoHudModule() {
        super("PvpInfo", "Displays critical PvP combat indicators.", 50.0f, 50.0f);
        this.pos.setValueNoEvent(new Vector2f(0.0016666661f, 0.37592593f));
        INSTANCE = this;
    }

    @Override
    protected void render(Render2DEvent event) {
        super.render(event);
        if (PvpInfoHudModule.nullCheck() || PvpInfoHudModule.mc.field_1724 == null || PvpInfoHudModule.mc.field_1687 == null) {
            return;
        }
        class_332 context = event.getContext();
        int curX = (int)this.getX();
        int curY = (int)this.getY();
        ArrayList<String> items = new ArrayList<>();
        class_1657 nearestEnemy = this.getNearestEnemy(12.0);
        if (this.showHtr.getValue().booleanValue()) {
            boolean inHitRange = nearestEnemy != null && PvpInfoHudModule.mc.field_1724.method_5739((class_1297)nearestEnemy) <= 4.0f;
            items.add(String.valueOf(inHitRange ? class_124.field_1060 : class_124.field_1079) + "HTR");
        }
        if (this.showPlr.getValue().booleanValue()) {
            boolean playerNearby = nearestEnemy != null && PvpInfoHudModule.mc.field_1724.method_5739((class_1297)nearestEnemy) <= 10.0f;
            items.add(String.valueOf(playerNearby ? class_124.field_1060 : class_124.field_1079) + "PLR");
        }
        if (this.showPing.getValue().booleanValue()) {
            int ping = this.getPlayerPing();
            class_124 pingColor = ping < 40 ? class_124.field_1060 : (ping < 80 ? class_124.field_1054 : class_124.field_1061);
            items.add(String.valueOf(pingColor) + String.valueOf(ping) + " MS");
        }
        if (this.showTotem.getValue().booleanValue()) {
            int totems = this.countTotems();
            class_124 totemColor = totems > 0 ? class_124.field_1060 : class_124.field_1061;
            items.add(String.valueOf(totemColor) + String.valueOf(totems));
        }
        if (this.showLby.getValue().booleanValue()) {
            boolean inSafeHole = this.isPlayerInSafeHole();
            items.add(String.valueOf(inSafeHole ? class_124.field_1060 : class_124.field_1079) + "LBY");
        }
        if (items.isEmpty()) {
            return;
        }
        if (this.mode.getValue() == Mode.VERTICAL) {
            float maxWidth = 0.0f;
            int drawY = curY;
            float lineH = 10.0f;
            for (String string : items) {
                FontRenderUtil.draw(context, string, (double)curX, (double)drawY, -1, true);
                maxWidth = Math.max(maxWidth, (float)FontRenderUtil.width(string));
                drawY += (int)lineH;
            }
            this.setWidth(maxWidth);
            this.setHeight((float)items.size() * lineH);
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); ++i) {
                sb.append((String)items.get(i));
                if (i >= items.size() - 1) continue;
                sb.append(class_124.field_1070).append(" ");
            }
            String fullLine = sb.toString();
            FontRenderUtil.draw(context, fullLine, (double)curX, (double)curY, -1, true);
            this.setWidth(FontRenderUtil.width(fullLine));
            this.setHeight(10.0f);
        }
    }

    private int countTotems() {
        int count = PvpInfoHudModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288) ? PvpInfoHudModule.mc.field_1724.method_6079().method_7947() : 0;
        for (int slot = 0; slot < 36; ++slot) {
            class_1799 stack = PvpInfoHudModule.mc.field_1724.method_31548().method_5438(slot);
            if (!stack.method_31574(class_1802.field_8288)) continue;
            count += stack.method_7947();
        }
        return count;
    }

    private int getPlayerPing() {
        if (mc.method_1562() == null || PvpInfoHudModule.mc.field_1724 == null) {
            return 0;
        }
        class_640 info = mc.method_1562().method_2871(PvpInfoHudModule.mc.field_1724.method_5667());
        return info != null ? info.method_2959() : 0;
    }

    private class_1657 getNearestEnemy(double maxDistance) {
        class_1657 closest = null;
        double closestDist = maxDistance * maxDistance;
        for (class_1657 p : PvpInfoHudModule.mc.field_1687.method_18456()) {
            double dist;
            if (p == PvpInfoHudModule.mc.field_1724 || !p.method_5805() || p.method_7325() || OyVey.friendManager != null && OyVey.friendManager.isFriend(p) || !((dist = PvpInfoHudModule.mc.field_1724.method_5858((class_1297)p)) <= closestDist)) continue;
            closestDist = dist;
            closest = p;
        }
        return closest;
    }

    private boolean isPlayerInSafeHole() {
        class_2350[] directions;
        class_2338 feetPos = PvpInfoHudModule.mc.field_1724.method_24515();
        for (class_2350 dir : directions = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039}) {
            class_2338 sidePos = feetPos.method_10093(dir);
            class_2680 state = PvpInfoHudModule.mc.field_1687.method_8320(sidePos);
            if (state.method_27852(class_2246.field_9987) || state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_22423) || state.method_27852(class_2246.field_23152)) continue;
            return false;
        }
        return true;
    }

    public static enum Mode {
        VERTICAL,
        HORIZONTAL;

    }
}


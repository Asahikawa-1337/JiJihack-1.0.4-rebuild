/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_746
 *  org.joml.Vector2f
 */
package me.alpha432.oyvey.features.modules.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_746;
import org.joml.Vector2f;

public final class TextRadarHudModule
extends HudModule {
    public final Setting<Double> range = this.num("Range", Double.valueOf(64.0), Double.valueOf(1.0), Double.valueOf(256.0), 1.0);
    public final Setting<Integer> maxPlayers = this.num("MaxPlayers", 8, 1, 32);
    public final Setting<Boolean> health = this.bool("Health", true);
    public final Setting<Boolean> distance = this.bool("Distance", true);
    public final Setting<Boolean> shadow = this.bool("Shadow", true);
    public final Setting<Color> playerColor = this.color("PlayerColor", Color.WHITE);
    public final Setting<Color> friendColor = this.color("FriendColor", 85, 255, 85, 255);

    public TextRadarHudModule() {
        super("TextRadar", "Displays nearby players, health, and distance.", 96.0f, 12.0f);
        this.pos.setValueNoEvent(new Vector2f(0.001666673f, 0.05925926f));
    }

    @Override
    protected void render(Render2DEvent event) {
        List<RadarLine> lines = this.lines();
        int lineHeight = FontRenderUtil.height();
        int width = 0;
        float y = this.getY();
        for (RadarLine line : lines) {
            FontRenderUtil.draw(event.getContext(), line.text(), (double)this.getX(), (double)y, line.color(), (boolean)this.shadow.getValue());
            width = Math.max(width, FontRenderUtil.width(line.text()));
            y += (float)lineHeight;
        }
        this.setWidth(Math.max(96.0f, (float)width));
        this.setHeight(Math.max(lineHeight, lines.size() * lineHeight));
        super.render(event);
    }

    private List<RadarLine> lines() {
        if (TextRadarHudModule.nullCheck()) {
            return TextRadarHudModule.mc.field_1755 instanceof HudEditorScreen ? List.of(new RadarLine("TextRadar", -1)) : List.of();
        }
        double maxDistanceSqr = this.range.getValue() * this.range.getValue();
        ArrayList<class_1657> players = new ArrayList<class_1657>();
        for (class_1657 player : TextRadarHudModule.mc.field_1687.method_18456()) {
            if (player == TextRadarHudModule.mc.field_1724 || !player.method_5805() || player.method_7325() || player.method_7334().name().isEmpty() || !(TextRadarHudModule.mc.field_1724.method_5858((class_1297)player) <= maxDistanceSqr)) continue;
            players.add(player);
        }
        players.sort(Comparator.comparingDouble(arg_0 -> ((class_746)TextRadarHudModule.mc.field_1724).method_5858(arg_0)));
        ArrayList<RadarLine> result = new ArrayList<RadarLine>();
        for (class_1657 player : players) {
            if (result.size() >= this.maxPlayers.getValue()) break;
            StringBuilder text = new StringBuilder(player.method_7334().name());
            if (this.health.getValue().booleanValue()) {
                text.append(String.format(Locale.ROOT, " %.1f", Float.valueOf(player.method_6032() + player.method_6067())));
            }
            if (this.distance.getValue().booleanValue()) {
                text.append(String.format(Locale.ROOT, " %.1fm", Float.valueOf(TextRadarHudModule.mc.field_1724.method_5739((class_1297)player))));
            }
            int color = OyVey.friendManager != null && OyVey.friendManager.isFriend(player) ? this.friendColor.getValue().getRGB() : this.playerColor.getValue().getRGB();
            result.add(new RadarLine(text.toString(), color));
        }
        if (result.isEmpty() && TextRadarHudModule.mc.field_1755 instanceof HudEditorScreen) {
            result.add(new RadarLine("TextRadar", -1));
        }
        return result;
    }

    private record RadarLine(String text, int color) {
    }
}


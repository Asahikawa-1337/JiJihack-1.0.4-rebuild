/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2620
 *  net.minecraft.class_2680
 *  net.minecraft.class_4587
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.animation.Easing;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2620;
import net.minecraft.class_2680;
import net.minecraft.class_4587;

public final class BreakESPModule
extends Module {
    public static BreakESPModule INSTANCE;
    public final Setting<Boolean> progress = this.bool("Progress", true);
    public final Setting<Float> damage = this.num("Damage", Float.valueOf(0.64f), Float.valueOf(0.0f), Float.valueOf(2.0f), Float.valueOf(0.01f));
    public final Setting<Color> box = this.color("Box", 225, 62, 73, 134);
    public final Setting<Color> fill = this.color("Fill", 234, 36, 36, 52);
    public final Setting<Color> friendBox = this.color("FriendBox", 30, 169, 60, 255);
    public final Setting<Color> friendFill = this.color("FriendFill", 30, 169, 50, 78);
    public final Setting<Easing> ease = this.mode("Ease", Easing.OUT_CUBIC);
    public final Setting<Boolean> second = this.bool("Second", true);
    public final Setting<Color> secondBox = this.color("SecondBox", 255, 255, 255, 255);
    public final Setting<Color> secondFill = this.color("SecondFill", 255, 255, 255, 24);
    private final Map<Integer, BreakData> active = new ConcurrentHashMap<Integer, BreakData>();
    private final Map<Integer, BreakData> doubles = new ConcurrentHashMap<Integer, BreakData>();
    private final DecimalFormat decimal = new DecimalFormat("0.0");
    private static final Color START;
    private static final Color END;
    private static final Color DOUBLE;

    public BreakESPModule() {
        super("BreakESP", "Shows remote players' block-breaking progress.", Module.Category.RENDER);
        INSTANCE = this;
        this.box.description("Outline for normal remote breaks.");
        this.fill.description("Fill for normal remote breaks.");
    }

    @Override
    public void onDisable() {
        this.active.clear();
        this.doubles.clear();
    }

    @Override
    public void onTick() {
        if (BreakESPModule.nullCheck()) {
            return;
        }
        long now = System.currentTimeMillis();
        this.active.entrySet().removeIf(entry -> this.update((BreakData)entry.getValue(), now));
        this.doubles.entrySet().removeIf(entry -> {
            BreakData data = (BreakData)entry.getValue();
            return data == null || data.entity() == null || data.age(now) > 1600L || BreakESPModule.mc.field_1687.method_8320(data.pos).method_26215();
        });
    }

    private boolean update(BreakData data, long now) {
        class_1657 player = data.entity();
        if (player == null || !player.method_5805() || BreakESPModule.mc.field_1724.method_5858((class_1297)player) > 4096.0) {
            return true;
        }
        class_2680 state = BreakESPModule.mc.field_1687.method_8320(data.pos);
        if (state.method_26215()) {
            data.complete = true;
            return data.age(now) > 500L;
        }
        data.breakTime = Math.max(50.0, BreakESPModule.getBreakTime(data.pos, false));
        if (!data.complete && (double)data.age(now) > Math.max(1500.0, data.breakTime * 2.5)) {
            data.failed = true;
        }
        return data.failed && data.age(now) > 300L;
    }

    @Subscribe
    public void onPacketReceive(PacketEvent.Receive event) {
        class_1657 player;
        class_2596<?> class_25962;
        if (BreakESPModule.nullCheck() || !((class_25962 = event.getPacket()) instanceof class_2620)) {
            return;
        }
        class_2620 packet = (class_2620)class_25962;
        int id = packet.method_11280();
        class_2338 pos = packet.method_11277();
        class_1297 entity = BreakESPModule.mc.field_1687.method_8469(id);
        if (!(entity instanceof class_1657) || (player = (class_1657)entity) == BreakESPModule.mc.field_1724) {
            return;
        }
        if (player.method_33571().method_1025(class_243.method_24953((class_2382)pos)) > 64.0) {
            return;
        }
        int stage = packet.method_11278();
        if (stage >= 10) {
            this.active.remove(id);
            this.doubles.remove(id);
            return;
        }
        long now = System.currentTimeMillis();
        BreakData current = this.active.get(id);
        if (current != null && !current.pos.equals((Object)pos)) {
            this.doubles.put(id, current);
            current = new BreakData(this, pos, id, false);
            this.active.put(id, current);
        } else if (current == null) {
            current = new BreakData(this, pos, id, false);
            this.active.put(id, current);
        }
        current.lastPacket = now;
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (BreakESPModule.nullCheck()) {
            return;
        }
        for (BreakData data : this.active.values()) {
            this.renderData(event, data, false);
        }
        if (this.second.getValue().booleanValue()) {
            for (BreakData data : this.doubles.values()) {
                if (data == null || data.pos.equals((Object)this.active.getOrDefault((Object)Integer.valueOf((int)data.id), (BreakData)data).pos)) continue;
                this.renderData(event, data, true);
            }
        }
    }

    private void renderData(Render3DEvent event, BreakData data, boolean isDouble) {
        
        
        class_1657 player = data.entity();
        if (player == null || data.pos == null || !data.complete && data.failed) {
            return;
        }
        double amount = data.complete ? 1.0 : Math.min(1.0, (double)data.elapsed(System.currentTimeMillis()) / data.breakTime);
        double eased = this.ease.getValue().inc((float)amount);
        double inset = 0.5 * (1.0 - eased);
        class_238 bounds = new class_238(data.pos).method_1014(-inset);
        Color fillColor = isDouble ? this.secondFill.getValue() : (this.friend(player) ? this.friendFill.getValue() : this.fill.getValue());
        Color boxColor = isDouble ? this.secondBox.getValue() : (this.friend(player) ? this.friendBox.getValue() : this.box.getValue());
        if (fillColor.getAlpha() > 0) {
            RenderUtil.drawBoxFilled(event.getMatrix(), bounds, fillColor);
        }
        if (boxColor.getAlpha() > 0) {
            RenderUtil.drawBox(event.getMatrix(), bounds, boxColor, 1.0f);
        }
        if (this.progress.getValue().booleanValue()) {
            
            String label = isDouble ? "Double" : (data.failed ? "Failed" : (data.complete ? "Broke" : this.decimal.format(amount * 100.0)));
            int labelColor = isDouble ? DOUBLE.getRGB() : (data.complete ? (BreakESPModule.mc.field_1687.method_8320(data.pos).method_26215() ? END.getRGB() : START.getRGB()) : BreakESPModule.lerp(START, END, amount).getRGB());
            this.renderLabel(event.getMatrix(), player.method_5477().getString(), data.pos, 0.15, Color.WHITE.getRGB());
            this.renderLabel(event.getMatrix(), label, data.pos, -0.15, labelColor);
        } else {
            this.renderLabel(event.getMatrix(), player.method_5477().getString(), data.pos, 0.0, Color.WHITE.getRGB());
        }
    }

    private void renderLabel(class_4587 ignored, String text, class_2338 pos, double yOffset, int color) {
        RenderUtil.drawText3D(class_243.method_24953((class_2382)pos).method_1031(0.0, yOffset, 0.0), text, 1.0f, 14.5f, color, true);
    }

    private boolean friend(class_1657 player) {
        return OyVey.friendManager != null && OyVey.friendManager.isFriend(player);
    }

    public static double getBreakTime(class_2338 pos, boolean extra) {
        if (INSTANCE == null || BreakESPModule.nullCheck()) {
            return 1000.0;
        }
        class_2680 state = BreakESPModule.mc.field_1687.method_8320(pos);
        float strength = state.method_26165((class_1657)BreakESPModule.mc.field_1724, (class_1922)BreakESPModule.mc.field_1687, pos);
        if (strength <= 0.0f) {
            return 100000.0;
        }
        return 1000.0 / ((double)strength * 20.0) * (double)BreakESPModule.INSTANCE.damage.getValue().floatValue();
    }

    private static Color lerp(Color start, Color end, double amount) {
        amount = Math.max(0.0, Math.min(1.0, amount));
        return new Color((int)Math.round((double)start.getRed() + (double)(end.getRed() - start.getRed()) * amount), (int)Math.round((double)start.getGreen() + (double)(end.getGreen() - start.getGreen()) * amount), (int)Math.round((double)start.getBlue() + (double)(end.getBlue() - start.getBlue()) * amount));
    }

    static {
        START = new Color(255, 6, 6);
        END = new Color(0, 255, 12);
        DOUBLE = new Color(255, 179, 96);
    }

    private final class BreakData {
        private class_2338 pos;
        private final int id;
        private final long created;
        private long lastPacket;
        private double breakTime;
        private boolean failed;
        private boolean complete;

        private BreakData(BreakESPModule breakESPModule, class_2338 pos, int id, boolean extra) {
            this.lastPacket = this.created = System.currentTimeMillis();
            this.pos = pos.method_10062();
            this.id = id;
            this.breakTime = Math.max(50.0, BreakESPModule.getBreakTime(pos, extra));
        }

        private class_1657 entity() {
            class_1657 player;
            class_1297 entity = Util.mc.field_1687 == null ? null : Util.mc.field_1687.method_8469(this.id);
            return entity instanceof class_1657 ? (player = (class_1657)entity) : null;
        }

        private long age(long now) {
            return now - Math.max(this.created, this.lastPacket);
        }

        private long elapsed(long now) {
            return Math.max(0L, now - this.created);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.brigadier.arguments.BoolArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2378
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4081
 *  net.minecraft.class_6880
 *  net.minecraft.class_7923
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package me.alpha432.oyvey.features.commands.impl;

import bichi.event.system.Subscribe;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2378;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4081;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class HoprcCommand
extends Command {
    private static final class_2960 HEART = class_2960.method_60655((String)"lalahack", (String)"textures/particles/heart.png");
    private static final class_2960 EFFECT_ID = class_2960.method_60655((String)"lalahack", (String)"hoprc");
    private static class_6880<class_1291> EFFECT;
    private static final Random RANDOM;
    private static final int MAX_PARTICLES = 36;
    private static final int EFFECT_AMPLIFIER = 2;
    private static final String TARGET_NAME = "HoPRCandCHI";
    private static final double CHECK_RANGE_SQR = 4096.0;
    private final List<HeartParticle> particles = new ArrayList<HeartParticle>();
    private boolean enabled;
    private boolean check = true;
    private boolean checkTriggered;
    private int ticks;

    public static void registerEffect() {
        if (EFFECT == null) {
            EFFECT = class_2378.method_47985((class_2378)class_7923.field_41174, (class_2960)EFFECT_ID, (Object)((Object)new HoprcStatusEffect()));
        }
    }

    public HoprcCommand() {
        super(new String[]{"hoprc"});
        this.setDescription("Enables or disables the HoPRC effect");
        HoprcCommand.registerEffect();
        EVENT_BUS.register(this);
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(HoprcCommand.argument("enabled", BoolArgumentType.bool()).executes(context -> this.setEnabled(BoolArgumentType.getBool((CommandContext)context, (String)"enabled"))));
        builder.then(HoprcCommand.literal("check").then(HoprcCommand.argument("enabled", BoolArgumentType.bool()).executes(context -> this.setCheckEnabled(BoolArgumentType.getBool((CommandContext)context, (String)"enabled")))));
    }

    private int setEnabled(boolean value) {
        this.applyEnabled(value);
        this.persistState();
        return this.success("HoPRC is now %s", value ? "{green}enabled" : "{red}disabled");
    }

    private int setCheckEnabled(boolean value) {
        this.check = value;
        if (!value) {
            this.checkTriggered = false;
        }
        this.persistState();
        return this.success("HoPRC auto check is now %s", value ? "{green}enabled" : "{red}disabled");
    }

    private void applyEnabled(boolean value) {
        if (value && !this.enabled) {
            this.enabled = true;
            this.ticks = 0;
            this.particles.clear();
        } else if (!value) {
            this.enabled = false;
            this.checkTriggered = false;
            this.particles.clear();
            if (!HoprcCommand.nullCheck()) {
                HoprcCommand.mc.field_1724.method_6016(EFFECT);
            }
        }
    }

    private void persistState() {
        if (OyVey.configManager != null) {
            OyVey.configManager.save();
        }
    }

    public void restoreState(boolean enabled, boolean check) {
        this.check = check;
        this.applyEnabled(enabled);
    }

    public boolean isEnabledState() {
        return this.enabled;
    }

    public boolean isCheckEnabled() {
        return this.check;
    }

    @Subscribe
    public void onTick(TickEvent.Post event) {
        if (HoprcCommand.nullCheck()) {
            this.particles.clear();
            this.checkTriggered = false;
            return;
        }
        if (!this.enabled && this.check) {
            class_1657 target = HoprcCommand.mc.field_1687.method_8390(class_1657.class, HoprcCommand.mc.field_1724.method_5829().method_1014(64.0), player -> player != HoprcCommand.mc.field_1724 && player.method_5805() && TARGET_NAME.equals(player.method_7334().name())).stream().filter(player -> HoprcCommand.mc.field_1724.method_5858((class_1297)player) <= 4096.0).findFirst().orElse(null);
            if (target == null) {
                this.checkTriggered = false;
            } else if (!this.checkTriggered) {
                this.checkTriggered = true;
                this.applyEnabled(true);
                this.persistState();
                HoprcCommand.mc.field_1724.method_7353((class_2561)class_2561.method_43470((String)"\u53d1\u73b0\u5c0f\u6da9\u732b\u5a18 Ho\uff0c\u54c7\u54c7\u54c7\uff0c\u53d1\u60c5\u4e86...").method_27694(style -> style.method_36139(16738740)), false);
            }
        }
        if (!this.enabled) {
            this.particles.clear();
            return;
        }
        ++this.ticks;
        this.updateVanillaEffect();
        Iterator<HeartParticle> iterator = this.particles.iterator();
        while (iterator.hasNext()) {
            if (!iterator.next().tick()) continue;
            iterator.remove();
        }
        int level = this.getLevel();
        int target = Math.min(36, 8 + level * 5);
        if (this.ticks % 2 == 0) {
            while (this.particles.size() < target) {
                this.spawnParticle(level);
            }
        }
    }

    @Subscribe
    public void onRender3D(Render3DEvent event) {
        if (!this.enabled || HoprcCommand.nullCheck() || this.particles.isEmpty()) {
            return;
        }
        class_243 camera = HoprcCommand.mc.method_1561().field_4686.method_71156();
        class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1575);
        Matrix4f matrix = event.getMatrix().method_23760().method_23761();
        Vector3f right = this.cameraBasis(1.0f, 0.0f);
        Vector3f up = this.cameraBasis(0.0f, 1.0f);
        int rendered = 0;
        for (HeartParticle particle : this.particles) {
            if (camera.method_1028(particle.x, particle.y, particle.z) > 4096.0) continue;
            class_243 position = particle.interpolate(event.getDelta());
            float size = particle.size * (0.85f + 0.15f * class_3532.method_15374((double)(((float)this.ticks + event.getDelta()) * 0.15f)));
            int alpha = Math.round(255.0f * particle.alpha(event.getDelta()));
            HoprcCommand.vertex(buffer, matrix, position, right, up, camera, -size, size, 0.0f, 0.0f, alpha);
            HoprcCommand.vertex(buffer, matrix, position, right, up, camera, size, size, 1.0f, 0.0f, alpha);
            HoprcCommand.vertex(buffer, matrix, position, right, up, camera, size, -size, 1.0f, 1.0f, alpha);
            HoprcCommand.vertex(buffer, matrix, position, right, up, camera, -size, -size, 0.0f, 1.0f, alpha);
            ++rendered;
        }
        if (rendered > 0) {
            Layers.particle(HEART).method_60895(buffer.method_60800());
        }
    }

    private void updateVanillaEffect() {
        class_1293 current = HoprcCommand.mc.field_1724.method_6112(EFFECT);
        if (current == null || current.method_5578() != 2 || !current.method_48559()) {
            HoprcCommand.mc.field_1724.method_6092(new class_1293(EFFECT, -1, 2, false, true, true));
        }
    }

    private void spawnParticle(int level) {
        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        double radius = 0.2 + RANDOM.nextDouble() * 0.55;
        this.particles.add(new HeartParticle(HoprcCommand.mc.field_1724.method_23317() + Math.cos(angle) * radius, HoprcCommand.mc.field_1724.method_23318() + 0.15 + RANDOM.nextDouble() * 1.15, HoprcCommand.mc.field_1724.method_23321() + Math.sin(angle) * radius, (RANDOM.nextDouble() - 0.5) * 0.008, 0.018 + (double)level * 0.004 + RANDOM.nextDouble() * 0.018, (RANDOM.nextDouble() - 0.5) * 0.008, 28 + RANDOM.nextInt(22), 0.075f + (float)level * 0.012f));
    }

    private int getLevel() {
        return 3;
    }

    private Vector3f cameraBasis(float x, float y) {
        return new Vector3f(x, y, 0.0f).rotate((Quaternionfc)new Quaternionf((Quaternionfc)HoprcCommand.mc.field_1773.method_19418().method_23767()));
    }

    private static void vertex(class_287 buffer, Matrix4f matrix, class_243 center, Vector3f right, Vector3f up, class_243 camera, float x, float y, float u, float v, int alpha) {
        float px = (float)(center.field_1352 - camera.field_1352) + right.x() * x + up.x() * y;
        float py = (float)(center.field_1351 - camera.field_1351) + right.y() * x + up.y() * y;
        float pz = (float)(center.field_1350 - camera.field_1350) + right.z() * x + up.z() * y;
        buffer.method_22918((Matrix4fc)matrix, px, py, pz).method_22913(u, v).method_1336(255, 110, 170, alpha);
    }

    static {
        RANDOM = new Random();
    }

    private static final class HoprcStatusEffect
    extends class_1291 {
        private HoprcStatusEffect() {
            super(class_4081.field_18271, -41058);
        }
    }

    private static final class HeartParticle {
        private double x;
        private double y;
        private double z;
        private double previousX;
        private double previousY;
        private double previousZ;
        private final double motionX;
        private final double motionY;
        private final double motionZ;
        private final int maxAge;
        private int age;
        private final float size;

        private HeartParticle(double x, double y, double z, double motionX, double motionY, double motionZ, int maxAge, float size) {
            this.x = this.previousX = x;
            this.y = this.previousY = y;
            this.z = this.previousZ = z;
            this.motionX = motionX;
            this.motionY = motionY;
            this.motionZ = motionZ;
            this.maxAge = maxAge;
            this.age = maxAge;
            this.size = size;
        }

        private boolean tick() {
            this.previousX = this.x;
            this.previousY = this.y;
            this.previousZ = this.z;
            this.x += this.motionX;
            this.y += this.motionY;
            this.z += this.motionZ;
            return --this.age <= 0;
        }

        private class_243 interpolate(float delta) {
            return new class_243(class_3532.method_16436((double)delta, (double)this.previousX, (double)this.x), class_3532.method_16436((double)delta, (double)this.previousY, (double)this.y), class_3532.method_16436((double)delta, (double)this.previousZ, (double)this.z));
        }

        private float alpha(float delta) {
            return Math.max(0.0f, Math.min(1.0f, ((float)this.age - delta) / (float)this.maxAge));
        }
    }
}


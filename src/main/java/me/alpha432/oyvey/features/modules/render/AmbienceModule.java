/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2761
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package me.alpha432.oyvey.features.modules.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.Layers;
import me.alpha432.oyvey.util.render.ShaderSkyRenderer;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2761;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public class AmbienceModule
extends Module {
    public static AmbienceModule INSTANCE;
    public final Setting<Boolean> customTime = this.bool("CustomTime", true);
    public final Setting<Integer> time = this.num("Time", Integer.valueOf(18058), Integer.valueOf(0), Integer.valueOf(24000), 1);
    public final Setting<Boolean> fog = this.bool("Fog", false);
    public final Setting<Boolean> fogTerrain = this.bool("FogTerrain", false);
    public final Setting<Float> terrainStart = this.num("TerrainStart", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(100.0f), Float.valueOf(1.0f));
    public final Setting<Float> terrainEnd = this.num("TerrainEnd", Float.valueOf(1.45f), Float.valueOf(0.0f), Float.valueOf(100.0f), Float.valueOf(1.0f));
    public final Setting<Boolean> fogSky = this.bool("FogSky", false);
    public final Setting<Float> skyStart = this.num("SkyStart", Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(100.0f), Float.valueOf(1.0f));
    public final Setting<Float> skyEnd = this.num("SkyEnd", Float.valueOf(1.45f), Float.valueOf(0.0f), Float.valueOf(100.0f), Float.valueOf(1.0f));
    public final Setting<Color> fogColor = this.color("FogColor", Color.WHITE);
    public final Setting<Boolean> sky = this.bool("Sky", true);
    public final Setting<SkyMode> skyMode = this.mode("SkyMode", SkyMode.TEXTURE);
    public final Setting<NewSkyStyle> newSkyStyle = this.mode("NewSkyStyle", NewSkyStyle.Cine);
    public final Setting<Float> newSkySpeed = this.num("NewSkySpeed", Float.valueOf(4.0f), Float.valueOf(0.0f), Float.valueOf(20.0f), Float.valueOf(0.1f));
    public final Setting<Color> newSkyColor = this.color("NewSkyColor", new Color(255, 255, 255, 200));
    public final Setting<Color> newSkyBackground = this.color("NewSkyBackground", new Color(16, 24, 48, 255));
    public final Setting<LocalSkyMode> localSkyMode = this.mode("LocalSkyMode", LocalSkyMode.MouseFollow);
    public final Setting<Float> nebulaBrightness = this.num("NebulaBrightness", Float.valueOf(1.0f), Float.valueOf(0.25f), Float.valueOf(2.0f), Float.valueOf(0.05f));
    public final Setting<Float> nebulaRotation = this.num("NebulaRotation", Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(360.0f), Float.valueOf(1.0f));
    public final Setting<ShaderStyle> shaderStyle = this.mode("ShaderStyle", ShaderStyle.BLACKHOLE);
    public final Setting<Float> shaderSpeed = this.num("ShaderSpeed", Float.valueOf(5.0f), Float.valueOf(0.0f), Float.valueOf(5.0f), Float.valueOf(0.1f));
    public final Setting<Float> blackHole2Budget = this.num("BlackHole2Budget", Float.valueOf(2.1000001f), Float.valueOf(0.25f), Float.valueOf(8.0f), Float.valueOf(0.05f));
    public final Setting<Color> skyColor = this.color("SkyColor", Color.BLACK);
    public final Setting<Boolean> bloom = this.bool("Bloom", true);
    public final Setting<Float> blur = this.num("Blur", Float.valueOf(510.0f), Float.valueOf(1.0f), Float.valueOf(1000.0f), Float.valueOf(1.0f));
    public final Setting<Float> intensity = this.num("BloomIntensity", Float.valueOf(0.14999999f), Float.valueOf(0.0f), Float.valueOf(1.0f), Float.valueOf(0.01f));
    public final Setting<Boolean> lightning = this.bool("Lightning", false);
    public final Setting<Color> lightningColor = this.color("LightningColor", Color.WHITE);
    public final Setting<Boolean> particles = this.bool("Particles", false);
    public final Setting<Boolean> fireflies = this.bool("Fireflies", true);
    public final Setting<Color> fireflyColor = this.color("FF-Color", Color.WHITE);
    public final Setting<Integer> fireflyCount = this.num("FF-Count", Integer.valueOf(91), Integer.valueOf(10), Integer.valueOf(200), 1);
    public final Setting<Float> fireflySize = this.num("FF-Size", Float.valueOf(10.25f), Float.valueOf(0.1f), Float.valueOf(15.0f), Float.valueOf(0.05f));
    public final Setting<Boolean> fireflyTrails = this.bool("FF-Trails", true);
    public final Setting<Integer> trailLength = this.num("TrailLen", Integer.valueOf(10), Integer.valueOf(3), Integer.valueOf(20), 1);
    public final Setting<ParticleMode> particleMode = this.mode("Mode", ParticleMode.SNOWFLAKE);
    public final Setting<Integer> particleCount = this.num("Count", Integer.valueOf(43), Integer.valueOf(20), Integer.valueOf(400), 1);
    public final Setting<Float> particleSize = this.num("Size", Float.valueOf(15.0f), Float.valueOf(0.1f), Float.valueOf(15.0f), Float.valueOf(0.05f));
    public final Setting<Color> particleColor = this.color("Color", Color.WHITE);
    public final Setting<ParticlePhysics> particlePhysics = this.mode("Physics", ParticlePhysics.DROP);
    public final Setting<Boolean> particlePerformance = this.bool("Performance", true);
    public final Setting<Float> particleCullDistance = this.num("CullDist", Float.valueOf(34.0f), Float.valueOf(10.0f), Float.valueOf(100.0f), Float.valueOf(1.0f));
    private long oldTime;
    private static final Random PARTICLE_RANDOM;
    private static final class_2960 STAR;
    private static final class_2960 HEART;
    private static final class_2960 DOLLAR;
    private static final class_2960 SNOWFLAKE;
    private static final class_2960 FIREFLY;
    private final List<Particle> fireflyParticles = new ArrayList<Particle>();
    private final List<Particle> particlesList = new ArrayList<Particle>();

    public AmbienceModule() {
        super("Ambience", "Custom time, weather, fog and sky colors.", Module.Category.RENDER);
        INSTANCE = this;
        this.fogTerrain.setVisibility(v -> this.fog.getValue());
        this.terrainStart.setVisibility(v -> this.fog.getValue() != false && this.fogTerrain.getValue() != false);
        this.terrainEnd.setVisibility(v -> this.fog.getValue() != false && this.fogTerrain.getValue() != false);
        this.fogSky.setVisibility(v -> this.fog.getValue());
        this.skyStart.setVisibility(v -> this.fog.getValue() != false && this.fogSky.getValue() != false);
        this.skyEnd.setVisibility(v -> this.fog.getValue() != false && this.fogSky.getValue() != false);
        this.fogColor.setVisibility(v -> this.fog.getValue());
        this.skyMode.setVisibility(v -> this.sky.getValue());
        this.newSkyStyle.setVisibility(v -> this.isNewSkySelected());
        this.newSkySpeed.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() != NewSkyStyle.Nebula);
        this.newSkyColor.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() != NewSkyStyle.Nebula);
        this.newSkyBackground.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() == NewSkyStyle.Local);
        this.localSkyMode.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() == NewSkyStyle.Local);
        this.nebulaBrightness.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() == NewSkyStyle.Nebula);
        this.nebulaRotation.setVisibility(v -> this.isNewSkySelected() && this.newSkyStyle.getValue() == NewSkyStyle.Nebula);
        this.shaderStyle.setVisibility(v -> this.sky.getValue() != false && this.skyMode.getValue() == SkyMode.SHADER);
        this.shaderSpeed.setVisibility(v -> this.sky.getValue() != false && this.skyMode.getValue() == SkyMode.SHADER);
        this.blackHole2Budget.setVisibility(v -> this.sky.getValue() != false && this.skyMode.getValue() == SkyMode.SHADER && this.shaderStyle.getValue() == ShaderStyle.BLACKHOLE2);
        this.skyColor.setVisibility(v -> this.sky.getValue() != false && this.skyMode.getValue() != SkyMode.New);
        this.blur.setVisibility(v -> this.bloom.getValue());
        this.intensity.setVisibility(v -> this.bloom.getValue());
        this.lightningColor.setVisibility(v -> this.lightning.getValue());
        this.fireflies.setParent(this.particles);
        this.fireflyColor.setParent(this.fireflies);
        this.fireflyCount.setParent(this.fireflies);
        this.fireflySize.setParent(this.fireflies);
        this.fireflyTrails.setParent(this.fireflies);
        this.trailLength.setParent(this.fireflyTrails);
        this.particleMode.setParent(this.particles);
        this.particleCount.setParent(this.particles);
        this.particleSize.setParent(this.particles);
        this.particleColor.setParent(this.particles);
        this.particlePhysics.setParent(this.particles);
        this.particlePerformance.setParent(this.particles);
        this.particleCullDistance.setParent(this.particles);
        this.fireflyCount.setVisibility(v -> this.particles.getValue() != false && this.fireflies.getValue() != false && this.fireflies.isExpanded());
        this.fireflyColor.setVisibility(v -> this.particles.getValue() != false && this.fireflies.getValue() != false && this.fireflies.isExpanded());
        this.fireflySize.setVisibility(v -> this.particles.getValue() != false && this.fireflies.getValue() != false && this.fireflies.isExpanded());
        this.fireflyTrails.setVisibility(v -> this.particles.getValue() != false && this.fireflies.getValue() != false && this.fireflies.isExpanded());
        this.trailLength.setVisibility(v -> this.particles.getValue() != false && this.fireflies.getValue() != false && this.fireflies.isExpanded() && this.fireflyTrails.getValue() != false);
        this.particleCount.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particleSize.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particleColor.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particleMode.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particlePhysics.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particlePerformance.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded());
        this.particleCullDistance.setVisibility(v -> this.particles.getValue() != false && this.particles.isExpanded() && this.particlePerformance.getValue() != false);
    }

    @Override
    public void onEnable() {
        if (AmbienceModule.nullCheck()) {
            return;
        }
        this.oldTime = AmbienceModule.mc.field_1687.method_8532();
        this.fireflyParticles.clear();
        this.particlesList.clear();
        this.apply();
    }

    @Override
    public void onDisable() {
        ShaderSkyRenderer.cleanup();
        if (AmbienceModule.nullCheck()) {
            return;
        }
        AmbienceModule.mc.field_1687.method_28104().method_165(this.oldTime);
        AmbienceModule.mc.field_1769.method_3279();
        this.fireflyParticles.clear();
        this.particlesList.clear();
    }

    @Override
    public void onTick() {
        if (AmbienceModule.nullCheck()) {
            return;
        }
        this.apply();
        this.tickParticles();
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (AmbienceModule.nullCheck()) {
            return;
        }
        this.renderParticles(event);
    }

    public void handleTimePacket(class_2761 packet) {
        if (this.customTime.getValue().booleanValue()) {
            this.oldTime = packet.comp_3220();
        }
    }

    public boolean shouldCancelTimePacket() {
        return this.isEnabled() && this.customTime.getValue() != false;
    }

    private void apply() {
        if (this.customTime.getValue().booleanValue()) {
            AmbienceModule.mc.field_1687.method_28104().method_165((long)this.time.getValue().intValue());
        }
    }

    private void tickParticles() {
        if (!this.particles.getValue().booleanValue()) {
            this.fireflyParticles.clear();
            this.particlesList.clear();
            return;
        }
        this.fireflyParticles.removeIf(Particle::tick);
        this.particlesList.removeIf(Particle::tick);
        if (this.fireflies.getValue().booleanValue()) {
            while (this.fireflyParticles.size() < this.fireflyCount.getValue()) {
                this.fireflyParticles.add(new Firefly((float)(AmbienceModule.mc.field_1724.method_23317() + (double)AmbienceModule.random(-30.0f, 30.0f)), (float)(AmbienceModule.mc.field_1724.method_23318() + (double)AmbienceModule.random(2.0f, 18.0f)), (float)(AmbienceModule.mc.field_1724.method_23321() + (double)AmbienceModule.random(-30.0f, 30.0f)), AmbienceModule.random(-0.25f, 0.25f), AmbienceModule.random(-0.15f, 0.15f), AmbienceModule.random(-0.25f, 0.25f)));
            }
        } else {
            this.fireflyParticles.clear();
        }
        if (this.particleMode.getValue() != ParticleMode.OFF) {
            boolean drop;
            boolean bl = drop = this.particlePhysics.getValue() == ParticlePhysics.DROP;
            while (this.particlesList.size() < this.particleCount.getValue()) {
                this.particlesList.add(new Particle((float)(AmbienceModule.mc.field_1724.method_23317() + (double)AmbienceModule.random(-40.0f, 40.0f)), (float)(AmbienceModule.mc.field_1724.method_23318() + (double)AmbienceModule.random(2.0f, 40.0f)), (float)(AmbienceModule.mc.field_1724.method_23321() + (double)AmbienceModule.random(-40.0f, 40.0f)), drop ? 0.0f : AmbienceModule.random(-0.4f, 0.4f), drop ? AmbienceModule.random(-0.2f, -0.05f) : AmbienceModule.random(-0.1f, 0.1f), drop ? 0.0f : AmbienceModule.random(-0.4f, 0.4f)));
            }
        }
    }

    private void renderParticles(Render3DEvent event) {
        if (!this.particles.getValue().booleanValue() || this.fireflyParticles.isEmpty() && this.particlesList.isEmpty()) {
            return;
        }
        class_243 camera = AmbienceModule.mc.method_1561().field_4686.method_71156();
        if (this.fireflies.getValue().booleanValue() && !this.fireflyParticles.isEmpty()) {
            this.renderParticleBatch(event, FIREFLY, this.fireflyParticles, this.fireflySize.getValue().floatValue(), this.fireflyColor.getValue(), camera, true);
        }
        if (this.particleMode.getValue() != ParticleMode.OFF && !this.particlesList.isEmpty()) {
            this.renderParticleBatch(event, this.textureForMode(), this.particlesList, this.particleSize.getValue().floatValue(), this.particleColor.getValue(), camera, false);
        }
    }

    private void renderParticleBatch(Render3DEvent event, class_2960 texture, List<Particle> list, float size, Color tint, class_243 camera, boolean trails) {
        class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1575);
        int vertices = 0;
        float partial = event.getDelta();
        for (Particle particle : list) {
            if (!particle.shouldRender(camera, this.particleCullDistance.getValue().floatValue())) continue;
            this.drawParticleQuad(buffer, event.getMatrix(), partial, particle, size, tint, camera);
            vertices += 4;
            if (!trails || !this.fireflyTrails.getValue().booleanValue() || !(particle instanceof Firefly)) continue;
            Firefly firefly = (Firefly)particle;
            firefly.renderTrails(buffer, event.getMatrix(), partial, size * 0.6f, tint, camera);
        }
        if (vertices > 0) {
            Layers.particle(texture).method_60895(buffer.method_60800());
        }
    }

    private void drawParticleQuad(class_287 buffer, class_4587 matrices, float partial, Particle particle, float quadSize, Color tint, class_243 camera) {
        class_243 interp = particle.interpolate(partial);
        float time = (float)(System.currentTimeMillis() % 2000L) / 2000.0f;
        float pulse = 0.9f + 0.2f * class_3532.method_15374((double)(time * ((float)Math.PI * 2)));
        float s = quadSize * pulse * 0.1f;
        int alpha = (int)(200.0f * Math.max(0.0f, Math.min(1.0f, (float)particle.age / (float)particle.maxAge)));
        Matrix4f matrix = matrices.method_23760().method_23761();
        float spin = (particle.x * 73.0f + particle.z * 137.0f) % 360.0f;
        Vector3f right = this.cameraBasis(1.0f, 0.0f, spin);
        Vector3f up = this.cameraBasis(0.0f, 1.0f, spin);
        AmbienceModule.particleVertex(buffer, matrix, interp, right, up, -s, s, 0.0f, 1.0f, alpha, tint, camera);
        AmbienceModule.particleVertex(buffer, matrix, interp, right, up, s, s, 1.0f, 1.0f, alpha, tint, camera);
        AmbienceModule.particleVertex(buffer, matrix, interp, right, up, s, -s, 1.0f, 0.0f, alpha, tint, camera);
        AmbienceModule.particleVertex(buffer, matrix, interp, right, up, -s, -s, 0.0f, 0.0f, alpha, tint, camera);
    }

    private static void particleVertex(class_287 buffer, Matrix4f matrix, class_243 center, Vector3f right, Vector3f up, float x, float y, float u, float v, int alpha, Color tint, class_243 camera) {
        float px = (float)(center.field_1352 - camera.field_1352) + right.x() * x + up.x() * y;
        float py = (float)(center.field_1351 - camera.field_1351) + right.y() * x + up.y() * y;
        float pz = (float)(center.field_1350 - camera.field_1350) + right.z() * x + up.z() * y;
        int tintAlpha = Math.round((float)alpha * ((float)tint.getAlpha() / 255.0f));
        buffer.method_22918((Matrix4fc)matrix, px, py, pz).method_22913(u, v).method_1336(tint.getRed(), tint.getGreen(), tint.getBlue(), tintAlpha);
    }

    private Vector3f cameraBasis(float x, float y, float spinDegrees) {
        Vector3f basis = new Vector3f(x, y, 0.0f).rotateZ((float)Math.toRadians(spinDegrees));
        return basis.rotate((Quaternionfc)new Quaternionf((Quaternionfc)AmbienceModule.mc.field_1773.method_19418().method_23767()));
    }

    private class_2960 textureForMode() {
        return switch (this.particleMode.getValue().ordinal()) {
            case 2 -> STAR;
            case 3 -> HEART;
            case 4 -> DOLLAR;
            case 5 -> FIREFLY;
            default -> SNOWFLAKE;
        };
    }

    private static float random(float min, float max) {
        return min + PARTICLE_RANDOM.nextFloat() * (max - min);
    }

    private static int randomInt(int min, int max) {
        return min + PARTICLE_RANDOM.nextInt(Math.max(1, max - min + 1));
    }

    public boolean overridesEnvironment() {
        return this.isEnabled();
    }

    public int color(Color value) {
        return value.getRGB();
    }

    public boolean isNewSkySelected() {
        return this.sky.getValue() != false && this.skyMode.getValue() == SkyMode.New;
    }

    static {
        PARTICLE_RANDOM = new Random();
        STAR = class_2960.method_60655((String)"lalahack", (String)"textures/particles/star.png");
        HEART = class_2960.method_60655((String)"lalahack", (String)"textures/particles/heart.png");
        DOLLAR = class_2960.method_60655((String)"lalahack", (String)"textures/particles/dollar.png");
        SNOWFLAKE = class_2960.method_60655((String)"lalahack", (String)"textures/particles/snowflake.png");
        FIREFLY = class_2960.method_60655((String)"lalahack", (String)"textures/particles/firefly.png");
    }

    public static enum SkyMode {
        COLOR,
        TEXTURE,
        SHADER,
        New;

    }

    public static enum NewSkyStyle {
        Cine,
        Aurora,
        BlackHole,
        Dusk,
        Local,
        Nebula;

    }

    public static enum LocalSkyMode {
        MouseFollow,
        Fixed;

    }

    public static enum ShaderStyle {
        GALAXY,
        NEBULA,
        ECLIPSE,
        BLACKHOLE,
        BLACKHOLE2;

    }

    public static enum ParticleMode {
        OFF,
        SNOWFLAKE,
        STARS,
        HEARTS,
        DOLLARS,
        BLOOM;

    }

    public static enum ParticlePhysics {
        FLY,
        DROP;

    }

    private final class Firefly
    extends Particle {
        private final List<Trail> trails;

        Firefly(float x, float y, float z, float motionX, float motionY, float motionZ) {
            super(x, y, z, motionX, motionY, motionZ);
            this.trails = new ArrayList<Trail>();
        }

        @Override
        boolean tick() {
            this.age = Util.mc.field_1724.method_5649((double)this.x, (double)this.y, (double)this.z) > 2500.0 ? (this.age -= 5) : (!Util.mc.field_1687.method_8320(class_2338.method_49637((double)this.x, (double)this.y, (double)this.z)).method_26215() ? (this.age -= 10) : --this.age);
            if (this.age <= 0) {
                return true;
            }
            this.trails.removeIf(Trail::update);
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.x += this.motionX;
            this.y += this.motionY;
            this.z += this.motionZ;
            if (this.trails.size() < AmbienceModule.this.trailLength.getValue()) {
                this.trails.add(new Trail(new class_243((double)this.prevX, (double)this.prevY, (double)this.prevZ), new class_243((double)this.x, (double)this.y, (double)this.z)));
            }
            this.motionX *= 0.96f;
            this.motionY *= 0.96f;
            this.motionZ *= 0.96f;
            return false;
        }

        void renderTrails(class_287 buffer, class_4587 matrices, float partial, float size, Color tint, class_243 camera) {
            for (Trail trail : this.trails) {
                trail.render(buffer, matrices, partial, size, tint, camera);
            }
        }
    }

    private class Particle {
        float prevX;
        float prevY;
        float prevZ;
        float x;
        float y;
        float z;
        float motionX;
        float motionY;
        float motionZ;
        int age;
        final int maxAge;

        Particle(float x, float y, float z, float motionX, float motionY, float motionZ) {
            this.maxAge = this.age = AmbienceModule.randomInt(120, 280);
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.motionX = motionX;
            this.motionY = motionY;
            this.motionZ = motionZ;
        }

        boolean tick() {
            if (Util.mc.field_1724.method_5649((double)this.x, (double)this.y, (double)this.z) > 4096.0) {
                this.age -= 8;
            }
            if (--this.age <= 0) {
                return true;
            }
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.x += this.motionX;
            this.y += this.motionY;
            this.z += this.motionZ;
            this.motionX *= 0.88f;
            this.motionZ *= 0.88f;
            if (AmbienceModule.this.particlePhysics.getValue() == ParticlePhysics.FLY) {
                this.motionY *= 0.88f;
            }
            this.motionY -= 0.002f;
            return false;
        }

        boolean shouldRender(class_243 camera, float maxDistance) {
            return AmbienceModule.this.particlePerformance.getValue() == false || camera.method_1028((double)this.x, (double)this.y, (double)this.z) <= (double)(maxDistance * maxDistance);
        }

        class_243 interpolate(float partial) {
            return new class_243((double)class_3532.method_16439((float)partial, (float)this.prevX, (float)this.x), (double)class_3532.method_16439((float)partial, (float)this.prevY, (float)this.y), (double)class_3532.method_16439((float)partial, (float)this.prevZ, (float)this.z));
        }
    }

    private final class Trail {
        private final class_243 from;
        private final class_243 to;
        private int life = 15;
        private int prevLife = 15;

        Trail(class_243 from, class_243 to) {
            this.from = from;
            this.to = to;
        }

        boolean update() {
            this.prevLife = this.life--;
            return this.life <= 0;
        }

        void render(class_287 buffer, class_4587 matrices, float partial, float size, Color tint, class_243 camera) {
            float progress = ((float)this.prevLife + (float)(this.life - this.prevLife) * partial) / 15.0f;
            float alphaFactor = progress * progress;
            if (alphaFactor <= 0.01f) {
                return;
            }
            class_243 point = new class_243(class_3532.method_16436((double)partial, (double)this.from.field_1352, (double)this.to.field_1352), class_3532.method_16436((double)partial, (double)this.from.field_1351, (double)this.to.field_1351), class_3532.method_16436((double)partial, (double)this.from.field_1350, (double)this.to.field_1350));
            float alpha = 200.0f * alphaFactor;
            float s = size * 0.1f * (0.5f + alphaFactor * 0.5f);
            Matrix4f matrix = matrices.method_23760().method_23761();
            Vector3f right = AmbienceModule.this.cameraBasis(1.0f, 0.0f, 0.0f);
            Vector3f up = AmbienceModule.this.cameraBasis(0.0f, 1.0f, 0.0f);
            int trailAlpha = Math.round(alpha);
            AmbienceModule.particleVertex(buffer, matrix, point, right, up, -s, s, 0.0f, 1.0f, trailAlpha, tint, camera);
            AmbienceModule.particleVertex(buffer, matrix, point, right, up, s, s, 1.0f, 1.0f, trailAlpha, tint, camera);
            AmbienceModule.particleVertex(buffer, matrix, point, right, up, s, -s, 1.0f, 0.0f, trailAlpha, tint, camera);
            AmbienceModule.particleVertex(buffer, matrix, point, right, up, -s, -s, 0.0f, 0.0f, trailAlpha, tint, camera);
        }
    }
}


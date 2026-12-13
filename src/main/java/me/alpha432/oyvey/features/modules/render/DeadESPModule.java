/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_10017
 *  net.minecraft.class_10042
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1538
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_4050
 *  net.minecraft.class_4587
 *  net.minecraft.class_638
 *  net.minecraft.class_745
 *  net.minecraft.class_898
 */
package me.alpha432.oyvey.features.modules.render;

import bichi.event.system.Subscribe;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import me.alpha432.oyvey.event.impl.entity.DeathEvent;
import me.alpha432.oyvey.event.impl.entity.player.TickEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1538;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_4050;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_745;
import net.minecraft.class_898;

public class DeadESPModule
extends Module {
    public static DeadESPModule INSTANCE;
    public final Setting<Boolean> cancelAnimation = this.bool("CancelAnimation", true);
    public final Setting<Mode> mode = this.mode("Mode", Mode.Sleep);
    public final Setting<Double> sleepTime = this.num("SleepTime", Double.valueOf(2.5), Double.valueOf(1.0), Double.valueOf(30.0), 0.5);
    public final Setting<Double> sleepY = this.num("SleepY", Double.valueOf(0.35), Double.valueOf(0.0), Double.valueOf(1.0), 0.05);
    public final Setting<Double> alphaTime = this.num("AlphaTime", Double.valueOf(3.0), Double.valueOf(0.5), Double.valueOf(10.0), 0.1);
    public final Setting<Integer> lightningCount = this.num("LightningCount", Integer.valueOf(2), Integer.valueOf(1), Integer.valueOf(20), 1);
    private static final Map<Object, Integer> STATE_ALPHAS;
    private final List<DeadFake> fakes = new ArrayList<DeadFake>();
    private final Set<class_1297> fakeEntities = Collections.newSetFromMap(new WeakHashMap());
    private final Map<UUID, PoseSnapshot> lastPoses = new HashMap<UUID, PoseSnapshot>();

    public DeadESPModule() {
        super("DeadESP", "Renders a ghost where a player died.", Module.Category.RENDER);
        INSTANCE = this;
        this.sleepTime.setVisibility(v -> this.mode.getValue() == Mode.Sleep);
        this.sleepY.setVisibility(v -> this.mode.getValue() == Mode.Sleep);
        this.alphaTime.setVisibility(v -> this.mode.getValue() == Mode.Alpha);
        this.lightningCount.setVisibility(v -> this.mode.getValue() == Mode.Lightning);
    }

    public static boolean isFakeEntity(class_1297 entity) {
        return INSTANCE != null && DeadESPModule.INSTANCE.fakeEntities.contains(entity);
    }

    public static boolean shouldHideDeathState(class_10042 state) {
        return INSTANCE != null && INSTANCE.isEnabled() && DeadESPModule.INSTANCE.cancelAnimation.getValue() != false && state.field_53449 > 0.0f;
    }

    public static boolean shouldCancelDeathAnimation(class_1309 entity) {
        return INSTANCE != null && INSTANCE.isEnabled() && DeadESPModule.INSTANCE.cancelAnimation.getValue() != false && entity instanceof class_1657 && entity != DeadESPModule.mc.field_1724 && entity.method_29504();
    }

    public static Integer getStateAlpha(Object state) {
        return STATE_ALPHAS.get(state);
    }

    public static void markAlphaState(class_1297 entity, Object state, int alpha) {
        if (!DeadESPModule.isFakeEntity(entity)) {
            return;
        }
        STATE_ALPHAS.put(state, alpha);
    }

    @Override
    public void onEnable() {
        this.lastPoses.clear();
        this.fakes.clear();
        this.fakeEntities.clear();
    }

    @Override
    public void onDisable() {
        this.fakes.clear();
        this.fakeEntities.clear();
        this.lastPoses.clear();
    }

    @Subscribe
    public void onTick(TickEvent.Post event) {
        if (!this.isEnabled() || DeadESPModule.nullCheck()) {
            return;
        }
        for (class_1657 player : DeadESPModule.mc.field_1687.method_18456()) {
            if (player == DeadESPModule.mc.field_1724) continue;
            this.lastPoses.put(player.method_5667(), PoseSnapshot.capture(player));
        }
        this.fakes.removeIf(fake -> fake.expired() || fake.entity == null);
    }

    @Subscribe
    public void onDeath(DeathEvent event) {
        class_1657 player;
        if (!this.isEnabled() || DeadESPModule.nullCheck()) {
            return;
        }
        class_1309 class_13092 = event.getEntity();
        if (!(class_13092 instanceof class_1657) || (player = (class_1657)class_13092) == DeadESPModule.mc.field_1724) {
            return;
        }
        PoseSnapshot snapshot = this.lastPoses.get(player.method_5667());
        if (snapshot == null) {
            snapshot = PoseSnapshot.capture(player);
        }
        if (this.mode.getValue() == Mode.Lightning) {
            DeadESPModule.spawnLightning(snapshot, this.lightningCount.getValue());
            return;
        }
        DeadFake fake = this.mode.getValue() == Mode.Sleep ? DeadFake.sleep(snapshot, this.sleepTime.getValue(), this.sleepY.getValue()) : DeadFake.alpha(snapshot, this.alphaTime.getValue());
        this.fakes.add(fake);
        this.fakeEntities.add((class_1297)fake.entity);
    }

    private static void spawnLightning(PoseSnapshot snapshot, int count) {
        int amount = Math.max(1, count);
        for (int i = 0; i < amount; ++i) {
            double x = snapshot.x + (DeadESPModule.mc.field_1687.field_9229.method_43058() - 0.5) * 1.2;
            double z = snapshot.z + (DeadESPModule.mc.field_1687.field_9229.method_43058() - 0.5) * 1.2;
            class_1538 bolt = new class_1538(class_1299.field_6112, (class_1937)DeadESPModule.mc.field_1687);
            bolt.method_5814(x, snapshot.y, z);
            bolt.method_29498(true);
            DeadESPModule.mc.field_1687.method_53875((class_1297)bolt);
        }
    }

    public static void onSubmitEntities(class_4587 pose, class_12075 cameraState, class_11659 collector) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || DeadESPModule.nullCheck()) {
            return;
        }
        if (DeadESPModule.INSTANCE.fakes.isEmpty()) {
            return;
        }
        class_898 dispatcher = mc.method_1561();
        class_243 camera = cameraState.field_63078 != null ? cameraState.field_63078 : DeadESPModule.mc.field_1773.method_19418().method_71156();
        float partial = mc.method_61966().method_60637(true);
        for (DeadFake fake : DeadESPModule.INSTANCE.fakes) {
            int alpha;
            if (fake.expired() || (alpha = fake.alpha()) <= 0) continue;
            class_10017 state = dispatcher.method_72977((class_1297)fake.entity, partial);
            DeadESPModule.markAlphaState((class_1297)fake.entity, state, alpha);
            dispatcher.method_72976(state, cameraState, fake.entity.method_23317() - camera.field_1352, fake.entity.method_23318() - camera.field_1351, fake.entity.method_23321() - camera.field_1350, pose, collector);
        }
    }

    static {
        STATE_ALPHAS = Collections.synchronizedMap(new WeakHashMap());
    }

    public static enum Mode {
        Sleep,
        Alpha,
        Lightning;

    }

    private record PoseSnapshot(GameProfile profile, double x, double y, double z, float yaw, float pitch, float headYaw, float bodyYaw, class_4050 pose, boolean sneaking, boolean sprinting, boolean onGround, class_1799 mainHand, class_1799 offHand) {
        private static PoseSnapshot capture(class_1657 player) {
            return new PoseSnapshot(player.method_7334(), player.method_23317(), player.method_23318(), player.method_23321(), player.method_36454(), player.method_36455(), player.method_5791(), player.field_6283, player.method_18376(), player.method_5715(), player.method_5624(), player.method_24828(), player.method_6047().method_7972(), player.method_6079().method_7972());
        }
    }

    private static final class DeadFake {
        private final class_745 entity;
        private final long createdAt;
        private final long expiresAt;
        private final long alphaDurationMs;
        private final boolean alphaMode;

        private DeadFake(class_745 entity, long createdAt, long expiresAt, long alphaDurationMs, boolean alphaMode) {
            this.entity = entity;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
            this.alphaDurationMs = alphaDurationMs;
            this.alphaMode = alphaMode;
        }

        private static DeadFake sleep(PoseSnapshot snapshot, double seconds, double yOffset) {
            long now = System.currentTimeMillis();
            class_745 ghost = DeadFake.createGhost(snapshot);
            ghost.method_18380(class_4050.field_18078);
            ghost.method_5814(snapshot.x, snapshot.y + yOffset, snapshot.z);
            long lifetime = (long)Math.max(1.0, seconds * 1000.0);
            return new DeadFake(ghost, now, now + lifetime, 0L, false);
        }

        private static DeadFake alpha(PoseSnapshot snapshot, double alphaSeconds) {
            long now = System.currentTimeMillis();
            class_745 ghost = DeadFake.createGhost(snapshot);
            long duration = (long)Math.max(1.0, alphaSeconds * 1000.0);
            return new DeadFake(ghost, now, now + duration, duration, true);
        }

        private static class_745 createGhost(PoseSnapshot snapshot) {
            class_638 level = Util.mc.field_1687;
            GameProfile original = snapshot.profile;
            GameProfile profile = new GameProfile(original.id(), "", original.properties());
            class_745 ghost = new class_745(level, profile);
            ghost.method_5814(snapshot.x, snapshot.y, snapshot.z);
            ghost.field_6038 = ghost.method_23317();
            ghost.field_5971 = ghost.method_23318();
            ghost.field_5989 = ghost.method_23321();
            ghost.method_36456(snapshot.yaw);
            ghost.method_36457(snapshot.pitch);
            ghost.method_5847(snapshot.headYaw);
            ghost.method_5636(snapshot.bodyYaw);
            ghost.field_5982 = ghost.method_36454();
            ghost.field_6004 = ghost.method_36455();
            ghost.field_6259 = ghost.method_5791();
            ghost.field_6220 = ghost.field_6283;
            ghost.method_18380(snapshot.pose);
            ghost.method_5660(snapshot.sneaking);
            ghost.method_5728(snapshot.sprinting);
            ghost.method_24830(snapshot.onGround);
            ghost.method_6122(class_1268.field_5808, snapshot.mainHand);
            ghost.method_6122(class_1268.field_5810, snapshot.offHand);
            ghost.method_5880(false);
            ghost.method_5673(class_1304.field_6169, class_1799.field_8037);
            ghost.method_5673(class_1304.field_6174, class_1799.field_8037);
            ghost.method_5673(class_1304.field_6172, class_1799.field_8037);
            ghost.method_5673(class_1304.field_6166, class_1799.field_8037);
            return ghost;
        }

        private boolean expired() {
            return System.currentTimeMillis() >= this.expiresAt;
        }

        private int alpha() {
            if (!this.alphaMode) {
                return 255;
            }
            long elapsed = System.currentTimeMillis() - this.createdAt;
            if (elapsed < 0L) {
                return 255;
            }
            if (elapsed >= this.alphaDurationMs) {
                return 0;
            }
            double t = (double)elapsed / (double)this.alphaDurationMs;
            double value = t < 0.3333333333333333 ? DeadFake.lerp(191.0, 64.0, t * 3.0) : (t < 0.6666666666666666 ? DeadFake.lerp(64.0, 191.0, (t - 0.3333333333333333) * 3.0) : DeadFake.lerp(191.0, 0.0, (t - 0.6666666666666666) * 3.0));
            return Math.max(0, Math.min(255, (int)Math.round(value)));
        }

        private static double lerp(double from, double to, double t) {
            return from + (to - from) * Math.max(0.0, Math.min(1.0, t));
        }
    }
}


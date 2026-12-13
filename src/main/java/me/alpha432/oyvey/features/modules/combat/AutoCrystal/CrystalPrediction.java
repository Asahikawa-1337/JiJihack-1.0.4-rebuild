/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionState;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionTracker;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;

public final class CrystalPrediction {
    public static final int MAX_TICKS = 7;
    private static final int LOCAL_MAX_TICKS = 50;
    private static final double EPSILON_SQR = 1.0E-8;

    private CrystalPrediction() {
    }

    public static class_238 predict(class_1937 level, class_1657 player, int ticks, Settings settings) {
        if (player == null) {
            return new class_238(class_243.field_1353, class_243.field_1353);
        }
        if (ticks <= 0) {
            return player.method_5829();
        }
        if (RemotePredictionTracker.isTrackableRemote(player)) {
            class_238 tracked = RemotePredictionTracker.box(player, CrystalPrediction.normalizeRemoteTicks(ticks));
            return tracked == null ? player.method_5829() : tracked;
        }
        return CrystalPrediction.predictLocal(level, player, ticks, settings);
    }

    public static boolean hasTrackedSnapshot(class_1657 player, int ticks) {
        return RemotePredictionTracker.isTrackableRemote(player) && RemotePredictionTracker.snapshot(player, CrystalPrediction.normalizeRemoteTicks(ticks)) != null;
    }

    public static List<PredictionPath> paths(class_1937 level, class_1657 localPlayer, boolean includeSelf, int ticks, Settings settings, double range) {
        return CrystalPrediction.collectPaths(level, localPlayer, includeSelf, ticks, settings, range, true, false, false);
    }

    public static List<PredictionPath> facingPaths(class_1937 level, class_1657 localPlayer, boolean includeSelf, int ticks, Settings settings, double range, boolean targetVelocity) {
        return CrystalPrediction.collectPaths(level, localPlayer, includeSelf, ticks, settings, range, !targetVelocity, true, targetVelocity);
    }

    private static List<PredictionPath> collectPaths(class_1937 level, class_1657 localPlayer, boolean includeSelf, int ticks, Settings settings, double range, boolean useTrackedRemote, boolean facingDirection, boolean targetVelocity) {
        if (level == null || localPlayer == null || ticks <= 0 || range <= 0.0) {
            return List.of();
        }
        ArrayList<PredictionPath> paths = new ArrayList<PredictionPath>();
        for (class_1657 player : level.method_8390(class_1657.class, localPlayer.method_5829().method_1014(range), class_1297::method_5805)) {
            List<class_243> positions;
            if (player.method_7325() || player == localPlayer && !includeSelf || (positions = useTrackedRemote && RemotePredictionTracker.isTrackableRemote(player) ? RemotePredictionTracker.path(player, CrystalPrediction.normalizeRemoteTicks(ticks)) : CrystalPrediction.velocityPath(player, ticks, settings, facingDirection, targetVelocity && player != localPlayer)).size() <= 1) continue;
            paths.add(new PredictionPath(player.method_5667(), player.method_5628(), List.copyOf(positions)));
        }
        return List.copyOf(paths);
    }

    private static class_238 predictLocal(class_1937 level, class_1657 player, int ticks, Settings settings) {
        if (level == null) {
            return player.method_5829();
        }
        return ticks >= 7 ? RemotePredictionState.simulateLocalLatency(player) : RemotePredictionState.simulateLocal(player, ticks);
    }

    private static List<class_243> velocityPath(class_1657 player, int ticks, Settings settings, boolean facingDirection, boolean targetVelocity) {
        ArrayList<class_243> positions = new ArrayList<class_243>(Math.min(ticks, 50) + 1);
        class_238 box = player.method_5829();
        positions.add(player.method_73189());
        int limit = Math.min(Math.max(ticks, 0), 50);
        for (int tick = 0; tick < limit; ++tick) {
            class_243 resolved;
            class_243 requested = CrystalPrediction.localMove(player, tick, settings);
            if (facingDirection) {
                requested = CrystalPrediction.facingMove(player, requested, targetVelocity);
            }
            if (requested == null || !CrystalPrediction.finite(requested) || !CrystalPrediction.finite(resolved = CrystalPrediction.collide(player.method_73183(), player, box, requested))) break;
            box = box.method_997(resolved);
            class_243 position = CrystalPrediction.boxPosition(box);
            if (!(((class_243)positions.get(positions.size() - 1)).method_1025(position) > 1.0E-8)) continue;
            positions.add(position);
        }
        return positions;
    }

    private static int normalizeRemoteTicks(int ticks) {
        return ticks >= 7 ? 7 : Math.max(0, Math.min(ticks, 7));
    }

    private static class_243 facingMove(class_1657 player, class_243 velocity, boolean targetVelocity) {
        if (velocity == null || targetVelocity) {
            return class_243.field_1353;
        }
        double horizontalSpeed = Math.hypot(velocity.field_1352, velocity.field_1350);
        if (horizontalSpeed <= 1.0E-8) {
            return new class_243(0.0, velocity.field_1351, 0.0);
        }
        double yaw = Math.toRadians(player.method_36454() + 90.0f);
        return new class_243(Math.cos(yaw) * horizontalSpeed, velocity.field_1351, Math.sin(yaw) * horizontalSpeed);
    }

    private static class_243 localMove(class_1657 player, int tick, Settings settings) {
        double y;
        class_243 velocity = player.method_18798();
        if (!CrystalPrediction.finite(velocity)) {
            return null;
        }
        double d = y = velocity.field_1351 > 0.0 ? velocity.field_1351 * settings.yPlusFactor() : velocity.field_1351 * settings.yMinusFactor();
        if (settings.gravity()) {
            y = velocity.field_1351 - 0.04 * settings.gravityFactor() * (double)tick;
        }
        return new class_243(velocity.field_1352, y, velocity.field_1350);
    }

    private static class_243 collide(class_1937 level, class_1657 player, class_238 box, class_243 requested) {
        if (level == null || requested.method_1027() <= 1.0E-8) {
            return requested;
        }
        return class_1297.method_20736((class_1297)player, (class_243)requested, (class_238)box, (class_1937)level, new ArrayList(level.method_20743((class_1297)player, box.method_18804(requested))));
    }

    private static class_243 boxPosition(class_238 box) {
        return new class_243((box.field_1323 + box.field_1320) * 0.5, box.field_1322, (box.field_1321 + box.field_1324) * 0.5);
    }

    private static boolean finite(class_243 vector) {
        return vector != null && Double.isFinite(vector.field_1352) && Double.isFinite(vector.field_1351) && Double.isFinite(vector.field_1350);
    }

    public record Settings(boolean gravity, double gravityFactor, double yPlusFactor, double yMinusFactor) {
        public Settings {
            gravityFactor = Settings.sanitize(gravityFactor);
            yPlusFactor = Settings.sanitize(yPlusFactor);
            yMinusFactor = Settings.sanitize(yMinusFactor);
        }

        private static double sanitize(double value) {
            return Double.isFinite(value) ? Math.max(0.0, Math.min(value, 5.0)) : 1.0;
        }
    }

    public record PredictionPath(UUID playerId, int entityId, List<class_243> positions) {
    }
}


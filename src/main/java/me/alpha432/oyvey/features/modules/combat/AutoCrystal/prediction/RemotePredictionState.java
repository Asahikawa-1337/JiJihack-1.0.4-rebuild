/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_745
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction;

import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.PredictionPlayer;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionTracker;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_745;

public final class RemotePredictionState {
    public static final int SNAPSHOT_COUNT = 7;
    private static final long INVALID_DELTA_RESET_MS = 100L;
    private static final long STALE_RESET_MS = 150L;
    private static final double MAX_DELTA_SQR = 9.0;
    private static final double GRAVITY = 0.08;
    private static final double DRAG = 0.98;
    private final Tracker[] trackers = new Tracker[7];
    private long lastLerp;
    private class_243 lastNetworkTarget;

    public void acceptTarget(class_745 player, class_243 previousTarget, class_243 target, double factor, long now) {
        if (player == null || !RemotePredictionState.finite(previousTarget) || !RemotePredictionState.finite(target)) {
            return;
        }
        class_243 delta = target.method_1020(previousTarget).method_1021(RemotePredictionState.sanitizeFactor(factor));
        boolean invalidDelta = delta.method_1027() == 0.0 || delta.method_1027() > 9.0;
        boolean oldLerp = now - this.lastLerp >= 100L;
        this.lastLerp = now;
        this.lastNetworkTarget = target;
        if (invalidDelta) {
            if (oldLerp) {
                this.rebaseWithoutPrediction(player, target);
            }
            return;
        }
        Tracker previous = null;
        for (int index = 0; index < this.trackers.length; ++index) {
            Tracker tracker = this.trackerAt(player, index);
            if (tracker == null) {
                return;
            }
            tracker.lastPrediction = now;
            if (previous == null) {
                tracker.player.syncPose((class_1657)player);
                tracker.player.moveTo(target);
                tracker.player.method_18799(delta);
                tracker.player.method_24830(true);
            } else {
                tracker.player.copyStateFrom(previous.player);
            }
            class_243 velocity = tracker.player.method_18798();
            double y = tracker.player.method_24828() ? -0.0784 : (velocity.field_1351 - 0.08) * 0.98;
            tracker.player.method_18800(delta.field_1352, y, delta.field_1350);
            tracker.player.moveOneTick(tracker.player.method_18798());
            previous = tracker;
        }
    }

    public void reset(class_745 player, class_243 target, long now) {
        if (player == null || !RemotePredictionState.finite(target)) {
            return;
        }
        this.lastNetworkTarget = target;
        this.lastLerp = now;
        this.rebaseWithoutPrediction(player, target);
    }

    public void resetIfStale(class_745 player, long now) {
        class_243 target;
        if (player == null) {
            return;
        }
        class_243 class_2432 = target = player.method_66233() == null ? null : player.method_66233().method_66265();
        if (!RemotePredictionState.finite(target)) {
            target = this.lastNetworkTarget;
        }
        if (!RemotePredictionState.finite(target)) {
            return;
        }
        for (Tracker tracker : this.trackers) {
            if (tracker == null || now - tracker.lastPrediction < 150L) break;
            tracker.player.syncPose((class_1657)player);
            tracker.player.method_18799(class_243.field_1353);
            tracker.player.moveTo(target);
        }
    }

    public Snapshot snapshot(int ticks) {
        if (ticks <= 0) {
            return null;
        }
        return this.snapshotAtIndex(Math.min(ticks - 1, this.trackers.length - 1));
    }

    public Snapshot snapshotAtIndex(int index) {
        if (index < 0 || index >= this.trackers.length || this.trackers[index] == null) {
            return null;
        }
        Tracker tracker = this.trackers[index];
        return new Snapshot(tracker.player.method_5829(), tracker.player.method_18798(), tracker.player.method_24828(), tracker.lastPrediction);
    }

    public static class_238 simulateLocalLatency(class_1657 source) {
        return RemotePredictionState.simulateLocal(source, RemotePredictionTracker.latencyTicks());
    }

    public static class_238 simulateLocal(class_1657 source, int ticks) {
        PredictionPlayer prediction = PredictionPlayer.create(source);
        if (prediction == null || ticks <= 0) {
            return source == null ? new class_238(class_243.field_1353, class_243.field_1353) : source.method_5829();
        }
        class_243 input = new class_243((double)source.field_6212, (double)source.field_6227, (double)source.field_6250);
        for (int tick = 0; tick < Math.max(0, Math.min(ticks, 16)); ++tick) {
            prediction.travelWithInput(input);
        }
        return prediction.method_5829();
    }

    public static List<class_243> simulateLocalPath(class_1657 source, int ticks) {
        PredictionPlayer prediction = PredictionPlayer.create(source);
        if (prediction == null || ticks <= 0) {
            return List.of();
        }
        class_243 input = new class_243((double)source.field_6212, (double)source.field_6227, (double)source.field_6250);
        ArrayList<class_243> positions = new ArrayList<class_243>(Math.min(ticks, 16) + 1);
        positions.add(prediction.method_73189());
        for (int tick = 0; tick < Math.max(0, Math.min(ticks, 16)); ++tick) {
            prediction.travelWithInput(input);
            positions.add(prediction.method_73189());
        }
        return List.copyOf(positions);
    }

    private Tracker trackerAt(class_745 source, int index) {
        Tracker tracker = this.trackers[index];
        if (tracker != null) {
            return tracker;
        }
        PredictionPlayer prediction = PredictionPlayer.create((class_1657)source);
        if (prediction == null) {
            return null;
        }
        this.trackers[index] = tracker = new Tracker(prediction);
        return tracker;
    }

    private void rebaseWithoutPrediction(class_745 source, class_243 target) {
        for (int index = 0; index < this.trackers.length; ++index) {
            Tracker tracker = this.trackerAt(source, index);
            if (tracker == null) continue;
            tracker.player.syncPose((class_1657)source);
            tracker.player.moveTo(target);
        }
    }

    private static boolean finite(class_243 value) {
        return value != null && Double.isFinite(value.field_1352) && Double.isFinite(value.field_1351) && Double.isFinite(value.field_1350);
    }

    private static double sanitizeFactor(double factor) {
        return Double.isFinite(factor) ? Math.max(0.1, Math.min(factor, 3.0)) : 1.0;
    }

    private static final class Tracker {
        private final PredictionPlayer player;
        private long lastPrediction;

        private Tracker(PredictionPlayer player) {
            this.player = player;
        }
    }

    public record Snapshot(class_238 box, class_243 velocity, boolean onGround, long lastPrediction) {
        public class_243 position() {
            return new class_243((this.box.field_1323 + this.box.field_1320) * 0.5, this.box.field_1322, (this.box.field_1321 + this.box.field_1324) * 0.5);
        }
    }
}


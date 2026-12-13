/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_640
 *  net.minecraft.class_745
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction;

import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionAccess;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionState;
import me.alpha432.oyvey.features.modules.misc.FakePlayerModule;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_640;
import net.minecraft.class_745;
import net.minecraft.class_746;

public final class RemotePredictionTracker {
    public static final double TRACK_RANGE_SQR = 400.0;
    public static final int LATENCY_TICKS = 7;

    private RemotePredictionTracker() {
    }

    public static boolean isTrackableRemote(class_1657 player) {
        return RemotePredictionTracker.stateFor(player) != null;
    }

    public static void capture(class_745 player, class_243 previousTarget, class_243 target) {
        class_310 minecraft = class_310.method_1551();
        RemotePredictionState state = RemotePredictionTracker.stateFor((class_1657)player);
        if (player == null || minecraft.field_1724 == null || minecraft.field_1687 == null || !AntiCheatModule.predictionEnabled() || player.method_73183() != minecraft.field_1687 || player.method_5858((class_1297)minecraft.field_1724) > 400.0 || state == null) {
            return;
        }
        state.acceptTarget(player, previousTarget, target, AntiCheatModule.predictionFactor(), RemotePredictionTracker.millis());
    }

    public static void reset(class_745 player, class_243 target) {
        class_310 minecraft = class_310.method_1551();
        RemotePredictionState state = RemotePredictionTracker.stateFor((class_1657)player);
        if (player == null || minecraft.field_1724 == null || minecraft.field_1687 == null || !AntiCheatModule.predictionEnabled() || player.method_73183() != minecraft.field_1687 || player.method_5858((class_1297)minecraft.field_1724) > 400.0 || state == null) {
            return;
        }
        state.reset(player, target, RemotePredictionTracker.millis());
    }

    public static void tick(class_746 localPlayer) {
        if (localPlayer == null || localPlayer.method_73183() == null) {
            return;
        }
        long now = RemotePredictionTracker.millis();
        for (class_1657 player : localPlayer.method_73183().method_18456()) {
            class_745 remote;
            RemotePredictionState state;
            if (!(player instanceof class_745) || (state = RemotePredictionTracker.stateFor((class_1657)(remote = (class_745)player))) == null) continue;
            state.resetIfStale(remote, now);
        }
    }

    public static RemotePredictionState.Snapshot snapshot(class_1657 player, int ticks) {
        if (!AntiCheatModule.predictionEnabled()) {
            return null;
        }
        RemotePredictionState state = RemotePredictionTracker.stateFor(player);
        if (state == null) {
            return null;
        }
        if (ticks == 7) {
            return RemotePredictionTracker.latencySnapshot(state);
        }
        return state.snapshot(ticks);
    }

    public static class_238 box(class_1657 player, int ticks) {
        RemotePredictionState.Snapshot snapshot = RemotePredictionTracker.snapshot(player, ticks);
        return snapshot == null ? null : snapshot.box();
    }

    public static List<class_243> path(class_1657 player, int ticks) {
        if (!AntiCheatModule.predictionEnabled()) {
            return List.of();
        }
        RemotePredictionState state = RemotePredictionTracker.stateFor(player);
        if (state == null) {
            return List.of();
        }
        int limit = ticks == 7 ? 7 : Math.max(0, Math.min(ticks, 7));
        ArrayList<class_243> points = new ArrayList<class_243>(limit + 1);
        points.add(player.method_73189());
        for (int index = 0; index < limit; ++index) {
            RemotePredictionState.Snapshot snapshot = state.snapshotAtIndex(index);
            if (snapshot == null) continue;
            points.add(snapshot.position());
        }
        return List.copyOf(points);
    }

    public static RemotePredictionState.Snapshot latencySnapshot(class_1657 player) {
        if (!AntiCheatModule.predictionEnabled()) {
            return null;
        }
        RemotePredictionState state = RemotePredictionTracker.stateFor(player);
        return state == null ? null : RemotePredictionTracker.latencySnapshot(state);
    }

    private static RemotePredictionState stateFor(class_1657 player) {
        if (!(player instanceof class_745) || FakePlayerModule.isFakePlayer((class_1297)player) || !(player instanceof RemotePredictionAccess)) {
            return null;
        }
        RemotePredictionAccess access = (RemotePredictionAccess)player;
        return access.lalahack$getRemotePredictionState();
    }

    private static RemotePredictionState.Snapshot latencySnapshot(RemotePredictionState state) {
        int index = Math.max(0, Math.min(RemotePredictionTracker.latencyTicks() - 1, 6));
        return state.snapshotAtIndex(index);
    }

    public static int latencyTicks() {
        class_310 minecraft = class_310.method_1551();
        if (minecraft.field_1724 == null || minecraft.method_1562() == null) {
            return 0;
        }
        class_640 info = minecraft.method_1562().method_2871(minecraft.field_1724.method_5667());
        int latency = info == null ? 0 : info.method_2959();
        return Math.max(0, Math.min(latency / 50, 4));
    }

    private static long millis() {
        return System.nanoTime() / 1000000L;
    }
}


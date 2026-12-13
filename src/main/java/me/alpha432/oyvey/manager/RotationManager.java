/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  net.minecraft.class_746
 */
package me.alpha432.oyvey.manager;

import bichi.event.system.Subscribe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import me.alpha432.oyvey.event.Stage;
import me.alpha432.oyvey.event.impl.entity.FireworkShooterRotationEvent;
import me.alpha432.oyvey.event.impl.entity.player.UpdateWalkingPlayerEvent;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.util.models.Angles;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_3532;
import net.minecraft.class_746;

public class RotationManager
implements Util {
    private final List<Callback> callbacks = new ArrayList<Callback>();
    private boolean updateRender;
    private Angles renderSnapshot;
    private Angles renderSnapshot0;
    private Angles rotationSnapshot;
    private Angles serverRotation;
    private Callback activeCallback;
    private int renderTicks;
    private int rotationSyncDepth;

    public RotationManager() {
        EVENT_BUS.register(this);
    }

    @Subscribe
    public void onUpdateWalking(UpdateWalkingPlayerEvent event) {
        if (RotationManager.mc.field_1724 == null) {
            return;
        }
        if (event.getStage() == Stage.PRE) {
            boolean reachedTarget;
            this.callbacks.removeIf(callback -> !callback.isValid());
            if (this.callbacks.isEmpty()) {
                if (this.serverRotation != null && this.renderTicks-- > 0) {
                    this.updateRenderSnapshot(this.serverRotation, true);
                } else {
                    this.renderTicks = 0;
                    this.updateRenderSnapshot(new Angles(RotationManager.mc.field_1724.method_36454(), RotationManager.mc.field_1724.method_36455()), false);
                }
                return;
            }
            Callback highest = this.callbacks.stream().max(Comparator.comparing(Callback::priority)).orElse(null);
            if (highest == null) {
                return;
            }
            this.callbacks.remove(highest);
            if (!highest.isValid()) {
                return;
            }
            Angles rotation = this.resolveRotation(highest.angles(), highest.mode());
            Angles target = highest.angles();
            boolean bl = reachedTarget = Math.abs(class_3532.method_15393((float)(rotation.yRot() - target.yRot()))) < 0.001f && Math.abs(rotation.xRot() - target.xRot()) < 0.001f;
            if (!reachedTarget) {
                this.callbacks.add(highest);
            } else {
                this.activeCallback = highest;
            }
            this.updateServerRotation(rotation);
        } else if (this.activeCallback != null) {
            if (this.activeCallback.isValid()) {
                this.activeCallback.execute();
            }
            this.activeCallback = null;
        }
    }

    @Subscribe
    public void onFireworkRotation(FireworkShooterRotationEvent event) {
        if (RotationManager.mc.field_1724 == null) {
            return;
        }
        if (event.shooter != RotationManager.mc.field_1724) {
            return;
        }
        if (!this.isRotating()) {
            return;
        }
        Angles serverRot = this.getServerRotation();
        event.yaw = serverRot.yRot();
        event.pitch = serverRot.xRot();
        event.cancel();
    }

    public void sync(Angles angles, Runnable runnable) {
        this.sync(angles, 0, runnable);
    }

    public void sync(Angles angles, int priority, Runnable runnable) {
        this.request(Type.SYNC, angles, priority, runnable, null, null);
    }

    public void sync(Angles angles, int priority, Runnable runnable, AntiCheatModule.RotateMode mode) {
        this.request(Type.SYNC, angles, priority, runnable, mode, null);
    }

    public void sync(Angles angles, int priority, Runnable runnable, AntiCheatModule.RotateMode mode, Object owner) {
        this.request(Type.SYNC, angles, priority, runnable, mode, owner);
    }

    public void sync(Angles angles, int priority, Runnable runnable, AntiCheatModule.RotateMode mode, Object owner, BooleanSupplier validity) {
        this.request(Type.SYNC, angles, priority, runnable, mode, owner, validity);
    }

    public void cancel(Object owner) {
        if (owner == null) {
            return;
        }
        this.callbacks.removeIf(callback -> callback.owner() == owner);
        if (this.activeCallback != null && this.activeCallback.owner() == owner) {
            this.activeCallback = null;
        }
        if (this.callbacks.isEmpty() && this.activeCallback == null && RotationManager.mc.field_1724 != null) {
            Angles local;
            this.serverRotation = local = new Angles(RotationManager.mc.field_1724.method_36454(), RotationManager.mc.field_1724.method_36455());
            this.renderTicks = 0;
            this.updateRenderSnapshot(local, false);
        }
    }

    public void rotateC06(Angles angles, int priority, Runnable runnable) {
        if (RotationManager.mc.field_1724 == null) {
            return;
        }
        this.silent(angles, runnable, AntiCheatModule.RotateMode.ONTICK);
    }

    public void motion(Angles angles, Runnable runnable) {
        this.motion(angles, 0, runnable);
    }

    public void motion(Angles angles, int priority, Runnable runnable) {
        this.request(Type.MOTION, angles, priority, runnable, null, null);
    }

    public void silent(Angles angles, Runnable runnable) {
        this.request(Type.SILENT, angles, 0, runnable, null, null);
    }

    public void silent(Angles angles, Runnable runnable, AntiCheatModule.RotateMode mode) {
        this.request(Type.SILENT, angles, 0, runnable, mode, null);
    }

    public boolean isRotating() {
        return this.activeCallback != null || !this.callbacks.isEmpty() || this.renderTicks > 0;
    }

    public boolean shouldMoveFix() {
        return AntiCheatModule.globalMoveFix() && this.isRotating();
    }

    public void pushPacketRotation(class_746 player) {
        if (player != null && this.isRotating()) {
            this.pushRotation(player);
        }
    }

    public void popPacketRotation(class_746 player) {
        this.popRotation(player);
    }

    public void pushMoveFixRotation(class_746 player) {
        if (player != null && this.shouldMoveFix()) {
            this.pushRotation(player);
        }
    }

    public void popMoveFixRotation(class_746 player) {
        this.popRotation(player);
    }

    public float getServerYaw() {
        return this.getServerRotation().yRot();
    }

    public float getServerPitch() {
        return this.getServerRotation().xRot();
    }

    public boolean inFov(Angles target, float fov) {
        float pitchDelta;
        if (RotationManager.mc.field_1724 == null || target == null || !Float.isFinite(fov)) {
            return false;
        }
        Angles current = this.getServerRotation();
        float yawDelta = class_3532.method_15393((float)(target.yRot() - current.yRot()));
        return yawDelta * yawDelta + (pitchDelta = target.xRot() - current.xRot()) * pitchDelta <= fov * fov;
    }

    public Angles getLerpRenderSnapshot(float lerp) {
        if (!this.updateRender) {
            return null;
        }
        if (this.renderSnapshot0 == null || this.renderSnapshot == null) {
            return this.renderSnapshot;
        }
        return new Angles(class_3532.method_16439((float)lerp, (float)this.renderSnapshot0.yRot(), (float)this.renderSnapshot.yRot()), class_3532.method_16439((float)lerp, (float)this.renderSnapshot0.xRot(), (float)this.renderSnapshot.xRot()));
    }

    public void sendDuplicate(float yaw, float pitch) {
    }

    public boolean hasHigherPriorityActive(int priority) {
        if (this.activeCallback != null && this.activeCallback.isValid() && this.activeCallback.priority() > priority) {
            return true;
        }
        this.callbacks.removeIf(callback -> !callback.isValid());
        for (Callback c : this.callbacks) {
            if (c.priority() <= priority) continue;
            return true;
        }
        return false;
    }

    private void request(Type type, Angles angles, int priority, Runnable runnable, AntiCheatModule.RotateMode requestedMode, Object owner) {
        this.request(type, angles, priority, runnable, requestedMode, owner, null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void request(Type type, Angles angles, int priority, Runnable runnable, AntiCheatModule.RotateMode requestedMode, Object owner, BooleanSupplier validity) {
        AntiCheatModule.RotateMode mode = requestedMode;
        if (mode == null) {
            mode = AntiCheatModule.globalRotateMode();
        }
        if (mode == AntiCheatModule.RotateMode.C06) {
            mode = AntiCheatModule.RotateMode.ONTICK;
        }
        Callback callback = new Callback(type, angles, priority, runnable, mode, owner, validity);
        if (type == Type.SILENT) {
            if (this.hasHigherPriorityActive(priority)) {
                return;
            }
            this.callbacks.removeIf(existing -> existing.priority() < priority);
            if (this.activeCallback != null && this.activeCallback.priority() < priority) {
                this.activeCallback = null;
            }
            Angles rotation = this.resolveRotation(angles, mode);
            this.updateServerRotation(rotation);
            if (RotationManager.mc.field_1724 != null) {
                float oldYaw = RotationManager.mc.field_1724.method_36454();
                float oldPitch = RotationManager.mc.field_1724.method_36455();
                RotationManager.mc.field_1724.method_36456(rotation.yRot());
                RotationManager.mc.field_1724.method_36457(rotation.xRot());
                try {
                    callback.execute();
                }
                finally {
                    RotationManager.mc.field_1724.method_36456(oldYaw);
                    RotationManager.mc.field_1724.method_36457(oldPitch);
                }
            } else {
                callback.execute();
            }
        } else {
            this.callbacks.removeIf(existing -> existing.sameRequest(callback));
            this.callbacks.add(callback);
        }
    }

    private Angles getServerRotation() {
        if (this.serverRotation != null) {
            return this.serverRotation;
        }
        if (RotationManager.mc.field_1724 == null) {
            return new Angles(0.0f, 0.0f);
        }
        return new Angles(RotationManager.mc.field_1724.method_36454(), RotationManager.mc.field_1724.method_36455());
    }

    private Angles resolveRotation(Angles target, AntiCheatModule.RotateMode mode) {
        if (mode != AntiCheatModule.RotateMode.SMOOTH) {
            return target;
        }
        Angles current = this.getServerRotation();
        float speed = AntiCheatModule.globalRotateSpeed();
        float yawDelta = class_3532.method_15393((float)(target.yRot() - current.yRot()));
        float pitchDelta = target.xRot() - current.xRot();
        float yaw = current.yRot() + class_3532.method_15363((float)yawDelta, (float)(-speed), (float)speed);
        float pitch = class_3532.method_15363((float)(current.xRot() + class_3532.method_15363((float)pitchDelta, (float)(-speed), (float)speed)), (float)-90.0f, (float)90.0f);
        return new Angles(yaw, pitch);
    }

    private void updateServerRotation(Angles rotation) {
        this.serverRotation = rotation;
        this.renderTicks = 10;
        this.updateRenderSnapshot(rotation, true);
    }

    private void pushRotation(class_746 player) {
        if (this.rotationSyncDepth++ != 0) {
            return;
        }
        this.rotationSnapshot = new Angles(player.method_36454(), player.method_36455());
        Angles rotation = this.getServerRotation();
        player.method_36456(rotation.yRot());
        player.method_36457(rotation.xRot());
    }

    private void popRotation(class_746 player) {
        if (player == null || this.rotationSyncDepth == 0) {
            return;
        }
        if (--this.rotationSyncDepth != 0 || this.rotationSnapshot == null) {
            return;
        }
        player.method_36456(this.rotationSnapshot.yRot());
        player.method_36457(this.rotationSnapshot.xRot());
        this.rotationSnapshot = null;
    }

    private void updateRenderSnapshot(Angles angles, boolean update) {
        if (this.renderSnapshot == null || !update) {
            this.renderSnapshot0 = angles;
            this.renderSnapshot = angles;
            this.updateRender = update;
            return;
        }
        this.renderSnapshot0 = this.renderSnapshot;
        this.renderSnapshot = angles;
        this.updateRender = true;
        if (class_3532.method_15379((float)(this.renderSnapshot.yRot() - this.renderSnapshot0.yRot())) > 320.0f) {
            this.renderSnapshot0 = this.renderSnapshot;
        }
    }

    record Callback(Type type, Angles angles, int priority, Runnable action, AntiCheatModule.RotateMode mode, Object owner, BooleanSupplier validity) {
        boolean isValid() {
            return this.validity == null || this.validity.getAsBoolean();
        }

        boolean sameRequest(Callback other) {
            if (this.owner == null || this.owner != other.owner || this.type != other.type || this.mode != other.mode) {
                return false;
            }
            return Math.abs(class_3532.method_15393((float)(this.angles.yRot() - other.angles.yRot()))) < 0.01f && Math.abs(this.angles.xRot() - other.angles.xRot()) < 0.01f;
        }

        public void execute() {
            if (this.action != null) {
                this.action.run();
            }
        }
    }

    public static enum Type {
        MOTION,
        SYNC,
        SILENT;

    }
}


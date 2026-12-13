/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.movement;

public final class FireworkFlightRotation {
    private FireworkFlightRotation() {
    }

    public static boolean shouldRotate(boolean enabled, boolean flying, boolean onlyUpWithFollower, boolean followerEnabled, boolean jump, boolean sneak) {
        return enabled && flying && (!onlyUpWithFollower || !followerEnabled || jump && !sneak);
    }

    public static Heading heading(float cameraYaw, float previousYaw, float previousPitch, boolean forward, boolean back, boolean left, boolean right, boolean jump, boolean sneak) {
        float yaw;
        int longitudinal = (forward ? 1 : 0) - (back ? 1 : 0);
        int lateral = (left ? 1 : 0) - (right ? 1 : 0);
        boolean moving = longitudinal != 0 || lateral != 0;
        float f = yaw = moving ? FireworkFlightRotation.wrap(cameraYaw + (float)Math.toDegrees(Math.atan2(-lateral, longitudinal))) : previousYaw;
        float pitch = moving ? (sneak ? 45.0f : (jump ? -45.0f : -1.9f)) : (sneak ? 89.0f : (jump ? -89.0f : previousPitch));
        return new Heading(yaw, pitch);
    }

    public static double[] horizontal(double speed, float yaw, boolean moving) {
        if (!moving) {
            return new double[]{0.0, 0.0};
        }
        double radians = Math.toRadians(yaw);
        return new double[]{-Math.sin(radians) * speed, Math.cos(radians) * speed};
    }

    private static float wrap(float angle) {
        float result = angle % 360.0f;
        if (result >= 180.0f) {
            result -= 360.0f;
        }
        if (result < -180.0f) {
            result += 360.0f;
        }
        return result;
    }

    public record Heading(float yaw, float pitch) {
    }
}


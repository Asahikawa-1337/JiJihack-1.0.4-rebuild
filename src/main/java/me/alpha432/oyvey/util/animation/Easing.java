/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.animation;

public enum Easing {
    OUT_CUBIC{

        @Override
        protected float inc0(float value) {
            float inverse = 1.0f - value;
            return 1.0f - inverse * inverse * inverse;
        }
    }
    ,
    OUT_EXPO{

        @Override
        protected float inc0(float value) {
            return value >= 1.0f ? 1.0f : 1.0f - (float)Math.pow(2.0, -10.0f * value);
        }
    };


    public float incOrDec(float delta, float min, float max) {
        return min + (max - min) * this.inc(delta);
    }

    public float inc(float value) {
        if (value <= 0.0f) {
            return 0.0f;
        }
        if (value >= 1.0f) {
            return 1.0f;
        }
        return this.inc0(value);
    }

    protected abstract float inc0(float var1);

    public static float toDelta(long start, float length) {
        return Math.max(0.0f, Math.min(1.0f, (float)(System.currentTimeMillis() - start) / length));
    }
}


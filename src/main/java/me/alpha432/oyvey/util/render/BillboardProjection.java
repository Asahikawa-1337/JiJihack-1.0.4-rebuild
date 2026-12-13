/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Vector4f
 */
package me.alpha432.oyvey.util.render;

import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class BillboardProjection {
    private final Vector4f bl = new Vector4f();
    private final Vector4f br = new Vector4f();
    private final Vector4f tl = new Vector4f();
    private final Vector4f tr = new Vector4f();

    public boolean project(Matrix4f matrix, double x, double y, double z, float width, float height, float widthScale, float screenWidth, float screenHeight, Vector4f result) {
        if (x * x + y * y + z * z < 0.05) {
            return false;
        }
        double length = Math.sqrt(x * x + z * z);
        double half = (double)width * 0.5 * (double)widthScale;
        double rx = length > 0.001 ? -z / length * half : half;
        double rz = length > 0.001 ? x / length * half : 0.0;
        boolean a = BillboardProjection.point(matrix, x - rx, y, z - rz, screenWidth, screenHeight, this.bl);
        boolean b = BillboardProjection.point(matrix, x + rx, y, z + rz, screenWidth, screenHeight, this.br);
        boolean c = BillboardProjection.point(matrix, x - rx, y + (double)height, z - rz, screenWidth, screenHeight, this.tl);
        boolean d = BillboardProjection.point(matrix, x + rx, y + (double)height, z + rz, screenWidth, screenHeight, this.tr);
        if (!(a && b && c && d)) {
            if (!BillboardProjection.point(matrix, x, y, z, screenWidth, screenHeight, this.bl) || !BillboardProjection.point(matrix, x, y + (double)height, z, screenWidth, screenHeight, this.tl)) {
                return false;
            }
            float h = Math.abs(this.bl.y - this.tl.y);
            float w = h * (width / Math.max(0.1f, height)) * widthScale;
            result.set(this.bl.x - w * 0.5f, this.tl.y, this.bl.x + w * 0.5f, this.bl.y);
        } else {
            result.set(Math.min(Math.min(this.bl.x, this.br.x), Math.min(this.tl.x, this.tr.x)), Math.min(Math.min(this.bl.y, this.br.y), Math.min(this.tl.y, this.tr.y)), Math.max(Math.max(this.bl.x, this.br.x), Math.max(this.tl.x, this.tr.x)), Math.max(Math.max(this.bl.y, this.br.y), Math.max(this.tl.y, this.tr.y)));
        }
        return result.isFinite();
    }

    private static boolean point(Matrix4f matrix, double x, double y, double z, float screenWidth, float screenHeight, Vector4f out) {
        matrix.transform(out.set((float)x, (float)y, (float)z, 1.0f));
        if (out.w <= 0.05f) {
            return false;
        }
        out.x = (out.x / out.w + 1.0f) * 0.5f * screenWidth;
        out.y = (1.0f - out.y / out.w) * 0.5f * screenHeight;
        return true;
    }

    public static boolean intersectsScreen(Vector4f box, float width, float height, float padding) {
        return box.z >= -padding && box.x <= width + padding && box.w >= -padding && box.y <= height + padding;
    }
}


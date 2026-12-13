/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11902
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector4f
 */
package me.alpha432.oyvey.util.render;

import me.alpha432.oyvey.features.modules.render.CameraModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_11902;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class ProjectionUtil
implements Util {
    public static Matrix4f getMVPMatrix() {
        class_1297 camEntity;
        class_4184 camera = ProjectionUtil.mc.field_1773.method_19418();
        float fov = ProjectionUtil.getEffectiveFov();
        float aspect = ProjectionUtil.getEffectiveAspectRatio();
        Matrix4f projMatrix = new Matrix4f().perspective(fov * ((float)Math.PI / 180), aspect, 0.05f, ProjectionUtil.mc.field_1773.method_32796());
        if (((Boolean)ProjectionUtil.mc.field_1690.method_42448().method_41753()).booleanValue() && (camEntity = mc.method_1560()) instanceof class_742) {
            class_742 player = (class_742)camEntity;
            class_11902 avatarState = player.method_74192();
            float f = camera.method_55437();
            float g = avatarState.method_74205(f);
            float h = avatarState.method_74204(f);
            class_4587 bobStack = new class_4587();
            bobStack.method_46416(class_3532.method_15374((double)(g * (float)Math.PI)) * h * 0.5f, -Math.abs(class_3532.method_15362((double)(g * (float)Math.PI)) * h), 0.0f);
            bobStack.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(class_3532.method_15374((double)(g * (float)Math.PI)) * h * 3.0f));
            bobStack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(Math.abs(class_3532.method_15362((double)(g * (float)Math.PI - 0.2f))) * h * 5.0f));
            projMatrix.mul((Matrix4fc)bobStack.method_23760().method_23761());
        }
        Quaternionf rot = camera.method_23767().conjugate(new Quaternionf());
        Matrix4f viewMatrix = new Matrix4f().rotation((Quaternionfc)rot);
        return projMatrix.mul((Matrix4fc)viewMatrix);
    }

    public static Vector3f toScreen(double worldX, double worldY, double worldZ, Matrix4f mvpMatrix) {
        class_4184 camera = ProjectionUtil.mc.field_1773.method_19418();
        class_243 camPos = camera.method_71156();
        Vector4f clip = new Vector4f((float)(worldX - camPos.field_1352), (float)(worldY - camPos.field_1351), (float)(worldZ - camPos.field_1350), 1.0f);
        mvpMatrix.transform(clip);
        if (clip.w <= 0.05f) {
            return null;
        }
        float ndcX = clip.x / clip.w;
        float ndcY = clip.y / clip.w;
        float guiScale = mc.method_22683().method_4495();
        float screenW = (float)mc.method_22683().method_4489() / guiScale;
        float screenH = (float)mc.method_22683().method_4506() / guiScale;
        float screenX = (ndcX + 1.0f) * 0.5f * screenW;
        float screenY = (1.0f - ndcY) * 0.5f * screenH;
        return new Vector3f(screenX, screenY, clip.w);
    }

    public static Vector3f toScreen(class_243 pos, Matrix4f mvpMatrix) {
        return ProjectionUtil.toScreen(pos.field_1352, pos.field_1351, pos.field_1350, mvpMatrix);
    }

    public static Vector4f projectEntity(class_1297 entity, float tickDelta, Matrix4f mvpMatrix, float widthScale) {
        class_4184 camera = ProjectionUtil.mc.field_1773.method_19418();
        class_243 camPos = camera.method_71156();
        double posX = class_3532.method_16436((double)tickDelta, (double)entity.field_6014, (double)entity.method_23317());
        double posY = class_3532.method_16436((double)tickDelta, (double)entity.field_6036, (double)entity.method_23318());
        double posZ = class_3532.method_16436((double)tickDelta, (double)entity.field_5969, (double)entity.method_23321());
        class_243 feet = new class_243(posX, posY, posZ);
        float entityW = entity.method_17681();
        float entityH = entity.method_17682();
        double halfW = (double)entityW * 0.5 * (double)widthScale;
        class_243 toEntity = feet.method_1020(camPos);
        double distSq = toEntity.method_1027();
        if (distSq < 0.05) {
            return null;
        }
        double xzLen = Math.sqrt(toEntity.field_1352 * toEntity.field_1352 + toEntity.field_1350 * toEntity.field_1350);
        class_243 rightVec = xzLen > 0.001 ? new class_243(-toEntity.field_1350 / xzLen, 0.0, toEntity.field_1352 / xzLen) : new class_243(1.0, 0.0, 0.0);
        class_243 bLeft = feet.method_1019(rightVec.method_1021(-halfW));
        class_243 bRight = feet.method_1019(rightVec.method_1021(halfW));
        class_243 tLeft = bLeft.method_1031(0.0, (double)entityH, 0.0);
        class_243 tRight = bRight.method_1031(0.0, (double)entityH, 0.0);
        Vector3f sBL = ProjectionUtil.toScreen(bLeft, mvpMatrix);
        Vector3f sBR = ProjectionUtil.toScreen(bRight, mvpMatrix);
        Vector3f sTL = ProjectionUtil.toScreen(tLeft, mvpMatrix);
        Vector3f sTR = ProjectionUtil.toScreen(tRight, mvpMatrix);
        if (sBL == null || sBR == null || sTL == null || sTR == null) {
            Vector3f sFeet = ProjectionUtil.toScreen(feet, mvpMatrix);
            Vector3f sHead = ProjectionUtil.toScreen(feet.method_1031(0.0, (double)entityH, 0.0), mvpMatrix);
            if (sFeet == null || sHead == null) {
                return null;
            }
            float h = Math.abs(sFeet.y - sHead.y);
            float w = h * (entityW / Math.max(0.1f, entityH)) * widthScale;
            return new Vector4f(sFeet.x - w * 0.5f, sHead.y, sFeet.x + w * 0.5f, sFeet.y);
        }
        float left = Math.min(Math.min(sBL.x, sBR.x), Math.min(sTL.x, sTR.x));
        float right = Math.max(Math.max(sBL.x, sBR.x), Math.max(sTL.x, sTR.x));
        float top = Math.min(Math.min(sBL.y, sBR.y), Math.min(sTL.y, sTR.y));
        float bottom = Math.max(Math.max(sBL.y, sBR.y), Math.max(sTL.y, sTR.y));
        return new Vector4f(left, top, right, bottom);
    }

    private static float getEffectiveFov() {
        CameraModule cam = CameraModule.getInstance();
        if (cam != null && cam.isFovOn()) {
            return cam.fovValue.getValue().floatValue();
        }
        return ((Integer)ProjectionUtil.mc.field_1690.method_41808().method_41753()).intValue();
    }

    private static float getEffectiveAspectRatio() {
        CameraModule cam = CameraModule.getInstance();
        if (cam != null && cam.isAspectRatioOn()) {
            return cam.ratio.getValue().floatValue();
        }
        return (float)mc.method_22683().method_4489() / Math.max(1.0f, (float)mc.method_22683().method_4506());
    }
}


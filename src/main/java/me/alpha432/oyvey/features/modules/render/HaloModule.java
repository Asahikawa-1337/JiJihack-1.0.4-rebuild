/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_243
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package me.alpha432.oyvey.features.modules.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.Layers;
import net.minecraft.class_243;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class HaloModule
extends Module {
    public static HaloModule INSTANCE;
    public final Setting<Boolean> firstPerson = this.bool("FirstPerson", true);
    public final Setting<Boolean> followHead = this.bool("FollowPitch", false);
    public final Setting<Integer> style = this.num("StyleID", Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(3), 1);
    public final Setting<Float> size = this.num("Size", Float.valueOf(1.1f), Float.valueOf(0.1f), Float.valueOf(3.0f), Float.valueOf(0.1f));
    public final Setting<Float> spacing = this.num("Spacing", Float.valueOf(0.9f), Float.valueOf(0.5f), Float.valueOf(2.0f), Float.valueOf(0.05f));
    public final Setting<Float> yawRotation = this.num("RotateX", Float.valueOf(0.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(1.0f));
    public final Setting<Float> pitchRotation = this.num("RotateY", Float.valueOf(-1.0f), Float.valueOf(-180.0f), Float.valueOf(180.0f), Float.valueOf(1.0f));
    public final Setting<Color> color = this.color("Color", Color.WHITE);
    private final List<HaloStyle> styles = List.of(new HaloStyle(0.08, "shiroko/layer0.png", "shiroko/layer1.png"), new HaloStyle(0.08, "serika/layer0.png", "serika/layer1.png"), new HaloStyle(0.06, "hoshino/layer0.png", "hoshino/layer1.png", "hoshino/layer2.png"), new HaloStyle(0.0, "logo.png"));

    public HaloModule() {
        super("Halo", "Renders a layered Blue Archive style halo.", Module.Category.RENDER);
        INSTANCE = this;
    }

    @Override
    public void onRender3D(Render3DEvent event) {
        if (HaloModule.nullCheck()) {
            return;
        }
        if (HaloModule.mc.field_1690.method_31044().method_31034() && !this.firstPerson.getValue().booleanValue()) {
            return;
        }
        HaloStyle halo = this.styles.get(Math.max(0, Math.min(this.style.getValue(), this.styles.size() - 1)));
        float partial = event.getDelta();
        class_243 camera = HaloModule.mc.method_1561().field_4686.method_71156();
        class_243 center = new class_243(class_3532.method_16436((double)partial, (double)HaloModule.mc.field_1724.field_6038, (double)HaloModule.mc.field_1724.method_23317()), class_3532.method_16436((double)partial, (double)HaloModule.mc.field_1724.field_5971, (double)HaloModule.mc.field_1724.method_23318()) + (double)HaloModule.mc.field_1724.method_17682() + 0.3, class_3532.method_16436((double)partial, (double)HaloModule.mc.field_1724.field_5989, (double)HaloModule.mc.field_1724.method_23321()));
        double bob = Math.sin((double)(System.currentTimeMillis() % 4000L) / 2000.0 * Math.PI) * 0.05 + 0.05;
        center = center.method_1031(0.0, bob, 0.0);
        class_4587 matrices = event.getMatrix();
        matrices.method_22903();
        matrices.method_22904(center.field_1352 - camera.field_1352, center.field_1351 - camera.field_1351, center.field_1350 - camera.field_1350);
        float bodyYaw = class_3532.method_17821((float)partial, (float)HaloModule.mc.field_1724.field_6220, (float)HaloModule.mc.field_1724.field_6283);
        matrices.method_22907((Quaternionfc)class_7833.field_40716.rotationDegrees(bodyYaw));
        if (this.followHead.getValue().booleanValue()) {
            matrices.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(HaloModule.mc.field_1773.method_19418().method_19329()));
        }
        matrices.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(this.yawRotation.getValue().floatValue()));
        matrices.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(this.pitchRotation.getValue().floatValue()));
        matrices.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(90.0f));
        float haloSize = this.size.getValue().floatValue();
        float half = haloSize / 2.0f;
        Matrix4f matrix = matrices.method_23760().method_23761();
        Color tint = this.color.getValue();
        int layer = 0;
        for (class_2960 texture : halo.textures) {
            class_287 buffer = class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1575);
            float offset = (float)(-halo.spacing * (double)haloSize / 1.5 * (double)layer);
            HaloModule.vertex(buffer, matrix, -half, half, offset, 0.0f, 1.0f, tint);
            HaloModule.vertex(buffer, matrix, half, half, offset, 1.0f, 1.0f, tint);
            HaloModule.vertex(buffer, matrix, half, -half, offset, 1.0f, 0.0f, tint);
            HaloModule.vertex(buffer, matrix, -half, -half, offset, 0.0f, 0.0f, tint);
            Layers.particle(texture).method_60895(buffer.method_60800());
            ++layer;
        }
        matrices.method_22909();
    }

    private static void vertex(class_287 buffer, Matrix4f matrix, float x, float y, float z, float u, float v, Color tint) {
        buffer.method_22918((Matrix4fc)matrix, x, y, z).method_22913(u, v).method_1336(tint.getRed(), tint.getGreen(), tint.getBlue(), tint.getAlpha());
    }

    private record HaloStyle(double spacing, List<class_2960> textures) {
        private HaloStyle(double spacing, String ... paths) {
            this(spacing, Arrays.stream(paths).map(path -> class_2960.method_60655((String)"lalahack", (String)("textures/halo/" + path))).toList());
        }
    }
}


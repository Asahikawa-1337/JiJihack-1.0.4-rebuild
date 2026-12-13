/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.jetbrains.annotations.Nullable
 */
package me.alpha432.oyvey.util.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.function.Consumer;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.jetbrains.annotations.Nullable;

public record FontRunRenderState(class_11231 textureSetup, class_8030 scissorArea, class_8030 bounds, Consumer<class_4588> vertices)
implements class_11244 {

    public FontRunRenderState(class_11231 textureSetup, @Nullable class_8030 scissorArea, class_8030 bounds, Consumer<class_4588> vertices) {
        this.textureSetup = textureSetup;
        this.scissorArea = scissorArea;
        this.bounds = bounds;
        this.vertices = vertices;
    }

    public RenderPipeline comp_4055() {
        return class_10799.field_56883;
    }

    public void method_70917(class_4588 consumer) {
        this.vertices.accept(consumer);
    }




    public class_11231 comp_4056() {
        return this.textureSetup;
    }

    @Nullable
    public class_8030 comp_4069() {
        return this.scissorArea;
    }

    public class_8030 comp_4274() {
        return this.bounds;
    }

    public Consumer<class_4588> vertices() {
        return this.vertices;
    }
}


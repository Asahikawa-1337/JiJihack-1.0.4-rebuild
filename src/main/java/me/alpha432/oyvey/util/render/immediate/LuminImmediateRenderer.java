/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.minecraft.class_1044
 *  net.minecraft.class_12250
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_9848
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryUtil
 */
package me.alpha432.oyvey.util.render.immediate;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import me.alpha432.oyvey.util.render.LuminRenderSystem;
import me.alpha432.oyvey.util.render.buffer.LuminRingBuffer;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1044;
import net.minecraft.class_12250;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_9848;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryUtil;

public final class LuminImmediateRenderer {
    private static final long DEFAULT_BUFFER_SIZE = 0x100000L;
    private static final boolean LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
    private static final Channel POS_COLOR_QUADS = new Channel(class_290.field_1576, VertexFormat.class_5596.field_27382);
    private static final Channel POS_COLOR_TRIANGLE_STRIP = new Channel(class_290.field_1576, VertexFormat.class_5596.field_27380);
    private static final Channel POS_COLOR_TRIANGLE_FAN = new Channel(class_290.field_1576, VertexFormat.class_5596.field_27381);
    private static final Channel POS_TEX_COLOR_QUADS = new Channel(class_290.field_1575, VertexFormat.class_5596.field_27382);
    private static final Channel POS_COLOR_NORMAL_LINE_WIDTH_LINES = new Channel(class_290.field_63455, VertexFormat.class_5596.field_27377);

    private LuminImmediateRenderer() {
    }

    public static PosColorQuads beginPosColorQuads(RenderPipeline pipeline) {
        return new PosColorQuads(POS_COLOR_QUADS.begin(pipeline, null));
    }

    public static PosColorTriangleStrip beginPosColorTriangleStrip(RenderPipeline pipeline) {
        return new PosColorTriangleStrip(POS_COLOR_TRIANGLE_STRIP.begin(pipeline, null));
    }

    public static PosColorTriangleFan beginPosColorTriangleFan(RenderPipeline pipeline) {
        return new PosColorTriangleFan(POS_COLOR_TRIANGLE_FAN.begin(pipeline, null));
    }

    public static PosTexColorQuads beginPosTexColorQuads(RenderPipeline pipeline, class_2960 texture) {
        return new PosTexColorQuads(POS_TEX_COLOR_QUADS.begin(pipeline, texture));
    }

    public static Lines beginLines(RenderPipeline pipeline) {
        return new Lines(POS_COLOR_NORMAL_LINE_WIDTH_LINES.begin(pipeline, null));
    }

    public static void endFrame() {
        POS_COLOR_QUADS.endFrame();
        POS_COLOR_TRIANGLE_STRIP.endFrame();
        POS_COLOR_TRIANGLE_FAN.endFrame();
        POS_TEX_COLOR_QUADS.endFrame();
        POS_COLOR_NORMAL_LINE_WIDTH_LINES.endFrame();
    }

    public static final class PosColorQuads {
        private final Channel channel;

        private PosColorQuads(Channel channel) {
            this.channel = channel;
        }

        public void vertex(Matrix4f matrix, float x, float y, float z, int color) {
            this.channel.putPosition(matrix, x, y, z);
            this.channel.putColor(color);
            this.channel.finishVertex();
        }

        public void end() {
            this.channel.drawAndReset();
        }
    }

    private static final class Channel {
        private final LuminRingBuffer ringBuffer;
        private final VertexFormat format;
        private final VertexFormat.class_5596 mode;
        private final int stride;
        private final int positionOffset;
        private final int colorOffset;
        private final int uvOffset;
        private final int normalOffset;
        private final int lineWidthOffset;
        private final Vector3f posTmp = new Vector3f();
        private boolean building;
        private long currentOffset;
        private long frameOffset;
        private long batchStartOffset;
        private int vertexCount;
        private boolean frameUsed;
        private long vertexBaseAddr;
        private RenderPipeline pipeline;
        private class_2960 texture;

        private Channel(VertexFormat format, VertexFormat.class_5596 mode) {
            this.ringBuffer = new LuminRingBuffer(0x100000L, 32);
            this.format = format;
            this.mode = mode;
            this.stride = format.getVertexSize();
            this.positionOffset = Channel.resolveOffset(format, VertexFormatElement.POSITION);
            this.colorOffset = Channel.resolveOffset(format, VertexFormatElement.COLOR);
            this.uvOffset = Channel.resolveOffset(format, VertexFormatElement.UV0);
            this.normalOffset = Channel.resolveOffset(format, VertexFormatElement.NORMAL);
            this.lineWidthOffset = Channel.resolveOffset(format, VertexFormatElement.LINE_WIDTH);
        }

        private static int resolveOffset(VertexFormat format, VertexFormatElement element) {
            return format.contains(element) ? format.getOffset(element) : -1;
        }

        private Channel begin(RenderPipeline pipeline, class_2960 texture) {
            if (this.building) {
                throw new IllegalStateException("Immediate channel is already building");
            }
            this.building = true;
            this.currentOffset = this.frameOffset;
            this.batchStartOffset = this.frameOffset;
            this.vertexCount = 0;
            this.pipeline = pipeline;
            this.texture = texture;
            this.ringBuffer.tryMap();
            return this;
        }

        private void putPosition(Matrix4f matrix, float x, float y, float z) {
            if (this.positionOffset < 0 || !this.ensureCapacity()) {
                return;
            }
            matrix.transformPosition(x, y, z, this.posTmp);
            long p = this.vertexBaseAddr + (long)this.positionOffset;
            MemoryUtil.memPutFloat((long)p, (float)this.posTmp.x);
            MemoryUtil.memPutFloat((long)(p + 4L), (float)this.posTmp.y);
            MemoryUtil.memPutFloat((long)(p + 8L), (float)this.posTmp.z);
        }

        private void putColor(int color) {
            if (this.colorOffset < 0 || !this.ensureCapacity()) {
                return;
            }
            int abgr = class_9848.method_61337((int)color);
            long p = this.vertexBaseAddr + (long)this.colorOffset;
            MemoryUtil.memPutInt((long)p, (int)(LITTLE_ENDIAN ? abgr : Integer.reverseBytes(abgr)));
        }

        private void putUv(float u, float v) {
            if (this.uvOffset < 0 || !this.ensureCapacity()) {
                return;
            }
            long p = this.vertexBaseAddr + (long)this.uvOffset;
            MemoryUtil.memPutFloat((long)p, (float)u);
            MemoryUtil.memPutFloat((long)(p + 4L), (float)v);
        }

        private void putNormal(float nx, float ny, float nz) {
            if (this.normalOffset < 0 || !this.ensureCapacity()) {
                return;
            }
            long p = this.vertexBaseAddr + (long)this.normalOffset;
            MemoryUtil.memPutByte((long)p, (byte)Channel.packNormal(nx));
            MemoryUtil.memPutByte((long)(p + 1L), (byte)Channel.packNormal(ny));
            MemoryUtil.memPutByte((long)(p + 2L), (byte)Channel.packNormal(nz));
        }

        private void putLineWidth(float width) {
            if (this.lineWidthOffset < 0 || !this.ensureCapacity()) {
                return;
            }
            MemoryUtil.memPutFloat((long)(this.vertexBaseAddr + (long)this.lineWidthOffset), (float)width);
        }

        private void finishVertex() {
            if (!this.building || this.vertexBaseAddr == 0L) {
                return;
            }
            long completedVertexBaseAddr = this.vertexBaseAddr;
            this.currentOffset += (long)this.stride;
            ++this.vertexCount;
            if (this.mode == VertexFormat.class_5596.field_27377) {
                long duplicateVertexBaseAddr = MemoryUtil.memAddress((ByteBuffer)this.ringBuffer.getMappedBuffer()) + this.currentOffset;
                MemoryUtil.memCopy((long)completedVertexBaseAddr, (long)duplicateVertexBaseAddr, (long)this.stride);
                this.currentOffset += (long)this.stride;
                ++this.vertexCount;
            }
            this.vertexBaseAddr = 0L;
        }

        private boolean ensureCapacity() {
            if (!this.building) {
                return false;
            }
            if (this.vertexBaseAddr != 0L) {
                return true;
            }
            long requiredBytes = this.mode == VertexFormat.class_5596.field_27377 ? (long)this.stride * 2L : (long)this.stride;
            this.ringBuffer.ensureCapacity(this.currentOffset + requiredBytes);
            if (!this.ringBuffer.isMapped()) {
                this.ringBuffer.tryMap();
            }
            this.vertexBaseAddr = MemoryUtil.memAddress((ByteBuffer)this.ringBuffer.getMappedBuffer()) + this.currentOffset;
            return true;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled force condition propagation
         * Lifted jumps to return sites
         */
        private void drawAndReset() {
            boolean submittedDraw = false;
            long completedOffset = this.currentOffset;
            try {
                if (this.vertexCount <= 0) {
                    return;
                }
                if (this.ringBuffer.isMapped()) {
                    this.ringBuffer.unmap();
                }
                GpuTextureView colorView = LuminRenderSystem.resolveColorView();
                GpuTextureView depthView = LuminRenderSystem.resolveDepthView();
                if (colorView == null) {
                    return;
                }
                GpuBufferSlice dynamicUniforms = RenderSystem.getDynamicUniforms().method_71106((Matrix4fc)RenderSystem.getModelViewMatrix(), (Vector4fc)new Vector4f(1.0f, 1.0f, 1.0f, 1.0f), (Vector3fc)new Vector3f(0.0f, 0.0f, 0.0f), (Matrix4fc)class_12250.field_64068.method_76030());
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Lumin Immediate Draw", colorView, OptionalInt.empty(), depthView, OptionalDouble.empty());){
                    pass.setPipeline(this.pipeline);
                    RenderSystem.bindDefaultUniforms((RenderPass)pass);
                    pass.setUniform("DynamicTransforms", dynamicUniforms);
                    pass.setVertexBuffer(0, this.ringBuffer.getGpuBuffer());
                    if (this.texture != null) {
                        class_1044 textureObject = Util.mc.method_1531().method_4619(this.texture);
                        pass.bindTexture("Sampler0", textureObject.method_71659(), textureObject.method_75484());
                    }
                    switch (this.mode) {
                        case field_27377: 
                        case field_27382: {
                            int indexCount = this.mode.method_31973(this.vertexCount);
                            if (indexCount <= 0) return;
                            RenderSystem.class_5590 autoIndices = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)this.mode);
                            GpuBuffer ibo = autoIndices.method_68274(indexCount);
                            pass.setIndexBuffer(ibo, autoIndices.method_31924());
                            pass.drawIndexed(Math.toIntExact(this.batchStartOffset / (long)this.stride), 0, indexCount, 1);
                            submittedDraw = true;
                            return;
                        }
                        default: {
                            pass.draw(Math.toIntExact(this.batchStartOffset / (long)this.stride), this.vertexCount);
                            submittedDraw = true;
                            return;
                        }
                    }
                }
            }
            finally {
                if (this.ringBuffer.isMapped()) {
                    this.ringBuffer.unmap();
                }
                if (submittedDraw) {
                    this.frameUsed = true;
                    this.frameOffset = completedOffset;
                }
                this.building = false;
                this.currentOffset = this.frameOffset;
                this.batchStartOffset = this.frameOffset;
                this.vertexCount = 0;
                this.vertexBaseAddr = 0L;
                this.pipeline = null;
                this.texture = null;
            }
        }

        private void endFrame() {
            if (this.ringBuffer.isMapped()) {
                this.ringBuffer.unmap();
            }
            if (this.frameUsed) {
                this.ringBuffer.rotate();
            }
            this.frameUsed = false;
            this.frameOffset = 0L;
            this.currentOffset = 0L;
            this.batchStartOffset = 0L;
        }

        private static byte packNormal(float value) {
            float clamped = class_3532.method_15363((float)value, (float)-1.0f, (float)1.0f);
            return (byte)((int)(clamped * 127.0f) & 0xFF);
        }
    }

    public static final class PosColorTriangleStrip {
        private final Channel channel;

        private PosColorTriangleStrip(Channel channel) {
            this.channel = channel;
        }

        public void vertex(Matrix4f matrix, float x, float y, float z, int color) {
            this.channel.putPosition(matrix, x, y, z);
            this.channel.putColor(color);
            this.channel.finishVertex();
        }

        public void end() {
            this.channel.drawAndReset();
        }
    }

    public static final class PosColorTriangleFan {
        private final Channel channel;

        private PosColorTriangleFan(Channel channel) {
            this.channel = channel;
        }

        public void vertex(Matrix4f matrix, float x, float y, float z, int color) {
            this.channel.putPosition(matrix, x, y, z);
            this.channel.putColor(color);
            this.channel.finishVertex();
        }

        public void end() {
            this.channel.drawAndReset();
        }
    }

    public static final class PosTexColorQuads {
        private final Channel channel;

        private PosTexColorQuads(Channel channel) {
            this.channel = channel;
        }

        public void vertex(Matrix4f matrix, float x, float y, float z, float u, float v, int color) {
            this.channel.putPosition(matrix, x, y, z);
            this.channel.putUv(u, v);
            this.channel.putColor(color);
            this.channel.finishVertex();
        }

        public void end() {
            this.channel.drawAndReset();
        }
    }

    public static final class Lines {
        private final Channel channel;
        private final Vector3f normalTmp = new Vector3f();

        private Lines(Channel channel) {
            this.channel = channel;
        }

        public void vertex(Matrix4f matrix, class_4587.class_4665 pose, float x, float y, float z, int color, float nx, float ny, float nz, float width) {
            this.channel.putPosition(matrix, x, y, z);
            this.channel.putColor(color);
            pose.method_56820(nx, ny, nz, this.normalTmp).normalize();
            this.channel.putNormal(this.normalTmp.x, this.normalTmp.y, this.normalTmp.z);
            this.channel.putLineWidth(width);
            this.channel.finishVertex();
        }

        public void end() {
            this.channel.drawAndReset();
        }
    }
}


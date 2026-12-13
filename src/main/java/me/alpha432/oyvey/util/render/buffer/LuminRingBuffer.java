/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.GpuBuffer$class_12113
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderSystem
 *  org.lwjgl.system.MemoryUtil
 */
package me.alpha432.oyvey.util.render.buffer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.util.render.LuminRenderSystem;
import org.lwjgl.system.MemoryUtil;

public class LuminRingBuffer {
    private static final int BUFFER_COUNT = 3;
    private final int usage;
    private final GpuBuffer[] buffers = new GpuBuffer[3];
    private final int[] sizes = new int[3];
    private final List<GpuBuffer> retiredBuffers = new ArrayList<GpuBuffer>();
    private GpuBuffer.MappedView mappedBuffer;
    private int current;
    private boolean mapped;
    private long frameId = Long.MIN_VALUE;

    public LuminRingBuffer(long size, @GpuBuffer.class_12113 int usage) {
        int initialSize = LuminRingBuffer.checkedBufferSize(size);
        this.usage = 0x1A | usage;
        for (int i = 0; i < this.buffers.length; ++i) {
            this.buffers[i] = this.createBuffer(i, initialSize);
            this.sizes[i] = initialSize;
        }
    }

    public int size() {
        return this.sizes[this.current];
    }

    public boolean isMapped() {
        return this.mapped;
    }

    public ByteBuffer getMappedBuffer() {
        if (this.mappedBuffer == null) {
            throw new IllegalStateException("LuminRingBuffer is not mapped");
        }
        return this.mappedBuffer.data();
    }

    public void ensureCapacity(long requiredBytes) {
        if (requiredBytes <= (long)this.size()) {
            return;
        }
        this.resizeCurrent(LuminRingBuffer.growSize(this.size(), requiredBytes));
    }

    public void tryMap() {
        if (this.mapped) {
            return;
        }
        this.beginFrameIfNeeded();
        this.mappedBuffer = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.getGpuBuffer(), false, true);
        this.mapped = true;
    }

    public void unmap() {
        if (!this.mapped) {
            return;
        }
        this.mappedBuffer.close();
        this.mappedBuffer = null;
        this.mapped = false;
    }

    public void rotate() {
        this.beginFrameIfNeeded();
        this.current = (this.current + 1) % this.buffers.length;
    }

    public GpuBuffer unmapAndRotate() {
        GpuBuffer lastGpuBuffer = this.getGpuBuffer();
        this.unmap();
        this.rotate();
        return lastGpuBuffer;
    }

    public GpuBuffer getGpuBuffer() {
        return this.buffers[this.current];
    }

    public void write(CommandEncoder commandEncoder, long offset, ByteBuffer source) {
        this.ensureCapacity(offset + (long)source.remaining());
        try (GpuBuffer.MappedView mappedView = commandEncoder.mapBuffer(this.getGpuBuffer().slice((long)((int)offset), (long)source.remaining()), false, true);){
            MemoryUtil.memCopy((ByteBuffer)source, (ByteBuffer)mappedView.data());
        }
    }

    public void close() {
        if (this.mapped) {
            this.unmap();
        }
        for (GpuBuffer buffer : this.buffers) {
            buffer.close();
        }
        this.closeRetiredBuffers();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void resizeCurrent(int nextSize) {
        GpuBuffer nextBuffer;
        int oldSize = this.sizes[this.current];
        if (nextSize <= oldSize) {
            return;
        }
        ByteBuffer preservedMappedData = null;
        int preservedBytes = Math.min(oldSize, nextSize);
        if (this.mapped && preservedBytes > 0) {
            ByteBuffer source = this.mappedBuffer.data();
            preservedMappedData = MemoryUtil.memAlloc((int)preservedBytes);
            MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)source), (long)MemoryUtil.memAddress((ByteBuffer)preservedMappedData), (long)preservedBytes);
        }
        if (this.mapped) {
            this.unmap();
        }
        GpuBuffer oldBuffer = this.buffers[this.current];
        this.buffers[this.current] = nextBuffer = this.createBuffer(this.current, nextSize);
        this.sizes[this.current] = nextSize;
        if (preservedMappedData != null) {
            try {
                this.tryMap();
                MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)preservedMappedData), (long)MemoryUtil.memAddress((ByteBuffer)this.mappedBuffer.data()), (long)preservedBytes);
            }
            finally {
                MemoryUtil.memFree((Buffer)preservedMappedData);
            }
        } else if (preservedBytes > 0) {
            RenderSystem.getDevice().createCommandEncoder().copyToBuffer(oldBuffer.slice(0L, (long)preservedBytes), nextBuffer.slice(0L, (long)preservedBytes));
        }
        this.retiredBuffers.add(oldBuffer);
    }

    private void beginFrameIfNeeded() {
        long currentFrameId = LuminRenderSystem.getRenderFrameId();
        if (this.frameId == currentFrameId) {
            return;
        }
        this.frameId = currentFrameId;
        this.closeRetiredBuffers();
    }

    private void closeRetiredBuffers() {
        if (this.retiredBuffers.isEmpty()) {
            return;
        }
        this.retiredBuffers.forEach(GpuBuffer::close);
        this.retiredBuffers.clear();
    }

    private static int checkedBufferSize(long size) {
        int checkedSize = Math.toIntExact(size);
        if (checkedSize <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        return checkedSize;
    }

    private static int growSize(int currentSize, long requiredBytes) {
        int requiredSize = LuminRingBuffer.checkedBufferSize(requiredBytes);
        int nextSize = currentSize;
        while (requiredSize > nextSize) {
            nextSize = Math.multiplyExact(nextSize, 2);
        }
        return nextSize;
    }

    private GpuBuffer createBuffer(int index, int size) {
        return RenderSystem.getDevice().createBuffer(() -> "lumin-ring-buffer #" + index, this.usage, (long)size);
    }
}


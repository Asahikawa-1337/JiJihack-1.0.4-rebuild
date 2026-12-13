/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javazoom.jl.decoder.Bitstream
 *  javazoom.jl.decoder.BitstreamException
 *  javazoom.jl.decoder.Decoder
 *  javazoom.jl.decoder.DecoderException
 *  javazoom.jl.decoder.Header
 *  javazoom.jl.decoder.JavaLayerException
 *  javazoom.jl.decoder.SampleBuffer
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.openal.AL10
 */
package me.alpha432.oyvey.util.music;

import java.io.InputStream;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;

public final class Mp3OpenALPlayer {
    private final Decoder decoder = new Decoder();
    private final Bitstream bitstream;
    private IntBuffer source;
    private IntBuffer buffer;
    private float gain = 1.0f;
    private volatile boolean playing;

    public Mp3OpenALPlayer(InputStream stream) {
        this.bitstream = new Bitstream(stream);
    }

    public void play(boolean fadeIn) throws JavaLayerException {
        this.source = BufferUtils.createIntBuffer((int)1);
        AL10.alGenSources((IntBuffer)this.source);
        this.alCheck();
        AL10.alSourcei((int)this.source.get(0), (int)4103, (int)0);
        AL10.alSourcef((int)this.source.get(0), (int)4099, (float)1.0f);
        this.applyGain(fadeIn ? 0.0f : 1.0f);
        this.alCheck();
        this.playing = true;
        long fadeStart = System.currentTimeMillis();
        while (this.playing) {
            if (fadeIn) {
                float p = Math.min(1.0f, (float)(System.currentTimeMillis() - fadeStart) / 1200.0f);
                this.applyGain(p);
                if (p >= 1.0f) {
                    fadeIn = false;
                }
            }
            try {
                if (this.decodeAndQueueFrame()) continue;
                break;
            }
            catch (JavaLayerException e) {
                this.close();
                throw e;
            }
        }
        this.close();
    }

    public void stop() {
        this.playing = false;
        if (this.source != null) {
            try {
                AL10.alSourceStop((int)this.source.get(0));
                this.alCheck();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public void setGain(float gain) {
        this.gain = Math.max(0.0f, Math.min(1.0f, gain));
        if (this.source != null) {
            this.applyGain(1.0f);
        }
    }

    private boolean decodeAndQueueFrame() throws BitstreamException, DecoderException {
        Header header;
        try {
            header = this.bitstream.readFrame();
        }
        catch (BitstreamException e) {
            if (e.getErrorCode() == 258 || e.getErrorCode() == 259 || e.getErrorCode() == 260) {
                return false;
            }
            throw e;
        }
        if (header == null) {
            return false;
        }
        SampleBuffer output = (SampleBuffer)this.decoder.decodeFrame(header, this.bitstream);
        short[] samples = output.getBuffer();
        if (this.buffer == null) {
            this.buffer = BufferUtils.createIntBuffer((int)1);
        } else {
            int processed = AL10.alGetSourcei((int)this.source.get(0), (int)4118);
            this.alCheck();
            while (processed-- > 0) {
                AL10.alSourceUnqueueBuffers((int)this.source.get(0), (IntBuffer)this.buffer);
            }
        }
        AL10.alGenBuffers((IntBuffer)this.buffer);
        ShortBuffer shortBuffer = BufferUtils.createShortBuffer((int)output.getBufferLength()).put(samples, 0, output.getBufferLength());
        ShortBuffer data = (ShortBuffer)((Buffer)shortBuffer).flip();
        int format = output.getChannelCount() > 1 ? 4355 : 4353;
        AL10.alBufferData((int)this.buffer.get(0), (int)format, (ShortBuffer)data, (int)output.getSampleFrequency());
        AL10.alSourceQueueBuffers((int)this.source.get(0), (IntBuffer)this.buffer);
        this.alCheck();
        int state = AL10.alGetSourcei((int)this.source.get(0), (int)4112);
        if (this.playing && state != 4114) {
            AL10.alSourcePlay((int)this.source.get(0));
        }
        this.alCheck();
        this.bitstream.closeFrame();
        return true;
    }

    private void applyGain(float multiplier) {
        if (this.source == null) {
            return;
        }
        float m = Math.max(0.0f, Math.min(1.0f, multiplier));
        float value = (float)((Math.exp(m * this.gain) - 1.0) / 1.718281828459045);
        AL10.alSourcef((int)this.source.get(0), (int)4106, (float)value);
    }

    private void alCheck() {
        AL10.alGetError();
    }

    public void close() {
        try {
            if (this.source != null) {
                AL10.alSourceStop((int)this.source.get(0));
                AL10.alDeleteSources((IntBuffer)this.source);
                this.source = null;
            }
            if (this.buffer != null) {
                AL10.alDeleteBuffers((IntBuffer)this.buffer);
                this.buffer = null;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            this.bitstream.close();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}


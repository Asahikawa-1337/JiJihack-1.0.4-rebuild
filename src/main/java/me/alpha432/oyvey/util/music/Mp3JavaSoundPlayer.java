/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javazoom.jl.decoder.Bitstream
 *  javazoom.jl.decoder.BitstreamException
 *  javazoom.jl.decoder.Decoder
 *  javazoom.jl.decoder.DecoderException
 *  javazoom.jl.decoder.Header
 *  javazoom.jl.decoder.SampleBuffer
 */
package me.alpha432.oyvey.util.music;

import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

public final class Mp3JavaSoundPlayer {
    private final Decoder decoder = new Decoder();
    private final Bitstream bitstream;
    private volatile boolean playing;
    private volatile float volume01 = 0.8f;
    private final long startAtMs;
    private volatile long playedMs;
    private SourceDataLine line;
    private FloatControl gainControl;

    public Mp3JavaSoundPlayer(InputStream stream) {
        this(stream, 0L);
    }

    public Mp3JavaSoundPlayer(InputStream stream, long startAtMs) {
        this.bitstream = new Bitstream(stream);
        this.startAtMs = Math.max(0L, startAtMs);
    }

    public void setVolume01(float v) {
        this.volume01 = Math.max(0.0f, Math.min(1.0f, v));
        this.applyVolume();
    }

    public void stop() {
        this.playing = false;
        try {
            if (this.line != null) {
                this.line.stop();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public long getPlayedMs() {
        return this.playedMs;
    }

    public void play() throws Exception {
        this.playing = true;
        byte[] pcmOut = new byte[4608];
        long ms = 0L;
        while (this.playing) {
            SampleBuffer output;
            Header header;
            try {
                header = this.bitstream.readFrame();
            }
            catch (BitstreamException e) {
                break;
            }
            if (header == null) break;
            try {
                output = (SampleBuffer)this.decoder.decodeFrame(header, this.bitstream);
            }
            catch (DecoderException e) {
                break;
            }
            long frameMs = Math.max(1L, (long)header.ms_per_frame());
            if (ms + frameMs < this.startAtMs) {
                this.playedMs = ms += frameMs;
                this.bitstream.closeFrame();
                continue;
            }
            if (this.line == null) {
                this.openLine(output.getSampleFrequency(), output.getChannelCount());
                this.applyVolume();
            }
            short[] samples = output.getBuffer();
            int sampleCount = output.getBufferLength();
            int bytesNeeded = sampleCount * 2;
            if (pcmOut.length < bytesNeeded) {
                pcmOut = new byte[Math.max(bytesNeeded, pcmOut.length * 2)];
            }
            int bi = 0;
            for (int i = 0; i < sampleCount; ++i) {
                short s = samples[i];
                pcmOut[bi++] = (byte)(s & 0xFF);
                pcmOut[bi++] = (byte)(s >> 8 & 0xFF);
            }
            this.line.write(pcmOut, 0, bytesNeeded);
            this.playedMs = ms += frameMs;
            this.bitstream.closeFrame();
        }
        this.close();
    }

    private void openLine(int sampleRate, int channels) throws LineUnavailableException {
        AudioFormat format = new AudioFormat(sampleRate, 16, channels, true, false);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
        this.line = (SourceDataLine)AudioSystem.getLine(info);
        this.line.open(format, sampleRate);
        this.line.start();
        if (this.line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            this.gainControl = (FloatControl)this.line.getControl(FloatControl.Type.MASTER_GAIN);
        }
    }

    private void applyVolume() {
        if (this.gainControl == null) {
            return;
        }
        float v = Math.max(1.0E-4f, this.volume01);
        float dB = (float)(20.0 * Math.log10(v));
        dB = Math.max(this.gainControl.getMinimum(), Math.min(this.gainControl.getMaximum(), dB));
        try {
            this.gainControl.setValue(dB);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void close() {
        try {
            this.bitstream.close();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (this.line != null) {
                this.line.drain();
                this.line.stop();
                this.line.close();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        this.line = null;
        this.gainControl = null;
        this.playing = false;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_310
 *  net.minecraft.class_5250
 */
package me.alpha432.oyvey.util.debug;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.SimpleSignature;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_5250;

public final class PacketDebugLog {
    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);
    private final String name;
    private final AtomicLong sequence = new AtomicLong();
    private final Object fileLock = new Object();
    private volatile boolean toChat;
    private volatile BufferedWriter writer;
    private volatile Path path;
    private volatile long anchorNanos = System.nanoTime();

    public PacketDebugLog(String name) {
        this.name = name;
    }

    public void open(boolean chat, boolean file) {
        this.close();
        this.sequence.set(0L);
        this.anchorNanos = System.nanoTime();
        this.toChat = chat;
        if (file) {
            this.openFile();
        }
        this.line("LOG", "opened" + (String)(this.path == null ? "" : " -> " + String.valueOf(this.path)));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void close() {
        Object object = this.fileLock;
        synchronized (object) {
            BufferedWriter open = this.writer;
            this.writer = null;
            if (open != null) {
                try {
                    open.write("--- closed ---");
                    open.newLine();
                    open.flush();
                    open.close();
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
        }
        this.toChat = false;
    }

    public void anchor(String label) {
        this.anchorNanos = System.nanoTime();
        this.sequence.set(0L);
        this.line("MARK", "===== " + label + " =====");
    }

    public boolean isOpen() {
        return this.toChat || this.writer != null;
    }

    public Path getPath() {
        return this.path;
    }

    public void line(String category, String detail) {
        if (!this.isOpen()) {
            return;
        }
        long index = this.sequence.incrementAndGet();
        double seconds = (double)(System.nanoTime() - this.anchorNanos) / 1.0E9;
        String text = String.format(Locale.ROOT, "[%+07.3fs #%03d] %-5s %s", seconds, index, category, detail);
        this.writeFile(text);
        if (this.toChat) {
            this.writeChat(index, category, text);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void writeFile(String text) {
        Object object = this.fileLock;
        synchronized (object) {
            BufferedWriter open = this.writer;
            if (open == null) {
                return;
            }
            try {
                open.write(text);
                open.newLine();
                open.flush();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    private void writeChat(long index, String category, String text) {
        class_310 mc = class_310.method_1551();
        if (mc == null) {
            return;
        }
        class_5250 component = class_2561.method_43470((String)text).method_10862(class_2583.field_24360.method_10977(PacketDebugLog.colourFor(category)));
        mc.execute(() -> ChatUtil.sendClientSideMessage((class_2561)component, SimpleSignature.fromLong(this.hash(index))));
    }

    private long hash(long index) {
        return (long)this.name.hashCode() << 32 ^ index;
    }

    private static class_124 colourFor(String category) {
        return switch (category) {
            case "MARK" -> class_124.field_1065;
            case "RECV" -> class_124.field_1075;
            case "SEND" -> class_124.field_1060;
            case "DROP" -> class_124.field_1061;
            case "STATE" -> class_124.field_1076;
            default -> class_124.field_1080;
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void openFile() {
        try {
            Path directory = FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("packetlog");
            Files.createDirectories(directory, new FileAttribute[0]);
            Path target = directory.resolve(this.name + "-" + LocalDateTime.now().format(FILE_STAMP) + ".log");
            Object object = this.fileLock;
            synchronized (object) {
                this.writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                this.path = target;
            }
        }
        catch (Throwable ignored) {
            Object object = this.fileLock;
            synchronized (object) {
                this.writer = null;
                this.path = null;
            }
        }
    }
}


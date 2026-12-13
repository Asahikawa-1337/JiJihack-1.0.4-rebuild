/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package me.alpha432.oyvey.util.music;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import me.alpha432.oyvey.util.music.NeteaseApiClient;
import me.alpha432.oyvey.util.music.NeteaseSong;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class AlbumArtManager {
    private static final int MAX_CACHE_SIZE = 100;
    private static final int MAX_BATCH = 50;
    private static final long BATCH_WINDOW_MS = 200L;
    private static final long PENDING_STALE_MS = 1500L;
    private static final long MISS_BACKOFF_MS = 600000L;
    private static final long RETRY_BASE_MS = 5000L;
    private static final long RETRY_MAX_MS = 60000L;
    private static final long BATCH_RETRY_MAX_MS = 20000L;
    private static final int MAX_RESOLVED_URLS = 512;
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(4, task -> {
        Thread thread = new Thread(task, "lalahack-album-art");
        thread.setDaemon(true);
        return thread;
    });
    private static final ScheduledExecutorService BATCHER = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "lalahack-album-batch");
        thread.setDaemon(true);
        return thread;
    });
    private final NeteaseApiClient api;
    private final Set<Long> inFlight = ConcurrentHashMap.newKeySet();
    private final Map<Long, Pending> pending = new ConcurrentHashMap<Long, Pending>();
    private final Map<Long, Failure> failures = new ConcurrentHashMap<Long, Failure>();
    private final Map<Long, String> resolvedUrls = new ConcurrentHashMap<Long, String>();
    private final Object flushLock = new Object();
    private ScheduledFuture<?> flushTask;
    private long flushDueAt;
    private volatile long batchRetryMs = 5000L;
    private volatile long batchBlockedUntil;
    private volatile int lastBatchRequested;
    private volatile int lastBatchReturned;
    private volatile int lastBatchPics;
    private volatile String lastBatchReason = "";
    private volatile String lastEvent = "";
    private final Map<Long, CachedTexture> cache = new LinkedHashMap<Long, CachedTexture>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, CachedTexture> eldest) {
            if (this.size() > 100) {
                class_310.method_1551().execute(() -> ((CachedTexture)eldest.getValue()).destroy());
                return true;
            }
            return false;
        }
    };

    public AlbumArtManager(NeteaseApiClient api) {
        this.api = api;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public String getLastDebug() {
        int cached;
        Map<Long, CachedTexture> map = this.cache;
        synchronized (map) {
            cached = this.cache.size();
        }
        StringBuilder out = new StringBuilder("albumArt pending=").append(this.pending.size()).append(" inflight=").append(this.inFlight.size()).append(" cached=").append(cached).append(" misses=").append(this.failures.size()).append(" batch=").append(this.lastBatchRequested).append("->").append(this.lastBatchReturned).append(" pics=").append(this.lastBatchPics);
        long blocked = this.batchBlockedUntil - System.currentTimeMillis();
        if (blocked > 0L) {
            out.append(" blocked=").append((blocked + 999L) / 1000L).append('s');
            if (!this.lastBatchReason.isEmpty()) {
                out.append('(').append(this.lastBatchReason).append(')');
            }
        }
        if (!this.lastEvent.isEmpty()) {
            out.append(' ').append(this.lastEvent);
        }
        return out.toString();
    }

    public class_2960 getOrRequest(long songId, String picUrl) {
        if (picUrl == null || picUrl.isBlank()) {
            return null;
        }
        class_2960 hit = this.lookup(songId);
        if (hit != null) {
            return hit;
        }
        if (songId <= 0L || this.backedOff(songId) || this.inFlight.contains(songId)) {
            return null;
        }
        this.startFetch(songId, () -> picUrl);
        return null;
    }

    public class_2960 getOrRequest(NeteaseSong song, Function<NeteaseSong, String> urlResolver) {
        long detailId;
        if (song == null) {
            return null;
        }
        long songId = song.id();
        class_2960 hit = this.lookup(songId);
        if (hit != null) {
            return hit;
        }
        if (songId <= 0L) {
            return null;
        }
        Pending waiting = this.pending.get(songId);
        if (waiting != null) {
            waiting.lastSeen = System.currentTimeMillis();
        }
        if (this.backedOff(songId) || this.inFlight.contains(songId)) {
            return null;
        }
        String picUrl = song.picUrl();
        if (picUrl == null || picUrl.isBlank()) {
            picUrl = this.resolvedUrls.get(songId);
        }
        if (picUrl != null && !picUrl.isBlank()) {
            String url = picUrl;
            this.startFetch(songId, () -> url);
            return null;
        }
        long l = detailId = AlbumArtManager.isNetease(song) ? AlbumArtManager.neteaseIdOf(song) : -1L;
        if (detailId > 0L) {
            this.enqueueBatch(songId, detailId);
            return null;
        }
        if (urlResolver != null) {
            this.startFetch(songId, () -> (String)urlResolver.apply(song));
        }
        return null;
    }

    public void clearAll() {
        class_310 minecraft = class_310.method_1551();
        minecraft.execute(() -> {
            Map<Long, CachedTexture> map = this.cache;
            synchronized (map) {
                for (CachedTexture cached : this.cache.values()) {
                    cached.destroy();
                }
                this.cache.clear();
            }
        });
        this.inFlight.clear();
        this.pending.clear();
        this.failures.clear();
        this.resolvedUrls.clear();
        this.batchRetryMs = 5000L;
        this.batchBlockedUntil = 0L;
        this.lastBatchRequested = 0;
        this.lastBatchReturned = 0;
        this.lastBatchPics = 0;
        this.lastBatchReason = "";
        this.lastEvent = "";
    }

    public void cleanupOld(long maxAgeMs) {
        long now = System.currentTimeMillis();
        this.failures.entrySet().removeIf(entry -> now - ((Failure)entry.getValue()).at > ((Failure)entry.getValue()).delayMs);
        this.pending.entrySet().removeIf(entry -> now - ((Pending)entry.getValue()).lastSeen > 1500L);
        class_310 minecraft = class_310.method_1551();
        minecraft.execute(() -> {
            Map<Long, CachedTexture> map = this.cache;
            synchronized (map) {
                Iterator<Map.Entry<Long, CachedTexture>> it = this.cache.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<Long, CachedTexture> entry = it.next();
                    if (now - entry.getValue().lastAccessTime <= maxAgeMs) continue;
                    entry.getValue().destroy();
                    it.remove();
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private class_2960 lookup(long songId) {
        Map<Long, CachedTexture> map = this.cache;
        synchronized (map) {
            CachedTexture cached = this.cache.get(songId);
            if (cached == null) {
                return null;
            }
            cached.lastAccessTime = System.currentTimeMillis();
            return cached.id;
        }
    }

    private void enqueueBatch(long songId, long detailId) {
        this.pending.computeIfAbsent(songId, key -> new Pending(detailId)).lastSeen = System.currentTimeMillis();
        this.scheduleFlush(200L);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void scheduleFlush(long delayMs) {
        long now = System.currentTimeMillis();
        long delay = Math.max(Math.max(0L, delayMs), this.batchBlockedUntil - now);
        long dueAt = now + delay;
        Object object = this.flushLock;
        synchronized (object) {
            if (this.flushTask != null && !this.flushTask.isDone() && this.flushDueAt <= dueAt) {
                return;
            }
            if (this.flushTask != null) {
                this.flushTask.cancel(false);
            }
            this.flushDueAt = dueAt;
            this.flushTask = BATCHER.schedule(this::flush, delay, TimeUnit.MILLISECONDS);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void flush() {
        List<NeteaseSong> details;
        int requested;
        Object object = this.flushLock;
        synchronized (object) {
            this.flushTask = null;
        }
        long now = System.currentTimeMillis();
        this.pending.entrySet().removeIf(entry -> now - ((Pending)entry.getValue()).lastSeen > 1500L);
        if (this.pending.isEmpty()) {
            return;
        }
        long blockedFor = this.batchBlockedUntil - now;
        if (blockedFor > 0L) {
            this.scheduleFlush(blockedFor);
            return;
        }
        if (this.batchBlockedUntil != 0L) {
            this.batchBlockedUntil = 0L;
            AlbumArtManager.log("album art batching resumed, " + this.pending.size() + " pending");
        }
        LinkedHashMap<Long, Long> songIdByDetailId = new LinkedHashMap<Long, Long>();
        for (Map.Entry<Long, Pending> entry2 : this.pending.entrySet()) {
            if (songIdByDetailId.size() >= 50) break;
            songIdByDetailId.putIfAbsent(entry2.getValue().detailId, entry2.getKey());
        }
        this.lastBatchRequested = requested = songIdByDetailId.size();
        try {
            details = this.api.getSongDetails(new ArrayList<Long>(songIdByDetailId.keySet()));
        }
        catch (InterruptedException e) {
            Thread.interrupted();
            this.backOffBatches("interrupted", requested);
            return;
        }
        catch (Throwable t) {
            this.backOffBatches(t.getClass().getSimpleName() + (String)(t.getMessage() == null ? "" : ": " + t.getMessage()), requested);
            return;
        }
        if (details.isEmpty()) {
            this.backOffBatches("empty response", requested);
            return;
        }
        this.batchRetryMs = 5000L;
        this.lastBatchReason = "";
        int withPic = 0;
        for (NeteaseSong detail : details) {
            Long songId = (Long)songIdByDetailId.remove(detail.id());
            if (songId == null) continue;
            this.pending.remove(songId);
            String picUrl = detail.picUrl();
            if (picUrl == null || picUrl.isBlank()) {
                this.noteMiss(songId);
                continue;
            }
            ++withPic;
            this.rememberUrl(songId, picUrl);
            this.startFetch(songId, () -> picUrl);
        }
        int unanswered = songIdByDetailId.size();
        for (Long songId : songIdByDetailId.values()) {
            this.pending.remove(songId);
            this.noteRetry(songId);
        }
        this.lastBatchReturned = details.size();
        this.lastBatchPics = withPic;
        AlbumArtManager.log("album art batch " + requested + " ids -> " + details.size() + " songs, " + withPic + " covers" + (String)(unanswered > 0 ? ", " + unanswered + " unanswered" : ""));
        if (!this.pending.isEmpty()) {
            this.scheduleFlush(200L);
        }
    }

    private void backOffBatches(String reason, int requested) {
        long delay = this.batchRetryMs;
        this.batchBlockedUntil = System.currentTimeMillis() + delay;
        this.batchRetryMs = Math.min(delay * 2L, 20000L);
        this.lastBatchReason = reason;
        this.lastBatchReturned = 0;
        this.lastBatchPics = 0;
        AlbumArtManager.log("album art batch " + requested + " ids failed (" + reason + "), retry in " + delay + "ms");
        this.scheduleFlush(delay);
    }

    private void rememberUrl(long songId, String picUrl) {
        if (this.resolvedUrls.size() >= 512) {
            this.resolvedUrls.clear();
        }
        this.resolvedUrls.put(songId, picUrl);
    }

    private void startFetch(long songId, Supplier<String> urlSupplier) {
        if (!this.inFlight.add(songId)) {
            return;
        }
        class_310 minecraft = class_310.method_1551();
        class_2960 id = class_2960.method_60655((String)"lalahack", (String)("music/album_" + songId));
        CompletableFuture.runAsync(() -> {
            boolean handedOff = false;
            try {
                String picUrl = (String)urlSupplier.get();
                if (picUrl == null || picUrl.isBlank()) {
                    this.noteFetchFailure(songId, "nourl");
                    return;
                }
                class_1011 image = AlbumArtManager.downloadNativeImage(picUrl);
                if (image == null) {
                    this.noteFetchFailure(songId, "download failed");
                    return;
                }
                handedOff = true;
                try {
                    minecraft.execute(() -> {
                        try {
                            this.register(minecraft, songId, id, image);
                        }
                        finally {
                            this.inFlight.remove(songId);
                        }
                    });
                }
                catch (Throwable t) {
                    handedOff = false;
                    image.close();
                    throw t;
                }
            }
            catch (Throwable t) {
                this.noteFetchFailure(songId, "ex " + t.getClass().getSimpleName());
            }
            finally {
                if (!handedOff) {
                    this.inFlight.remove(songId);
                }
            }
        }, WORKERS);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void register(class_310 minecraft, long songId, class_2960 id, class_1011 image) {
        class_1043 texture = null;
        try {
            texture = new class_1043(() -> id.toString(), image);
            minecraft.method_1531().method_4616(id, (class_1044)texture);
            Map<Long, CachedTexture> map = this.cache;
            synchronized (map) {
                this.cache.put(songId, new CachedTexture(id, texture));
            }
            this.failures.remove(songId);
            this.lastEvent = "ok id=" + songId;
        }
        catch (Throwable t) {
            if (texture != null) {
                texture.close();
            } else {
                image.close();
            }
            this.noteFetchFailure(songId, "register failed");
        }
    }

    private boolean backedOff(long songId) {
        Failure failure = this.failures.get(songId);
        if (failure == null) {
            return false;
        }
        if (System.currentTimeMillis() - failure.at < failure.delayMs) {
            return true;
        }
        this.failures.remove(songId, failure);
        return false;
    }

    private void noteMiss(long songId) {
        this.failures.put(songId, new Failure(600000L));
    }

    private void noteRetry(long songId) {
        Failure previous = this.failures.get(songId);
        this.failures.put(songId, new Failure(previous == null ? 5000L : Math.min(previous.delayMs * 2L, 60000L)));
    }

    private void noteFetchFailure(long songId, String what) {
        boolean first = this.failures.get(songId) == null;
        this.noteRetry(songId);
        this.lastEvent = what + " id=" + songId;
        if (first) {
            AlbumArtManager.log("album art " + what + " id=" + songId);
        }
    }

    private static void log(String message) {
        System.out.println("[MusicPlayer] " + message);
    }

    private static boolean isNetease(NeteaseSong song) {
        String source = song.source();
        return source == null || source.isBlank() || source.trim().equalsIgnoreCase("netease");
    }

    private static long neteaseIdOf(NeteaseSong song) {
        String rawId = song.rawId();
        if (rawId == null || rawId.isBlank()) {
            return song.id();
        }
        try {
            return Long.parseLong(rawId.trim());
        }
        catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    private static class_1011 downloadNativeImage(String picUrl) {
        class_1011 image = AlbumArtManager.tryDownload(picUrl, true);
        if (image != null) {
            return image;
        }
        return AlbumArtManager.tryDownload(picUrl, false);
    }

    private static class_1011 tryDownload(String picUrl, boolean useParam) {
        try {
            String url = picUrl;
            if (url.startsWith("http://")) url = "https://" + url.substring("http://".length());
            if (useParam && !url.contains("param=")) url += (url.contains("?") ? "&" : "?") + "param=130y130";
            HttpURLConnection conn = (HttpURLConnection)URI.create(url).toURL().openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64; Trident/7.0; rv:11.0) like Gecko");
            conn.setRequestProperty("Accept", "image/jpeg, image/png");
            if (conn.getResponseCode() != 200) return null;
            try (InputStream in = conn.getInputStream()) {
                return AlbumArtManager.decode(in.readAllBytes());
            }
        } catch (Throwable ignored) {
            return null;
        }
    }
    private static class_1011 decode(byte[] bytes) {
        boolean png;
        if (bytes == null || bytes.length < 8) {
            return null;
        }
        boolean bl = png = (bytes[0] & 0xFF) == 137 && bytes[1] == 80 && bytes[2] == 78 && bytes[3] == 71;
        if (png) {
            try {
                return class_1011.method_4309((InputStream)new ByteArrayInputStream(bytes));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        try {
            BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(bytes));
            if (decoded == null) {
                return null;
            }
            return AlbumArtManager.fromBufferedImage(decoded);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    private static class_1011 fromBufferedImage(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        class_1011 image = new class_1011(width, height, false);
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int argb = source.getRGB(x, y);
                int r = argb >> 16 & 0xFF;
                int g = argb >> 8 & 0xFF;
                int b = argb & 0xFF;
                image.method_61941(x, y, argb & 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
        return image;
    }

    private static /* synthetic */ Pending createPendingArt(long detailId, Long key) {
        return new Pending(detailId);
    }

    private static final class Pending {
        final long detailId;
        volatile long lastSeen;

        Pending(long detailId) {
            this.detailId = detailId;
            this.lastSeen = System.currentTimeMillis();
        }
    }

    private static final class CachedTexture {
        final class_2960 id;
        final class_1043 texture;
        long lastAccessTime;

        CachedTexture(class_2960 id, class_1043 texture) {
            this.id = id;
            this.texture = texture;
            this.lastAccessTime = System.currentTimeMillis();
        }

        void destroy() {
            try {
                class_310 minecraft = class_310.method_1551();
                if (minecraft != null && minecraft.method_1531() != null) {
                    minecraft.method_1531().method_4615(this.id);
                    return;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                if (this.texture != null) {
                    this.texture.close();
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private static final class Failure {
        final long at = System.currentTimeMillis();
        final long delayMs;

        Failure(long delayMs) {
            this.delayMs = delayMs;
        }
    }
}


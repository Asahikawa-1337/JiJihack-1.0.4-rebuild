/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package me.alpha432.oyvey.util.music;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import me.alpha432.oyvey.util.music.AlbumArtManager;
import me.alpha432.oyvey.util.music.LrcLine;
import me.alpha432.oyvey.util.music.LrcParser;
import me.alpha432.oyvey.util.music.Mp3JavaSoundPlayer;
import me.alpha432.oyvey.util.music.NeteaseApiClient;
import me.alpha432.oyvey.util.music.NeteaseLoginManager;
import me.alpha432.oyvey.util.music.NeteaseSong;
import net.minecraft.class_2960;

public final class MusicPlayerService {
    private final NeteaseApiClient api = new NeteaseApiClient();
    private final ExecutorService io = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "OyVey-MusicPlayer");
        t.setDaemon(true);
        return t;
    });
    private volatile Mp3JavaSoundPlayer currentPlayer;
    private volatile Future<?> currentTask;
    private volatile NeteaseSong currentSong;
    private volatile long songStartMs;
    private volatile long basePositionMs;
    private volatile boolean paused;
    private volatile float volume01 = 0.8f;
    private volatile List<LrcLine> lrcLines = List.of();
    private volatile PlaybackState playbackState = PlaybackState.IDLE;
    private volatile String lastError = "";
    private final AlbumArtManager albumArt = new AlbumArtManager(this.api);
    private volatile class_2960 currentAlbumTex;
    private volatile PlayMode playMode = PlayMode.QUEUE;
    private final List<NeteaseSong> queue = new CopyOnWriteArrayList<NeteaseSong>();
    private volatile int queueIndex = -1;
    private final Set<Long> likedIds = ConcurrentHashMap.newKeySet();
    private final AtomicLong sessionCounter = new AtomicLong(0L);
    private volatile SharedAudioSource sharedSource;
    private volatile NeteaseSong sharedSong;
    private volatile boolean sharedTried;
    private volatile boolean sharedFinished;
    private volatile LongSupplier sharedPosition;
    private volatile long sharedTarget;

    public MusicPlayerService() {
        NeteaseLoginManager.getInstance().setOnCookieChangeListener(cookies -> {
            if (cookies != null) {
                this.api.setAuthCookies((Map<String, String>)cookies);
                this.refreshLikedIds();
            } else {
                this.api.clearAuthCookies();
                this.likedIds.clear();
            }
        });
        if (NeteaseLoginManager.getInstance().isLoggedIn()) {
            this.api.setAuthCookies(NeteaseLoginManager.getInstance().getLoginCookies());
            this.refreshLikedIds();
        }
    }

    public boolean isLiked(long trackId) {
        return this.likedIds.contains(trackId);
    }

    public void refreshLikedIds() {
        CompletableFuture.runAsync(() -> {
            try {
                Set<Long> ids = this.api.likedTrackIds();
                this.likedIds.clear();
                this.likedIds.addAll(ids);
            }
            catch (Throwable t) {
                System.err.println("[MusicPlayer] liked ids failed: " + t.getMessage());
            }
        });
    }

    public void setLiked(long trackId, boolean liked, Consumer<Boolean> onSettled) {
        this.applyLiked(trackId, liked);
        CompletableFuture.runAsync(() -> {
            boolean ok = this.api.setLiked(trackId, liked);
            if (!ok) {
                this.applyLiked(trackId, !liked);
            }
            if (onSettled != null) {
                onSettled.accept(ok);
            }
        });
    }

    private void applyLiked(long trackId, boolean liked) {
        if (liked) {
            this.likedIds.add(trackId);
        } else {
            this.likedIds.remove(trackId);
        }
    }

    public NeteaseApiClient api() {
        return this.api;
    }

    public AlbumArtManager getAlbumArtManager() {
        return this.albumArt;
    }

    public synchronized void stop() {
        this.stop(true);
    }

    private synchronized void stop(boolean clearQueue) {
        this.sharedSource = null;
        this.sharedSong = null;
        this.sharedPosition = null;
        this.sharedTried = false;
        this.sharedFinished = false;
        this.sessionCounter.incrementAndGet();
        if (this.currentTask != null) {
            this.currentTask.cancel(true);
            this.currentTask = null;
        }
        if (this.currentPlayer != null) {
            this.currentPlayer.stop();
            this.currentPlayer.close();
            this.currentPlayer = null;
        }
        this.currentSong = null;
        this.lrcLines = List.of();
        this.songStartMs = 0L;
        this.basePositionMs = 0L;
        this.paused = false;
        this.playbackState = PlaybackState.IDLE;
        this.lastError = "";
        this.currentAlbumTex = null;
        if (clearQueue) {
            this.queue.clear();
            this.queueIndex = -1;
        }
    }

    public boolean sharedAudioTried() {
        return this.sharedTried;
    }

    public boolean sharedAudioFinished() {
        return this.sharedFinished;
    }

    public boolean sharedAudioSeeking() {
        Mp3JavaSoundPlayer player = this.currentPlayer;
        return this.sharedSong != null && player != null && player.getPlayedMs() + 100L < this.sharedTarget;
    }

    public synchronized void playShared(NeteaseSong song, LongSupplier position, SharedAudioSource audio) {
        this.stop(true);
        this.sharedSource = audio;
        this.sharedSong = song;
        this.sharedPosition = position;
        this.sharedTried = false;
        this.sharedFinished = false;
        this.playFromInternal(song, position.getAsLong());
    }

    public synchronized void play(NeteaseSong song, boolean fadeIn) {
        this.sharedSource = null;
        this.sharedSong = null;
        this.sharedPosition = null;
        this.sharedTried = false;
        this.sharedFinished = false;
        Objects.requireNonNull(song, "song");
        this.stop(true);
        this.queue.clear();
        this.queueIndex = -1;
        this.playFromInternal(song, 0L);
    }

    private InputStream openSharedAudio() throws Exception {
        this.sharedTried = true;
        return this.sharedSource.open();
    }

    public synchronized void pause() {
        if (this.currentSong == null || this.paused) {
            return;
        }
        this.paused = true;
        this.sessionCounter.incrementAndGet();
        if (this.currentPlayer != null) {
            this.basePositionMs = this.currentPlayer.getPlayedMs();
            this.currentPlayer.stop();
        } else {
            this.basePositionMs = this.getSongPositionMs();
        }
        this.playbackState = PlaybackState.IDLE;
    }

    public synchronized void resume() {
        if (this.currentSong == null || !this.paused) {
            return;
        }
        this.paused = false;
        this.playFromInternal(this.currentSong, this.basePositionMs);
    }

    public synchronized void seekTo(long positionMs) {
        if (this.currentSong == null) {
            return;
        }
        this.basePositionMs = Math.max(0L, positionMs);
        this.paused = false;
        this.playFromInternal(this.currentSong, this.basePositionMs);
    }

    private void playFromInternal(NeteaseSong song, long positionMs) {
        if (this.currentTask != null) {
            this.currentTask.cancel(true);
            this.currentTask = null;
        }
        if (this.currentPlayer != null) {
            this.currentPlayer.stop();
            this.currentPlayer.close();
            this.currentPlayer = null;
        }
        this.currentSong = song;
        this.basePositionMs = Math.max(0L, positionMs);
        this.songStartMs = System.currentTimeMillis();
        this.playbackState = PlaybackState.LOADING;
        this.lastError = "";
        this.currentAlbumTex = this.albumArt.getOrRequest(song, this.api::resolvePicUrl);
        long sessionId = this.sessionCounter.incrementAndGet();
        NeteaseSong songToPlay = song;
        long startPosition = this.basePositionMs;
        this.currentTask = this.io.submit(() -> this.playSession(sessionId, songToPlay, startPosition));
    }

    private void scheduleNextSong() {
        this.io.submit(() -> {
            MusicPlayerService musicPlayerService = this;
            synchronized (musicPlayerService) {
                this.playNextInQueueIfAny();
            }
        });
    }

    private void scheduleNextOnError() {
        this.io.submit(() -> {
            MusicPlayerService musicPlayerService = this;
            synchronized (musicPlayerService) {
                this.playNextInQueueAfterError();
            }
        });
    }

    private synchronized void playNextInQueueAfterError() {
        if (this.queue.isEmpty()) {
            return;
        }
        int next = this.queueIndex + 1;
        if (next >= 0 && next < this.queue.size()) {
            this.queueIndex = next;
            NeteaseSong nextSong = this.queue.get(this.queueIndex);
            this.basePositionMs = 0L;
            this.paused = false;
            System.out.println("[MusicPlayer] Skipping to next: " + nextSong.name());
            this.playFromInternal(nextSong, 0L);
        } else if (!this.queue.isEmpty()) {
            this.queueIndex = 0;
            NeteaseSong nextSong = this.queue.get(this.queueIndex);
            this.basePositionMs = 0L;
            this.paused = false;
            this.playFromInternal(nextSong, 0L);
        }
    }

    private boolean isVipOrBlockedError(Throwable t) {
        String msg = t.getMessage();
        if (msg == null) {
            return false;
        }
        return msg.contains("403") || msg.contains("404") || msg.contains("\u4ed8\u8d39") || msg.contains("VIP") || msg.contains("\u7248\u6743") || msg.contains("blocked") || msg.contains("denied") || msg.contains("unavailable");
    }

    public synchronized void setQueue(List<NeteaseSong> songs, int startIndex) {
        this.stop(false);
        this.queue.clear();
        if (songs != null) {
            this.queue.addAll(songs);
        }
        this.queueIndex = Math.max(0, Math.min(startIndex, this.queue.size() - 1));
        if (this.queueIndex >= 0 && this.queueIndex < this.queue.size()) {
            NeteaseSong first = this.queue.get(this.queueIndex);
            this.paused = false;
            this.playFromInternal(first, 0L);
        }
    }

    public synchronized void appendQueue(List<NeteaseSong> songs) {
        if (songs == null || songs.isEmpty()) {
            return;
        }
        this.queue.addAll(songs);
    }

    public int queueRemaining() {
        int index = this.queueIndex;
        if (index < 0) {
            return 0;
        }
        return Math.max(0, this.queue.size() - 1 - index);
    }

    private synchronized void playNextInQueueIfAny() {
        if (this.playMode == PlayMode.LOOP_ONE && this.currentSong != null) {
            if (this.lastError != null && (this.lastError.contains("403") || this.lastError.contains("404"))) {
                this.playNextInQueueAfterError();
                return;
            }
            this.paused = false;
            this.basePositionMs = 0L;
            this.playFromInternal(this.currentSong, 0L);
            return;
        }
        if (this.queue.isEmpty()) {
            return;
        }
        int next = this.queueIndex + 1;
        if (next >= 0 && next < this.queue.size()) {
            this.queueIndex = next;
            NeteaseSong nextSong = this.queue.get(this.queueIndex);
            this.basePositionMs = 0L;
            this.paused = false;
            this.playFromInternal(nextSong, 0L);
        }
    }

    public synchronized void setVolume01(float v) {
        this.volume01 = Math.max(0.0f, Math.min(1.0f, v));
        if (this.currentPlayer != null) {
            this.currentPlayer.setVolume01(this.volume01);
        }
    }

    public float getVolume01() {
        return this.volume01;
    }

    public PlaybackState getPlaybackState() {
        return this.playbackState;
    }

    public String getLastError() {
        return this.lastError;
    }

    public boolean isPaused() {
        return this.paused;
    }

    public class_2960 getCurrentAlbumTex() {
        NeteaseSong s = this.currentSong;
        if (s != null) {
            class_2960 id = this.albumArt.getOrRequest(s, this.api::resolvePicUrl);
            if (id != null) {
                this.currentAlbumTex = id;
            }
        }
        return this.currentAlbumTex;
    }

    public class_2960 getAlbumTexFor(NeteaseSong song) {
        if (song == null) {
            return null;
        }
        class_2960 id = this.albumArt.getOrRequest(song, this.api::resolvePicUrl);
        if (song == this.currentSong && id != null) {
            this.currentAlbumTex = id;
        }
        return id;
    }

    public String getAlbumArtDebug() {
        return this.albumArt.getLastDebug();
    }

    public void setPlayMode(PlayMode mode) {
        if (mode != null) {
            this.playMode = mode;
        }
    }

    public PlayMode getPlayMode() {
        return this.playMode;
    }

    public synchronized boolean next() {
        if (this.queue.isEmpty()) {
            return false;
        }
        int next = this.queueIndex + 1;
        if (next < 0 || next >= this.queue.size()) {
            return false;
        }
        this.queueIndex = next;
        this.paused = false;
        this.basePositionMs = 0L;
        this.playFromInternal(this.queue.get(this.queueIndex), 0L);
        return true;
    }

    public synchronized boolean prev() {
        if (this.queue.isEmpty()) {
            return false;
        }
        int prev = this.queueIndex - 1;
        if (prev < 0 || prev >= this.queue.size()) {
            return false;
        }
        this.queueIndex = prev;
        this.paused = false;
        this.basePositionMs = 0L;
        this.playFromInternal(this.queue.get(this.queueIndex), 0L);
        return true;
    }

    public NeteaseSong getCurrentSong() {
        return this.currentSong;
    }

    public long getSongPositionMs() {
        if (this.paused) {
            return Math.max(0L, this.basePositionMs);
        }
        if (this.currentPlayer != null) {
            return Math.max(0L, this.currentPlayer.getPlayedMs());
        }
        return Math.max(0L, this.basePositionMs);
    }

    public List<LrcLine> getLrcLines() {
        return this.lrcLines;
    }

    public String getLyricAt(long timeMs) {
        List<LrcLine> lines = this.lrcLines;
        int idx = LrcParser.findLineIndex(lines, timeMs);
        if (idx < 0 || idx >= lines.size()) {
            return "";
        }
        return lines.get(idx).text();
    }

    public String getNextLyricAt(long timeMs) {
        List<LrcLine> lines = this.lrcLines;
        int idx = LrcParser.findLineIndex(lines, timeMs);
        int next = idx + 1;
        if (next < 0 || next >= lines.size()) {
            return "";
        }
        return lines.get(next).text();
    }

    public void cleanup() {
        this.stop(true);
        this.albumArt.clearAll();
    }

    private static InputStream openStreamFollowRedirects(URI uri) throws IOException {
        URL url = uri.toURL();
        for (int i = 0; i < 5; ++i) {
            HttpURLConnection conn = (HttpURLConnection)url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Referer", "https://music.163.com/");
            int code = conn.getResponseCode();
            if (code >= 300 && code < 400) {
                String loc = conn.getHeaderField("Location");
                if (loc == null || loc.isBlank()) {
                    throw new IOException("redirect without Location");
                }
                try {
                    url = url.toURI().resolve(loc).toURL();
                }
                catch (Exception e) {
                    url = URI.create(loc).toURL();
                }
                continue;
            }
            if (code != 200) {
                throw new IOException("http " + code);
            }
            return conn.getInputStream();
        }
        throw new IOException("too many redirects");
    }

    private static boolean looksLikeMp3(BufferedInputStream in) throws IOException {
        in.mark(64);
        byte[] b = new byte[16];
        int n = in.read(b);
        in.reset();
        if (n < 4) {
            return false;
        }
        if (b[0] == 73 && b[1] == 68 && b[2] == 51) {
            return true;
        }
        int b0 = b[0] & 0xFF;
        int b1 = b[1] & 0xFF;
        return b0 == 255 && (b1 & 0xE0) == 224;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private void playSession(long sessionId, NeteaseSong songToPlay, long startPosition) {
            Mp3JavaSoundPlayer player = null;
            try {
                if (sessionCounter.get() != sessionId) return;

                URI audioUri;
                try {
                    audioUri = sharedSource != null && songToPlay.equals(sharedSong) ? null : api.streamUrl(songToPlay);
                } catch (Throwable t) {
                    playbackState = PlaybackState.ERROR;
                    lastError = "Failed to resolve audio url: " + t.getMessage();
                    scheduleNextOnError();
                    return;
                }
                try (InputStream in = audioUri == null ? openSharedAudio() : openStreamFollowRedirects(audioUri)) {
                    if (sessionCounter.get() != sessionId) return;
                    try {
                        String lrc = api.lyric(songToPlay);
                        if (sessionCounter.get() == sessionId) {
                            lrcLines = LrcParser.parse(lrc);
                        }
                    } catch (Throwable ignored) {
                        if (sessionCounter.get() == sessionId) {
                            lrcLines = List.of();
                        }
                    }

                    BufferedInputStream bin = new BufferedInputStream(in);
                    if (!looksLikeMp3(bin)) {
                        if (sessionCounter.get() == sessionId) {
                            playbackState = PlaybackState.ERROR;
                            lastError = "Stream is not MP3 (possibly VIP/blocked).";
                            scheduleNextOnError();
                        }
                        return;
                    }

                    if (sessionCounter.get() != sessionId) return;

                    playbackState = PlaybackState.PLAYING;
                    long alignedPosition=sharedPosition!=null && songToPlay.equals(sharedSong)?Math.max(0,sharedPosition.getAsLong()):startPosition;
                    sharedTarget=alignedPosition;
                    player = new Mp3JavaSoundPlayer(bin, alignedPosition);

                    synchronized (this) {
                        if (sessionCounter.get() == sessionId) {
                            currentPlayer = player;
                        } else {
                            player.close();
                            return;
                        }
                    }

                    player.setVolume01(volume01);
                    player.play();
                    if (sessionCounter.get() == sessionId) {
                        synchronized (this) {
                            basePositionMs = player.getPlayedMs();
                            if(songToPlay.equals(sharedSong))sharedFinished=true;
                            playbackState = PlaybackState.IDLE;
                        }
                        scheduleNextSong();
                    }
                }
            } catch (Throwable t) {
                if (sessionCounter.get() == sessionId) {
                    synchronized (this) {
                        playbackState = PlaybackState.ERROR;
                        lastError = t.getClass().getSimpleName() +
                                (t.getMessage() == null ? "" : (": " + t.getMessage()));
                    }

                    if (isVipOrBlockedError(t) || lastError.contains("403") || lastError.contains("404")) {
                        System.out.println("[MusicPlayer] VIP/Error song skipped: " + songToPlay.name() + " - " + lastError);
                        scheduleNextOnError();
                    } else {
                        scheduleNextSong();
                    }
                }
            } finally {
                synchronized (this) {
                    if (currentPlayer == player && player != null) {
                        player.stop();
                        player.close();
                        currentPlayer = null;
                    }
                    currentTask = null;
                }
            }
    }
    public static enum PlaybackState {
        IDLE,
        LOADING,
        PLAYING,
        ERROR;

    }

    public static enum PlayMode {
        QUEUE,
        LOOP_ONE;

    }

    @FunctionalInterface
    public static interface SharedAudioSource {
        public InputStream open() throws Exception;
    }
}


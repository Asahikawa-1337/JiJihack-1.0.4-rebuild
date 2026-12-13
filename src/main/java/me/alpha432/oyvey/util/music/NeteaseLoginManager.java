/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.google.zxing.BarcodeFormat
 *  com.google.zxing.common.BitMatrix
 *  com.google.zxing.qrcode.QRCodeWriter
 *  net.fabricmc.loader.api.FabricLoader
 */
package me.alpha432.oyvey.util.music;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;

public class NeteaseLoginManager {
    private static final String BASE_URL = "https://music.163.com";
    private final String sessionCookie;
    private static final HttpClient httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
    private String currentUnikey;
    private LoginState loginState = LoginState.NONE;
    private Map<String, String> loginCookies = new HashMap<String, String>();
    private static NeteaseLoginManager INSTANCE;
    private ScheduledExecutorService scheduler;
    private AtomicBoolean polling = new AtomicBoolean(false);
    private Consumer<Map<String, String>> onCookieChangeListener;

    private static Path cookieSavePath() {
        return FabricLoader.getInstance().getGameDir().resolve("lalahack").resolve("music").resolve("login.json");
    }

    public static synchronized NeteaseLoginManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new NeteaseLoginManager();
        }
        return INSTANCE;
    }

    public void setOnCookieChangeListener(Consumer<Map<String, String>> listener) {
        this.onCookieChangeListener = listener;
    }

    public NeteaseLoginManager() {
        String randomCsrf = UUID.randomUUID().toString().replace("-", "");
        this.sessionCookie = "os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease; __csrf=" + randomCsrf;
        this.loadCookiesFromDisk();
    }

    private void loadCookiesFromDisk() {
        try {
            Path p = NeteaseLoginManager.cookieSavePath();
            if (!Files.exists(p, new LinkOption[0])) {
                return;
            }
            String json = Files.readString(p, StandardCharsets.UTF_8);
            JsonObject obj = JsonParser.parseString((String)json).getAsJsonObject();
            HashMap<String, String> loaded = new HashMap<String, String>();
            for (Map.Entry entry : obj.entrySet()) {
                loaded.put((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
            }
            if (!loaded.isEmpty()) {
                this.loginCookies.putAll(loaded);
                this.loginState = LoginState.SUCCESS;
                System.out.println("[NeteaseLoginManager] Loaded saved cookies, auto logged in.");
                if (this.onCookieChangeListener != null) {
                    this.onCookieChangeListener.accept(new HashMap<String, String>(this.loginCookies));
                }
            }
        }
        catch (Throwable e) {
            System.err.println("[NeteaseLoginManager] Failed to load cookies: " + e.getMessage());
        }
    }

    private void saveCookiesToDisk() {
        try {
            Path p = NeteaseLoginManager.cookieSavePath();
            Files.createDirectories(p.getParent(), new FileAttribute[0]);
            JsonObject obj = new JsonObject();
            for (Map.Entry<String, String> entry : this.loginCookies.entrySet()) {
                obj.addProperty(entry.getKey(), entry.getValue());
            }
            Files.writeString(p, (CharSequence)new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)obj), StandardCharsets.UTF_8, new OpenOption[0]);
            System.out.println("[NeteaseLoginManager] Cookies saved to disk.");
        }
        catch (Throwable e) {
            System.err.println("[NeteaseLoginManager] Failed to save cookies: " + e.getMessage());
        }
    }

    private void deleteCookiesFromDisk() {
        try {
            Path p = NeteaseLoginManager.cookieSavePath();
            Files.deleteIfExists(p);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void reset() {
        this.stopPolling();
        this.loginState = LoginState.NONE;
        this.loginCookies.clear();
        this.currentUnikey = null;
        this.deleteCookiesFromDisk();
        if (this.onCookieChangeListener != null) {
            this.onCookieChangeListener.accept(null);
        }
    }

    public CompletableFuture<String> fetchUnikey() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = "https://music.163.com/api/login/qrcode/unikey";
                String body = "type=1";
                HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36").header("Referer", "https://music.163.com/").header("Content-Type", "application/x-www-form-urlencoded").header("Cookie", this.sessionCookie).POST(HttpRequest.BodyPublishers.ofString(body)).build();
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() == 200) {
                    JsonObject data;
                    JsonObject json = JsonParser.parseString((String)response.body()).getAsJsonObject();
                    if (json.has("unikey")) {
                        this.currentUnikey = json.get("unikey").getAsString();
                        return this.currentUnikey;
                    }
                    if (json.has("data") && (data = json.getAsJsonObject("data")).has("unikey")) {
                        this.currentUnikey = data.get("unikey").getAsString();
                        return this.currentUnikey;
                    }
                }
                this.loginState = LoginState.FAILED;
                throw new IOException("Failed to get unikey: HTTP " + response.statusCode());
            }
            catch (Exception e) {
                this.loginState = LoginState.FAILED;
                throw new RuntimeException("Error in fetchUnikey: " + e.getMessage(), e);
            }
        });
    }

    public BufferedImage generateQrCode(String unikey) {
        try {
            String qrContent = "https://music.163.com/login?codekey=" + unikey;
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, 200, 200);
            BufferedImage image = new BufferedImage(200, 200, 1);
            for (int x = 0; x < 200; ++x) {
                for (int y = 0; y < 200; ++y) {
                    image.setRGB(x, y, matrix.get(x, y) ? -16777216 : -1);
                }
            }
            return image;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void startPolling(String unikey, LoginCallback callback) {
        if (this.polling.get()) {
            return;
        }
        if (this.scheduler == null || this.scheduler.isShutdown()) {
            this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "NeteaseLogin-Polling");
                t.setDaemon(true);
                return t;
            });
        }
        this.polling.set(true);
        this.scheduler.scheduleAtFixedRate(() -> {
            if (!this.polling.get()) {
                return;
            }
            try {
                long timestamp = System.currentTimeMillis();
                String url = "https://music.163.com/api/login/qrcode/client/login?t=" + timestamp;
                String body = "key=" + unikey + "&type=1";
                HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36").header("Referer", "https://music.163.com/").header("Content-Type", "application/x-www-form-urlencoded").header("Cookie", this.sessionCookie).POST(HttpRequest.BodyPublishers.ofString(body)).build();
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() == 200) {
                    JsonObject json = JsonParser.parseString((String)response.body()).getAsJsonObject();
                    int code = json.get("code").getAsInt();
                    switch (code) {
                        case 800: {
                            this.loginState = LoginState.EXPIRED;
                            this.polling.set(false);
                            callback.onStateChange(this.loginState, "\u4e8c\u7ef4\u7801\u5df2\u8fc7\u671f\uff0c\u8bf7\u70b9\u51fb\u5237\u65b0");
                            break;
                        }
                        case 801: {
                            this.loginState = LoginState.WAITING_SCAN;
                            callback.onStateChange(this.loginState, "\u8bf7\u4f7f\u7528\u7f51\u6613\u4e91\u97f3\u4e50 APP \u626b\u7801");
                            break;
                        }
                        case 802: {
                            this.loginState = LoginState.SCANNED;
                            callback.onStateChange(this.loginState, "\u5df2\u626b\u7801\uff0c\u8bf7\u5728\u624b\u673a\u4e0a\u786e\u8ba4\u767b\u5f55");
                            break;
                        }
                        case 803: {
                            this.loginState = LoginState.SUCCESS;
                            this.polling.set(false);
                            List<String> headerCookies = response.headers().allValues("Set-Cookie");
                            for (String cookieStr : headerCookies) {
                                String[] parts = cookieStr.split(";")[0].split("=", 2);
                                if (parts.length != 2) continue;
                                this.loginCookies.put(parts[0].trim(), parts[1].trim());
                            }
                            if (json.has("cookie")) {
                                String[] cookies;
                                for (String cookie : cookies = json.get("cookie").getAsString().split("; ")) {
                                    String[] parts = cookie.split("=", 2);
                                    if (parts.length != 2) continue;
                                    this.loginCookies.put(parts[0].trim(), parts[1].trim());
                                }
                            }
                            this.saveCookiesToDisk();
                            if (this.onCookieChangeListener != null) {
                                this.onCookieChangeListener.accept(new HashMap<String, String>(this.loginCookies));
                            }
                            callback.onSuccess(this.loginCookies);
                            callback.onStateChange(this.loginState, "\u767b\u5f55\u6210\u529f");
                            break;
                        }
                        case 8821: {
                            this.loginState = LoginState.FAILED;
                            this.polling.set(false);
                            callback.onStateChange(this.loginState, "\u7f51\u6613\u4e91\u98ce\u63a7\u62e6\u622a\uff0c\u8bf7\u5237\u65b0\u91cd\u8bd5");
                            break;
                        }
                        default: {
                            System.out.println("[NeteaseLoginManager] Unknown code: " + code);
                        }
                    }
                }
            }
            catch (Exception e) {
                callback.onStateChange(LoginState.FAILED, "\u7f51\u7edc\u9519\u8bef: " + e.getMessage());
                this.polling.set(false);
            }
        }, 0L, 2L, TimeUnit.SECONDS);
    }

    public void stopPolling() {
        this.polling.set(false);
        if (this.scheduler != null && !this.scheduler.isShutdown()) {
            this.scheduler.shutdown();
            try {
                if (!this.scheduler.awaitTermination(2L, TimeUnit.SECONDS)) {
                    this.scheduler.shutdownNow();
                }
            }
            catch (InterruptedException e) {
                this.scheduler.shutdownNow();
            }
            this.scheduler = null;
        }
    }

    public LoginState getLoginState() {
        return this.loginState;
    }

    public Map<String, String> getLoginCookies() {
        return new HashMap<String, String>(this.loginCookies);
    }

    public boolean isLoggedIn() {
        return this.loginState == LoginState.SUCCESS && !this.loginCookies.isEmpty();
    }

    public static enum LoginState {
        NONE,
        WAITING_SCAN,
        SCANNED,
        SUCCESS,
        EXPIRED,
        FAILED;

    }

    public static interface LoginCallback {
        public void onStateChange(LoginState var1, String var2);

        public void onSuccess(Map<String, String> var1);
    }
}


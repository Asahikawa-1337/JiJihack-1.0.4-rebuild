/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3965
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_640
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package me.alpha432.oyvey.features.modules.misc;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.spec.SecretKeySpec;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_640;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;

public final class PunctuationModule
extends Module {
    public static PunctuationModule INSTANCE;
    private static final int NONCE_LENGTH = 8;
    private static final int PAYLOAD_LENGTH = 15;
    private static final byte MARK_ENEMY = 1;
    private static final Pattern MARK_PATTERN;
    private static final Pattern SENDER_PATTERN;
    public final Setting<Boolean> sound = this.bool("Sound", true);
    public final Setting<Double> clearTime = this.num("ClearTime", Double.valueOf(10.0), Double.valueOf(0.0), Double.valueOf(100.0), 0.1);
    public final Setting<Color> color = this.color("Color", 79, 219, 208, 100);
    public final Setting<Bind> enemySpot = this.key("EnemySpot", Bind.none());
    public final Setting<String> encryptKey = this.str("EncryptKey", "IDKWTFTHIS");
    public final Setting<SendMode> sendMode = this.mode("SendMode", SendMode.Public);
    public final Setting<String> singleName = this.str("SingleName", "TargetPlayer");
    public final Setting<Double> friendDelay = this.num("FriendDelay", Double.valueOf(1.0), Double.valueOf(0.1), Double.valueOf(10.0), 0.1);
    public final Map<String, Spot> waypoints = new ConcurrentHashMap<String, Spot>();
    private final Queue<String> friendQueue = new ConcurrentLinkedQueue<String>();
    private String currentPayload = "";
    private long lastFriendSend;
    private boolean enemySpotHeld;

    public PunctuationModule() {
        super("Punctuation", "Shares encrypted coordinate markers with other DiDaHack users.", Module.Category.MISC);
        INSTANCE = this;
        this.sound.description("Plays a sound when a marker is created or received.");
        this.clearTime.description("Seconds before a received or local marker expires.");
        this.color.description("Beam color and the color sent with this marker.");
        this.enemySpot.description("Marks the block currently under the crosshair.");
        this.encryptKey.description("Only players using the same key can read marker messages.");
        this.sendMode.description("Sends the encrypted marker publicly, to one player, or to every online friend.");
        this.singleName.description("The recipient used by Single mode.");
        this.friendDelay.description("Delay between direct messages in Friend mode.");
        this.singleName.setVisibility(value -> this.sendMode.getValue() == SendMode.Single);
        this.friendDelay.setVisibility(value -> this.sendMode.getValue() == SendMode.Friend);
    }

    @Override
    @Oa7hExclude
    public void onDisable() {
        this.waypoints.clear();
        this.friendQueue.clear();
        this.currentPayload = "";
        this.enemySpotHeld = false;
    }

    @Override
    @Oa7hExclude
    public void onTick() {
        if (PunctuationModule.nullCheck()) {
            return;
        }
        long now = System.currentTimeMillis();
        long lifetime = (long)(this.clearTime.getValue() * 1000.0);
        this.waypoints.values().removeIf(spot -> now - spot.createdAt() >= lifetime);
        boolean held = this.enemySpot.getValue().isDown();
        if (held && !this.enemySpotHeld && PunctuationModule.mc.field_1755 == null) {
            this.markCrosshair();
        }
        this.enemySpotHeld = held;
        this.sendQueuedFriend(now);
    }

    @Override
    @Oa7hExclude
    public void onRender3D(Render3DEvent event) {
        if (PunctuationModule.nullCheck()) {
            return;
        }
        class_4587 pose = event.getMatrix();
        for (Spot spot : this.waypoints.values()) {
            class_2338 pos = spot.pos();
            RenderUtil.drawBoxFilled(pose, new class_238((double)pos.method_10263() + 0.25, -60.0, (double)pos.method_10260() + 0.25, (double)pos.method_10263() + 0.75, 320.0, (double)pos.method_10260() + 0.75), spot.color());
        }
    }

    @Override
    @Oa7hExclude
    public void onRender2D(Render2DEvent event) {
        if (PunctuationModule.nullCheck()) {
            return;
        }
        for (Spot spot : this.waypoints.values()) {
            ScreenPoint point = this.project(spot.pos().method_46558().method_1031(0.0, 1.0, 0.0));
            if (point == null) continue;
            String sender = spot.name().isBlank() ? "Unknown" : spot.name();
            String coordinates = " (" + spot.pos().method_10263() + ", " + spot.pos().method_10264() + ", " + spot.pos().method_10260() + ")";
            int senderWidth = PunctuationModule.mc.field_1772.method_1727(sender);
            int totalWidth = senderWidth + PunctuationModule.mc.field_1772.method_1727(coordinates);
            event.getContext().method_51448().pushMatrix();
            event.getContext().method_51448().translate(point.x(), point.y());
            event.getContext().method_51448().scale(0.5f, 0.5f);
            event.getContext().method_51433(PunctuationModule.mc.field_1772, sender, -totalWidth / 2, -10, -11141291, true);
            event.getContext().method_51433(PunctuationModule.mc.field_1772, coordinates, -totalWidth / 2 + senderWidth, -10, -1, true);
            event.getContext().method_51448().popMatrix();
        }
    }

    @Oa7hExclude
    public boolean receive(String message) {
        if (!this.isEnabled() || PunctuationModule.nullCheck() || message == null) {
            return false;
        }
        try {
            String clean = message.replaceAll("\\u00a7[0-9A-FK-ORa-fk-or]", "");
            DecodedMarker marker = this.findMarker(clean);
            if (marker == null) {
                return false;
            }
            String sender = this.sender(clean);
            Object key = sender.isBlank() ? "marker-" + System.nanoTime() : sender;
            this.waypoints.put((String)key, new Spot(sender, marker.pos(), marker.color(), System.currentTimeMillis()));
            this.playMarkerSound();
            Command.sendMessage("{aqua} %s marked at {white}(%d, %d, %d).", MessageSignatures.GENERAL, sender.isBlank() ? "Unknown" : sender, marker.pos().method_10263(), marker.pos().method_10264(), marker.pos().method_10260());
            return true;
        }
        catch (RuntimeException ignored) {
            return false;
        }
    }

    public String Encrypt(String value) {
        try {
            Matcher matcher = MARK_PATTERN.matcher(value);
            if (!matcher.find()) {
                return null;
            }
            byte[] payload = new byte[15];
            payload[0] = 1;
            PunctuationModule.putInt(payload, 1, Integer.parseInt(matcher.group(1)));
            PunctuationModule.putShort(payload, 5, (short)Integer.parseInt(matcher.group(2)));
            PunctuationModule.putInt(payload, 7, Integer.parseInt(matcher.group(3)));
            PunctuationModule.putInt(payload, 11, Integer.parseInt(matcher.group(4)));
            byte[] nonce = new byte[8];
            new SecureRandom().nextBytes(nonce);
            byte[] encrypted = PunctuationModule.xorStream(payload, this.encryptKey.getValue(), PunctuationModule.toHex(nonce));
            byte[] wire = new byte[8 + encrypted.length];
            System.arraycopy(nonce, 0, wire, 0, 8);
            System.arraycopy(encrypted, 0, wire, 8, encrypted.length);
            return Base64.getEncoder().encodeToString(wire);
        }
        catch (RuntimeException ignored) {
            return null;
        }
    }

    public String Decrypt(String value) {
        DecodedMarker marker = this.decrypt(value);
        if (marker == null) {
            return null;
        }
        class_2338 pos = marker.pos();
        return "EnemyHere{" + pos.method_10263() + "," + pos.method_10264() + "," + pos.method_10260() + "," + marker.color().getRGB() + "}";
    }

    @Oa7hExclude
    public static SecretKeySpec getKey(String key) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(Arrays.copyOf(bytes, 16), "AES");
        }
        catch (Exception ignored) {
            return null;
        }
    }

    @Oa7hExclude
    private void markCrosshair() {
        class_1297 cameraEntity = mc.method_1560();
        if (cameraEntity == null || mc.method_1562() == null) {
            return;
        }
        class_239 hit = cameraEntity.method_5745(256.0, 0.0f, false);
        if (!(hit instanceof class_3965)) {
            return;
        }
        class_3965 blockHit = (class_3965)hit;
        class_2338 pos = blockHit.method_17777();
        String payload = this.Encrypt("EnemyHere{" + pos.method_10263() + "," + pos.method_10264() + "," + pos.method_10260() + "," + this.color.getValue().getRGB() + "}");
        if (payload == null) {
            Command.sendMessage("{red} Unable to encrypt Punctuation marker.", MessageSignatures.FAIL);
            return;
        }
        String self = PunctuationModule.mc.field_1724.method_7334().name();
        this.waypoints.put(self, new Spot(self, pos.method_10062(), this.color.getValue(), System.currentTimeMillis()));
        this.playMarkerSound();
        Command.sendMessage("{aqua} %s marked at {white}(%d, %d, %d).", MessageSignatures.GENERAL, self, pos.method_10263(), pos.method_10264(), pos.method_10260());
        switch (this.sendMode.getValue().ordinal()) {
            case 0: {
                mc.method_1562().method_45729(payload);
                break;
            }
            case 1: {
                this.sendSingle(payload, this.singleName.getValue());
                break;
            }
            case 2: {
                this.queueFriends(payload, self);
            }
        }
    }

    @Oa7hExclude
    private void sendSingle(String payload, String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        mc.method_1562().method_45730("tell " + name.trim() + " " + payload);
    }

    @Oa7hExclude
    private void queueFriends(String payload, String self) {
        this.friendQueue.clear();
        this.currentPayload = payload;
        for (class_640 info : mc.method_1562().method_2880()) {
            String name = info.method_2966().name();
            if (name.equalsIgnoreCase(self) || OyVey.friendManager == null || !OyVey.friendManager.isFriend(name)) continue;
            this.friendQueue.add(name);
        }
        this.lastFriendSend = 0L;
    }

    @Oa7hExclude
    private void sendQueuedFriend(long now) {
        if (this.friendQueue.isEmpty() || this.sendMode.getValue() != SendMode.Friend || mc.method_1562() == null) {
            return;
        }
        if (now - this.lastFriendSend < (long)(this.friendDelay.getValue() * 1000.0)) {
            return;
        }
        String friend = this.friendQueue.poll();
        if (friend == null) {
            return;
        }
        mc.method_1562().method_45730("tell " + friend + " " + this.currentPayload);
        Command.sendMessage("{gray} Marker sent to %s.", MessageSignatures.GENERAL, friend);
        this.lastFriendSend = now;
    }

    private DecodedMarker findMarker(String text) {
        for (String word : text.split("\\s+")) {
            DecodedMarker marker;
            String candidate = word.replaceAll("[^a-zA-Z0-9+/=]", "");
            if (candidate.length() < 10 || (marker = this.decrypt(candidate)) == null) continue;
            return marker;
        }
        return null;
    }

    private DecodedMarker decrypt(String value) {
        try {
            byte[] wire = Base64.getDecoder().decode(value);
            if (wire.length != 23) {
                return null;
            }
            byte[] nonce = Arrays.copyOf(wire, 8);
            byte[] payload = PunctuationModule.xorStream(Arrays.copyOfRange(wire, 8, wire.length), this.encryptKey.getValue(), PunctuationModule.toHex(nonce));
            if (payload[0] != 1) {
                return null;
            }
            class_2338 pos = new class_2338(PunctuationModule.getInt(payload, 1), (int)PunctuationModule.getShort(payload, 5), PunctuationModule.getInt(payload, 7));
            return new DecodedMarker(pos, new Color(PunctuationModule.getInt(payload, 11), true));
        }
        catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Oa7hExclude
    private String sender(String message) {
        Matcher matcher = SENDER_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        String[] words = message.trim().split("\\s+");
        if (words.length == 0) {
            return "";
        }
        return words[0].replaceAll("[^a-zA-Z0-9_]", "");
    }

    @Oa7hExclude
    private void playMarkerSound() {
        if (this.sound.getValue().booleanValue() && PunctuationModule.mc.field_1687 != null) {
            PunctuationModule.mc.field_1687.method_55116((class_1297)PunctuationModule.mc.field_1724, class_3417.field_14627, class_3419.field_15248, 100.0f, 1.9f);
        }
    }

    @Oa7hExclude
    private ScreenPoint project(class_243 world) {
        class_4184 camera = PunctuationModule.mc.field_1773.method_19418();
        if (camera == null || !camera.method_19332()) {
            return null;
        }
        class_243 cameraPos = camera.method_71156();
        Vector3f target = new Vector3f((float)(world.field_1352 - cameraPos.field_1352), (float)(world.field_1351 - cameraPos.field_1351), (float)(world.field_1350 - cameraPos.field_1350));
        target.rotate((Quaternionfc)new Quaternionf((Quaternionfc)camera.method_23767()).conjugate());
        if (target.z >= -0.05f) {
            return null;
        }
        float width = mc.method_22683().method_4486();
        float height = mc.method_22683().method_4502();
        if (width <= 0.0f || height <= 0.0f) {
            return null;
        }
        float fovRadians = (float)Math.toRadians(((Integer)PunctuationModule.mc.field_1690.method_41808().method_41753()).intValue());
        float tanHalfFov = (float)Math.tan(fovRadians * 0.5f);
        float depth = -target.z;
        float x = width * 0.5f + target.x / (depth * tanHalfFov * (width / height)) * width * 0.5f;
        float y = height * 0.5f - target.y / (depth * tanHalfFov) * height * 0.5f;
        return x < -64.0f || x > width + 64.0f || y < -32.0f || y > height + 32.0f ? null : new ScreenPoint(x, y);
    }

    private static byte[] xorStream(byte[] data, String key, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(key.getBytes(StandardCharsets.UTF_8));
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] block = digest.digest();
            byte[] result = new byte[data.length];
            for (int index = 0; index < data.length; ++index) {
                if (index > 0 && index % 32 == 0) {
                    digest.reset();
                    digest.update(block);
                    digest.update((byte)(index / 32));
                    block = digest.digest();
                }
                result[index] = (byte)(data[index] ^ block[index % 32]);
            }
            return result;
        }
        catch (Exception ignored) {
            return (byte[])data.clone();
        }
    }

    @Oa7hExclude
    private static void putInt(byte[] bytes, int offset, int value) {
        bytes[offset] = (byte)(value >>> 24);
        bytes[offset + 1] = (byte)(value >>> 16);
        bytes[offset + 2] = (byte)(value >>> 8);
        bytes[offset + 3] = (byte)value;
    }

    @Oa7hExclude
    private static void putShort(byte[] bytes, int offset, short value) {
        bytes[offset] = (byte)(value >>> 8);
        bytes[offset + 1] = (byte)value;
    }

    @Oa7hExclude
    private static int getInt(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFF) << 24 | (bytes[offset + 1] & 0xFF) << 16 | (bytes[offset + 2] & 0xFF) << 8 | bytes[offset + 3] & 0xFF;
    }

    @Oa7hExclude
    private static short getShort(byte[] bytes, int offset) {
        return (short)((bytes[offset] & 0xFF) << 8 | bytes[offset + 1] & 0xFF);
    }

    @Oa7hExclude
    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }

    static {
        MARK_PATTERN = Pattern.compile("EnemyHere\\{(-?\\d+),(-?\\d+),(-?\\d+),(-?\\d+)\\}");
        SENDER_PATTERN = Pattern.compile("<(.*?)>");
    }

    public static enum SendMode {
        Public,
        Single,
        Friend;

    }

    public record Spot(String name, class_2338 pos, Color color, long createdAt) {
    }

    private record ScreenPoint(float x, float y) {
    }

    private record DecodedMarker(class_2338 pos, Color color) {
    }
}


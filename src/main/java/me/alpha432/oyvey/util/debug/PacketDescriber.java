/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10182
 *  net.minecraft.class_10264
 *  net.minecraft.class_10387
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2668
 *  net.minecraft.class_2668$class_5402
 *  net.minecraft.class_2678
 *  net.minecraft.class_2708
 *  net.minecraft.class_2709
 *  net.minecraft.class_2724
 *  net.minecraft.class_2749
 *  net.minecraft.class_2759
 *  net.minecraft.class_2777
 *  net.minecraft.class_2793
 *  net.minecraft.class_2799
 *  net.minecraft.class_2828
 *  net.minecraft.class_310
 *  net.minecraft.class_4208
 *  net.minecraft.class_5217$class_12064
 *  net.minecraft.class_5892
 *  net.minecraft.class_746
 *  net.minecraft.class_8589
 */
package me.alpha432.oyvey.util.debug;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.class_10182;
import net.minecraft.class_10264;
import net.minecraft.class_10387;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2668;
import net.minecraft.class_2678;
import net.minecraft.class_2708;
import net.minecraft.class_2709;
import net.minecraft.class_2724;
import net.minecraft.class_2749;
import net.minecraft.class_2759;
import net.minecraft.class_2777;
import net.minecraft.class_2793;
import net.minecraft.class_2799;
import net.minecraft.class_2828;
import net.minecraft.class_310;
import net.minecraft.class_4208;
import net.minecraft.class_5217;
import net.minecraft.class_5892;
import net.minecraft.class_746;
import net.minecraft.class_8589;

public final class PacketDescriber {
    private PacketDescriber() {
    }

    public static Relevance relevanceOf(class_2596<?> packet) {
        if (packet instanceof class_2828) {
            return Relevance.MOVE;
        }
        if (packet instanceof class_5892 || packet instanceof class_2724 || packet instanceof class_2708 || packet instanceof class_2749 || packet instanceof class_2668 || packet instanceof class_2759 || packet instanceof class_2678 || packet instanceof class_2793 || packet instanceof class_2799 || packet instanceof class_10387) {
            return Relevance.KEY;
        }
        if (packet instanceof class_10264) {
            class_10264 sync = (class_10264)packet;
            return PacketDescriber.isSelf(sync.comp_3223()) ? Relevance.KEY : Relevance.OTHER;
        }
        if (packet instanceof class_2777) {
            class_2777 teleport = (class_2777)packet;
            return PacketDescriber.isSelf(teleport.comp_3237()) ? Relevance.KEY : Relevance.OTHER;
        }
        return Relevance.OTHER;
    }

    public static String describe(class_2596<?> packet) {
        if (packet instanceof class_5892) {
            class_5892 kill = (class_5892)packet;
            return PacketDescriber.pad("PlayerCombatKill") + "entity=" + kill.comp_2275() + PacketDescriber.self(kill.comp_2275()) + " reason=\"" + PacketDescriber.flatten(kill.comp_2276() == null ? "" : kill.comp_2276().getString()) + "\" clientPos=" + PacketDescriber.clientPos();
        }
        if (packet instanceof class_2724) {
            class_2724 respawn = (class_2724)packet;
            class_8589 info = respawn.comp_1728();
            return PacketDescriber.pad("Respawn") + "dim=" + String.valueOf(info.comp_1554().method_29177()) + " gameType=" + String.valueOf(info.comp_1556()) + " dataToKeep=0x" + Integer.toHexString(respawn.comp_1729() & 0xFF) + " lastDeath=" + PacketDescriber.globalPos(info.comp_1560());
        }
        if (packet instanceof class_2708) {
            class_2708 position = (class_2708)packet;
            return PacketDescriber.pad("PlayerPosition") + "id=" + position.comp_3133() + " " + PacketDescriber.change(position.comp_3228(), position.comp_3229());
        }
        if (packet instanceof class_2749) {
            class_2749 health = (class_2749)packet;
            return PacketDescriber.pad("SetHealth") + String.format(Locale.ROOT, "hp=%.2f food=%d sat=%.2f", Float.valueOf(health.method_11833()), health.method_11831(), Float.valueOf(health.method_11834()));
        }
        if (packet instanceof class_2668) {
            class_2668 event = (class_2668)packet;
            return PacketDescriber.pad("GameEvent") + "type=" + PacketDescriber.gameEventName(event.method_11491()) + String.format(Locale.ROOT, " param=%.2f", Float.valueOf(event.method_11492()));
        }
        if (packet instanceof class_2759) {
            class_2759 spawn = (class_2759)packet;
            class_5217.class_12064 data = spawn.comp_4904();
            return PacketDescriber.pad("SetDefaultSpawn") + "dim=" + String.valueOf(data.method_74894().method_29177()) + " pos=" + data.method_74897().method_23854() + String.format(Locale.ROOT, " yaw=%.1f pitch=%.1f", Float.valueOf(data.comp_4916()), Float.valueOf(data.comp_4917()));
        }
        if (packet instanceof class_10264) {
            class_10264 sync = (class_10264)packet;
            return PacketDescriber.pad("EntityPosSync") + "entity=" + sync.comp_3223() + PacketDescriber.self(sync.comp_3223()) + " onGround=" + sync.comp_3225() + " " + PacketDescriber.change(sync.comp_3224(), Set.of());
        }
        if (packet instanceof class_2777) {
            class_2777 teleport = (class_2777)packet;
            return PacketDescriber.pad("TeleportEntity") + "entity=" + teleport.comp_3237() + PacketDescriber.self(teleport.comp_3237()) + " onGround=" + teleport.comp_3240() + " " + PacketDescriber.change(teleport.comp_3238(), teleport.comp_3239());
        }
        if (packet instanceof class_2678) {
            class_2678 login = (class_2678)packet;
            return PacketDescriber.pad("Login") + "entity=" + login.comp_88() + " dim=" + String.valueOf(login.comp_1727().comp_1554().method_29177());
        }
        if (packet instanceof class_2793) {
            class_2793 accept = (class_2793)packet;
            return PacketDescriber.pad("AcceptTeleport") + "id=" + accept.method_12086() + " clientPos=" + PacketDescriber.clientPos();
        }
        if (packet instanceof class_2799) {
            class_2799 command = (class_2799)packet;
            return PacketDescriber.pad("ClientCommand") + "action=" + String.valueOf(command.method_12119());
        }
        if (packet instanceof class_10387) {
            return PacketDescriber.pad("PlayerLoaded") + "(client reports chunks loaded)";
        }
        if (packet instanceof class_2828) {
            class_2828 move = (class_2828)packet;
            StringBuilder text = new StringBuilder(PacketDescriber.pad("MovePlayer"));
            text.append(move.getClass().getSimpleName());
            if (move.method_36171()) {
                text.append(String.format(Locale.ROOT, " pos=(%.3f, %.3f, %.3f)", move.method_12269(0.0), move.method_12268(0.0), move.method_12274(0.0)));
            }
            if (move.method_36172()) {
                text.append(String.format(Locale.ROOT, " rot=(%.1f, %.1f)", Float.valueOf(move.method_12271(0.0f)), Float.valueOf(move.method_12270(0.0f))));
            }
            return text.append(" onGround=").append(move.method_12273()).toString();
        }
        return PacketDescriber.pad(packet.getClass().getSimpleName());
    }

    private static String change(class_10182 move, Set<class_2709> relatives) {
        class_243 raw = move.comp_3148();
        StringBuilder text = new StringBuilder(String.format(Locale.ROOT, "raw=(%.3f, %.3f, %.3f) rot=(%.1f, %.1f) relatives=%s", raw.field_1352, raw.field_1351, raw.field_1350, Float.valueOf(move.comp_3150()), Float.valueOf(move.comp_3151()), relatives.isEmpty() ? "none" : relatives));
        class_746 player = PacketDescriber.player();
        if (player != null) {
            class_243 absolute;
            class_243 class_2432 = absolute = relatives.isEmpty() ? raw : class_10182.method_63639((class_10182)class_10182.method_63638((class_1297)player), (class_10182)move, relatives).comp_3148();
            if (!relatives.isEmpty()) {
                text.append(String.format(Locale.ROOT, " absolute=(%.3f, %.3f, %.3f)", absolute.field_1352, absolute.field_1351, absolute.field_1350));
            }
            text.append(String.format(Locale.ROOT, " deltaFromClient=%.3f", player.method_73189().method_1022(absolute)));
        }
        return text.toString();
    }

    private static String clientPos() {
        class_746 player = PacketDescriber.player();
        if (player == null) {
            return "(no player)";
        }
        return String.format(Locale.ROOT, "(%.3f, %.3f, %.3f)", player.method_23317(), player.method_23318(), player.method_23321());
    }

    private static String globalPos(Optional<class_4208> pos) {
        return pos.map(value -> String.valueOf(value.comp_2207().method_29177()) + " " + value.comp_2208().method_23854()).orElse("none");
    }

    private static boolean isSelf(int entityId) {
        class_746 player = PacketDescriber.player();
        return player != null && player.method_5628() == entityId;
    }

    private static String self(int entityId) {
        return PacketDescriber.isSelf(entityId) ? " (SELF)" : "";
    }

    private static class_746 player() {
        class_310 mc = class_310.method_1551();
        return mc == null ? null : mc.field_1724;
    }

    private static String pad(String name) {
        return String.format(Locale.ROOT, "%-22s ", name);
    }

    private static String flatten(String text) {
        return text.replace('\n', ' ').replace('\r', ' ');
    }

    private static String gameEventName(class_2668.class_5402 type) {
        if (type == class_2668.field_25645) {
            return "NO_RESPAWN_BLOCK_AVAILABLE";
        }
        if (type == class_2668.field_25646) {
            return "START_RAINING";
        }
        if (type == class_2668.field_25647) {
            return "STOP_RAINING";
        }
        if (type == class_2668.field_25648) {
            return "CHANGE_GAME_MODE";
        }
        if (type == class_2668.field_25649) {
            return "WIN_GAME";
        }
        if (type == class_2668.field_25650) {
            return "DEMO_EVENT";
        }
        if (type == class_2668.field_25651) {
            return "PLAY_ARROW_HIT_SOUND";
        }
        if (type == class_2668.field_25652) {
            return "RAIN_LEVEL_CHANGE";
        }
        if (type == class_2668.field_25653) {
            return "THUNDER_LEVEL_CHANGE";
        }
        if (type == class_2668.field_25654) {
            return "PUFFER_FISH_STING";
        }
        if (type == class_2668.field_25655) {
            return "GUARDIAN_ELDER_EFFECT";
        }
        if (type == class_2668.field_25656) {
            return "IMMEDIATE_RESPAWN";
        }
        if (type == class_2668.field_46189) {
            return "LIMITED_CRAFTING";
        }
        if (type == class_2668.field_46637) {
            return "LEVEL_CHUNKS_LOAD_START";
        }
        return "unknown";
    }

    public static enum Relevance {
        KEY,
        MOVE,
        OTHER;

    }
}


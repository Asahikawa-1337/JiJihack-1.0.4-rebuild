/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 *  net.minecraft.class_1267
 *  net.minecraft.class_1268
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_238
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_265
 *  net.minecraft.class_2664
 *  net.minecraft.class_2680
 *  net.minecraft.class_2824
 *  net.minecraft.class_2824$class_5907
 *  net.minecraft.class_3417
 *  net.minecraft.class_3419
 *  net.minecraft.class_3532
 *  net.minecraft.class_3965
 *  net.minecraft.class_5134
 *  net.minecraft.class_5321
 *  net.minecraft.class_638
 *  net.minecraft.class_6880
 *  net.minecraft.class_745
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import me.alpha432.oyvey.event.impl.entity.TotemEvent;
import me.alpha432.oyvey.event.impl.network.PacketEvent;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1267;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_265;
import net.minecraft.class_2664;
import net.minecraft.class_2680;
import net.minecraft.class_2824;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import net.minecraft.class_745;

public final class FakePlayerModule
extends Module {
    public static final UUID FAKE_UUID = UUID.fromString("66666666-6666-6666-6666-666666666666");
    public static FakePlayerModule INSTANCE;
    private static FakePlayerEntity fakePlayer;
    public final Setting<String> name = this.str("Name", "FakePlayer");
    public final Setting<Boolean> damage = this.bool("Damage", true);
    public final Setting<Boolean> autoTotem = this.bool("AutoTotem", true);
    public final Setting<Boolean> record = this.bool("Record", false);
    public final Setting<Boolean> play = this.bool("Play", false);
    private final List<PlayerState> positions = new ArrayList<PlayerState>();
    private int movementTick;
    private int damageCooldown;
    private boolean lastRecordValue;

    public FakePlayerModule() {
        super("FakePlayer", "Spawns a local player copy with damage simulation and movement playback.", Module.Category.MISC);
        INSTANCE = this;
    }

    @Override
    public String getDisplayInfo() {
        return this.name.getValue();
    }

    @Override
    public String getInfo() {
        return this.name.getValue();
    }

    @Override
    public void onEnable() {
        if (FakePlayerModule.nullCheck()) {
            this.disable();
            return;
        }
        FakePlayerModule.removeFakePlayer();
        fakePlayer = new FakePlayerEntity((class_1657)FakePlayerModule.mc.field_1724, this.name.getValue());
        FakePlayerModule.mc.field_1687.method_53875((class_1297)fakePlayer);
        this.movementTick = 0;
        this.damageCooldown = 0;
    }

    @Override
    public void onTick() {
        FakePlayerEntity player = fakePlayer;
        if (FakePlayerModule.nullCheck() || player == null || FakePlayerModule.mc.field_1687.method_8469(player.method_5628()) != player) {
            if (this.isEnabled()) {
                this.disable();
            }
            return;
        }
        if (this.damageCooldown > 0) {
            --this.damageCooldown;
        }
        if (this.autoTotem.getValue().booleanValue()) {
            this.equipTotems(player);
        }
        if (this.record.getValue().booleanValue() && !this.lastRecordValue) {
            this.positions.clear();
            this.movementTick = 0;
        }
        this.lastRecordValue = this.record.getValue();
        if (this.record.getValue().booleanValue()) {
            this.positions.add(PlayerState.capture((class_1657)FakePlayerModule.mc.field_1724));
        }
        if (this.play.getValue().booleanValue() && !this.positions.isEmpty()) {
            PlayerState state = this.positions.get(this.movementTick);
            state.apply(player);
            this.movementTick = (this.movementTick + 1) % this.positions.size();
        } else if (!this.play.getValue().booleanValue()) {
            this.movementTick = 0;
        }
    }

    @Override
    public void onDisable() {
        FakePlayerModule.removeFakePlayer();
        this.movementTick = 0;
        this.damageCooldown = 0;
    }

    @Subscribe
    private void onPacketSend(PacketEvent.Send event) {
        FakePlayerEntity player;
        block5: {
            block4: {
                class_2596<?> class_25962;
                player = fakePlayer;
                if (FakePlayerModule.nullCheck() || player == null || this.damageCooldown > 0 || !((class_25962 = event.getPacket()) instanceof class_2824)) break block4;
                class_2824 packet = (class_2824)class_25962;
                if (packet.field_12871.method_34211() == class_2824.class_5907.field_29172 && packet.field_12870 == player.method_5628()) break block5;
            }
            return;
        }
        boolean critical = this.isCriticalHit();
        FakePlayerModule.mc.field_1687.method_55116((class_1297)player, class_3417.field_15115, class_3419.field_15248, 1.0f, 1.0f);
        if (critical) {
            FakePlayerModule.mc.field_1687.method_55116((class_1297)player, class_3417.field_15016, class_3419.field_15248, 1.0f, 1.0f);
            FakePlayerModule.mc.field_1724.method_7277((class_1297)player);
        }
        this.applyDamage(this.calculateAttackDamage(critical));
    }

    @Subscribe
    private void onPacketReceive(PacketEvent.Receive event) {
        class_2596<?> class_25962;
        FakePlayerEntity player = fakePlayer;
        if (FakePlayerModule.nullCheck() || !this.damage.getValue().booleanValue() || player == null || this.damageCooldown > 0 || !((class_25962 = event.getPacket()) instanceof class_2664)) {
            return;
        }
        class_2664 explosion = (class_2664)class_25962;
        class_243 center = explosion.comp_2883();
        if (center.method_1025(player.method_73189()) > 100.0) {
            return;
        }
        this.applyDamage(this.calculateExplosionDamage(center, (class_1309)player));
    }

    public static boolean isFakePlayer(class_1297 entity) {
        class_1657 player;
        return entity instanceof class_1657 && FAKE_UUID.equals((player = (class_1657)entity).method_7334().id());
    }

    public static FakePlayerEntity getFakePlayer() {
        return fakePlayer;
    }

    private void equipTotems(FakePlayerEntity player) {
        if (!player.method_6079().method_31574(class_1802.field_8288)) {
            player.method_6122(class_1268.field_5810, new class_1799((class_1935)class_1802.field_8288));
        }
        if (!player.method_6047().method_31574(class_1802.field_8288)) {
            player.method_6122(class_1268.field_5808, new class_1799((class_1935)class_1802.field_8288));
        }
    }

    private float calculateAttackDamage(boolean critical) {
        float charge = FakePlayerModule.mc.field_1724.method_7261(0.5f);
        float base = (float)FakePlayerModule.mc.field_1724.method_45325(class_5134.field_23721);
        class_1293 strength = FakePlayerModule.mc.field_1724.method_6112(class_1294.field_5910);
        if (strength != null) {
            base += 3.0f * (float)(strength.method_5578() + 1);
        }
        float damage = base * (0.2f + charge * charge * 0.8f);
        int sharpness = FakePlayerModule.enchantmentLevel(FakePlayerModule.mc.field_1724.method_6047(), (class_5321<class_1887>)class_1893.field_9118);
        if (sharpness > 0) {
            damage += (1.0f + 0.5f * (float)(sharpness - 1)) * charge;
        }
        if (critical) {
            damage *= 1.5f;
        }
        return this.reduceDamage(damage, (class_1309)fakePlayer, false);
    }

    private boolean isCriticalHit() {
        return FakePlayerModule.mc.field_1724.method_7261(0.5f) > 0.9f && FakePlayerModule.mc.field_1724.field_6017 > 0.0 && !FakePlayerModule.mc.field_1724.method_24828() && !FakePlayerModule.mc.field_1724.method_5799() && !FakePlayerModule.mc.field_1724.method_5771() && !FakePlayerModule.mc.field_1724.method_6059(class_1294.field_5919) && !FakePlayerModule.mc.field_1724.method_5765();
    }

    private float calculateExplosionDamage(class_243 center, class_1309 target) {
        class_1657 player;
        if (target instanceof class_1657 && (player = (class_1657)target).method_68878()) {
            return 0.0f;
        }
        float radius = 6.0f;
        class_243 feet = new class_243(class_3532.method_16436((double)0.5, (double)target.method_5829().field_1323, (double)target.method_5829().field_1320), target.method_5829().field_1322, class_3532.method_16436((double)0.5, (double)target.method_5829().field_1321, (double)target.method_5829().field_1324));
        double distance = feet.method_1022(center);
        if (distance > 6.0) {
            return 0.0f;
        }
        float exposure = this.explosionExposure(center, target.method_5829());
        double impact = (1.0 - distance / 6.0) * (double)exposure;
        float damage = (int)((impact * impact + impact) * 0.5 * 7.0 * 6.0 + 1.0);
        return this.reduceDamage(damage, target, true);
    }

    private float explosionExposure(class_243 explosion, class_238 box) {
        double xStep = 1.0 / ((box.field_1320 - box.field_1323) * 2.0 + 1.0);
        double yStep = 1.0 / ((box.field_1325 - box.field_1322) * 2.0 + 1.0);
        double zStep = 1.0 / ((box.field_1324 - box.field_1321) * 2.0 + 1.0);
        if (xStep <= 0.0 || yStep <= 0.0 || zStep <= 0.0) {
            return 0.0f;
        }
        double xOffset = (1.0 - Math.floor(1.0 / xStep) * xStep) * 0.5;
        double zOffset = (1.0 - Math.floor(1.0 / zStep) * zStep) * 0.5;
        int misses = 0;
        int samples = 0;
        for (double x = 0.0; x <= 1.0; x += xStep) {
            for (double y = 0.0; y <= 1.0; y += yStep) {
                for (double z = 0.0; z <= 1.0; z += zStep) {
                    class_243 sample = new class_243(class_3532.method_16436((double)x, (double)box.field_1323, (double)box.field_1320) + xOffset, class_3532.method_16436((double)y, (double)box.field_1322, (double)box.field_1325), class_3532.method_16436((double)z, (double)box.field_1321, (double)box.field_1324) + zOffset);
                    if (this.raycast(sample, explosion) == class_239.class_240.field_1333) {
                        ++misses;
                    }
                    ++samples;
                }
            }
        }
        return samples == 0 ? 0.0f : (float)misses / (float)samples;
    }

    private class_239.class_240 raycast(class_243 start, class_243 end) {
        class_3965 result = (class_3965)class_1922.method_17744((class_243)start, (class_243)end, FakePlayerModule.mc.field_1687, (level, pos) -> {
            class_2680 state = level.method_8320(pos);
            if (state.method_26204().method_9520() < 600.0f) {
                return null;
            }
            class_265 shape = state.method_26220((class_1922)level, pos);
            return shape.method_1092(start, end, pos);
        }, level -> null);
        return result == null ? class_239.class_240.field_1333 : result.method_17783();
    }

    private float reduceDamage(float damage, class_1309 target, boolean explosion) {
        if (explosion) {
            class_1267 difficulty = FakePlayerModule.mc.field_1687.method_8407();
            if (difficulty == class_1267.field_5805) {
                damage = Math.min(damage * 0.5f + 1.0f, damage);
            } else if (difficulty == class_1267.field_5807) {
                damage *= 1.5f;
            }
        }
        float armor = target.method_6096();
        float toughness = (float)target.method_45325(class_5134.field_23725);
        float armorFactor = class_3532.method_15363((float)(armor - damage / (2.0f + toughness / 4.0f)), (float)(armor * 0.2f), (float)20.0f);
        damage *= 1.0f - armorFactor / 25.0f;
        class_1293 resistance = target.method_6112(class_1294.field_5907);
        if (resistance != null) {
            damage *= 1.0f - (float)(resistance.method_5578() + 1) * 0.2f;
        }
        int protection = 0;
        for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
            class_1799 stack = target.method_6118(slot);
            if (stack.method_7960()) continue;
            protection += FakePlayerModule.enchantmentLevel(stack, (class_5321<class_1887>)class_1893.field_9111);
            if (!explosion) continue;
            protection += FakePlayerModule.enchantmentLevel(stack, (class_5321<class_1887>)class_1893.field_9107) * 2;
        }
        return Math.max(damage *= 1.0f - class_3532.method_15363((float)((float)protection * 0.04f), (float)0.0f, (float)0.8f), 0.0f);
    }

    private static int enchantmentLevel(class_1799 stack, class_5321<class_1887> enchantment) {
        if (stack.method_7960()) {
            return 0;
        }
        for (Object2IntMap.Entry entry : stack.method_58657().method_57539()) {
            if (!((class_6880)entry.getKey()).method_40225(enchantment)) continue;
            return entry.getIntValue();
        }
        return 0;
    }

    private void applyDamage(float amount) {
        FakePlayerEntity player = fakePlayer;
        if (player == null || amount <= 0.0f) {
            return;
        }
        player.method_5879(0.0f);
        float absorption = player.method_6067();
        if (absorption >= amount) {
            player.method_6073(absorption - amount);
        } else {
            player.method_6073(0.0f);
            player.method_6033(player.method_6032() - (amount - absorption));
        }
        this.damageCooldown = 10;
        if (player.method_6032() <= 0.0f && this.consumeTotem(player)) {
            player.method_6033(10.0f);
            player.method_6073(0.0f);
            player.method_5711((byte)35);
            EVENT_BUS.post(new TotemEvent((class_1657)player));
        }
    }

    private boolean consumeTotem(FakePlayerEntity player) {
        if (player.method_6079().method_31574(class_1802.field_8288)) {
            player.method_6122(class_1268.field_5810, class_1799.field_8037);
            return true;
        }
        if (player.method_6047().method_31574(class_1802.field_8288)) {
            player.method_6122(class_1268.field_5808, class_1799.field_8037);
            return true;
        }
        for (int slot = 0; slot < player.method_31548().method_5439(); ++slot) {
            if (!player.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) continue;
            player.method_31548().method_5434(slot, 1);
            return true;
        }
        return false;
    }

    private static void removeFakePlayer() {
        FakePlayerEntity player = fakePlayer;
        fakePlayer = null;
        if (player == null) {
            return;
        }
        if (FakePlayerModule.mc.field_1687 != null && FakePlayerModule.mc.field_1687.method_8469(player.method_5628()) == player) {
            FakePlayerModule.mc.field_1687.method_2945(player.method_5628(), class_1297.class_5529.field_26998);
        } else {
            player.method_31472();
        }
    }

    public static final class FakePlayerEntity
    extends class_745 {
        private FakePlayerEntity(class_1657 source, String name) {
            super((class_638)source.method_73183(), new GameProfile(FAKE_UUID, name));
            this.method_5719((class_1297)source);
            this.method_36456(source.method_36454());
            this.method_36457(source.method_36455());
            this.method_5847(source.method_5791());
            this.method_5636(source.field_6283);
            this.method_24830(source.method_24828());
            this.method_5660(source.method_5715());
            this.method_5728(source.method_5624());
            this.method_18380(source.method_18376());
            this.method_5729(7, source.method_6128());
            this.method_31548().method_7377(source.method_31548());
            this.method_6122(class_1268.field_5808, source.method_6047().method_7972());
            this.method_6122(class_1268.field_5810, source.method_6079().method_7972());
            for (class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
                this.method_5673(slot, source.method_6118(slot).method_7972());
            }
            this.method_6073(source.method_6067());
            this.method_6033(source.method_6032());
        }

        public boolean method_7325() {
            return false;
        }

        public boolean method_68878() {
            return false;
        }
    }

    private record PlayerState(double x, double y, double z, float yaw, float pitch, float headYaw, float bodyYaw) {
        private static PlayerState capture(class_1657 player) {
            return new PlayerState(player.method_23317(), player.method_23318(), player.method_23321(), player.method_36454(), player.method_36455(), player.method_5791(), player.field_6283);
        }

        private void apply(FakePlayerEntity player) {
            player.method_5814(this.x, this.y, this.z);
            player.method_36456(this.yaw);
            player.method_36457(this.pitch);
            player.method_5847(this.headYaw);
            player.method_5636(this.bodyYaw);
        }
    }
}


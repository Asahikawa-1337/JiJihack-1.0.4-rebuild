/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package me.alpha432.oyvey.manager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.impl.render.Render3DEvent;
import me.alpha432.oyvey.features.commands.ModuleCommand;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.features.modules.client.AntiCrashModule;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import me.alpha432.oyvey.features.modules.client.DescModule;
import me.alpha432.oyvey.features.modules.client.FontModule;
import me.alpha432.oyvey.features.modules.client.HudEditorModule;
import me.alpha432.oyvey.features.modules.client.MapDrawerModule;
import me.alpha432.oyvey.features.modules.client.MusicPlayerModule;
import me.alpha432.oyvey.features.modules.client.NotificationsModule;
import me.alpha432.oyvey.features.modules.client.PingReporterModule;
import me.alpha432.oyvey.features.modules.client.SilentDisconnectModule;
import me.alpha432.oyvey.features.modules.client.SkinModule;
import me.alpha432.oyvey.features.modules.combat.AntiRegearModule;
import me.alpha432.oyvey.features.modules.combat.AutoAnchorModule;
import me.alpha432.oyvey.features.modules.combat.AutoCevModule;
import me.alpha432.oyvey.features.modules.combat.AutoCrystalBaseModule;
import me.alpha432.oyvey.features.modules.combat.AutoMineModule;
import me.alpha432.oyvey.features.modules.combat.AutoRegearModule;
import me.alpha432.oyvey.features.modules.combat.AutoSpearModule;
import me.alpha432.oyvey.features.modules.combat.AutoSpearPlusModule;
import me.alpha432.oyvey.features.modules.combat.AutoTrapModule;
import me.alpha432.oyvey.features.modules.combat.AutoWebModule;
import me.alpha432.oyvey.features.modules.combat.AutoXPModule;
import me.alpha432.oyvey.features.modules.combat.BlockLagModule;
import me.alpha432.oyvey.features.modules.combat.CrystalAuraModule;
import me.alpha432.oyvey.features.modules.combat.HoleKickModule;
import me.alpha432.oyvey.features.modules.combat.KillAuraModule;
import me.alpha432.oyvey.features.modules.combat.MaceGodModule;
import me.alpha432.oyvey.features.modules.combat.OffhandModule;
import me.alpha432.oyvey.features.modules.combat.PistonCrystalModule;
import me.alpha432.oyvey.features.modules.combat.SelfTrapModule;
import me.alpha432.oyvey.features.modules.combat.SurroundModule;
import me.alpha432.oyvey.features.modules.hud.ArmorHudModule;
import me.alpha432.oyvey.features.modules.hud.ArrayListHudModule;
import me.alpha432.oyvey.features.modules.hud.AutoRegearHudModule;
import me.alpha432.oyvey.features.modules.hud.BindListModule;
import me.alpha432.oyvey.features.modules.hud.CoordinatesHudModule;
import me.alpha432.oyvey.features.modules.hud.FpsHudModule;
import me.alpha432.oyvey.features.modules.hud.InventoryHudModule;
import me.alpha432.oyvey.features.modules.hud.MusicHudModule;
import me.alpha432.oyvey.features.modules.hud.PingHudModule;
import me.alpha432.oyvey.features.modules.hud.PvpInfoHudModule;
import me.alpha432.oyvey.features.modules.hud.SpeedHudModule;
import me.alpha432.oyvey.features.modules.hud.TextRadarHudModule;
import me.alpha432.oyvey.features.modules.hud.TotemHudModule;
import me.alpha432.oyvey.features.modules.hud.TpsHudModule;
import me.alpha432.oyvey.features.modules.hud.WatermarkHudModule;
import me.alpha432.oyvey.features.modules.misc.AntiAimModule;
import me.alpha432.oyvey.features.modules.misc.AntiHungerModule;
import me.alpha432.oyvey.features.modules.misc.AutoAnswerModule;
import me.alpha432.oyvey.features.modules.misc.AutoEZModule;
import me.alpha432.oyvey.features.modules.misc.AutoWitherModule;
import me.alpha432.oyvey.features.modules.misc.BowKillerModule;
import me.alpha432.oyvey.features.modules.misc.ChatModule;
import me.alpha432.oyvey.features.modules.misc.DebugModule;
import me.alpha432.oyvey.features.modules.misc.FakePlayerModule;
import me.alpha432.oyvey.features.modules.misc.FollowerModule;
import me.alpha432.oyvey.features.modules.misc.FriendModule;
import me.alpha432.oyvey.features.modules.misc.GodModeModule;
import me.alpha432.oyvey.features.modules.misc.KeyPearlModule;
import me.alpha432.oyvey.features.modules.misc.NoPacketModule;
import me.alpha432.oyvey.features.modules.misc.NoSoundModule;
import me.alpha432.oyvey.features.modules.misc.PunctuationModule;
import me.alpha432.oyvey.features.modules.misc.RespawnSpoofModule;
import me.alpha432.oyvey.features.modules.misc.TipsModule;
import me.alpha432.oyvey.features.modules.misc.TooltipsModule;
import me.alpha432.oyvey.features.modules.movement.AccelerationModule;
import me.alpha432.oyvey.features.modules.movement.BurrowMoveModule;
import me.alpha432.oyvey.features.modules.movement.ElytraFlyModule;
import me.alpha432.oyvey.features.modules.movement.ElytraFlyPlusModule;
import me.alpha432.oyvey.features.modules.movement.FlightModule;
import me.alpha432.oyvey.features.modules.movement.HighJumpModule;
import me.alpha432.oyvey.features.modules.movement.HoleSnapModule;
import me.alpha432.oyvey.features.modules.movement.InvMoveModule;
import me.alpha432.oyvey.features.modules.movement.NoJumpDelayModule;
import me.alpha432.oyvey.features.modules.movement.NoPushModule;
import me.alpha432.oyvey.features.modules.movement.NoSlowModule;
import me.alpha432.oyvey.features.modules.movement.NoWebModule;
import me.alpha432.oyvey.features.modules.movement.PearlClipModule;
import me.alpha432.oyvey.features.modules.movement.ScaffoldModule;
import me.alpha432.oyvey.features.modules.movement.SprintModule;
import me.alpha432.oyvey.features.modules.movement.StepModule;
import me.alpha432.oyvey.features.modules.movement.TeleportModule;
import me.alpha432.oyvey.features.modules.movement.VClipModule;
import me.alpha432.oyvey.features.modules.movement.VelocityModule;
import me.alpha432.oyvey.features.modules.player.AntiPush;
import me.alpha432.oyvey.features.modules.player.AutoArmorModule;
import me.alpha432.oyvey.features.modules.player.AutoPotModule;
import me.alpha432.oyvey.features.modules.player.AutoRespawnModule;
import me.alpha432.oyvey.features.modules.player.BlinkModule;
import me.alpha432.oyvey.features.modules.player.CriticalsModule;
import me.alpha432.oyvey.features.modules.player.FastPlaceModule;
import me.alpha432.oyvey.features.modules.player.GhostHandModule;
import me.alpha432.oyvey.features.modules.player.MineTweakModule;
import me.alpha432.oyvey.features.modules.player.MultiTaskModule;
import me.alpha432.oyvey.features.modules.player.NoEffectModule;
import me.alpha432.oyvey.features.modules.player.NoFallModule;
import me.alpha432.oyvey.features.modules.player.PacketEatModule;
import me.alpha432.oyvey.features.modules.player.ReachModule;
import me.alpha432.oyvey.features.modules.player.ReplenishModule;
import me.alpha432.oyvey.features.modules.player.SpeedMineModule;
import me.alpha432.oyvey.features.modules.player.SwitchEatModule;
import me.alpha432.oyvey.features.modules.player.TimerModule;
import me.alpha432.oyvey.features.modules.player.XCarryModule;
import me.alpha432.oyvey.features.modules.render.AmbienceModule;
import me.alpha432.oyvey.features.modules.render.BlockHighlightModule;
import me.alpha432.oyvey.features.modules.render.BreakESPModule;
import me.alpha432.oyvey.features.modules.render.CameraModule;
import me.alpha432.oyvey.features.modules.render.ChamsModule;
import me.alpha432.oyvey.features.modules.render.CrystalChamsModule;
import me.alpha432.oyvey.features.modules.render.DeadESPModule;
import me.alpha432.oyvey.features.modules.render.ESP2DModule;
import me.alpha432.oyvey.features.modules.render.FullbrightModule;
import me.alpha432.oyvey.features.modules.render.HaloModule;
import me.alpha432.oyvey.features.modules.render.HoleESPModule;
import me.alpha432.oyvey.features.modules.render.LogESPModule;
import me.alpha432.oyvey.features.modules.render.NametagsModule;
import me.alpha432.oyvey.features.modules.render.NoRenderModule;
import me.alpha432.oyvey.features.modules.render.PlaceRenderModule;
import me.alpha432.oyvey.features.modules.render.PopChamsModule;
import me.alpha432.oyvey.features.modules.render.PredictionsModule;
import me.alpha432.oyvey.features.modules.render.RectBoxModule;
import me.alpha432.oyvey.features.modules.render.ShaderModule;
import me.alpha432.oyvey.features.modules.render.TracersModule;
import me.alpha432.oyvey.features.modules.render.ViewModelModule;
import me.alpha432.oyvey.features.modules.render.WeatherModule;
import me.alpha432.oyvey.util.traits.Jsonable;
import me.alpha432.oyvey.util.traits.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.Oa7hTeam.obfuscate.vm.Virtualize;

public class ModuleManager
implements Jsonable,
Util {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"ModuleManager");
    private final Map<Class<? extends Module>, Module> fastRegistry = new HashMap<Class<? extends Module>, Module>();
    private final List<Module> modules = new ArrayList<Module>();

    @Virtualize
    public void init() {
        this.register(new AutoSpearPlusModule());
        this.register(new WatermarkHudModule());
        this.register(new CoordinatesHudModule());
        this.register(new AutoRegearHudModule());
        this.register(new ArrayListHudModule());
        this.register(new ArmorHudModule());
        this.register(new InventoryHudModule());
        this.register(new FpsHudModule());
        this.register(new TpsHudModule());
        this.register(new PingHudModule());
        this.register(new SpeedHudModule());
        this.register(new MaceGodModule());
        this.register(new NoSoundModule());
        this.register(new AntiAimModule());
        this.register(new PingReporterModule());
        this.register(new GodModeModule());
        this.register(new BowKillerModule());
        this.register(new TextRadarHudModule());
        this.register(new TotemHudModule());
        this.register(new AutoCevModule());
        this.register(new MusicHudModule());
        this.register(new HudEditorModule());
        this.register(new AntiCheatModule());
        this.register(new ClientSetting());
        this.register(new AntiCrashModule());
        this.register(new SilentDisconnectModule());
        this.register(new AntiPush());
        this.register(new MusicPlayerModule());
        this.register(new FontModule());
        this.register(new ClickGuiModule());
        this.register(new XCarryModule());
        this.register(new DescModule());
        this.register(new AutoCrystalBaseModule());
        this.register(new NotificationsModule());
        this.register(new SkinModule());
        this.register(new CriticalsModule());
        this.register(new AutoRegearModule());
        this.register(new AutoXPModule());
        this.register(new PvpInfoHudModule());
        this.register(new BindListModule());
        this.register(new AntiRegearModule());
        this.register(new OffhandModule());
        this.register(new CrystalChamsModule());
        this.register(new DeadESPModule());
        this.register(new FriendModule());
        this.register(new FakePlayerModule());
        this.register(new ChatModule());
        this.register(new HoleKickModule());
        this.register(new PunctuationModule());
        this.register(new AutoEZModule());
        this.register(new TooltipsModule());
        this.register(new TipsModule());
        this.register(new NoPacketModule());
        this.register(new ESP2DModule());
        this.register(new RectBoxModule());
        this.register(new AntiHungerModule());
        this.register(new RespawnSpoofModule());
        this.register(new AutoAnswerModule());
        this.register(new StepModule());
        this.register(new HighJumpModule());
        this.register(new TeleportModule());
        this.register(new TimerModule());
        this.register(new ReplenishModule());
        this.register(new AccelerationModule());
        this.register(new NoWebModule());
        this.register(new SelfTrapModule());
        this.register(new BlinkModule());
        this.register(new BurrowMoveModule());
        this.register(new ScaffoldModule());
        this.register(new SprintModule());
        this.register(new NoSlowModule());
        this.register(new NoPushModule());
        this.register(new NoJumpDelayModule());
        this.register(new InvMoveModule());
        this.register(new DebugModule());
        this.register(new HoleSnapModule());
        this.register(new ElytraFlyModule());
        this.register(new ElytraFlyPlusModule());
        this.register(new PearlClipModule());
        this.register(new VClipModule());
        this.register(new FlightModule());
        this.register(new FastPlaceModule());
        this.register(new VelocityModule());
        this.register(new BlockHighlightModule());
        this.register(new TracersModule());
        this.register(new AutoSpearModule());
        this.register(new CameraModule());
        this.register(new NoRenderModule());
        this.register(new ShaderModule());
        this.register(new ViewModelModule());
        this.register(new LogESPModule());
        this.register(new PopChamsModule());
        this.register(new HoleESPModule());
        this.register(new WeatherModule());
        this.register(new AmbienceModule());
        this.register(new HaloModule());
        this.register(new BreakESPModule());
        this.register(new FullbrightModule());
        this.register(new ChamsModule());
        this.register(new FollowerModule());
        this.register(new NametagsModule());
        this.register(new PlaceRenderModule());
        this.register(new MapDrawerModule());
        this.register(new PredictionsModule());
        this.register(new NoFallModule());
        this.register(new NoEffectModule());
        this.register(new GhostHandModule());
        this.register(new CrystalAuraModule());
        this.register(new AutoPotModule());
        this.register(new SwitchEatModule());
        this.register(new PacketEatModule());
        this.register(new AutoRespawnModule());
        this.register(new MineTweakModule());
        this.register(new MultiTaskModule());
        this.register(new PistonCrystalModule());
        this.register(new ReachModule());
        this.register(new AutoArmorModule());
        this.register(new AutoAnchorModule());
        this.register(new SpeedMineModule());
        this.register(new AutoWitherModule());
        this.register(new AutoMineModule());
        this.register(new KeyPearlModule());
        this.register(new KillAuraModule());
        this.register(new SurroundModule());
        this.register(new AutoTrapModule());
        this.register(new AutoWebModule());
        this.register(new BlockLagModule());
        LOGGER.info("Registered {} modules", (Object)this.modules.size());
        for (Module module : this.modules) {
            if (module instanceof FakePlayerModule) continue;
            OyVey.commandManager.register(new ModuleCommand(module));
        }
        OyVey.configManager.addConfig(this);
    }

    public void register(Module module) {
        this.getModules().add(module);
        this.fastRegistry.put(module.getClass(), module);
    }

    public List<Module> getModules() {
        return this.modules;
    }

    public Stream<Module> stream() {
        return this.getModules().stream();
    }

    public <T extends Module> T getModuleByClass(Class<T> clazz) {
        return (T)this.fastRegistry.get(clazz);
    }

    public Module getModuleByName(String name) {
        for (Module module : this.getModules()) {
            if (!module.getName().equalsIgnoreCase(name)) continue;
            return module;
        }
        return null;
    }

    public Module getModuleByDisplayName(String display) {
        for (Module module : this.getModules()) {
            if (!module.getDisplayName().equalsIgnoreCase(display)) continue;
            return module;
        }
        return null;
    }

    public List<Module> getModulesByCategory(Module.Category category) {
        ArrayList<Module> result = new ArrayList<Module>();
        for (Module module : this.getModules()) {
            if (module.getCategory() != category) continue;
            result.add(module);
        }
        return result;
    }

    public List<Module.Category> getCategories() {
        return Arrays.asList(Module.Category.values());
    }

    public void onLoad() {
        for (Module module : this.getModules()) {
            module.onLoad();
        }
    }

    public void onTick() {
        this.updateHoldBindings();
        for (Module module : this.getModules()) {
            if (!module.isEnabled()) continue;
            module.onTick();
        }
    }

    private void updateHoldBindings() {
        if (ModuleManager.mc.field_1755 != null) {
            return;
        }
        for (Module module : this.getModules()) {
            if (module.getBindMode() != Module.BindMode.HOLD || module.getBind().isEmpty()) continue;
            boolean down = module.getBind().isDown();
            if (down && !module.isEnabled()) {
                module.enable();
                continue;
            }
            if (down || !module.isEnabled()) continue;
            module.disable();
        }
    }

    public void onRender2D(Render2DEvent event) {
        for (Module module : this.getModules()) {
            if (!module.isEnabled()) continue;
            module.onRender2D(event);
        }
    }

    public void onRender3D(Render3DEvent event) {
        for (Module module : this.getModules()) {
            if (!module.isEnabled()) continue;
            module.onRender3D(event);
        }
    }

    public void onUnload() {
        for (Module module : this.getModules()) {
            EVENT_BUS.unregister(module);
        }
        for (Module module : this.getModules()) {
            module.onUnload();
        }
    }

    public void onKeyPressed(int key) {
        if (key <= 0 || ModuleManager.mc.field_1755 != null) {
            return;
        }
        for (Module module : this.getModules()) {
            if (module.getBind().getKey() != key || module.getBindMode() != Module.BindMode.TOGGLE) continue;
            module.toggle();
        }
    }

    public void onKeyInput(int key, int action) {
        if (key <= 0 || ModuleManager.mc.field_1755 != null) {
            return;
        }
        for (Module module : this.getModules()) {
            if (module.getBind().getKey() != key || module.getBindMode() != Module.BindMode.HOLD) continue;
            if (action == 1) {
                module.enable();
                continue;
            }
            if (action != 0) continue;
            module.disable();
        }
        if (action == 1) {
            this.onKeyPressed(key);
        }
    }

    public void onMouseClicked(int button) {
        this.onMouseInput(button, 1);
    }

    public void onMouseInput(int button, int action) {
        if (ModuleManager.mc.field_1755 != null) {
            return;
        }
        int key = -button - 2;
        for (Module module : this.getModules()) {
            if (module.getBind().getKey() != key) continue;
            if (module.getBindMode() == Module.BindMode.HOLD) {
                if (action == 1) {
                    module.enable();
                    continue;
                }
                if (action != 0) continue;
                module.disable();
                continue;
            }
            if (action != 1) continue;
            module.toggle();
        }
    }

    @Override
    public JsonElement toJson() {
        JsonObject object = new JsonObject();
        for (Module module : this.getModules()) {
            object.add(module.getName(), module.toJson());
        }
        return object;
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        ModuleManager.migrateLegacyDescaption(element.getAsJsonObject());
        ModuleManager.migrateLegacyHudNames(element.getAsJsonObject());
        ModuleManager.migrateClientInteractionSettings(element.getAsJsonObject());
        ModuleManager.migrateAutoCrystalSettings(element.getAsJsonObject());
        for (Module module : this.getModules()) {
            module.fromJson(element.getAsJsonObject().get(module.getName()));
        }
    }

    private static void migrateLegacyDescaption(JsonObject modules) {
        if (!modules.has("Desc") && modules.has("Descaption")) {
            modules.add("Desc", modules.get("Descaption").deepCopy());
        }
    }

    private static void migrateLegacyHudNames(JsonObject modules) {
        if (!modules.has("Regear") && modules.has("AutoRegearHud")) {
            modules.add("Regear", modules.get("AutoRegearHud").deepCopy());
        }
    }

    private static void migrateClientInteractionSettings(JsonObject modules) {
        JsonElement oldElement = modules.get("ClientSetting");
        if (oldElement == null || !oldElement.isJsonObject()) {
            return;
        }
        JsonObject antiCheat = modules.has("AntiCheat") && modules.get("AntiCheat").isJsonObject() ? modules.getAsJsonObject("AntiCheat") : new JsonObject();
        String[] names = new String[]{"RotateMode", "RotateSpeed", "MoveFix", "SwitchMode", "PlaceRange"};
        JsonObject old = oldElement.getAsJsonObject();
        for (String name : names) {
            if (!old.has(name) || antiCheat.has(name)) continue;
            antiCheat.add(name, old.get(name).deepCopy());
        }
        modules.add("AntiCheat", (JsonElement)antiCheat);
    }

    private static void migrateAutoCrystalSettings(JsonObject modules) {
        JsonElement element;
        JsonElement legacyElement = modules.get("CrystalBot");
        if (legacyElement != null && legacyElement.isJsonObject()) {
            JsonElement displayName;
            JsonObject migrated;
            JsonObject legacy = legacyElement.getAsJsonObject();
            JsonObject jsonObject = migrated = modules.has("AutoCrystal") && modules.get("AutoCrystal").isJsonObject() ? modules.getAsJsonObject("AutoCrystal") : legacy.deepCopy();
            if (!migrated.has("SetDead") && legacy.has("Remove")) {
                migrated.add("SetDead", legacy.get("Remove").deepCopy());
            }
            if ((displayName = migrated.get("DisplayName")) != null && displayName.isJsonPrimitive() && "CrystalBot".equalsIgnoreCase(displayName.getAsString())) {
                migrated.addProperty("DisplayName", "AutoCrystal");
            }
            modules.add("AutoCrystal", (JsonElement)migrated);
        }
        if ((element = modules.get("AutoCrystal")) == null || !element.isJsonObject()) {
            return;
        }
        JsonObject autoCrystal = element.getAsJsonObject();
        if (autoCrystal.has("SetDead") && !autoCrystal.has("SetDeadMode")) {
            autoCrystal.addProperty("SetDeadMode", "KILL");
        }
    }

    @Override
    public String getFileName() {
        return "modules.json";
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package me.alpha432.oyvey;

import me.alpha432.oyvey.features.commands.impl.HoprcCommand;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.manager.ColorManager;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.manager.ConfigManager;
import me.alpha432.oyvey.manager.EventManager;
import me.alpha432.oyvey.manager.FontManager;
import me.alpha432.oyvey.manager.FontRenderManager;
import me.alpha432.oyvey.manager.FriendManager;
import me.alpha432.oyvey.manager.HoleManager;
import me.alpha432.oyvey.manager.ModuleManager;
import me.alpha432.oyvey.manager.PopManager;
import me.alpha432.oyvey.manager.PositionManager;
import me.alpha432.oyvey.manager.RotationManager;
import me.alpha432.oyvey.manager.ServerManager;
import me.alpha432.oyvey.manager.ShaderManager;
import me.alpha432.oyvey.manager.SpeedManager;
import me.alpha432.oyvey.manager.SwitchManager;
import me.alpha432.oyvey.manager.TimerManager;
import me.alpha432.oyvey.util.TextUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tech.Oa7hTeam.obfuscate.vm.Virtualize;

public class OyVey
implements ModInitializer,
ClientModInitializer {
    public static float TIMER = 1.0f;
    public static final Logger LOGGER = LogManager.getLogger((String)"OyVey");
    public static ServerManager serverManager;
    public static ColorManager colorManager;
    public static RotationManager rotationManager;
    public static TimerManager timerManager;
    public static SwitchManager switchManager;
    public static PositionManager positionManager;
    public static HoleManager holeManager;
    public static EventManager eventManager;
    public static PopManager popManager;
    public static SpeedManager speedManager;
    public static CommandManager commandManager;
    public static FriendManager friendManager;
    public static ModuleManager moduleManager;
    public static ConfigManager configManager;
    public static FontManager fontManager;
    public static FontRenderManager fontRenderManager;
    public static ShaderManager shaderManager;

    @Virtualize
    public void onInitialize() {
        LOGGER.info("Pre-initializing {} v{}", (Object)"JiJihack", (Object)"1.0.4");
        configManager = new ConfigManager();
        fontManager = new FontManager();
        fontRenderManager = new FontRenderManager();
        shaderManager = new ShaderManager();
        eventManager = new EventManager();
        popManager = new PopManager();
        serverManager = new ServerManager();
        rotationManager = new RotationManager();
        timerManager = new TimerManager();
        switchManager = new SwitchManager();
        positionManager = new PositionManager();
        friendManager = new FriendManager();
        colorManager = new ColorManager();
        commandManager = new CommandManager();
        moduleManager = new ModuleManager();
        speedManager = new SpeedManager();
        holeManager = new HoleManager();
        HoprcCommand.registerEffect();
        TextUtil.init();
    }

    public void onInitializeClient() {
        LOGGER.info("Initializing {}", (Object)"JiJihack");
        long startTime = System.nanoTime();
        eventManager.init();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> timerManager.reset());
        popManager.init();
        commandManager.init();
        moduleManager.init();
        configManager.addConfig(OyVeyGui.getClickGui());
        fontManager.init();
        friendManager.init();
        configManager.load();
        colorManager.init();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> configManager.save()));
        long endTime = System.nanoTime();
        LOGGER.info("Initialized {} in {}ms", (Object)"JiJihack", (Object)((double)(endTime - startTime) / 1000000.0));
    }
}


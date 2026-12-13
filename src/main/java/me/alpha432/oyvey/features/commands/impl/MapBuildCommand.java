/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.modules.client.MapDrawerModule;
import me.alpha432.oyvey.manager.CommandManager;

public final class MapBuildCommand
extends Command {
    public MapBuildCommand() {
        super(new String[]{"mapbuild"});
        this.setDescription("Lock, unlock, start, or stop MapDrawer");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(MapBuildCommand.literal("lock").executes(ctx -> this.action("lock")))).then(MapBuildCommand.literal("unlock").executes(ctx -> this.action("unlock")))).then(MapBuildCommand.literal("start").executes(ctx -> this.action("start")))).then(MapBuildCommand.literal("stop").executes(ctx -> this.action("stop")))).executes(ctx -> this.success("Usage: .mapbuild <lock|unlock|start|stop>", new Object[0]));
    }

    private int action(String name) {
        MapDrawerModule module = MapDrawerModule.INSTANCE;
        if (module == null) {
            return this.fail("MapDrawer is not initialized", new Object[0]);
        }
        return switch (name) {
            case "lock" -> {
                if (module.lockPosition()) {
                    yield this.success("MapDrawer preview locked", new Object[0]);
                }
                yield this.fail("MapDrawer has no loaded map", new Object[0]);
            }
            case "unlock" -> {
                module.unlockPosition();
                yield this.success("MapDrawer preview unlocked", new Object[0]);
            }
            case "start" -> {
                if (module.startBuilding()) {
                    yield this.success("MapDrawer building started", new Object[0]);
                }
                yield this.fail("MapDrawer has no loaded map", new Object[0]);
            }
            case "stop" -> {
                module.stopBuilding();
                yield this.success("MapDrawer building stopped", new Object[0]);
            }
            default -> this.fail("Unknown mapbuild action", new Object[0]);
        };
    }
}


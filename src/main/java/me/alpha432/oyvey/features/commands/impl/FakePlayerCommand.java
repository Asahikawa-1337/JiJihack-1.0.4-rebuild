/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.modules.misc.FakePlayerModule;
import me.alpha432.oyvey.manager.CommandManager;

public final class FakePlayerCommand
extends Command {
    public FakePlayerCommand() {
        super(new String[]{"fakeplayer"});
        this.setDescription("Toggles FakePlayer or its movement recording and playback");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.executes(context -> this.toggleModule());
        builder.then(FakePlayerCommand.literal("record").executes(context -> this.toggleRecord()));
        builder.then(FakePlayerCommand.literal("play").executes(context -> this.togglePlay()));
    }

    private int toggleModule() {
        FakePlayerModule module = FakePlayerCommand.module();
        if (module == null) {
            return this.fail("FakePlayer is not initialized", new Object[0]);
        }
        module.toggle();
        return this.success("FakePlayer is now %s", module.isEnabled() ? "{green}enabled" : "{red}disabled");
    }

    private int toggleRecord() {
        FakePlayerModule module = FakePlayerCommand.module();
        if (module == null) {
            return this.fail("FakePlayer is not initialized", new Object[0]);
        }
        boolean enabled = module.record.getValue() == false;
        module.record.setValue(enabled);
        return this.success("FakePlayer recording is now %s", enabled ? "{green}enabled" : "{red}disabled");
    }

    private int togglePlay() {
        FakePlayerModule module = FakePlayerCommand.module();
        if (module == null) {
            return this.fail("FakePlayer is not initialized", new Object[0]);
        }
        boolean enabled = module.play.getValue() == false;
        module.play.setValue(enabled);
        return this.success("FakePlayer playback is now %s", enabled ? "{green}enabled" : "{red}disabled");
    }

    private static FakePlayerModule module() {
        return OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(FakePlayerModule.class);
    }
}


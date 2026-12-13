/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 */
package me.alpha432.oyvey.features.commands.impl;

import bichi.event.system.Subscribe;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import me.alpha432.oyvey.event.impl.input.KeyInputEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.argument.KeybindArgumentType;
import me.alpha432.oyvey.features.commands.argument.ModuleArgumentType;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.util.KeyboardUtil;

public class BindCommand
extends Command {
    private Module module;

    public BindCommand() {
        super("bind", "setbind");
        this.setDescription("Sets a key bind for a module");
        EVENT_BUS.register(this);
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(((RequiredArgumentBuilder)BindCommand.argument("module", ModuleArgumentType.module(true)).then(BindCommand.argument("keybind", KeybindArgumentType.keybind()).executes(ctx -> {
            Module module = (Module)ctx.getArgument("module", Module.class);
            Bind bind = (Bind)ctx.getArgument("keybind", Bind.class);
            module.bind.setValue(bind);
            return this.success("Bind for {green} %s {} set to {green} %s", module.getName(), KeyboardUtil.getKeyName(bind));
        }))).executes(ctx -> {
            this.module = (Module)ctx.getArgument("module", Module.class);
            return this.success("Press any key...", new Object[0]);
        }));
    }

    @Subscribe
    public void onKey(KeyInputEvent event) {
        if (BindCommand.nullCheck() || this.module == null || event.getKey() == -1) {
            return;
        }
        if (event.getKey() == 256) {
            this.module = null;
            this.fail("Operation canceled.", new Object[0]);
            return;
        }
        this.module.bind.setValue(Bind.keyboard(event.getKey()));
        this.success("Bind for {green} %s {} set to {green} %s", this.module.getName(), KeyboardUtil.getKeyName(this.module.getBind()));
        this.module = null;
    }
}


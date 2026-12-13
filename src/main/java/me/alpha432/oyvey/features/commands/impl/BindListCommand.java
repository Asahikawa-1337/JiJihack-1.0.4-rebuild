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
import me.alpha432.oyvey.features.commands.argument.ModuleArgumentType;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.hud.BindListModule;
import me.alpha432.oyvey.manager.CommandManager;

public class BindListCommand
extends Command {
    public BindListCommand() {
        super("bindlist", "bl");
        this.setDescription("Toggles whether a module is hidden from the BindList HUD");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(BindListCommand.literal("hide").then(BindListCommand.argument("module", ModuleArgumentType.module(true)).executes(ctx -> {
            Module targetMod = (Module)ctx.getArgument("module", Module.class);
            if (targetMod == null) {
                return this.fail("Module not found.", new Object[0]);
            }
            BindListModule bindList = BindListModule.INSTANCE;
            if (bindList == null) {
                return this.fail("BindList module is not loaded.", new Object[0]);
            }
            boolean nowHidden = bindList.toggleHide(targetMod.getName());
            if (OyVey.configManager != null) {
                OyVey.configManager.saveModules();
            }
            if (nowHidden) {
                return this.success("Module {green}%s{} is now {red}hidden{} from BindList.", targetMod.getName());
            }
            return this.success("Module {green}%s{} is now {green}shown{} in BindList.", targetMod.getName());
        })));
    }
}


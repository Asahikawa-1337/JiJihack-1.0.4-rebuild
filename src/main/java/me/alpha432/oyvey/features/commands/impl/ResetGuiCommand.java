/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.manager.CommandManager;

public class ResetGuiCommand
extends Command {
    public ResetGuiCommand() {
        super(new String[]{"resetgui"});
        this.setDescription("Resets the ClickGUI panel layout to the default positions");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.executes(ctx -> {
            OyVeyGui.getClickGui().resetToDefaults();
            return this.success("ClickGUI layout reset to defaults", new Object[0]);
        });
    }
}


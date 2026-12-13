/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 */
package me.alpha432.oyvey.features.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.manager.CommandManager;

public class PrefixCommand
extends Command {
    public PrefixCommand() {
        super("prefix", "setprefix");
        this.setDescription("Sets the command prefix");
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        builder.then(PrefixCommand.argument("prefix", StringArgumentType.word()).executes(ctx -> {
            String prefix = StringArgumentType.getString((CommandContext)ctx, (String)"prefix");
            if (prefix == null || prefix.isEmpty()) {
                return this.fail("Prefix must contain more than one character", new Object[0]);
            }
            ((CommandManager)ctx.getSource()).setCommandPrefix(prefix);
            return this.success("Prefix changed to {green} %s", prefix);
        }));
    }
}


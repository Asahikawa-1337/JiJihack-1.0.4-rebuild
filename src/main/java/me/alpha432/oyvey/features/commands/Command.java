/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 *  net.minecraft.class_2561
 */
package me.alpha432.oyvey.features.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.util.TextUtil;
import me.alpha432.oyvey.util.chat.ChatUtil;
import me.alpha432.oyvey.util.chat.Signature;
import net.minecraft.class_2561;

public abstract class Command
extends Feature {
    public static final int NO_OP = -1;
    public static final int SINGLE_FAILURE = 0;
    private final String[] aliases;
    private String description = "No description was provided for this command.";

    public Command(String ... aliases) {
        super(aliases[0]);
        this.aliases = aliases;
    }

    public abstract void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> var1);

    protected int success(String message, Object ... format) {
        Command.sendMessage(message, MessageSignatures.SUCCESS, format);
        return -1;
    }

    protected int success() {
        return 1;
    }

    protected int fail(String message, Object ... format) {
        Command.sendMessage("{red} " + message, MessageSignatures.FAIL, format);
        return -1;
    }

    protected int fail() {
        return 0;
    }

    public String[] getAliases() {
        return this.aliases;
    }

    protected void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean isShown() {
        return true;
    }

    public static void sendMessage(String message, Signature identifier) {
        if (message == null) {
            return;
        }
        ChatUtil.sendMessage((class_2561)TextUtil.text(message, new Object[0]), identifier);
    }

    public static void sendMessage(String message, Signature identifier, Object ... format) {
        if (message == null) {
            return;
        }
        ChatUtil.sendMessage((class_2561)TextUtil.text(message, format), identifier);
    }

    public static LiteralArgumentBuilder<CommandManager> literal(String literal) {
        return LiteralArgumentBuilder.literal((String)literal);
    }

    public static <T> RequiredArgumentBuilder<CommandManager, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument((String)name, type);
    }
}


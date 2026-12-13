/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.LiteralMessage
 *  com.mojang.brigadier.Message
 *  com.mojang.brigadier.exceptions.SimpleCommandExceptionType
 */
package me.alpha432.oyvey.features.commands;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class CommandExceptions {
    public static SimpleCommandExceptionType invalidArgument(String message, Object ... format) {
        return new SimpleCommandExceptionType((Message)new LiteralMessage(String.format(message, format)));
    }
}


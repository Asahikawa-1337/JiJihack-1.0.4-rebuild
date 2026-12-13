/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.ImmutableStringReader
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  com.mojang.brigadier.suggestion.Suggestions
 *  com.mojang.brigadier.suggestion.SuggestionsBuilder
 */
package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.CommandExceptions;

public final class EnumArgumentType<T extends Enum<?>>
implements ArgumentType<T> {
    private final Map<String, T> enumNameMap = new HashMap<String, T>();
    private final T defaultValue;

    public EnumArgumentType(Class<T> clazz, T defaultValue) {
        this.defaultValue = defaultValue;
        Class<?> enumClass = clazz;
        while (!enumClass.isEnum() && enumClass.getSuperclass() != null) {
            enumClass = enumClass.getSuperclass();
        }
        Enum[] constants = (Enum[])enumClass.getEnumConstants();
        if (constants == null) {
            return;
        }
        for (Enum constant : constants) {
            this.enumNameMap.put(constant.toString(), (T)constant);
        }
    }

    public T parse(StringReader reader) throws CommandSyntaxException {
        String value = reader.readString();
        for (String name : this.enumNameMap.keySet()) {
            if (!value.equalsIgnoreCase(name)) continue;
            return (T)((Enum)this.enumNameMap.get(name));
        }
        if (this.defaultValue != null) {
            return this.defaultValue;
        }
        throw CommandExceptions.invalidArgument("Invalid enum type", new Object[0]).createWithContext((ImmutableStringReader)reader);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ArgumentSuggestions.suggest(this.enumNameMap.keySet(), builder);
    }

    public static <T extends Enum<?>> T getEnum(CommandContext<?> ctx, String name) {
        return (T)((Enum)ctx.getArgument(name, Object.class));
    }

    public static <T extends Enum<?>> EnumArgumentType<T> _enum(Class<T> clazz) {
        return EnumArgumentType._enum(clazz, null);
    }

    public static <T extends Enum<?>> EnumArgumentType<T> _enum(Class<T> clazz, T defaultValue) {
        return new EnumArgumentType<T>(clazz, defaultValue);
    }
}


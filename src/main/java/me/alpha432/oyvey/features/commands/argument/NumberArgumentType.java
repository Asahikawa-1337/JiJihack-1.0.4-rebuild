/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.ImmutableStringReader
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.context.CommandContext
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 */
package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.alpha432.oyvey.features.commands.CommandExceptions;

public record NumberArgumentType<T extends Number>(Class<T> type, Constraint<T> constraint) implements ArgumentType<T>
{
    public T parse(StringReader reader) throws CommandSyntaxException {
        String input = reader.readString();
        Number value = null;
        if (this.type.isAssignableFrom(Integer.class)) {
            value = Integer.valueOf(input);
        } else if (this.type.isAssignableFrom(Double.class)) {
            value = Double.valueOf(input);
        } else if (this.type.isAssignableFrom(Float.class)) {
            value = Float.valueOf(input);
        } else if (this.type.isAssignableFrom(Long.class)) {
            value = Long.valueOf(input);
        }
        if (this.constraint != null) {
            this.constraint.validate(reader, (T)value);
        }
        if (value == null) {
            throw CommandExceptions.invalidArgument("Could not parse \"%s\"", input).createWithContext((ImmutableStringReader)reader);
        }
        return (T)value;
    }

    public static <T extends Number> Constraint<T> minMax(T min, T max) {
        return (reader, input) -> {
            double value = input.doubleValue();
            if (min.doubleValue() > value) {
                throw CommandExceptions.invalidArgument("Value is less than minimum(%s)", min.toString()).createWithContext((ImmutableStringReader)reader);
            }
            if (max.doubleValue() < value) {
                throw CommandExceptions.invalidArgument("Value is more than maximum(%s)", max.toString()).createWithContext((ImmutableStringReader)reader);
            }
        };
    }

    public static <T extends Number> T get(Class<T> type, CommandContext<?> ctx, String name) {
        return (T)((Number)ctx.getArgument(name, type));
    }

    public static <T extends Number> NumberArgumentType<T> number(Class<T> type) {
        return NumberArgumentType.number(type, null);
    }

    public static <T extends Number> NumberArgumentType<T> number(Class<T> type, Constraint<T> constraint) {
        return new NumberArgumentType<T>(type, constraint);
    }

    public static interface Constraint<T extends Number> {
        public void validate(StringReader var1, T var2) throws CommandSyntaxException;
    }
}


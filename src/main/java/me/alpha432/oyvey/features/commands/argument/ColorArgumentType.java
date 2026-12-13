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
 *  net.minecraft.class_124
 */
package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.awt.Color;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.features.commands.ArgumentSuggestions;
import me.alpha432.oyvey.features.commands.CommandExceptions;
import net.minecraft.class_124;

public final class ColorArgumentType
implements ArgumentType<Color> {
    private static final List<String> EXAMPLES = List.of("hsb:55,100,100", "255,0,255", "0,255,255,80");
    private static final String[] RGBA_VALUES = new String[]{"Red", "Green", "Blue", "Alpha"};

    public Color parse(StringReader reader) throws CommandSyntaxException {
        String value = reader.getRemaining();
        reader.setCursor(reader.getTotalLength());
        if (value.startsWith("#")) {
            int color;
            if (value.length() == 4) {
                char[] c = value.toCharArray();
                String hex = "" + c[1] + c[1] + c[2] + c[2] + c[3] + c[3];
                color = Integer.parseInt(hex, 16);
            } else {
                color = Integer.parseInt(value.substring(1), 16);
            }
            return new Color(color);
        }
        if (value.startsWith("hsb:")) {
            int[] elements = this.parseColorElements(reader, value.substring(4));
            int hue = elements[0];
            if (hue < 0 || hue > 360) {
                throw CommandExceptions.invalidArgument("Hue value must be between 0-360", new Object[0]).createWithContext((ImmutableStringReader)reader);
            }
            int saturation = elements[1];
            if (saturation < 0 || saturation > 100) {
                throw CommandExceptions.invalidArgument("Saturation value must be between 0-100", new Object[0]).createWithContext((ImmutableStringReader)reader);
            }
            int brightness = elements[2];
            if (brightness < 0 || brightness > 100) {
                throw CommandExceptions.invalidArgument("Brightness value must be between 0-100", new Object[0]).createWithContext((ImmutableStringReader)reader);
            }
            return Color.getHSBColor((float)hue / 360.0f, (float)saturation / 100.0f, (float)brightness / 100.0f);
        }
        class_124 format = this.parseFormatting(value);
        if (format != null) {
            return new Color(format.method_532(), false);
        }
        int[] elements = this.parseColorElements(reader, value);
        for (int i = 0; i < elements.length; ++i) {
            int element = elements[i];
            if (element >= 0 && element <= 255) continue;
            throw CommandExceptions.invalidArgument("%s value must be between 0-255", RGBA_VALUES[i]).createWithContext((ImmutableStringReader)reader);
        }
        return new Color(elements[0], elements[1], elements[2], elements.length == 4 ? elements[3] : 255);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String input = builder.getRemainingLowerCase();
        if (input.isEmpty()) {
            builder.suggest("#");
            builder.suggest("hsb:");
            return builder.buildFuture();
        }
        if (input.startsWith("#")) {
            builder.suggest(input);
        } else if (input.startsWith("h")) {
            if (input.startsWith("hsb:")) {
                builder.suggest(input);
            } else {
                builder.suggest("hsb:");
            }
        } else if (!Character.isDigit(input.charAt(0))) {
            return ArgumentSuggestions.suggest(Arrays.stream(class_124.values()).filter(class_124::method_543).map(class_124::method_537), builder);
        }
        return builder.buildFuture();
    }

    private int[] parseColorElements(StringReader reader, String value) throws CommandSyntaxException {
        String[] parts = value.split(",");
        if (parts.length < 3) {
            throw CommandExceptions.invalidArgument("Color element must have three values (with optional alpha value), either RGB(A) or hsb:HSB", new Object[0]).createWithContext((ImmutableStringReader)reader);
        }
        int[] elements = new int[parts.length];
        for (int i = 0; i < parts.length; ++i) {
            elements[i] = Integer.parseInt(parts[i]);
        }
        return elements;
    }

    private class_124 parseFormatting(String value) {
        for (class_124 format : class_124.values()) {
            if (!format.method_543() || !value.equalsIgnoreCase(format.method_537())) continue;
            return format;
        }
        return null;
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static Color getColor(CommandContext<?> ctx, String name) {
        return (Color)ctx.getArgument(name, Color.class);
    }

    public static ColorArgumentType color() {
        return new ColorArgumentType();
    }
}


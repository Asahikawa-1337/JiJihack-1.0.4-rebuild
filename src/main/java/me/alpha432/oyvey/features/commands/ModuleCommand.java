/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.BoolArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.class_124
 *  net.minecraft.class_2558
 *  net.minecraft.class_2558$class_10610
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_5250
 */
package me.alpha432.oyvey.features.commands;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.awt.Color;
import java.util.Objects;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.commands.argument.ColorArgumentType;
import me.alpha432.oyvey.features.commands.argument.EnumArgumentType;
import me.alpha432.oyvey.features.commands.argument.KeybindArgumentType;
import me.alpha432.oyvey.features.commands.argument.NumberArgumentType;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Bind;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.manager.CommandManager;
import me.alpha432.oyvey.util.chat.ChatUtil;
import net.minecraft.class_124;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;

public class ModuleCommand
extends Command {
    private final Module module;

    public ModuleCommand(Module module) {
        super(new String[]{module.getName().toLowerCase()});
        this.setDescription("Command line configuration implementation for \"" + module.getName() + "\"");
        this.module = module;
    }

    @Override
    public void createArgumentBuilder(LiteralArgumentBuilder<CommandManager> builder) {
        this.registerDefault(builder);
        for (Setting<?> setting : this.module.getSettings()) {
            Class<?> type = setting.getDefaultValue().getClass();
            if (Boolean.class.isAssignableFrom(type)) {
                this.registerBooleanArgument(builder, (Setting<Boolean>)(Setting<?>)setting);
                continue;
            }
            if (Bind.class.isAssignableFrom(type)) {
                this.registerBindArgument(builder, (Setting<Bind>)(Setting<?>)setting);
                continue;
            }
            if (Number.class.isAssignableFrom(type)) {
                this.registerNumberArgument(builder, (Setting<Number>)(Setting<?>)setting);
                continue;
            }
            if (Enum.class.isAssignableFrom(type)) {
                this.registerEnumArgument(builder, (Setting<Enum<?>>)(Setting<?>)setting);
                continue;
            }
            if (String.class.isAssignableFrom(type)) {
                this.registerStringArgument(builder, (Setting<String>)(Setting<?>)setting);
                continue;
            }
            if (!Color.class.isAssignableFrom(type)) continue;
            this.registerColorArgument(builder, (Setting<Color>)(Setting<?>)setting);
        }
    }

    private void registerDefault(LiteralArgumentBuilder<CommandManager> builder) {
        builder.executes(ctx -> {
            class_5250 message = class_2561.method_43473();
            message.method_27693("[ ");
            message.method_10852((class_2561)class_2561.method_43470((String)this.module.getName()).method_27694(s -> s.method_10977(this.module.isToggled() ? class_124.field_1060 : class_124.field_1061)).method_27694(s -> s.method_10958(ModuleCommand.suggestCommand("toggle " + this.module.getName()))));
            message.method_27693(" ]");
            for (Setting<?> setting : this.module.getSettings()) {
                message.method_27693("\n");
                message.method_10852((class_2561)class_2561.method_43470((String)(setting.getName() + ": ")).method_27692(class_124.field_1080));
                message.method_10852((class_2561)class_2561.method_43470((String)setting.getValueAsString()).method_27694(s -> ModuleCommand.styledValue(setting, s)));
            }
            ChatUtil.sendMessage((class_2561)message, MessageSignatures.SUCCESS);
            return this.success();
        });
    }

    private void registerColorArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<Color> setting) {
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", ColorArgumentType.color()).executes(ctx -> {
            setting.setValue(ColorArgumentType.getColor(ctx, "value"));
            Color value = (Color)setting.getValue();
            return this.success("Set %s.%s to RGB(%s, %s, %s)", this.module.getName(), setting.getName(), value.getRed(), value.getGreen(), value.getBlue());
        })));
    }

    private void registerStringArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<String> setting) {
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", StringArgumentType.greedyString()).executes(ctx -> {
            setting.setValue(StringArgumentType.getString((CommandContext)ctx, (String)"value"));
            return this.settingChangeReturn(setting);
        })));
    }

    private void registerEnumArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<Enum<?>> setting) {
        Class type = setting.getDefaultValue().getClass();
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", EnumArgumentType._enum(type)).executes(ctx -> {
            setting.setValue((Enum<?>)EnumArgumentType.getEnum(ctx, "value"));
            return this.settingChangeReturn(setting);
        })));
    }

    private <T extends Number> void registerNumberArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<T> setting) {
        Class<T> type = (Class<T>)setting.getDefaultValue().getClass();
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", NumberArgumentType.number(type, NumberArgumentType.minMax(setting.getMin(), setting.getMax()))).executes(ctx -> {
            setting.setValue(NumberArgumentType.get(type, ctx, "value"));
            return this.settingChangeReturn(setting);
        })));
    }

    private void registerBooleanArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<Boolean> setting) {
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", BoolArgumentType.bool()).executes(ctx -> {
            setting.setValue(BoolArgumentType.getBool((CommandContext)ctx, (String)"value"));
            return this.settingChangeReturn(setting);
        })));
    }

    private void registerBindArgument(LiteralArgumentBuilder<CommandManager> builder, Setting<Bind> setting) {
        builder.then(ModuleCommand.literal(setting.getName().toLowerCase()).then(ModuleCommand.argument("value", KeybindArgumentType.keybind()).executes(ctx -> {
            setting.setValue((Bind)ctx.getArgument("value", Bind.class));
            return this.settingChangeReturn(setting);
        })));
    }

    private int settingChangeReturn(Setting<?> setting) {
        return this.success("Set %s.%s to %s", this.module.getName(), setting.getName(), setting.getValue());
    }

    private static class_2558 suggestCommand(String command) {
        return new class_2558.class_10610(OyVey.commandManager.getCommandPrefix() + command);
    }

    private static class_2583 styledValue(Setting<?> setting, class_2583 style) {
        Object value = Objects.requireNonNull(setting.getValue());
        if (value instanceof Boolean b) return style.method_10977(b ? class_124.field_1060 : class_124.field_1061);
        if (value instanceof Color c) return style.method_36139(c.getRGB());
        if (value instanceof Enum<?>) return style.method_10977(class_124.field_1054);
        return style.method_10977(class_124.field_1068);
    }
    @Override
    public boolean isShown() {
        return false;
    }
}


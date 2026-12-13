/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.sugar.Local
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.ParseResults
 *  com.mojang.brigadier.StringReader
 *  com.mojang.brigadier.suggestion.Suggestions
 *  net.minecraft.class_342
 *  net.minecraft.class_4717
 *  net.minecraft.class_4717$class_464
 *  net.minecraft.class_637
 *  org.jspecify.annotations.Nullable
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render.gui;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.manager.CommandManager;
import net.minecraft.class_342;
import net.minecraft.class_4717;
import net.minecraft.class_637;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_4717.class})
public abstract class MixinCommandSuggestions {
    @Shadow
    private class_4717.class_464 field_21612;
    @Shadow
    private @Nullable CompletableFuture<Suggestions> field_21611;
    @Shadow
    private @Nullable ParseResults<class_637> field_21610;
    @Shadow
    boolean field_21614;
    @Shadow
    @Final
    class_342 field_21599;

    @Shadow
    protected abstract void method_23937();

    @Inject(method={"method_23934"}, at={@At(value="RETURN")})
    public void updateCommandInfo(CallbackInfo ci, @Local StringReader stringReader) {
        ParseResults parse;
        if (!stringReader.canRead() || !stringReader.getString().startsWith(OyVey.commandManager.getCommandPrefix())) {
            return;
        }
        stringReader.skip();
        CommandDispatcher<CommandManager> dispatcher = OyVey.commandManager.getDispatcher();
        this.field_21610 = parse = dispatcher.parse(stringReader, OyVey.commandManager);
        if (this.field_21612 == null || !this.field_21614) {
            this.field_21611 = dispatcher.getCompletionSuggestions(parse, this.field_21599.method_1881());
            this.field_21611.thenRun(() -> {
                if (this.field_21611.isDone()) {
                    this.method_23937();
                }
            });
        }
    }
}


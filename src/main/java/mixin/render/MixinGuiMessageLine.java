/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_303$class_7590
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 */
package mixin.render;

import me.alpha432.oyvey.ducks.render.IGuiMessageLine;
import net.minecraft.class_303;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_303.class_7590.class})
public class MixinGuiMessageLine
implements IGuiMessageLine {
    @Unique
    private final long lalahack$animStart = System.currentTimeMillis();

    @Override
    public long lalahack$getAnimStart() {
        return this.lalahack$animStart;
    }
}


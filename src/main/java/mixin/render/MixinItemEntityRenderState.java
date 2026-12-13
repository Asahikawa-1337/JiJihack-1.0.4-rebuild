/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10039
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 */
package mixin.render;

import me.alpha432.oyvey.ducks.render.IItemEntityRenderState;
import net.minecraft.class_10039;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_10039.class})
public class MixinItemEntityRenderState
implements IItemEntityRenderState {
    @Unique
    private boolean lalahack$onGround;
    @Unique
    private float lalahack$yRot;

    @Override
    public boolean lalahack$isOnGround() {
        return this.lalahack$onGround;
    }

    @Override
    public void lalahack$setOnGround(boolean onGround) {
        this.lalahack$onGround = onGround;
    }

    @Override
    public float lalahack$getYRot() {
        return this.lalahack$yRot;
    }

    @Override
    public void lalahack$setYRot(float yRot) {
        this.lalahack$yRot = yRot;
    }
}


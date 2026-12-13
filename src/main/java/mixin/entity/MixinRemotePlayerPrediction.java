/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_745
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 */
package mixin.entity;

import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionAccess;
import me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction.RemotePredictionState;
import net.minecraft.class_745;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_745.class})
public abstract class MixinRemotePlayerPrediction
implements RemotePredictionAccess {
    @Unique
    private final RemotePredictionState lalahack$remotePredictionState = new RemotePredictionState();

    @Override
    public RemotePredictionState lalahack$getRemotePredictionState() {
        return this.lalahack$remotePredictionState;
    }
}


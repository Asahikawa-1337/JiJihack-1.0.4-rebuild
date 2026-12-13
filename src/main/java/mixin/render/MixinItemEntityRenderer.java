/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10039
 *  net.minecraft.class_10428
 *  net.minecraft.class_11659
 *  net.minecraft.class_12075
 *  net.minecraft.class_1542
 *  net.minecraft.class_238
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_5819
 *  net.minecraft.class_7833
 *  net.minecraft.class_897
 *  net.minecraft.class_916
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package mixin.render;

import me.alpha432.oyvey.ducks.render.IItemEntityRenderState;
import me.alpha432.oyvey.features.modules.client.ClientSetting;
import net.minecraft.class_10017;
import net.minecraft.class_10039;
import net.minecraft.class_10428;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1542;
import net.minecraft.class_238;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_5617;
import net.minecraft.class_5819;
import net.minecraft.class_7833;
import net.minecraft.class_897;
import net.minecraft.class_916;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.Oa7hTeam.obfuscate.mixin.MixinObfuscate;

@MixinObfuscate
@Mixin(value={class_916.class})
public abstract class MixinItemEntityRenderer
extends class_897<class_1542, class_10039> {
    @Shadow
    @Final
    private class_5819 field_4725;

    protected MixinItemEntityRenderer(class_5617.class_5618 context) {
        super(context);
    }

    @Inject(method={"method_62470"}, at={@At(value="TAIL")})
    private void lalahack$extractPhysicsState(class_1542 itemEntity, class_10039 itemEntityRenderState, float f, CallbackInfo ci) {
        if (itemEntityRenderState instanceof IItemEntityRenderState) {
            IItemEntityRenderState state = (IItemEntityRenderState)itemEntityRenderState;
            state.lalahack$setOnGround(itemEntity.method_24828());
            state.lalahack$setYRot(itemEntity.method_36454());
        }
    }

    @Inject(method={"method_3996"}, at={@At(value="HEAD")}, cancellable=true)
    private void lalahack$submitPhysics(class_10039 itemEntityRenderState, class_4587 poseStack, class_11659 submitNodeCollector, class_12075 cameraRenderState, CallbackInfo ci) {
        if (!ClientSetting.isItemPhysics() || itemEntityRenderState.field_55310.method_65606()) {
            return;
        }
        ci.cancel();
        poseStack.method_22903();
        class_238 aABB = itemEntityRenderState.field_55310.method_72173();
        float f = -((float)aABB.field_1322) + 0.0625f;
        boolean onGround = false;
        float yRot = 0.0f;
        if (itemEntityRenderState instanceof IItemEntityRenderState) {
            IItemEntityRenderState state = (IItemEntityRenderState)itemEntityRenderState;
            onGround = state.lalahack$isOnGround();
            yRot = state.lalahack$getYRot();
        }
        if (onGround) {
            poseStack.method_46416(0.0f, f + 0.03f, 0.0f);
            poseStack.method_22907((Quaternionfc)class_7833.field_40714.rotationDegrees(90.0f));
            poseStack.method_22907((Quaternionfc)class_7833.field_40718.rotationDegrees(yRot));
        } else {
            float g = class_3532.method_15374((double)(itemEntityRenderState.field_53328 / 10.0f + itemEntityRenderState.field_53435)) * 0.1f + 0.1f;
            poseStack.method_46416(0.0f, g + f, 0.0f);
            float weight = ClientSetting.getItemPhysicsWeight();
            float speed = ClientSetting.getItemPhysicsSpeed();
            float rot = (itemEntityRenderState.field_53328 / 20.0f + itemEntityRenderState.field_53435) * 57.295776f * speed;
            poseStack.method_22907((Quaternionfc)class_7833.field_40714.rotation(weight * rot * ((float)Math.PI / 180)));
            poseStack.method_22907((Quaternionfc)class_7833.field_40716.rotation(weight * rot * ((float)Math.PI / 180)));
            poseStack.method_22907((Quaternionfc)class_7833.field_40718.rotation(1.35f * rot * ((float)Math.PI / 180)));
        }
        class_916.method_72986((class_4587)poseStack, (class_11659)submitNodeCollector, (int)itemEntityRenderState.field_61820, (class_10428)itemEntityRenderState, (class_5819)(Object)this.field_4725, (class_238)aABB);
        poseStack.method_22909();
        super.method_3936(itemEntityRenderState, poseStack, submitNodeCollector, cameraRenderState);
    }
}


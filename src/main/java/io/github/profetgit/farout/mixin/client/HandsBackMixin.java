package io.github.profetgit.farout.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.farout.client.Zoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The other half of HandsMixin: takes the zoom's push back off at every way out of the method. */
//? if >=26.3 {
@Mixin(value = net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class, priority = 1100)
//?} else {
/*@Mixin(value = net.minecraft.client.renderer.ItemInHandRenderer.class, priority = 1100)
*///?}
public abstract class HandsBackMixin {
    @Inject(method = /*$ hands*/ "submitHandsWithItems" /**/, at = @At("RETURN"))
    private void farout$back(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) PoseStack pose) {
        if (!Zoom.handPushed) return;
        Zoom.handPushed = false;
        pose.popPose();
    }
}

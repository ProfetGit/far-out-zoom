package io.github.profetgit.farout.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.farout.client.Zoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The hand slides out of view while zoomed. Hooked in the hands renderer itself, not at vanilla's call in
 * GameRenderer: Iris draws the hand through its own HandRenderer, which calls this method directly.
 * <p>
 * Other hand mods (Punchy Lite) cancel this method. The push goes in early (priority 900, ahead of their cancel)
 * and the pop late (HandsBackMixin, 1100, so it also lands before their cancel's return). An unbalanced pose stack
 * draws the hand twice under shaders.
 */
//? if >=26.3 {
@Mixin(value = net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class, priority = 900)
//?} else {
/*@Mixin(value = net.minecraft.client.renderer.ItemInHandRenderer.class, priority = 900)
*///?}
public abstract class HandsMixin {
    @Inject(method = /*$ hands*/ "submitHandsWithItems" /**/, at = @At("HEAD"))
    private void farout$away(CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) PoseStack pose) {
        float away = Zoom.handAway();
        Zoom.handPushed = away > 0;
        if (!Zoom.handPushed) return;
        pose.pushPose();
        pose.translate(0, -0.95F * away, 0.2F * away);
    }
}

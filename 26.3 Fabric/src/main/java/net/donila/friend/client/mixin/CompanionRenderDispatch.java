package net.donila.friend.client.mixin;

import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.entity.EntityRenderDispatcher.class)
abstract class CompanionRenderDispatch {
    @Shadow private Map<net.minecraft.world.entity.EntityType<?>, net.minecraft.client.renderer.entity.EntityRenderer<?, ?>> renderers;

    @Inject(method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At("HEAD"), cancellable = true)
    private void borya$useEntityRenderer(net.minecraft.client.renderer.entity.state.EntityRenderState state, CallbackInfoReturnable<net.minecraft.client.renderer.entity.EntityRenderer<?, ?>> result) {
        // These mobs use the player model layout but their state belongs to a mob renderer.
        if (state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState && state.entityType != net.minecraft.world.entity.EntityTypes.PLAYER) {
            var renderer = renderers.get(state.entityType);
            if (renderer instanceof net.donila.friend.client.WalkerRenderer
                    || renderer instanceof net.donila.friend.client.FriendRenderer
                    || renderer instanceof net.donila.friend.client.PeeperRenderer) {
                result.setReturnValue(renderer);
            }
        }
    }
}

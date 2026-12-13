package net.donila.friend.client.mixin;

import java.util.Map;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1299;
import net.minecraft.class_897;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_898.class)
abstract class CompanionRenderDispatch {
    @Shadow private Map<class_1299<?>, class_897<?, ?>> field_4696;

    @Inject(method = "method_68832", at = @At("HEAD"), cancellable = true)
    private void borya$useEntityRenderer(class_10017 state, CallbackInfoReturnable<class_897<?, ?>> result) {
        // These mobs use the player model layout but their state belongs to a mob renderer.
        if (state instanceof class_10055 && state.field_58171 != class_1299.field_6097) {
            var renderer = field_4696.get(state.field_58171);
            if (renderer instanceof net.donila.friend.client.WalkerRenderer
                    || renderer instanceof net.donila.friend.client.FriendRenderer
                    || renderer instanceof net.donila.friend.client.PeeperRenderer) {
                result.setReturnValue(renderer);
            }
        }
    }
}

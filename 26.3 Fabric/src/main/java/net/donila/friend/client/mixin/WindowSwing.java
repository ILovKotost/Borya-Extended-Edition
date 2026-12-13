package net.donila.friend.client.mixin;

import net.donila.friend.client.okno.WindowSwingSamples;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class WindowSwing {
    @Inject(method = "getSwingAnimation", at = @At("HEAD"), cancellable = true)
    private void borya$readProgress(float partialTick, CallbackInfoReturnable<Float> callback) {
        Float progress = WindowSwingSamples.progress((LivingEntity) (Object) this, partialTick);
        if (progress != null) callback.setReturnValue(progress);
    }

    @Inject(method = "getCurrentSwing", at = @At("HEAD"), cancellable = true)
    private void borya$readHand(CallbackInfoReturnable<LivingEntity.SwingDescription> callback) {
        var swing = WindowSwingSamples.description((LivingEntity) (Object) this);
        if (swing != null) callback.setReturnValue(swing);
    }

}

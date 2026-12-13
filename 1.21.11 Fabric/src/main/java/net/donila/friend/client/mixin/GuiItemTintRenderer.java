package net.donila.friend.client.mixin;

import net.donila.friend.client.GuiItemTint;
import net.minecraft.class_11228;
import net.minecraft.class_11245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(class_11228.class)
public abstract class GuiItemTintRenderer {
    @ModifyArgs(method = "method_70887", remap = false, at = @At(value = "INVOKE", remap = false,
        target = "Lnet/minecraft/class_11241;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_11231;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/class_8030;Lnet/minecraft/class_8030;)V"))
    private void borya$setItemColor(Args args, class_11245 state, float u, float v, int quadSize, int atlasSize) {
        args.set(11, ((GuiItemTint)(Object)state).boryaItemTint());
    }
}

package net.donila.friend.client.mixin;

import net.donila.friend.client.GuiItemTint;
import net.minecraft.class_11245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_11245.class)
public abstract class GuiItemTintState implements GuiItemTint {
    @Unique private int borya$itemTint;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void borya$captureTint(CallbackInfo info) {
        borya$itemTint = GuiItemTint.COLOR.get();
    }

    @Override public int boryaItemTint() { return borya$itemTint; }
}

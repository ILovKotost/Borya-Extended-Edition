/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.donila.friend.client.BoryaRenderer
 *  net.donila.friend.client.WalkerRenderer
 *  net.donila.friend.entity.WalkerEntity
 *  net.minecraft.resources.Identifier
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.tixyyy.boryaskineditor.BoryaSkinEditor;

@Mixin(value={WalkerRenderer.class})
public abstract class WalkerRendererMixin {
    @Inject(method={"getTextureLocation"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$replaceBoryaTexture(WalkerEntity entity, CallbackInfoReturnable<net.minecraft.resources.Identifier> cir) {
        if(entity instanceof net.donila.friend.entity.BoryaEntity b && b.serverAppearance().getBoolean("managed").orElse(false))return;
        if ((Object)this instanceof BoryaRenderer && BoryaSkinEditor.hasCustomSkin()) {
            cir.setReturnValue(BoryaSkinEditor.CUSTOM_TEXTURE);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.donila.friend.client.BoryaRenderer
 *  net.donila.friend.entity.BoryaEntity
 *  net.donila.friend.entity.WalkerEntity
 *  net.minecraft.resources.Identifier
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.tixyyy.boryaskineditor.BoryaSkinEditor;

@Mixin(value={BoryaRenderer.class})
public abstract class BoryaRendererMixin {
    @Inject(method={"getTextureLocation"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$replaceBoryaTexture(WalkerEntity entity, CallbackInfoReturnable<net.minecraft.resources.Identifier> cir) {
        BoryaEntity borya;
        if(entity instanceof BoryaEntity b && b.serverAppearance().getBoolean("managed").orElse(false))return;
        if (!BoryaSkinEditor.hasCustomSkin()) {
            return;
        }
        if (entity instanceof BoryaEntity && (borya = (BoryaEntity)entity).costume()) {
            return;
        }
        cir.setReturnValue(BoryaSkinEditor.CUSTOM_TEXTURE);
    }
}


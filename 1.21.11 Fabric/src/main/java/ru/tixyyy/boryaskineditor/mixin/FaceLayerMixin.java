/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.donila.friend.client.FaceLayer
 *  net.donila.friend.entity.WalkerEntity
 *  net.minecraft.class_1309
 *  net.minecraft.class_4587
 *  net.minecraft.class_4597
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.donila.friend.client.FaceLayer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1309;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinEditor;

@Mixin(value={FaceLayer.class})
public abstract class FaceLayerMixin {
    @Inject(method={"render(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_1309;FFFFFF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$skipEyes(class_4587 matrices, class_4597 vertexConsumers, int light, class_1309 entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if(entity instanceof net.donila.friend.entity.BoryaEntity b && b.serverAppearance().method_10577("managed").orElse(false)){if(!b.serverAppearance().method_10577("eyes").orElse(false))ci.cancel();return;}
        if (entity instanceof WalkerEntity && !BoryaSkinEditor.shouldAnimateEyes()) {
            ci.cancel();
        }
    }
}


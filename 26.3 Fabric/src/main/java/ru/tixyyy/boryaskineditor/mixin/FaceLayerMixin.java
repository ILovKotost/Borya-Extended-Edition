/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.donila.friend.client.FaceLayer
 *  net.donila.friend.entity.WalkerEntity
 *  net.minecraft.world.entity.LivingEntity
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.donila.friend.client.GeometryBuffers
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.donila.friend.client.FaceLayer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.donila.friend.client.GeometryBuffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinEditor;

@Mixin(value={FaceLayer.class})
public abstract class FaceLayerMixin {
    @Inject(method={"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$skipEyes(com.mojang.blaze3d.vertex.PoseStack matrices, net.donila.friend.client.GeometryBuffers vertexConsumers, int light, net.minecraft.world.entity.LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if(entity instanceof net.donila.friend.entity.BoryaEntity b && b.serverAppearance().getBoolean("managed").orElse(false)){if(!b.serverAppearance().getBoolean("eyes").orElse(false))ci.cancel();return;}
        if (entity instanceof WalkerEntity && !BoryaSkinEditor.shouldAnimateEyes()) {
            ci.cancel();
        }
    }
}


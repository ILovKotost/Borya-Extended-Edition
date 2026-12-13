/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.Identifier
 *  com.mojang.blaze3d.audio.SoundBuffer
 *  net.minecraft.client.sounds.SoundBufferLibrary
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package ru.tixyyy.boryaskineditor.mixin;

import java.util.concurrent.CompletableFuture;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.audio.SoundBuffer;
import net.minecraft.client.sounds.SoundBufferLibrary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.tixyyy.boryaskineditor.BoryaSoundManager;

@Mixin(value={net.minecraft.client.sounds.SoundBufferLibrary.class})
public abstract class SoundLoaderMixin {
    @Inject(method={"getCompleteBuffer(Lnet/minecraft/resources/Identifier;)Ljava/util/concurrent/CompletableFuture;"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$customSound(net.minecraft.resources.Identifier id, CallbackInfoReturnable<CompletableFuture<com.mojang.blaze3d.audio.SoundBuffer>> cir) {
        com.mojang.blaze3d.audio.SoundBuffer custom = BoryaSoundManager.getCustomSound(id);
        if (custom != null) {
            cir.setReturnValue(CompletableFuture.completedFuture(custom));
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_4231
 *  net.minecraft.class_4237
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package ru.tixyyy.boryaskineditor.mixin;

import java.util.concurrent.CompletableFuture;
import net.minecraft.class_2960;
import net.minecraft.class_4231;
import net.minecraft.class_4237;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.tixyyy.boryaskineditor.BoryaSoundManager;

@Mixin(value={class_4237.class})
public abstract class SoundLoaderMixin {
    @Inject(method={"method_19743(Lnet/minecraft/class_2960;)Ljava/util/concurrent/CompletableFuture;"}, at={@At(value="HEAD")}, cancellable=true)
    private void boryaSkinEditor$customSound(class_2960 id, CallbackInfoReturnable<CompletableFuture<class_4231>> cir) {
        class_4231 custom = BoryaSoundManager.getCustomSound(id);
        if (custom != null) {
            cir.setReturnValue(CompletableFuture.completedFuture(custom));
        }
    }
}


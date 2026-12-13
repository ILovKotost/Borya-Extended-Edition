package net.donila.friend.mixin;

import net.donila.friend.perception.Weather;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_1959.class_1963;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1959.class})
public abstract class BiomeForced {
   @Inject(
      method = {"method_48163"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void mcfriend$естьОсадки(CallbackInfoReturnable<Boolean> cir) {
      if (Weather.навязано != null) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"method_48162"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void mcfriend$какиеОсадки(class_2338 pos, int seaLevel, CallbackInfoReturnable<class_1963> cir) {
      class_1963 навязано = Weather.навязано;
      if (навязано != null) {
         cir.setReturnValue(навязано);
      }
   }
}

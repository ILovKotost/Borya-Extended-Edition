package mcfriend.addons.recovery.mixin;

import mcfriend.addons.recovery.Recovery;

import net.donila.friend.wheel.Wheel;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1657.class)
abstract class DeathDrops {
   @Unique private boolean mcfriend$markDeathDrops;

   @Inject(method = "method_16078", at = @At("HEAD"))
   private void mark(CallbackInfo ci) {
      if ((Object)this instanceof class_3222 player) {
         var cat = Wheel.ближний(player);
         mcfriend$markDeathDrops = cat != null && cat.isCompanionOwner(player) && cat.relationship() >= 7;
      }
   }

   @Inject(method = "method_7329", at = @At("RETURN"))
   private void dropped(class_1799 stack, boolean scatter, boolean retainOwnership, CallbackInfoReturnable<class_1542> cir) {
      var drop = cir.getReturnValue();
      if (!mcfriend$markDeathDrops || drop == null) return;
      var player = (class_1657)(Object)this;
      drop.method_5780(Recovery.tag(player));
      drop.method_48349(player.method_5667());
      if (player instanceof class_3222 serverPlayer) Recovery.remember(serverPlayer, drop.method_24515());
   }

   @Inject(method = "method_16078", at = @At("RETURN"))
   private void unmark(CallbackInfo ci) {
      mcfriend$markDeathDrops = false;
   }
}

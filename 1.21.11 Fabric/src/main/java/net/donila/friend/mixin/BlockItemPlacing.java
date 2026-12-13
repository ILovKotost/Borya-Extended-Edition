package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.class_1269;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1747.class})
public abstract class BlockItemPlacing {
   @Inject(
      method = {"method_7712"},
      at = {@At("HEAD")}
   )
   private void mcfriend$начал(class_1750 context, CallbackInfoReturnable<class_1269> cir) {
      if (context.method_8036() != null && !context.method_8045().method_8608()) {
         Placed.ставитНачал();
      }
   }

   @Inject(
      method = {"method_7712"},
      at = {@At("RETURN")}
   )
   private void mcfriend$кончил(class_1750 context, CallbackInfoReturnable<class_1269> cir) {
      if (context.method_8036() != null && !context.method_8045().method_8608()) {
         Placed.ставитКончил();
         if (cir.getReturnValue().method_23665() && context.method_8036() instanceof net.minecraft.class_3222 player) {
            net.donila.friend.task.SecondHome.placed(player, context.method_8037());
         }
      }
   }
}

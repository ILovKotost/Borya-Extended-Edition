package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1548.class)
abstract class CreeperAvoidsBorya extends class_1588 {
   protected CreeperAvoidsBorya(class_1299<? extends class_1588> type, class_1937 world) {
      super(type, world);
   }

   @Inject(method = "method_5959", at = @At("TAIL"))
   private void avoidBorya(CallbackInfo ci) {
      field_6201.method_6277(3, new class_1338<>(this, BoryaEntity.class, 6F, 1, 1.2));
   }
}

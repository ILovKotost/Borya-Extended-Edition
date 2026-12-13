package net.donila.friend.mixin;

import net.donila.friend.entity.ЗлыеВокругБори;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_1308.class})
public abstract class DespawnNearBorya {
   @Redirect(
      method = {"method_5982"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1297;method_5858(Lnet/minecraft/class_1297;)D"
      )
   )
   private double mcfriend$иДоБори(class_1297 игрок, class_1297 я) {
      return ЗлыеВокругБори.ближе(игрок.method_5858(я), я.method_73183(), я.method_23317(), я.method_23318(), я.method_23321());
   }
}

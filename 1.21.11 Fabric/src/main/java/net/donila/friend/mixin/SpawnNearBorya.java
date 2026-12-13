package net.donila.friend.mixin;

import net.donila.friend.entity.ЗлыеВокругБори;
import net.minecraft.class_1657;
import net.minecraft.class_1948;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_1948.class})
public abstract class SpawnNearBorya {
   @Redirect(
      method = {"method_24930(Lnet/minecraft/class_1311;Lnet/minecraft/class_3218;Lnet/minecraft/class_2791;Lnet/minecraft/class_2338;Lnet/minecraft/class_1948$class_5261;Lnet/minecraft/class_1948$class_5259;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1657;method_5649(DDD)D"
      )
   )
   private static double mcfriend$иДоБори(class_1657 игрок, double x, double y, double z) {
      return ЗлыеВокругБори.ближе(игрок.method_5649(x, y, z), игрок.method_73183(), x, y, z);
   }
}

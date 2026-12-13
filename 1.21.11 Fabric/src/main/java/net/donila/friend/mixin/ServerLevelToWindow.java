package net.donila.friend.mixin;

import net.donila.friend.okno.ЧастицыОкну;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2394;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3218.class})
public abstract class ServerLevelToWindow {
   @Inject(
      method = {"method_14199(Lnet/minecraft/class_2394;ZZDDDIDDDD)I"},
      at = {@At("HEAD")}
   )
   private void mcfriend$частицыОкну(
      class_2394 что, boolean force, boolean important, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость, CallbackInfoReturnable<Integer> ответ
   ) {
      ЧастицыОкну.частицы((class_3218) (Object) this, что, x, y, z, сколько, dx, dy, dz, скорость);
   }

   @Inject(
      method = {"method_8444"},
      at = {@At("HEAD")}
   )
   private void mcfriend$событиеОкну(net.minecraft.class_1297 кто, int вид, class_2338 где, int данные, CallbackInfo ответ) {
      ЧастицыОкну.событие((class_3218) (Object) this, вид, где, данные);
   }
}

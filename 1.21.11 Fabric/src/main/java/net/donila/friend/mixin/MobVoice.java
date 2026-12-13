package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.class_1282;
import net.minecraft.class_1308;
import net.minecraft.class_3414;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1308.class})
public abstract class MobVoice implements Enemies.Голос {
   @Unique
   private long mcfriend$звучал = Long.MIN_VALUE;

   @Shadow
   protected abstract class_3414 method_5994();

   @Inject(
      method = {"method_5966"},
      at = {@At("HEAD")}
   )
   private void mcfriend$подалГолос(CallbackInfo info) {
      class_1308 сам = (class_1308) (Object) this;
      if (!сам.method_73183().method_8608() && !сам.method_5701() && this.method_5994() != null) {
         this.mcfriend$звучал = сам.method_73183().method_75260();
      }
   }

   @Inject(
      method = {"method_6013"},
      at = {@At("HEAD")}
   )
   private void mcfriend$крикнул(class_1282 откуда, CallbackInfo info) {
      class_1308 сам = (class_1308) (Object) this;
      if (!сам.method_73183().method_8608() && !сам.method_5701()) {
         this.mcfriend$звучал = сам.method_73183().method_75260();
      }
   }

   @Override
   public long mcfriend$звучал() {
      return this.mcfriend$звучал;
   }
}

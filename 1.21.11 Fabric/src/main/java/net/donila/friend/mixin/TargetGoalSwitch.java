package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1405;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1405.class})
public abstract class TargetGoalSwitch {
   @Shadow
   @Final
   protected class_1308 field_6660;
   @Unique
   private int mcfriend$проверял = -1073741824;

   @Inject(
      method = {"method_6266"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void mcfriend$кБлижнему(CallbackInfoReturnable<Boolean> info) {
      if (this instanceof Enemies.Цель цель
         && цель.mcfriend$наИгрока()
         && !this.field_6660.method_73183().method_8608()
         && this.field_6660.field_6012 - this.mcfriend$проверял >= 10) {
         this.mcfriend$проверял = this.field_6660.field_6012;
         class_1309 сейчас = this.field_6660.method_5968();
         if (сейчас != null && Enemies.ближеДругой(this.field_6660, сейчас, цель.mcfriend$условия())) {
            info.setReturnValue(false);
         }
      }
   }
}

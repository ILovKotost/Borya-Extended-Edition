package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.home.NightSkip;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5838;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({class_3218.class})
public abstract class SkipNightWithBorya {
   @Redirect(
      method = {"method_18765"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_5838;method_33813(ILjava/util/List;)Z"
      )
   )
   private boolean mcfriend$иБоряСпит(class_5838 статус, int процент, List<class_3222> игроки) {
      boolean игрокиСпят = статус.method_33813(процент, игроки);
      boolean боряСпит = NightSkip.можно((class_3218) (Object) this);
      return игрокиСпят && боряСпит;
   }
}

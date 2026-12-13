package net.donila.friend.client.mixin;

import net.donila.friend.client.WardrobeGuide;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_4264.class)
abstract class WardrobeButton {
   @Inject(method = "method_48579", at = @At("HEAD"), cancellable = true)
   private void theme(class_332 g, int mx, int my, float delta, CallbackInfo ci) {
      var client = class_310.method_1551();
      if (!WardrobeGuide.applies(client.field_1755)) return;
      var button = (class_339)(Object)this;
      int x=button.method_46426(), y=button.method_46427(), w=button.method_25368(), h=button.method_25364();
      boolean hover = !WardrobeGuide.covers(client.field_1755) && button.method_49606();
      net.donila.friend.client.BoryaUi.panel(g,x,y,x+w,y+h,button.field_22763 && hover ? 0xff46371d : 0xff1b1917,hover ? 0xffffd477 : 0xff926f37);
      var font=client.field_1772;
      String label=font.method_27523(button.method_25369().getString(),Math.max(1,w-6));
      g.method_27534(font,class_2561.method_43470(label),x+w/2,y+(h-8)/2,button.field_22763 ? 0xfffff7e8 : 0xffa39a89);
      ci.cancel();
   }
}

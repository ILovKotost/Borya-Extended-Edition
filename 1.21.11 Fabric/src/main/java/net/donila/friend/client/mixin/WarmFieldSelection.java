package net.donila.friend.client.mixin;
import net.minecraft.class_342;
import net.donila.friend.client.WarmWidgets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.class_332;
/** Only Borya's text fields use warm selection; other mods keep Minecraft's original color. */
@Mixin(class_342.class)
abstract class WarmFieldSelection {
   @Redirect(method = "method_48579", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/class_332;method_72238(IIIIZ)V"))
   private void mcfriend$warmSelection(class_332 gui, int x0, int y0, int x1, int y1, boolean overlay) {
      if ((Object)this instanceof WarmWidgets.Field) {
         gui.method_48196(net.minecraft.class_10799.field_56881, x0, y0, x1, y1, 0xffbd9458);
      } else {
         gui.method_72238(x0, y0, x1, y1, overlay);
      }
   }
}

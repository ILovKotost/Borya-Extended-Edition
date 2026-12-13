package net.donila.friend.client.mixin;
import net.minecraft.client.gui.components.EditBox;
import net.donila.friend.client.WarmWidgets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
/** Only Borya's text fields use warm selection; other mods keep Minecraft's original color. */
@Mixin(net.minecraft.client.gui.components.EditBox.class)
abstract class WarmFieldSelection {
   @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textHighlight(IIIIZ)V"))
   private void mcfriend$warmSelection(net.minecraft.client.gui.GuiGraphicsExtractor gui, int x0, int y0, int x1, int y1, boolean overlay) {
      if ((Object)this instanceof WarmWidgets.Field) {
         gui.fill(net.minecraft.client.renderer.RenderPipelines.GUI_TEXT_HIGHLIGHT, x0, y0, x1, y1, 0xffbd9458);
      } else {
         gui.textHighlight(x0, y0, x1, y1, overlay);
      }
   }
}

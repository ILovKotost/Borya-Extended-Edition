package net.donila.friend.client.mixin;

import net.donila.friend.client.WardrobeGuide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.gui.components.AbstractButton.class)
abstract class WardrobeButton {
   @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
   private void theme(net.minecraft.client.gui.GuiGraphicsExtractor g, int mx, int my, float delta, CallbackInfo ci) {
      var client = net.minecraft.client.Minecraft.getInstance();
      if (!WardrobeGuide.applies(client.gui.screen())) return;
      var button = (net.minecraft.client.gui.components.AbstractWidget)(Object)this;
      int x=button.getX(), y=button.getY(), w=button.getWidth(), h=button.getHeight();
      boolean hover = !WardrobeGuide.covers(client.gui.screen()) && button.isHovered();
      net.donila.friend.client.BoryaUi.panel(g,x,y,x+w,y+h,button.active && hover ? 0xff46371d : 0xff1b1917,hover ? 0xffffd477 : 0xff926f37);
      var font=client.font;
      String label=font.plainSubstrByWidth(button.getMessage().getString(),Math.max(1,w-6));
      g.centeredText(font,net.minecraft.network.chat.Component.literal(label),x+w/2,y+(h-8)/2,button.active ? 0xfffff7e8 : 0xffa39a89);
      ci.cancel();
   }
}

package net.donila.friend.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(net.minecraft.client.gui.screens.Screen.class)
abstract class WardrobeBackground {
   @Redirect(method = "extractRenderStateWithTooltipAndSubtitles", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
   private void backgroundBeforeWidgets(net.minecraft.client.gui.screens.Screen screen, net.minecraft.client.gui.GuiGraphicsExtractor graphics, int x, int y, float delta) {
      // These screens already draw their background before their panels and labels.
      switch (screen.getClass().getName()) {
         case "ru.tixyyy.boryaskineditor.BoryaSkinScreen",
              "ru.tixyyy.boryaskineditor.BoryaPhraseScreen",
              "ru.tixyyy.boryaskineditor.BoryaSoundScreen",
              "ru.tixyyy.boryaskineditor.CosmeticScreen",
              "ru.tixyyy.boryaskineditor.BoryaPixelEditorScreen",
              "net.donila.friend.client.skills.SkillsScreen",
              "net.donila.friend.client.okno.ОкноБориScreen",
              "net.donila.friend.client.wheel.WheelScreen",
              "net.donila.friend.client.BlueprintScreen" -> { }
         default -> screen.extractBackground(graphics, x, y, delta);
      }
   }
}

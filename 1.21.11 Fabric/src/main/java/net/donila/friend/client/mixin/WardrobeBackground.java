package net.donila.friend.client.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_437.class)
abstract class WardrobeBackground {
   @Redirect(method = "method_47413", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/class_437;method_25420(Lnet/minecraft/class_332;IIF)V"))
   private void backgroundBeforeWidgets(class_437 screen, class_332 graphics, int x, int y, float delta) {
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
         default -> screen.method_25420(graphics, x, y, delta);
      }
   }
}

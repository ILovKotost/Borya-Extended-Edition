package mcfriend.addons.litematica.mixin;

import mcfriend.addons.litematica.BlueprintExport;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicPlacementsList", remap = false)
abstract class PlacementScreen extends net.minecraft.client.gui.screens.Screen {
   protected PlacementScreen(net.minecraft.network.chat.Component title) { super(title); }

   @Inject(method = "initGui", at = @At("TAIL"), remap = false, require = 0)
   private void mcfriend$blueprint(CallbackInfo callback) {
      BlueprintExport.button((fi.dy.masa.litematica.gui.GuiSchematicPlacementsList) (Object) this, width, height);
   }
}

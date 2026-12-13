package net.donila.friend.client.mixin;

import net.donila.friend.client.BlueprintExport;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicPlacementsList", remap = false)
abstract class LitematicaBlueprint extends class_437 {
   protected LitematicaBlueprint(class_2561 title) { super(title); }

   @Inject(method = "initGui", at = @At("TAIL"), remap = false, require = 0)
   private void mcfriend$blueprint(CallbackInfo callback) {
      BlueprintExport.button((fi.dy.masa.litematica.gui.GuiSchematicPlacementsList) (Object) this, field_22789, field_22790);
   }
}

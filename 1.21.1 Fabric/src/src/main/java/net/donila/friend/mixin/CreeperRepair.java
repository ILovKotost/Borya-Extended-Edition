package net.donila.friend.mixin;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.home.Placed;
import net.donila.friend.task.РемонтДома;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1927.class)
abstract class CreeperRepair {
   @Shadow public abstract class_1297 method_46406();
   @Shadow public abstract java.util.List<class_2338> method_8346();

   @Unique private Map<class_2338, class_2680> mcfriend$before;

   @Inject(method = "method_8350", at = @At("HEAD"))
   private void mcfriend$beforeBlast(boolean particles, CallbackInfo ci) {
      if (!(method_46406() instanceof class_1548 creeper) || !(creeper.method_37908() instanceof class_3218 world)) return;
      var placed = Placed.of(world);
      mcfriend$before = new LinkedHashMap<>();
      for (var pos : method_8346()) {
         if (mcfriend$before.size() >= 256) break;
         if (!placed.есть(pos)) continue;
         var state = world.method_8320(pos);
         if (РемонтДома.supported(state)) mcfriend$before.put(pos.method_10062(), state);
      }
   }

   @Inject(method = "method_8350", at = @At("RETURN"))
   private void mcfriend$afterBlast(boolean particles, CallbackInfo ci) {
      if (mcfriend$before != null && method_46406().method_37908() instanceof class_3218 world) {
         РемонтДома.record(world, mcfriend$before);
         mcfriend$before = null;
      }
   }
}

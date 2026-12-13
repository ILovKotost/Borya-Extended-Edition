package net.donila.friend.mixin;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.home.Placed;
import net.donila.friend.task.РемонтДома;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.world.level.ServerExplosion.class)
abstract class CreeperRepair {
   @Shadow public abstract net.minecraft.world.entity.Entity getDirectSourceEntity();

   @Unique private Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> mcfriend$before;

   @Inject(method = "interactWithBlocks", at = @At("HEAD"))
   private void mcfriend$beforeBlast(java.util.List<net.minecraft.core.BlockPos> positions, CallbackInfo ci) {
      if (!(getDirectSourceEntity() instanceof net.minecraft.world.entity.monster.Creeper creeper) || !(creeper.level() instanceof net.minecraft.server.level.ServerLevel world)) return;
      var placed = Placed.of(world);
      mcfriend$before = new LinkedHashMap<>();
      for (var pos : positions) {
         if (mcfriend$before.size() >= 256) break;
         if (!placed.есть(pos)) continue;
         var state = world.getBlockState(pos);
         if (РемонтДома.supported(state)) mcfriend$before.put(pos.immutable(), state);
      }
   }

   @Inject(method = "interactWithBlocks", at = @At("RETURN"))
   private void mcfriend$afterBlast(java.util.List<net.minecraft.core.BlockPos> positions, CallbackInfo ci) {
      if (mcfriend$before != null && getDirectSourceEntity().level() instanceof net.minecraft.server.level.ServerLevel world) {
         РемонтДома.record(world, mcfriend$before);
         mcfriend$before = null;
      }
   }
}

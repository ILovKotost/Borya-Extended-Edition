package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.minecraft.world.level.chunk.LevelChunk.class})
public abstract class ChunkBlockChange {
   @Inject(
      method = {"setBlockState"},
      at = {@At("RETURN")}
   )
   private void mcfriend$сменился(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags, CallbackInfoReturnable<net.minecraft.world.level.block.state.BlockState> cir) {
      net.minecraft.world.level.block.state.BlockState было = (net.minecraft.world.level.block.state.BlockState)cir.getReturnValue();
      if (было != null && было.getBlock() != state.getBlock() && ((net.minecraft.world.level.chunk.LevelChunk) (Object) this).getLevel() instanceof net.minecraft.server.level.ServerLevel server) {
         Placed.сменился(server, pos, было, state);
      }
   }
}

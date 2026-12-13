package net.donila.friend.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.HitResult.Type;

@Environment(EnvType.CLIENT)
public final class ChiselRenderer {
   private static boolean showing;

   private ChiselRenderer() {
   }

   public static void showing(boolean on) {
      showing = on;
   }

   public static void render(LevelRenderContext context) {
      if (showing) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         if (client.level != null
            && client.player != null
            && client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
            && client.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            net.minecraft.core.BlockPos pos = hit.getBlockPos();
            net.minecraft.world.level.block.state.BlockState state = client.level.getBlockState(pos);
            if (!state.isAir()) {
               double ticks = Breaking.ticks(client.level, pos, state, client.player);
               String line = ticks >= 1000000.0 ? "не сломать" : String.format("%.1f тика · %.2f сек", ticks, ticks / 20.0);
               double top = state.getShape(client.level, pos).isEmpty()
                  ? 1.0
                  : state.getShape(client.level, pos).max(net.minecraft.core.Direction.Axis.Y);
               net.donila.friend.port.WorldOutlines.label(
                  context,
                  line,
                  pos.getX() + 0.5,
                  pos.getY() + top + 0.55,
                  pos.getZ() + 0.5,
                  -1,
                  0.012F
               );
            }
         }
      }
   }
}

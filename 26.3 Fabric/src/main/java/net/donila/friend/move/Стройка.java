package net.donila.friend.move;

import java.util.List;
import net.minecraft.core.BlockPos;

public final class Стройка implements Hazard {
   private final List<net.minecraft.core.BlockPos> блоки;

   public Стройка(List<net.minecraft.core.BlockPos> блоки) {
      this.блоки = блоки;
   }

   @Override
   public int body(net.minecraft.core.BlockPos feet) {
      int ближе = Integer.MAX_VALUE;

      for (net.minecraft.core.BlockPos блок : this.блоки) {
         ближе = Math.min(
            ближе,
            Math.max(
               Math.abs(блок.getX() - feet.getX()),
               Math.max(Math.abs(блок.getY() - feet.getY()), Math.abs(блок.getZ() - feet.getZ()))
            )
         );
      }

      return ближе;
   }

   @Override
   public double toll(net.minecraft.core.BlockPos feet, double walkCost) {
      return 0.0;
   }
}

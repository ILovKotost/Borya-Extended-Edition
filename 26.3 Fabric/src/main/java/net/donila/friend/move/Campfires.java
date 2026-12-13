package net.donila.friend.move;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;

public final class Campfires implements Hazard {
   private final net.minecraft.world.level.BlockGetter level;

   public Campfires(net.minecraft.world.level.BlockGetter level) {
      this.level = level;
   }

   @Override
   public int body(net.minecraft.core.BlockPos feet) {
      return !Terrain.litCampfire(this.level.getBlockState(feet)) && !Terrain.litCampfire(this.level.getBlockState(feet.above())) ? 1 : 0;
   }

   @Override
   public double toll(net.minecraft.core.BlockPos feet, double walkCost) {
      return 0.0;
   }
}

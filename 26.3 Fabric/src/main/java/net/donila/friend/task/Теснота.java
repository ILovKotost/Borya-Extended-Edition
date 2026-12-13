package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.PointedDripstoneBlock;

public final class Теснота {
   static final int ПРОХОДОВ = 3;
   static final int ПОТОЛОК = 4;
   static final int СТАЛАКТИТ_ВЫШЕ = 12;

   private Теснота() {
   }

   public static boolean узко(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги) {
      int проходов = 0;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (dx != 0 || dz != 0) {
               net.minecraft.core.BlockPos к = ноги.offset(dx, 0, dz);
               if (Terrain.passable(мир, к) && Terrain.passable(мир, к.above())) {
                  if (++проходов > 3) {
                     return false;
                  }
               }
            }
         }
      }

      for (int h = 2; h <= 4; h++) {
         if (!Terrain.passable(мир, ноги.above(h))) {
            return true;
         }
      }

      return false;
   }

   public static boolean подСталактитом(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги) {
      for (int h = 2; h <= 12; h++) {
         net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(ноги.above(h));
         if (!что.isAir()) {
            return что.is(net.minecraft.world.level.block.Blocks.POINTED_DRIPSTONE) && что.getValue(net.minecraft.world.level.block.PointedDripstoneBlock.TIP_DIRECTION) == net.minecraft.core.Direction.DOWN;
         }
      }

      return false;
   }

   public static boolean подЗемлёй(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги) {
      return !OpenSkills.шахта() ? false : мир instanceof net.minecraft.server.level.ServerLevel сервер && Where.подЗемлёй(сервер, ноги);
   }
}

package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.move.Terrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class Spots {
   private static final int[][] ASIDE = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

   private Spots() {
   }

   public static Spots.Columns of(net.minecraft.world.level.Level level) {
      return (x, z) -> level.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
   }

   static net.minecraft.core.BlockPos wander(
      net.minecraft.world.level.BlockGetter level, Spots.Columns columns, net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 player, double least, double most, double room, int tries, int span
   ) {
      net.minecraft.util.RandomSource random = who.getRandom();

      for (int attempt = 0; attempt < tries; attempt++) {
         double angle = random.nextDouble() * Math.PI * 2.0;
         double reach = least + random.nextDouble() * (most - least);
         int x = net.minecraft.util.Mth.floor(who.getX() + Math.cos(angle) * reach);
         int z = net.minecraft.util.Mth.floor(who.getZ() + Math.sin(angle) * reach);
         double flat = Math.hypot(x + 0.5 - who.getX(), z + 0.5 - who.getZ());
         if (!(flat < least) && !(flat > most) && !(Math.hypot(x + 0.5 - player.x, z + 0.5 - player.z) > room) && columns.loaded(x, z)) {
            net.minecraft.core.BlockPos spot = ground(level, x, z, who.getBlockY(), span, span, who.getBbHeight());
            if (spot != null && !(net.minecraft.world.phys.Vec3.atBottomCenterOf(spot).distanceTo(player) > room)) {
               return spot;
            }
         }
      }

      return null;
   }

   public static net.minecraft.core.BlockPos near(
      net.minecraft.world.level.BlockGetter level, Spots.Columns columns, net.minecraft.core.BlockPos centre, int inner, int outer, int down, int up, net.minecraft.core.BlockPos from, double height
   ) {
      return near(level, columns, centre, inner, outer, down, up, from, height, spot -> true);
   }

   public static net.minecraft.core.BlockPos near(
      net.minecraft.world.level.BlockGetter level,
      Spots.Columns columns,
      net.minecraft.core.BlockPos centre,
      int inner,
      int outer,
      int down,
      int up,
      net.minecraft.core.BlockPos from,
      double height,
      Predicate<net.minecraft.core.BlockPos> годится
   ) {
      net.minecraft.core.BlockPos best = null;
      double closest = Double.MAX_VALUE;

      for (int dx = -outer; dx <= outer; dx++) {
         for (int dz = -outer; dz <= outer; dz++) {
            int flat = dx * dx + dz * dz;
            if (flat >= inner * inner && flat <= outer * outer) {
               int x = centre.getX() + dx;
               int z = centre.getZ() + dz;
               if (columns.loaded(x, z)) {
                  net.minecraft.core.BlockPos spot = ground(level, x, z, centre.getY(), down, up, height);
                  if (spot != null) {
                     double away = spot.distSqr(from);
                     if (!(away >= closest) && годится.test(spot) && away < closest) {
                        closest = away;
                        best = spot;
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   static net.minecraft.core.BlockPos aside(net.minecraft.world.level.BlockGetter level, Spots.Columns columns, net.minecraft.world.entity.Entity who) {
      net.minecraft.core.BlockPos here = who.blockPosition();
      net.minecraft.world.level.block.state.BlockState under = level.getBlockState(here);
      if (!Terrain.wet(under) && !Terrain.climbable(under)) {
         double floor = Terrain.footHeight(level, here, under);
         double height = who.getBbHeight();
         net.minecraft.util.RandomSource random = who.getRandom();
         int[] order = new int[ASIDE.length];
         int i = 0;

         while (i < order.length) {
            order[i] = i++;
         }

         for (int ix = order.length - 1; ix > 0; ix--) {
            int j = random.nextInt(ix + 1);
            int swap = order[ix];
            order[ix] = order[j];
            order[j] = swap;
         }

         for (int index : order) {
            int dx = ASIDE[index][0];
            int dz = ASIDE[index][1];
            if (clear(level, columns, here, dx, dz, floor, height)) {
               return here.offset(dx, 0, dz);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean clear(net.minecraft.world.level.BlockGetter level, Spots.Columns columns, net.minecraft.core.BlockPos here, int dx, int dz, double floor, double height) {
      if (dx != 0 && dz != 0) {
         return even(level, columns, here.offset(dx, 0, 0), floor, height)
            && even(level, columns, here.offset(0, 0, dz), floor, height)
            && even(level, columns, here.offset(dx, 0, dz), floor, height);
      } else {
         return (Math.abs(dx) == 2 || Math.abs(dz) == 2) && !even(level, columns, here.offset(dx / 2, 0, dz / 2), floor, height)
            ? false
            : even(level, columns, here.offset(dx, 0, dz), floor, height);
      }
   }

   private static boolean even(net.minecraft.world.level.BlockGetter level, Spots.Columns columns, net.minecraft.core.BlockPos cell, double floor, double height) {
      if (!columns.loaded(cell.getX(), cell.getZ())) {
         return false;
      } else {
         net.minecraft.world.level.block.state.BlockState state = level.getBlockState(cell);
         if (Terrain.wet(state)
            || Terrain.climbable(state)
            || Terrain.openableGate(state)
            || Terrain.plate(state)
            || state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
            return false;
         } else {
            return !Terrain.standable(level, cell, height, state) ? false : Math.abs(Terrain.footHeight(level, cell, state) - floor) < 0.01;
         }
      }
   }

   public static net.minecraft.core.BlockPos ground(net.minecraft.world.level.BlockGetter level, int x, int z, int aroundY, int down, int up, double height) {
      int most = Math.max(down, up);

      for (int step = 0; step <= most; step++) {
         for (int sign = -1; sign <= 1; sign += 2) {
            if (step != 0 || sign <= 0) {
               int dy = step * sign;
               if (dy >= -down && dy <= up) {
                  int y = aroundY + dy;
                  if (!level.isOutsideBuildHeight(y)) {
                     net.minecraft.core.BlockPos feet = new net.minecraft.core.BlockPos(x, y, z);
                     net.minecraft.world.level.block.state.BlockState state = level.getBlockState(feet);
                     if (!Terrain.wet(state) && !Terrain.climbable(state) && Terrain.standable(level, feet, height, state)) {
                        return feet;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   @FunctionalInterface
   public interface Columns {
      boolean loaded(int var1, int var2);
   }
}

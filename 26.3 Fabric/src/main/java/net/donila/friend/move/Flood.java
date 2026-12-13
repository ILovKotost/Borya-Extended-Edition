package net.donila.friend.move;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;

public final class Flood implements Hazard {
   public static final int CLEAR = 3;
   public static final int COLD = 4;
   private static final int RADIUS = 8;
   private static final int AHEAD_TICKS = 40;
   public static final Flood NONE = new Flood(Map.of());
   private static final double[] TOLL = new double[]{10.0, 5.0, 2.0};
   private final Map<Long, Byte> levels;

   private Flood(Map<Long, Byte> levels) {
      this.levels = levels;
   }

   public boolean flowing() {
      return !this.levels.isEmpty();
   }

   public static Hazard wet(net.minecraft.world.level.BlockGetter level) {
      return new Hazard() {
         @Override
         public int body(net.minecraft.core.BlockPos feet) {
            return !Terrain.wet(level, feet) && !Terrain.wet(level, feet.above()) ? 4 : 0;
         }

         @Override
         public double toll(net.minecraft.core.BlockPos feet, double walkCost) {
            return 0.0;
         }
      };
   }

   @Override
   public int body(net.minecraft.core.BlockPos feet) {
      return Math.min(this.at(feet), this.at(feet.above()));
   }

   @Override
   public double toll(net.minecraft.core.BlockPos feet, double walkCost) {
      int level = this.body(feet);
      return level >= 3 ? 0.0 : TOLL[level] * walkCost;
   }

   private int at(net.minecraft.core.BlockPos pos) {
      Byte level = this.levels.get(pos.asLong());
      return level == null ? 4 : level;
   }

   public static Flood around(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos centre) {
      List<net.minecraft.core.BlockPos> flowing = new ArrayList<>();
      net.minecraft.core.BlockPos.MutableBlockPos cell = new net.minecraft.core.BlockPos.MutableBlockPos();
      int fromX = centre.getX() - 8 >> 4;
      int toX = centre.getX() + 8 >> 4;
      int fromY = centre.getY() - 8 >> 4;
      int toY = centre.getY() + 8 >> 4;
      int fromZ = centre.getZ() - 8 >> 4;
      int toZ = centre.getZ() + 8 >> 4;

      for (int sx = fromX; sx <= toX; sx++) {
         for (int sz = fromZ; sz <= toZ; sz++) {
            net.minecraft.world.level.chunk.ChunkAccess chunk = level.getChunkSource().getChunk(sx, sz, false);
            if (chunk instanceof net.minecraft.world.level.chunk.LevelChunk full) {
               for (int sy = fromY; sy <= toY; sy++) {
                  int index = full.getSectionIndexFromSectionY(sy);
                  if (index >= 0 && index < full.getSections().length) {
                     net.minecraft.world.level.chunk.LevelChunkSection section = full.getSections()[index];
                     if (section != null
                        && !section.hasOnlyAir()
                        && section.maybeHas(statex -> statex.getFluidState().is(net.minecraft.tags.FluidTags.WATER))) {
                        int baseX = net.minecraft.core.SectionPos.sectionToBlockCoord(sx);
                        int baseY = net.minecraft.core.SectionPos.sectionToBlockCoord(sy);
                        int baseZ = net.minecraft.core.SectionPos.sectionToBlockCoord(sz);

                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              for (int x = 0; x < 16; x++) {
                                 net.minecraft.world.level.material.FluidState fluid = section.getBlockState(x, y, z).getFluidState();
                                 if (fluid.is(net.minecraft.tags.FluidTags.WATER)) {
                                    cell.set(baseX + x, baseY + y, baseZ + z);
                                    if (Math.abs(cell.getX() - centre.getX()) <= 8
                                       && Math.abs(cell.getY() - centre.getY()) <= 8
                                       && Math.abs(cell.getZ() - centre.getZ()) <= 8
                                       && (
                                          level.getFluidTicks().hasScheduledTick(cell, net.minecraft.world.level.material.Fluids.WATER)
                                             || level.getFluidTicks().hasScheduledTick(cell, net.minecraft.world.level.material.Fluids.FLOWING_WATER)
                                       )
                                       && moves(level, cell, fluid)) {
                                       flowing.add(cell.immutable());
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (flowing.isEmpty()) {
         return NONE;
      } else {
         Map<Long, Byte> levels = new HashMap<>();
         List<net.minecraft.core.BlockPos> wave = new ArrayList<>();

         for (net.minecraft.core.BlockPos pos : flowing) {
            if (levels.put(pos.asLong(), (byte)0) == null) {
               wave.add(pos);
            }
         }

         spread(level, flowing, levels, wave);

         for (int step = 1; step <= 2 && !wave.isEmpty(); step++) {
            List<net.minecraft.core.BlockPos> next = new ArrayList<>();

            for (net.minecraft.core.BlockPos from : wave) {
               for (int ox = -1; ox <= 1; ox++) {
                  for (int oy = -1; oy <= 1; oy++) {
                     for (int oz = -1; oz <= 1; oz++) {
                        net.minecraft.core.BlockPos to = from.offset(ox, oy, oz);
                        long key = to.asLong();
                        if (!levels.containsKey(key)) {
                           net.minecraft.world.level.block.state.BlockState state = level.getBlockState(to);
                           if (state.getCollisionShape(level, to).isEmpty()) {
                              levels.put(key, (byte)step);
                              next.add(to);
                           }
                        }
                     }
                  }
               }
            }

            wave = next;
         }

         return new Flood(levels);
      }
   }

   private static void spread(net.minecraft.server.level.ServerLevel level, List<net.minecraft.core.BlockPos> flowing, Map<Long, Byte> levels, List<net.minecraft.core.BlockPos> wave) {
      List<Flood.Flow> frontier = new ArrayList<>();

      for (net.minecraft.core.BlockPos pos : flowing) {
         net.minecraft.world.level.material.FluidState fluid = level.getFluidState(pos);
         frontier.add(new Flood.Flow(pos, fluid.isSource() ? 8 : fluid.getAmount(), fluid.isSource()));
      }

      for (int step = 0; step < 8 && !frontier.isEmpty(); step++) {
         List<Flood.Flow> next = new ArrayList<>();
         Iterator var17 = frontier.iterator();

         label52:
         while (true) {
            if (var17.hasNext()) {
               Flood.Flow flow = (Flood.Flow)var17.next();
               net.minecraft.core.BlockPos below = flow.pos().below();
               boolean falls = holds(level, below);
               if (falls) {
                  reach(below, 8, levels, wave, next);
               }

               if (falls && !flow.source()) {
                  continue;
               }

               int left = flow.amount() - 1;
               if (left <= 0) {
                  continue;
               }

               Iterator var12 = net.minecraft.core.Direction.Plane.HORIZONTAL.iterator();

               while (true) {
                  if (!var12.hasNext()) {
                     continue label52;
                  }

                  net.minecraft.core.Direction side = (net.minecraft.core.Direction)var12.next();
                  net.minecraft.core.BlockPos aside = flow.pos().relative(side);
                  if (holds(level, aside)) {
                     reach(aside, left, levels, wave, next);
                  }
               }
            }

            frontier = next;
            break;
         }
      }
   }

   private static void reach(net.minecraft.core.BlockPos pos, int amount, Map<Long, Byte> levels, List<net.minecraft.core.BlockPos> wave, List<Flood.Flow> next) {
      if (!levels.containsKey(pos.asLong())) {
         levels.put(pos.asLong(), (byte)0);
         wave.add(pos);
         next.add(new Flood.Flow(pos, amount, false));
      }
   }

   private static boolean moves(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.FluidState fluid) {
      if (holds(level, pos.below())) {
         return true;
      } else if (!fluid.isSource() && fluid.getAmount() <= 1) {
         return false;
      } else {
         for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if (holds(level, pos.relative(side))) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean holds(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      return state.getFluidState().isEmpty() && state.canBeReplaced(net.minecraft.world.level.material.Fluids.WATER);
   }

   private record Flow(net.minecraft.core.BlockPos pos, int amount, boolean source) {
   }
}

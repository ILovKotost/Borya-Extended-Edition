package net.donila.friend.move;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;

public final class Terrain {
   private static final double FULL = 0.99;
   private static final double SHALLOW = 0.4;
   private static final double SIDEWAYS = 0.05;
   public static final int FALLING_STACK = 32;
   public static final double SLIPPERY = 0.61;
   private static final int CLIMB_COLUMN = 64;
   private static final int RANK_PLATE = 0;
   private static final int RANK_LEVER = 1;
   private static final int RANK_BUTTON = 2;
   private static final int RANK_NONE = 3;

   private Terrain() {
   }

   public static boolean passable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return passable(level, pos, level.getBlockState(pos));
   }

   public static boolean passable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      if (state.isAir()) {
         return true;
      } else if (state.is(net.minecraft.tags.BlockTags.CLIMBABLE)) {
         return true;
      } else if (burning(level, pos) || hurts(state)) {
         return false;
      } else if (litCampfire(state)) {
         return false;
      } else if (state.is(net.minecraft.world.level.block.Blocks.STONE_PRESSURE_PLATE) && tntBelow(level, pos)) {
         return false;
      } else if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
         return false;
      } else if (openableDoor(state)) {
         return true;
      } else {
         return openableGate(state) ? true : top(level, pos, state) < 0.99;
      }
   }

   public static boolean fits(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double height) {
      return fits(level, feet, height, level.getBlockState(feet));
   }

   public static boolean fits(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double height, net.minecraft.world.level.block.state.BlockState state) {
      return litCampfire(state) ? false : enters(level, feet, footHeight(level, feet, state) + height, state);
   }

   public static boolean litCampfire(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.CampfireBlock && (Boolean)state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT);
   }

   public static boolean enters(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double head) {
      return enters(level, feet, head, level.getBlockState(feet));
   }

   public static boolean enters(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double head, net.minecraft.world.level.block.state.BlockState feetState) {
      if (!passable(level, feet, feetState)) {
         return false;
      } else {
         for (int y = feet.getY() + 1; y < head; y++) {
            net.minecraft.core.BlockPos cell = new net.minecraft.core.BlockPos(feet.getX(), y, feet.getZ());
            net.minecraft.world.level.block.state.BlockState state = level.getBlockState(cell);
            if (hurts(state) || burning(level, cell)) {
               return false;
            }

            if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
               return false;
            }

            if (!openableDoor(state) && !state.is(net.minecraft.tags.BlockTags.CLIMBABLE) && bottom(level, cell, state) < head - y) {
               return false;
            }
         }

         return true;
      }
   }

   public static double footHeight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet) {
      return footHeight(level, feet, level.getBlockState(feet));
   }

   public static double footHeight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, net.minecraft.world.level.block.state.BlockState state) {
      double inside = top(level, feet, state);
      if (inside > 0.0 && inside < 0.99) {
         return feet.getY() + inside;
      } else {
         double under = top(level, feet.below());
         return under > 1.0 ? feet.getY() + (under - 1.0) : feet.getY();
      }
   }

   public static boolean supported(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet) {
      return supported(level, feet, level.getBlockState(feet));
   }

   public static boolean unknown(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.world.level.block.Blocks.BARRIER);
   }

   public static boolean supported(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, net.minecraft.world.level.block.state.BlockState state) {
      return holds(level, feet, state) && top(level, feet, state) < 0.99
         ? !drowned(level, feet, state)
         : holds(level, feet.below()) && top(level, feet.below()) >= 0.99;
   }

   private static boolean drowned(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, net.minecraft.world.level.block.state.BlockState state) {
      net.minecraft.core.BlockPos above = feet.above();
      net.minecraft.world.level.material.FluidState water = level.getFluidState(above);
      return !water.is(net.minecraft.tags.FluidTags.WATER) ? false : 1.0 + water.getHeight(level, above) - top(level, feet, state) > 0.4;
   }

   private static boolean holds(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return holds(level, pos, level.getBlockState(pos));
   }

   private static boolean holds(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      if (unknown(state)) {
         return false;
      } else if (state.isAir() || hurts(state) || burns(state)) {
         return false;
      } else if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
         return false;
      } else {
         return state.is(net.minecraft.tags.BlockTags.CLIMBABLE) ? false : top(level, pos, state) > 0.0;
      }
   }

   public static boolean clearBand(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos column, double low, double high) {
      for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); y++) {
         if (intrudes(level, new net.minecraft.core.BlockPos(column.getX(), y, column.getZ()), low, high)) {
            return false;
         }
      }

      return true;
   }

   public static boolean intrudes(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos cell, double low, double high) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(cell);
      if (state.isAir()) {
         return false;
      } else if (hurts(state) || burning(level, cell)) {
         return true;
      } else if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
         return true;
      } else {
         return state.is(net.minecraft.tags.BlockTags.CLIMBABLE)
            ? false
            : cell.getY() + bottom(level, cell, state) < high && cell.getY() + top(level, cell, state) > low;
      }
   }

   public static net.minecraft.core.BlockPos footing(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, double height) {
      for (int drop = 0; drop <= 2; drop++) {
         net.minecraft.core.BlockPos cell = pos.below(drop);
         if (standable(level, cell, height)) {
            return cell;
         }
      }

      return pos;
   }

   public static boolean standable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double height) {
      return standable(level, feet, height, level.getBlockState(feet));
   }

   public static boolean standable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double height, net.minecraft.world.level.block.state.BlockState state) {
      if (climbable(state) && !hanging(level, feet)) {
         return fits(level, feet, height, state);
      } else if (wet(state)) {
         return !wet(level, feet.above())
            ? fits(level, feet, height, state)
            : Moves.ВОДА_ЧИНИТЬ && подСтруёй(level, feet, state) && fits(level, feet, height, state);
      } else {
         return fits(level, feet, height, state) && supported(level, feet, state);
      }
   }

   public static boolean подСтруёй(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, net.minecraft.world.level.block.state.BlockState state) {
      net.minecraft.world.level.material.FluidState тут = state.getFluidState();
      if (тут.is(net.minecraft.tags.FluidTags.WATER) && !тут.isSource()) {
         net.minecraft.world.level.material.FluidState над = level.getFluidState(feet.above());
         if (над.is(net.minecraft.tags.FluidTags.WATER) && !над.isSource()) {
            net.minecraft.core.BlockPos низ = feet.below();
            net.minecraft.world.level.block.state.BlockState пол = level.getBlockState(низ);
            return !wet(пол) && holds(level, низ, пол) && top(level, низ, пол) >= 0.99;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean wet(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);
   }

   public static boolean wet(net.minecraft.world.level.block.state.BlockState state) {
      return state.getFluidState().is(net.minecraft.tags.FluidTags.WATER);
   }

   public static boolean flowing(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.phys.Vec3 flow = sweep(level, pos);
      return flow.x * flow.x + flow.z * flow.z > 0.0025000000000000005;
   }

   public static net.minecraft.world.phys.Vec3 sweep(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.material.FluidState fluid = level.getFluidState(pos);
      if (fluid.is(net.minecraft.tags.FluidTags.WATER) && !fluid.isSource()) {
         net.minecraft.world.phys.Vec3 flow = fluid.getFlow(level, pos);
         return new net.minecraft.world.phys.Vec3(flow.x, 0.0, flow.z);
      } else {
         return net.minecraft.world.phys.Vec3.ZERO;
      }
   }

   public static boolean burning(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return level.getFluidState(pos).is(net.minecraft.tags.FluidTags.LAVA);
   }

   public static boolean surface(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return wet(level, pos) && !wet(level, pos.above());
   }

   public static boolean pocket(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet) {
      if (!(level.getBlockState(feet).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
         return false;
      } else if (wet(level, feet.above(2))) {
         return true;
      } else {
         int around = 0;

         for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if (wet(level, feet.relative(side))) {
               around++;
            }
         }

         return around >= 3;
      }
   }

   public static boolean natural(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.tags.BlockTags.DIRT)
         || state.is(net.minecraft.tags.BlockTags.SAND)
         || state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
         || state.is(net.minecraft.tags.BlockTags.BASE_STONE_NETHER)
         || state.is(net.minecraft.tags.BlockTags.LEAVES)
         || state.is(net.minecraft.tags.BlockTags.SNOW)
         || state.is(net.minecraft.world.level.block.Blocks.GRAVEL)
         || state.is(net.minecraft.world.level.block.Blocks.CLAY);
   }

   public static boolean leaky(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      if (state.is(net.minecraft.world.level.block.Blocks.ICE) || state.getBlock() instanceof net.minecraft.world.level.block.InfestedBlock) {
         return true;
      } else if (sides(level, pos)) {
         return true;
      } else {
         net.minecraft.core.BlockPos up = pos.above();

         for (int i = 0; i < 32 && level.getBlockState(up).getBlock() instanceof net.minecraft.world.level.block.FallingBlock; i++) {
            if (sides(level, up)) {
               return true;
            }

            up = up.above();
         }

         if (!(level.getBlockState(up).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
            return leaks(level, up, true);
         } else {
            net.minecraft.core.BlockPos top = up.above();
            return sides(level, up) || sides(level, top) || leaks(level, top.above(), true);
         }
      }
   }

   private static boolean sides(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return leaks(level, pos.east(), false)
         || leaks(level, pos.west(), false)
         || leaks(level, pos.south(), false)
         || leaks(level, pos.north(), false);
   }

   private static boolean leaks(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, boolean above) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (!above && state.getBlock() instanceof net.minecraft.world.level.block.FallingBlock && net.minecraft.world.level.block.FallingBlock.isFree(level.getBlockState(pos.below()))) {
         return true;
      } else {
         net.minecraft.world.level.material.FluidState fluid = state.getFluidState();
         if (fluid.isEmpty()) {
            return false;
         } else {
            return !above && !fluid.isSource() ? level.getFluidState(pos.below()).isEmpty() : true;
         }
      }
   }

   public static boolean climbable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return climbable(level.getBlockState(pos));
   }

   public static boolean slippery(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet) {
      return level.getBlockState(feet.below()).getBlock().getFriction() > 0.61;
   }

   public static boolean climbable(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.tags.BlockTags.CLIMBABLE);
   }

   public static boolean climbTop(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return climbSafe(level, pos) && !climbable(level, pos.above());
   }

   public static boolean climbFoot(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return climbSafe(level, pos) && !climbable(level, pos.below());
   }

   public static boolean climbSafe(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return climbable(level, pos) && !hanging(level, pos);
   }

   public static boolean hanging(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.core.BlockPos foot = pos;

      for (int i = 0; i < 64 && climbable(level, foot.below()); i++) {
         foot = foot.below();
      }

      for (int depth = 0; depth <= 3; depth++) {
         net.minecraft.core.BlockPos feet = foot.below(depth);
         net.minecraft.world.level.block.state.BlockState state = level.getBlockState(feet);
         if (wet(state) || supported(level, feet, state)) {
            return false;
         }
      }

      return true;
   }

   public static net.minecraft.core.BlockPos support(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet) {
      return holds(level, feet) ? feet : feet.below();
   }

   public static double edgeHeight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction from) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return 0.0;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return 0.0;
         } else {
            double highest = 0.0;
            boolean reaches = false;

            for (net.minecraft.world.phys.AABB box : shape.toAabbs()) {
               if (touches(box, from)) {
                  reaches = true;
                  highest = Math.max(highest, box.maxY);
               }
            }

            return reaches ? highest : shape.max(net.minecraft.core.Direction.Axis.Y);
         }
      }
   }

   public static double supportReach(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, double ux, double uz, double top) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return 0.0;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return 0.0;
         } else {
            double furthest = 0.0;

            for (net.minecraft.world.phys.AABB box : shape.toAabbs()) {
               if (!(box.maxY < top - 1.0E-4)) {
                  double x = (ux > 0.0 ? box.maxX : box.minX) - 0.5;
                  double z = (uz > 0.0 ? box.maxZ : box.minZ) - 0.5;
                  furthest = Math.max(furthest, x * ux + z * uz);
               }
            }

            return furthest;
         }
      }
   }

   public static double footingReach(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos feet, double ux, double uz) {
      net.minecraft.core.BlockPos stands = support(level, feet);
      double top = footHeight(level, feet) - stands.getY();
      return supportReach(level, stands, ux, uz, top);
   }

   public static double supportReach(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, double ux, double uz) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return 0.0;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? 0.0 : supportReach(level, pos, ux, uz, shape.max(net.minecraft.core.Direction.Axis.Y));
      }
   }

   private static boolean touches(net.minecraft.world.phys.AABB box, net.minecraft.core.Direction side) {
      double edge = 1.0E-4;

      return switch (side) {
         case NORTH -> box.minZ <= edge;
         case SOUTH -> box.maxZ >= 1.0 - edge;
         case WEST -> box.minX <= edge;
         case EAST -> box.maxX >= 1.0 - edge;
         default -> true;
      };
   }

   static double top(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return top(level, pos, level.getBlockState(pos));
   }

   private static double top(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      if (state.isAir()) {
         return 0.0;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? 0.0 : shape.max(net.minecraft.core.Direction.Axis.Y);
      }
   }

   private static double bottom(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      if (state.isAir()) {
         return Double.MAX_VALUE;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         return shape.isEmpty() ? Double.MAX_VALUE : shape.min(net.minecraft.core.Direction.Axis.Y);
      }
   }

   public static boolean openableDoor(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && net.minecraft.world.level.block.DoorBlock.isWoodenDoor(state);
   }

   public static boolean door(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      return level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.DoorBlock;
   }

   public static boolean openableGate(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock;
   }

   public static boolean shutGate(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      return openableGate(state) && !(Boolean)state.getValue(net.minecraft.world.level.block.FenceGateBlock.OPEN);
   }

   public static net.minecraft.core.BlockPos mechPos(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos door, net.minecraft.core.BlockPos from) {
      if (!door(level, door)) {
         return null;
      } else {
         net.minecraft.core.BlockPos found = null;
         int best = 3;

         for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (dx != 0 || dz != 0) {
                     net.minecraft.core.BlockPos cell = door.offset(dx, dy, dz);
                     if (onSide(cell, from)) {
                        int rank = rank(level.getBlockState(cell));
                        if ((rank != 0 || cell.equals(from)) && rank < best) {
                           best = rank;
                           found = cell;
                        }
                     }
                  }
               }
            }
         }

         return found;
      }
   }

   private static int rank(net.minecraft.world.level.block.state.BlockState state) {
      if (state.getBlock() instanceof net.minecraft.world.level.block.BasePressurePlateBlock) {
         return 0;
      } else if (state.getBlock() instanceof net.minecraft.world.level.block.LeverBlock) {
         return 1;
      } else {
         return state.getBlock() instanceof net.minecraft.world.level.block.ButtonBlock ? 2 : 3;
      }
   }

   public static boolean tntBelow(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos plate) {
      for (int dy = 1; dy <= 3; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (level.getBlockState(plate.offset(dx, -dy, dz)).is(net.minecraft.world.level.block.Blocks.TNT)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean plate(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.BasePressurePlateBlock;
   }

   private static boolean onSide(net.minecraft.core.BlockPos mech, net.minecraft.core.BlockPos from) {
      int dy = mech.getY() - from.getY();
      return Math.abs(mech.getX() - from.getX()) <= 1 && Math.abs(mech.getZ() - from.getZ()) <= 1 && dy >= 0 && dy <= 1;
   }

   public static boolean mechNear(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos door) {
      if (!door(level, door)) {
         return false;
      } else {
         for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if ((dx != 0 || dz != 0) && mechanism(level.getBlockState(door.offset(dx, dy, dz)))) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static boolean mechanism(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.BasePressurePlateBlock || state.getBlock() instanceof net.minecraft.world.level.block.ButtonBlock || state.getBlock() instanceof net.minecraft.world.level.block.LeverBlock;
   }

   public static net.minecraft.core.BlockPos doorTwin(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (!(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
         return null;
      } else {
         return state.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? pos.above() : pos.below();
      }
   }

   public static boolean shut(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && !(Boolean)state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);
   }

   public static boolean doorBars(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos cell, net.minecraft.core.Direction side, boolean entering, double width) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(cell);
      if (!(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
         return false;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, cell);
         if (shape.isEmpty()) {
            return false;
         } else {
            double half = width / 2.0;
            net.minecraft.core.Direction.Axis aside = side.getClockWise().getAxis();
            if (!(shape.max(aside) <= 0.5 - half) && !(shape.min(aside) >= 0.5 + half)) {
               net.minecraft.core.Direction.Axis along = side.getAxis();
               boolean forward = side.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE;
               boolean low = entering == forward;
               double from = low ? 0.0 : 0.5 - half;
               double to = low ? 0.5 + half : 1.0;
               return shape.max(along) > from && shape.min(along) < to;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean narrow(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return false;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return false;
         } else {
            double wide = shape.max(net.minecraft.core.Direction.Axis.X) - shape.min(net.minecraft.core.Direction.Axis.X);
            double deep = shape.max(net.minecraft.core.Direction.Axis.Z) - shape.min(net.minecraft.core.Direction.Axis.Z);
            return Math.min(wide, deep) < 0.5;
         }
      }
   }

   public static boolean uneven(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
      if (state.isAir()) {
         return false;
      } else {
         net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(level, pos);
         if (shape.isEmpty()) {
            return false;
         } else {
            double high = shape.max(net.minecraft.core.Direction.Axis.Y);

            for (net.minecraft.world.phys.AABB part : shape.toAabbs()) {
               if (part.maxY < high - 1.0E-6) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private static boolean hurts(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.world.level.block.Blocks.COBWEB)
         || state.is(net.minecraft.world.level.block.Blocks.BIG_DRIPLEAF)
         || state.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH)
         || state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)
         || state.is(net.minecraft.world.level.block.Blocks.FIRE)
         || state.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)
         || state.is(net.minecraft.world.level.block.Blocks.END_PORTAL)
         || state.is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)
         || state.is(net.minecraft.world.level.block.Blocks.BUBBLE_COLUMN)
         || state.is(net.minecraft.world.level.block.Blocks.POINTED_DRIPSTONE);
   }

   public static boolean ранит(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos cell) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(cell);
      return !state.isAir() && (hurts(state) || burning(level, cell));
   }

   private static boolean burns(net.minecraft.world.level.block.state.BlockState state) {
      return state.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
         || state.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
         || state.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE)
         || state.is(net.minecraft.world.level.block.Blocks.CACTUS)
         || state.is(net.minecraft.world.level.block.Blocks.HONEY_BLOCK);
   }
}

package net.donila.friend.box;

import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class Box {
   private Box() {
   }

   public static net.minecraft.world.Container at(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where) {
      if (trapped(level, where)) {
         return null;
      } else {
         net.minecraft.world.level.block.state.BlockState state = level.getBlockState(where);
         if (state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock chest) {
            return net.minecraft.world.level.block.ChestBlock.getContainer(chest, state, level, where, true);
         } else {
            return level.getBlockEntity(where) instanceof net.minecraft.world.Container box ? box : null;
         }
      }
   }

   public static boolean trapped(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where) {
      return level.getBlockState(where).getBlock() instanceof net.minecraft.world.level.block.TrappedChestBlock;
   }

   public static boolean visible(net.minecraft.world.level.Level level, net.minecraft.world.phys.Vec3 eyes, net.minecraft.core.BlockPos where) {
      net.minecraft.world.phys.BlockHitResult hit = level.clip(
         new net.minecraft.world.level.ClipContext(eyes, net.minecraft.world.phys.Vec3.atCenterOf(where), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())
      );
      return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS || hit.getBlockPos().equals(where);
   }

   public static int moveOne(net.minecraft.world.Container from, net.minecraft.world.Container into, Predicate<net.minecraft.world.item.ItemStack> fits) {
      if (from != null && into != null) {
         for (int slot = 0; slot < from.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = from.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               int was = stack.getCount();
               int left = fit(into, stack.copyWithCount(was));
               int went = was - left;
               if (went != 0) {
                  stack.shrink(went);
                  from.setItem(slot, stack.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : stack);
                  from.setChanged();
                  into.setChanged();
                  return went;
               }
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   public static void open(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where) {
      lid(level, where, true);
   }

   public static void close(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where) {
      lid(level, where, false);
   }

   private static void lid(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where, boolean open) {
      net.minecraft.world.level.block.state.BlockState state = level.getBlockState(where);
      if (state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock) {
         level.blockEvent(where, state.getBlock(), 1, open ? 1 : 0);
         net.minecraft.core.Direction other = net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state);
         if (state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CHEST_TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE) {
            net.minecraft.core.BlockPos half = where.relative(other);
            level.blockEvent(half, level.getBlockState(half).getBlock(), 1, open ? 1 : 0);
         }

         sound(level, where, open ? net.minecraft.sounds.SoundEvents.CHEST_OPEN : net.minecraft.sounds.SoundEvents.CHEST_CLOSE);
      } else {
         if (state.getBlock() instanceof net.minecraft.world.level.block.BarrelBlock) {
            sound(level, where, open ? net.minecraft.sounds.SoundEvents.BARREL_OPEN : net.minecraft.sounds.SoundEvents.BARREL_CLOSE);
         }
      }
   }

   private static void sound(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos where, net.minecraft.sounds.SoundEvent what) {
      level.playSound(
         null,
         where.getX() + 0.5,
         where.getY() + 0.5,
         where.getZ() + 0.5,
         what,
         net.minecraft.sounds.SoundSource.BLOCKS,
         0.5F,
         level.getRandom().nextFloat() * 0.1F + 0.9F
      );
   }

   public static int count(net.minecraft.world.Container box, Predicate<net.minecraft.world.item.ItemStack> fits) {
      if (box == null) {
         return 0;
      } else {
         int total = 0;

         for (int slot = 0; slot < box.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = box.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               total += stack.getCount();
            }
         }

         return total;
      }
   }

   public static boolean has(net.minecraft.world.Container box, Predicate<net.minecraft.world.item.ItemStack> fits) {
      if (box == null) {
         return false;
      } else {
         for (int slot = 0; slot < box.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = box.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               return true;
            }
         }

         return false;
      }
   }

   public static int move(net.minecraft.world.Container from, net.minecraft.world.Container into, Predicate<net.minecraft.world.item.ItemStack> fits, int howMany) {
      if (from != null && into != null && howMany > 0) {
         int moved = 0;

         for (int slot = 0; slot < from.getContainerSize() && moved < howMany; slot++) {
            net.minecraft.world.item.ItemStack stack = from.getItem(slot);
            if (!stack.isEmpty() && fits.test(stack)) {
               int want = Math.min(stack.getCount(), howMany - moved);
               net.minecraft.world.item.ItemStack part = stack.copyWithCount(want);
               int left = fit(into, part);
               int went = want - left;
               if (went == 0) {
                  break;
               }

               stack.shrink(went);
               if (stack.isEmpty()) {
                  from.setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
               } else {
                  from.setItem(slot, stack);
               }

               moved += went;
            }
         }

         if (moved > 0) {
            from.setChanged();
            into.setChanged();
         }

         return moved;
      } else {
         return 0;
      }
   }

   private static int fit(net.minecraft.world.Container into, net.minecraft.world.item.ItemStack stack) {
      int left = stack.getCount();

      for (int slot = 0; slot < into.getContainerSize() && left > 0; slot++) {
         net.minecraft.world.item.ItemStack there = into.getItem(slot);
         if (!there.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(there, stack)) {
            int room = Math.min(there.getMaxStackSize(), into.getMaxStackSize()) - there.getCount();
            if (room > 0) {
               int put = Math.min(room, left);
               there.grow(put);
               into.setItem(slot, there);
               left -= put;
            }
         }
      }

      for (int slotx = 0; slotx < into.getContainerSize() && left > 0; slotx++) {
         if (into.getItem(slotx).isEmpty()) {
            net.minecraft.world.item.ItemStack part = stack.copyWithCount(1);
            if (into.canPlaceItem(slotx, part)) {
               int put = Math.min(Math.min(stack.getMaxStackSize(), into.getMaxStackSize()), left);
               into.setItem(slotx, stack.copyWithCount(put));
               left -= put;
            }
         }
      }

      return left;
   }
}

package net.donila.friend.move;

import net.donila.friend.item.Чары;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.Holder;

public final class Breaking {
   private static final double WITH_TOOL = 30.0;
   private static final double WITHOUT_TOOL = 100.0;

   private Breaking() {
   }

   public static double ticks(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack tool) {
      return ticks(level, pos, state, tool, 0.0, 1.0, true);
   }

   public static double ticks(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.LivingEntity holder) {
      return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), holder.onGround());
   }

   public static double ticksКакНаЗемле(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.LivingEntity holder) {
      return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), true);
   }

   public static double mining(net.minecraft.world.entity.LivingEntity holder) {
      return value(holder, net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY, 0.0);
   }

   public static double haste(net.minecraft.world.entity.LivingEntity holder) {
      return value(holder, net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_BREAK_SPEED, 1.0);
   }

   private static double value(net.minecraft.world.entity.LivingEntity holder, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what, double fallback) {
      net.minecraft.world.entity.ai.attributes.AttributeInstance instance = holder.getAttribute(what);
      return instance == null ? fallback : instance.getValue();
   }

   public static double ticks(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack tool, double efficiency, double haste, boolean onGround) {
      if (state.isAir()) {
         return 0.0;
      } else if (state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock || Hatches.hatch(state)) {
         return 1000000.0;
      } else {
         double hardness = state.getDestroySpeed(level, pos);
         if (hardness < 0.0) {
            return 1000000.0;
         } else if (hardness == 0.0) {
            return 0.0;
         } else {
            double per = perHardness(state, tool, efficiency, haste, onGround);
            return per >= 1000000.0 ? 1000000.0 : hardness * per;
         }
      }
   }

   public static double perHardness(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack tool, double efficiency, double haste, boolean onGround) {
      double speed = tool.isEmpty() ? 1.0 : tool.getDestroySpeed(state);
      if (speed > 1.0) {
         speed += Чары.эффективность(tool);
      }

      speed *= haste;
      if (!onGround) {
         speed /= 5.0;
      }

      return speed <= 0.0 ? 1000000.0 : divisor(state, tool) / speed;
   }

   private static double divisor(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack tool) {
      if (!state.requiresCorrectToolForDrops()) {
         return 30.0;
      } else {
         return !tool.isEmpty() && tool.isCorrectToolForDrops(state) ? 30.0 : 100.0;
      }
   }

   public static boolean сДобычей(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack tool) {
      return !state.requiresCorrectToolForDrops() || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
   }

   public static boolean лучшеДляДобычи(boolean сДобычейНовой, double ценаНовой, boolean сДобычейВыбранной, double цена) {
      return сДобычейНовой != сДобычейВыбранной ? сДобычейНовой : ценаНовой < цена;
   }

   public static boolean breakable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      return !state.isAir() && !Hatches.hatch(state) && !(state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) && state.getDestroySpeed(level, pos) >= 0.0;
   }
}

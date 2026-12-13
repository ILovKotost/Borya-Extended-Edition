package net.donila.friend.move;

import java.util.Set;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class Carved implements net.minecraft.world.level.BlockGetter {
   private final net.minecraft.world.level.BlockGetter under;
   private final Set<net.minecraft.core.BlockPos> gone;
   private final Set<net.minecraft.core.BlockPos> laid;
   private final net.minecraft.world.level.block.state.BlockState brick;
   private final Set<net.minecraft.core.BlockPos> drained;

   public Carved(net.minecraft.world.level.BlockGetter under, Set<net.minecraft.core.BlockPos> gone) {
      this(under, gone, Set.of(), null);
   }

   Carved(net.minecraft.world.level.BlockGetter under, Set<net.minecraft.core.BlockPos> gone, Set<net.minecraft.core.BlockPos> laid, net.minecraft.world.level.block.state.BlockState brick) {
      this(under, gone, laid, brick, Set.of());
   }

   Carved(net.minecraft.world.level.BlockGetter under, Set<net.minecraft.core.BlockPos> gone, Set<net.minecraft.core.BlockPos> laid, net.minecraft.world.level.block.state.BlockState brick, Set<net.minecraft.core.BlockPos> drained) {
      this.under = under;
      this.gone = gone;
      this.laid = laid;
      this.brick = brick;
      this.drained = drained;
   }

   public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return this.brick;
      } else if (!this.drained.isEmpty() && this.drained.contains(pos)) {
         return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
      } else if (this.gone.contains(pos)) {
         return this.soaked(pos) ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
      } else {
         return this.under.getBlockState(pos);
      }
   }

   private boolean soaked(net.minecraft.core.BlockPos pos) {
      return this.under.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER);
   }

   public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return this.brick.getFluidState();
      } else if (!this.drained.isEmpty() && this.drained.contains(pos)) {
         return net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
      } else if (this.gone.contains(pos)) {
         return this.soaked(pos) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : net.minecraft.world.level.material.Fluids.EMPTY.defaultFluidState();
      } else {
         return this.under.getFluidState(pos);
      }
   }

   public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) {
      if (!this.laid.isEmpty() && this.laid.contains(pos)) {
         return null;
      } else {
         return this.gone.contains(pos) ? null : this.under.getBlockEntity(pos);
      }
   }

   public int getHeight() {
      return this.under.getHeight();
   }

   public int getMinY() {
      return this.under.getMinY();
   }
}

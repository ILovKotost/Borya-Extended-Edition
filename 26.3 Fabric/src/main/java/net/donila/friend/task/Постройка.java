package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public final class Постройка {
   static final int ПОМНИТ = 512;
   private final List<net.minecraft.core.BlockPos> блоки = new ArrayList<>();

   public void положил(net.minecraft.core.BlockPos где) {
      this.блоки.remove(где);
      this.блоки.add(где.immutable());

      while (this.блоки.size() > 512) {
         this.блоки.remove(0);
      }
   }

   public List<net.minecraft.core.BlockPos> блоки() {
      return Collections.unmodifiableList(this.блоки);
   }

   void забыть(net.minecraft.core.BlockPos где) {
      this.блоки.remove(где);
   }

   static boolean стоит(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
      return s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE) || s.is(net.minecraft.world.level.block.Blocks.DIRT);
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      long[] всё = new long[this.блоки.size()];

      for (int i = 0; i < всё.length; i++) {
         всё[i] = this.блоки.get(i).asLong();
      }

      tag.putLongArray("Постройка", всё);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      this.блоки.clear();

      for (long где : tag.getLongArray("Постройка").orElse(new long[0])) {
         this.блоки.add(net.minecraft.core.BlockPos.of(где));
      }
   }
}

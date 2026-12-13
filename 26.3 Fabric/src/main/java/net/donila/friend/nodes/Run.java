package net.donila.friend.nodes;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class Run {
   BoryaEntity who;
   net.minecraft.server.level.ServerLevel level;
   net.minecraft.core.BlockPos chest;
   net.minecraft.world.entity.player.Player player;
   net.minecraft.world.entity.Entity lookAt;
   net.minecraft.world.item.ItemStack gift = net.minecraft.world.item.ItemStack.EMPTY;
   net.minecraft.world.entity.player.Player giver;

   void bind(BoryaEntity who) {
      this.who = who;
      this.level = who.level() instanceof net.minecraft.server.level.ServerLevel server ? server : null;
   }

   void forget() {
      this.chest = null;
      this.player = null;
      this.lookAt = null;
      this.gift = net.minecraft.world.item.ItemStack.EMPTY;
      this.giver = null;
   }

   public BoryaEntity who() {
      return this.who;
   }

   public net.minecraft.server.level.ServerLevel level() {
      return this.level;
   }

   public net.minecraft.core.BlockPos chest() {
      return this.chest;
   }

   public net.minecraft.world.entity.player.Player player() {
      return this.player;
   }

   public net.minecraft.world.item.ItemStack gift() {
      return this.gift;
   }

   public net.minecraft.world.entity.player.Player giver() {
      return this.giver;
   }

   public void gift(net.minecraft.world.item.ItemStack what) {
      this.gift(what, null);
   }

   public void gift(net.minecraft.world.item.ItemStack what, net.minecraft.world.entity.player.Player from) {
      this.gift = what == null ? net.minecraft.world.item.ItemStack.EMPTY : what;
      this.giver = from;
   }
}

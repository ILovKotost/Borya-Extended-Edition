package net.donila.friend.place;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.server.level.ServerLevel;

public final class Watch {
   private static final List<Watch.Pending> waiting = new ArrayList<>();

   private Watch() {
   }

   public static void register() {
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, level, hand, hit) -> {
         if (!level.isClientSide() && level instanceof net.minecraft.server.level.ServerLevel server) {
            net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
            if (held.getItem() instanceof net.minecraft.world.item.BlockItem item && item.getBlock() instanceof net.minecraft.world.level.block.EntityBlock) {
               watch(server, hit.getBlockPos(), player);
               watch(server, hit.getBlockPos().relative(hit.getDirection()), player);
               return net.minecraft.world.InteractionResult.PASS;
            } else {
               return net.minecraft.world.InteractionResult.PASS;
            }
         } else {
            return net.minecraft.world.InteractionResult.PASS;
         }
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> look());
   }

   private static void watch(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos where, net.minecraft.world.entity.player.Player who) {
      if (box(level, where) == null) {
         waiting.add(new Watch.Pending(level, where.immutable(), who));
      }
   }

   private static void look() {
      if (!waiting.isEmpty()) {
         for (Watch.Pending one : waiting) {
            if (box(one.level(), one.where()) != null) {
               Book.of(one.level()).own(one.where(), Book.Whose.OWN);
               McFriend.LOGGER.info("Места: {} поставил ящик в {} — теперь он хозяйский", one.who().getName().getString(), one.where().toShortString());
            }
         }

         waiting.clear();
      }
   }

   private static net.minecraft.world.Container box(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos where) {
      return level.getBlockEntity(where) instanceof net.minecraft.world.Container container ? container : null;
   }

   private record Pending(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos where, net.minecraft.world.entity.player.Player who) {
   }
}

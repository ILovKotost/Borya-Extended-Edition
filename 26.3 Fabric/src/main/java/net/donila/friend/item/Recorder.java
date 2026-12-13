package net.donila.friend.item;

import net.donila.friend.McFriend;
import net.donila.friend.debug.TraceMode;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item.Properties;

public class Recorder extends net.minecraft.world.item.Item {
   private static boolean writing;

   public Recorder(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide()) {
         toggle(player);
      }

      return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      net.minecraft.world.entity.player.Player player = context.getPlayer();
      if (!context.getLevel().isClientSide() && player != null) {
         toggle(player);
      }

      return net.minecraft.world.InteractionResult.SUCCESS;
   }

   private static void toggle(net.minecraft.world.entity.player.Player player) {
      writing = !writing;
      String line = writing ? "самописец: пишу каждый тик — иди и прыгай" : "самописец: остановлен, итог в логе";
      McFriend.LOGGER.info(line);
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(line));
      if (player instanceof net.minecraft.server.level.ServerPlayer server) {
         ServerPlayNetworking.send(server, new TraceMode(writing));
      }
   }
}

package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Surface;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item.Properties;

public class Exit extends net.minecraft.world.item.Item {
   private static final double SEARCH = 256.0;

   public Exit(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (level.isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
      } else {
         List<WalkerEntity> walkers = level.getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate(256.0));
         if (walkers.isEmpty()) {
            say(player, "Ходока рядом нет");
            return net.minecraft.world.InteractionResult.FAIL;
         } else {
            walkers.sort(Comparator.comparingDouble(player::distanceToSqr));
            WalkerEntity walker = walkers.get(0);
            net.minecraft.core.BlockPos where = walker.blockPosition();
            if (Surface.outside((net.minecraft.server.level.ServerLevel)level, where)) {
               say(player, "Он и так под открытым небом");
               return net.minecraft.world.InteractionResult.FAIL;
            } else {
               Surface.Exit exit = Surface.near((net.minecraft.server.level.ServerLevel)level, where);
               if (exit != null) {
                  go(walker, player, where, exit);
                  return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
               } else {
                  say(player, "Рядом выхода нет — ищу сушу по карте мира…");
                  Surface.farLater((net.minecraft.server.level.ServerLevel)level, where).thenAcceptAsync(far -> {
                     if (walker.isAlive() && !player.isRemoved()) {
                        if (far == null) {
                           say(player, "Выхода наверх не нашёл даже по карте мира — вокруг вода");
                        } else {
                           go(walker, player, where, far);
                        }
                     }
                  }, ((net.minecraft.server.level.ServerLevel)level).getServer());
                  return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
               }
            }
         }
      }
   }

   private static void go(WalkerEntity walker, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos where, Surface.Exit exit) {
      net.minecraft.core.BlockPos top = exit.feet();
      walker.sendTo(top, player);
      say(player, "Наверх, до " + top.toShortString() + " (" + (top.getY() - where.getY()) + " блоков вверх, " + exit.how() + ")");
   }

   private static void say(net.minecraft.world.entity.player.Player player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[выход] " + text));
   }
}

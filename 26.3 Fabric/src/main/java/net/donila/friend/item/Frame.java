package net.donila.friend.item;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.Cut;
import net.donila.friend.move.Moves;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item.Properties;

public class Frame extends net.minecraft.world.item.Item {
   private static final Map<UUID, net.minecraft.core.BlockPos[]> BOXES = new HashMap<>();

   public Frame(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      net.minecraft.world.entity.player.Player player = context.getPlayer();
      if (!context.getLevel().isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer server) {
         if (player.isShiftKeyDown()) {
            BOXES.remove(player.getUUID());
            show(server);
            say(server, "выделение сброшено");
            return net.minecraft.world.InteractionResult.CONSUME;
         } else {
            net.minecraft.core.BlockPos[] box = BOXES.computeIfAbsent(player.getUUID(), key -> new net.minecraft.core.BlockPos[2]);
            net.minecraft.core.BlockPos at = context.getClickedPos();
            if (box[0] != null && box[1] == null) {
               box[1] = at;
               say(server, String.format("угол B: %s · коробка %s", at.toShortString(), size(box[0], box[1])));
            } else {
               box[0] = at;
               box[1] = null;
               say(server, "угол A: " + at.toShortString());
            }

            show(server);
            return net.minecraft.world.InteractionResult.CONSUME;
         }
      } else {
         return net.minecraft.world.InteractionResult.SUCCESS;
      }
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer server) {
         this.save(server);
         return net.minecraft.world.InteractionResult.CONSUME.heldItemTransformedTo(held);
      } else {
         return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
      }
   }

   private void save(net.minecraft.server.level.ServerPlayer player) {
      net.minecraft.core.BlockPos[] box = BOXES.get(player.getUUID());
      if (box != null && box[0] != null && box[1] != null) {
         net.minecraft.core.BlockPos[] pair = ModItems.Wand.lastPair(player);
         if (pair == null) {
            say(player, "сперва проложи маршрут Указкой: шифт-тычок начало, шифт-тычок конец");
         } else {
            long cells = Cut.cells(box[0], box[1]);
            if (cells > 2000000L) {
               say(player, String.format("коробка великовата: %d клеток, больше %d нельзя", cells, 2000000L));
            } else if (inside(box, pair[0]) && inside(box, pair[1])) {
               Moves.Body body = ModItems.Wand.bodyFor(player, true);
               String tool = player.getOffhandItem().isEmpty() ? "" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).toString();
               String name = "срез-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd-HH-mm-ss"));

               try {
                  Cut.Done done = Cut.write(player.level(), box[0], box[1], pair[0], pair[1], body, tool, name);
                  say(player, String.format("записано: %s · %d блоков из %d клеток", done.name(), done.blocks(), done.cells()));
                  McFriend.LOGGER
                     .info(
                        "Рамка: записан срез {} — {} блоков, коробка {} клеток, начало {}, цель {}",
                        new Object[]{done.name(), done.blocks(), done.cells(), pair[0].toShortString(), pair[1].toShortString()}
                     );
               } catch (IOException var10) {
                  say(player, "не записалось: " + var10.getMessage());
                  McFriend.LOGGER.warn("Рамка: не записалось", var10);
               }
            } else {
               say(player, "начало или цель вне рамки — расширь её");
            }
         }
      } else {
         say(player, "сперва обведи область: два тычка по блокам");
      }
   }

   private static boolean inside(net.minecraft.core.BlockPos[] box, net.minecraft.core.BlockPos at) {
      return at.getX() >= Math.min(box[0].getX(), box[1].getX())
         && at.getX() <= Math.max(box[0].getX(), box[1].getX())
         && at.getY() >= Math.min(box[0].getY(), box[1].getY())
         && at.getY() <= Math.max(box[0].getY(), box[1].getY())
         && at.getZ() >= Math.min(box[0].getZ(), box[1].getZ())
         && at.getZ() <= Math.max(box[0].getZ(), box[1].getZ());
   }

   private static String size(net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b) {
      return String.format(
         "%d×%d×%d = %d клеток",
         Math.abs(a.getX() - b.getX()) + 1,
         Math.abs(a.getY() - b.getY()) + 1,
         Math.abs(a.getZ() - b.getZ()) + 1,
         Cut.cells(a, b)
      );
   }

   private static void show(net.minecraft.server.level.ServerPlayer player) {
      net.minecraft.core.BlockPos[] box = BOXES.get(player.getUUID());
      BoxReport report = box == null
         ? BoxReport.none()
         : new BoxReport(box[0] != null, box[0] == null ? net.minecraft.core.BlockPos.ZERO : box[0], box[1] != null, box[1] == null ? net.minecraft.core.BlockPos.ZERO : box[1]);
      ServerPlayNetworking.send(player, report);
   }

   private static void say(net.minecraft.server.level.ServerPlayer player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[рамка] " + text));
   }
}

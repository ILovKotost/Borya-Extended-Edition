package net.donila.friend.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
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
import net.minecraft.world.item.Item.Properties;

public class Gauge extends net.minecraft.world.item.Item {
   private static final Map<UUID, net.minecraft.core.BlockPos> STARTS = new HashMap<>();
   private static final Map<UUID, net.minecraft.core.BlockPos> FINISHES = new HashMap<>();

   public Gauge(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      if (context.getLevel().isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS;
      } else if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player) {
         net.minecraft.core.BlockPos var4 = Terrain.footing(context.getLevel(), context.getClickedPos().relative(context.getClickedFace()), 1.8);
         return player.isShiftKeyDown() ? this.begin(player) : this.mark(player, var4);
      } else {
         return net.minecraft.world.InteractionResult.PASS;
      }
   }

   private net.minecraft.world.InteractionResult mark(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos spot) {
      UUID id = player.getUUID();
      if (STARTS.get(id) == null) {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(player, "Старт: " + spot.toShortString() + ". Теперь ткни в конец");
         return net.minecraft.world.InteractionResult.CONSUME;
      } else if (FINISHES.get(id) == null) {
         FINISHES.put(id, spot);
         double length = Math.sqrt(STARTS.get(id).distSqr(spot));
         say(player, "Финиш: " + spot.toShortString() + ", длина " + String.format("%.0f", length) + " бл. Шифт — поехали");
         return net.minecraft.world.InteractionResult.CONSUME;
      } else {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(player, "Начинаю заново. Старт: " + spot.toShortString());
         return net.minecraft.world.InteractionResult.CONSUME;
      }
   }

   private net.minecraft.world.InteractionResult begin(net.minecraft.server.level.ServerPlayer player) {
      if (SpeedTest.running()) {
         SpeedTest.stop();
         say(player, "Прежний замер оборван");
         return net.minecraft.world.InteractionResult.CONSUME;
      } else {
         net.minecraft.core.BlockPos start = STARTS.get(player.getUUID());
         net.minecraft.core.BlockPos finish = FINISHES.get(player.getUUID());
         if (start != null && finish != null) {
            SpeedTest.start(player, start, finish);
            return net.minecraft.world.InteractionResult.CONSUME;
         } else {
            say(player, "Нужны обе точки: ткни в начало, потом в конец");
            return net.minecraft.world.InteractionResult.FAIL;
         }
      }
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer server) {
         if (player.isShiftKeyDown()) {
            WalkerEntity.tracing = !WalkerEntity.tracing;
            say(player, WalkerEntity.tracing ? "След включён — теперь каждый тик пишется в лог" : "След выключен");
            return net.minecraft.world.InteractionResult.CONSUME.heldItemTransformedTo(held);
         } else if (JumpTest.running()) {
            JumpTest.stop();
            say(player, "Прежний замер прыжка оборван");
            return net.minecraft.world.InteractionResult.CONSUME.heldItemTransformedTo(held);
         } else {
            net.minecraft.core.BlockPos start = STARTS.get(player.getUUID());
            net.minecraft.core.BlockPos line = FINISHES.get(player.getUUID());
            if (start != null && line != null) {
               JumpTest.start(server, start, line);
               return net.minecraft.world.InteractionResult.CONSUME.heldItemTransformedTo(held);
            } else {
               say(player, "Нужны обе точки: начало разбега и черта, с которой прыгать");
               return net.minecraft.world.InteractionResult.FAIL;
            }
         }
      } else {
         return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
      }
   }

   private static void say(net.minecraft.world.entity.player.Player player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[мерка] " + text));
   }
}

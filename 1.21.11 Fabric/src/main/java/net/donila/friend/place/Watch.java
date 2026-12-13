package net.donila.friend.place;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.class_1263;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_3218;

public final class Watch {
   private static final List<Watch.Pending> waiting = new ArrayList<>();

   private Watch() {
   }

   public static void register() {
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, level, hand, hit) -> {
         if (!level.method_8608() && level instanceof class_3218 server) {
            class_1799 held = player.method_5998(hand);
            if (held.method_7909() instanceof class_1747 item && item.method_7711() instanceof class_2343) {
               watch(server, hit.method_17777(), player);
               watch(server, hit.method_17777().method_10093(hit.method_17780()), player);
               return class_1269.field_5811;
            } else {
               return class_1269.field_5811;
            }
         } else {
            return class_1269.field_5811;
         }
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> look());
   }

   private static void watch(class_3218 level, class_2338 where, class_1657 who) {
      if (box(level, where) == null) {
         waiting.add(new Watch.Pending(level, where.method_10062(), who));
      }
   }

   private static void look() {
      if (!waiting.isEmpty()) {
         for (Watch.Pending one : waiting) {
            if (box(one.level(), one.where()) != null) {
               Book.of(one.level()).own(one.where(), Book.Whose.OWN);
               McFriend.LOGGER.info("Места: {} поставил ящик в {} — теперь он хозяйский", one.who().method_5477().getString(), one.where().method_23854());
            }
         }

         waiting.clear();
      }
   }

   private static class_1263 box(class_3218 level, class_2338 where) {
      return level.method_8321(where) instanceof class_1263 container ? container : null;
   }

   private record Pending(class_3218 level, class_2338 where, class_1657 who) {
   }
}

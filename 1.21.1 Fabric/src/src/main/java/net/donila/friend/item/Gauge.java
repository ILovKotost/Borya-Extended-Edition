package net.donila.friend.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_1792.class_1793;

public class Gauge extends class_1792 {
   private static final Map<UUID, class_2338> STARTS = new HashMap<>();
   private static final Map<UUID, class_2338> FINISHES = new HashMap<>();

   public Gauge(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      if (context.method_8045().field_9236) {
         return class_1269.field_5812;
      } else if (context.method_8036() instanceof class_3222 player) {
         class_2338 var4 = Terrain.footing(context.method_8045(), context.method_8037().method_10093(context.method_8038()), 1.8);
         return player.method_5715() ? this.begin(player) : this.mark(player, var4);
      } else {
         return class_1269.field_5811;
      }
   }

   private class_1269 mark(class_1657 player, class_2338 spot) {
      UUID id = player.method_5667();
      if (STARTS.get(id) == null) {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(player, "Старт: " + spot.method_23854() + ". Теперь ткни в конец");
         return class_1269.field_21466;
      } else if (FINISHES.get(id) == null) {
         FINISHES.put(id, spot);
         double length = Math.sqrt(STARTS.get(id).method_10262(spot));
         say(player, "Финиш: " + spot.method_23854() + ", длина " + String.format("%.0f", length) + " бл. Шифт — поехали");
         return class_1269.field_21466;
      } else {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(player, "Начинаю заново. Старт: " + spot.method_23854());
         return class_1269.field_21466;
      }
   }

   private class_1269 begin(class_3222 player) {
      if (SpeedTest.running()) {
         SpeedTest.stop();
         say(player, "Прежний замер оборван");
         return class_1269.field_21466;
      } else {
         class_2338 start = STARTS.get(player.method_5667());
         class_2338 finish = FINISHES.get(player.method_5667());
         if (start != null && finish != null) {
            SpeedTest.start(player, start, finish);
            return class_1269.field_21466;
         } else {
            say(player, "Нужны обе точки: ткни в начало, потом в конец");
            return class_1269.field_5814;
         }
      }
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (!level.field_9236 && player instanceof class_3222 server) {
         if (player.method_5715()) {
            WalkerEntity.tracing = !WalkerEntity.tracing;
            say(player, WalkerEntity.tracing ? "След включён — теперь каждый тик пишется в лог" : "След выключен");
            return class_1271.method_22428(held);
         } else if (JumpTest.running()) {
            JumpTest.stop();
            say(player, "Прежний замер прыжка оборван");
            return class_1271.method_22428(held);
         } else {
            class_2338 start = STARTS.get(player.method_5667());
            class_2338 line = FINISHES.get(player.method_5667());
            if (start != null && line != null) {
               JumpTest.start(server, start, line);
               return class_1271.method_22428(held);
            } else {
               say(player, "Нужны обе точки: начало разбега и черта, с которой прыгать");
               return class_1271.method_22431(held);
            }
         }
      } else {
         return class_1271.method_22427(held);
      }
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[мерка] " + text), true);
   }
}

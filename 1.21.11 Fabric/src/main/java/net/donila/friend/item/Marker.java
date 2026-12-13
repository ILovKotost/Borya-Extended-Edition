package net.donila.friend.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1838;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_1792.class_1793;

public class Marker extends class_1792 {
   private static final int MAX_POINTS = 16;
   public static final int CHANNEL = 2;
   private static final Map<UUID, List<class_2338>> POINTS = new HashMap<>();

   public Marker(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      if (context.method_8045().method_8608()) {
         return class_1269.field_5812;
      } else {
         class_1657 player = context.method_8036();
         if (player == null) {
            return class_1269.field_5811;
         } else {
            class_2338 spot = Terrain.footing(context.method_8045(), context.method_8037().method_10093(context.method_8038()), 1.8);
            return player.method_5715() ? this.finish(player) : this.add(player, spot);
         }
      }
   }

   private class_1269 add(class_1657 player, class_2338 spot) {
      List<class_2338> points = POINTS.computeIfAbsent(player.method_5667(), id -> new ArrayList<>());
      if (points.size() >= 16) {
         say(player, "Точек уже 16. Заверши шифтом");
         return class_1269.field_5814;
      } else {
         points.add(spot);
         draw(player, points);
         say(player, "Точка " + points.size() + ": " + spot.method_23854() + " (шифт — закончить)");
         return class_1269.field_21466;
      }
   }

   private class_1269 finish(class_1657 player) {
      List<class_2338> points = POINTS.remove(player.method_5667());
      if (points != null && !points.isEmpty()) {
         if (points.size() < 2) {
            say(player, "Нужно хотя бы две точки");
            draw(player, List.of());
            return class_1269.field_5814;
         } else {
            report(player, points);
            say(player, "Разметка из " + points.size() + " точек — разбор в логе");
            return class_1269.field_21466;
         }
      } else {
         say(player, "Разметка пуста");
         return class_1269.field_5814;
      }
   }

   private static void report(class_1657 player, List<class_2338> points) {
      Moves.Body body = WalkerEntity.defaultBody().jumping();
      McFriend.LOGGER.info("=== РАЗМЕТКА ЧЕЛОВЕКА: {} точек ===", points.size());

      for (int i = 0; i < points.size(); i++) {
         McFriend.LOGGER.info("точка {}: {}", i + 1, points.get(i).method_23854());
      }

      McFriend.LOGGER.info("--- проверка по отрезкам ---");
      int passed = 0;
      double total = 0.0;

      for (int i = 0; i + 1 < points.size(); i++) {
         class_2338 from = points.get(i);
         class_2338 to = points.get(i + 1);
         Route leg = Router.find(player.method_73183(), from, to, body);
         if (leg.reached()) {
            passed++;
            total += leg.cost();
         }

         McFriend.LOGGER
            .info(
               "отрезок {} ({} -> {}): {} | {} ходов, цена {}, клеток {}",
               new Object[]{i + 1, from.method_23854(), to.method_23854(), leg.why(), leg.size(), String.format("%.1f", leg.cost()), leg.visited()}
            );
      }

      int legs = points.size() - 1;
      McFriend.LOGGER.info("ИТОГ РАЗМЕТКИ: прошло {} отрезков из {}, суммарная цена {} тиков", new Object[]{passed, legs, String.format("%.1f", total)});
      if (passed == legs) {
         McFriend.LOGGER.info("ВЫВОД: по частям дорога есть вся. Значит целиком её не находит сам ПОИСК, а не мир.");
      } else {
         McFriend.LOGGER.info("ВЫВОД: {} отрезков не проходятся и по отдельности. Значит дело в каталоге ходов, а не в поиске.", legs - passed);
      }
   }

   private static void draw(class_1657 player, List<class_2338> points) {
      if (player instanceof class_3222 server) {
         ServerPlayNetworking.send(server, new RouteReport(player.method_5628(), List.copyOf(points), List.of(), -1, null, 2));
      }
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[разметка] " + text), true);
   }
}

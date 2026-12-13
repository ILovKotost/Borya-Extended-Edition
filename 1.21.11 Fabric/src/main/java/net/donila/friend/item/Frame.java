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
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_7923;
import net.minecraft.class_1792.class_1793;

public class Frame extends class_1792 {
   private static final Map<UUID, class_2338[]> BOXES = new HashMap<>();

   public Frame(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      class_1657 player = context.method_8036();
      if (!context.method_8045().method_8608() && player instanceof class_3222 server) {
         if (player.method_5715()) {
            BOXES.remove(player.method_5667());
            show(server);
            say(server, "выделение сброшено");
            return class_1269.field_21466;
         } else {
            class_2338[] box = BOXES.computeIfAbsent(player.method_5667(), key -> new class_2338[2]);
            class_2338 at = context.method_8037();
            if (box[0] != null && box[1] == null) {
               box[1] = at;
               say(server, String.format("угол B: %s · коробка %s", at.method_23854(), size(box[0], box[1])));
            } else {
               box[0] = at;
               box[1] = null;
               say(server, "угол A: " + at.method_23854());
            }

            show(server);
            return class_1269.field_21466;
         }
      } else {
         return class_1269.field_5812;
      }
   }

   public net.minecraft.class_1269 method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (!level.method_8608() && player instanceof class_3222 server) {
         this.save(server);
         return net.minecraft.class_1269.field_21466.method_61393(held);
      } else {
         return net.minecraft.class_1269.field_5812.method_61393(held);
      }
   }

   private void save(class_3222 player) {
      class_2338[] box = BOXES.get(player.method_5667());
      if (box != null && box[0] != null && box[1] != null) {
         class_2338[] pair = ModItems.Wand.lastPair(player);
         if (pair == null) {
            say(player, "сперва проложи маршрут Указкой: шифт-тычок начало, шифт-тычок конец");
         } else {
            long cells = Cut.cells(box[0], box[1]);
            if (cells > 2000000L) {
               say(player, String.format("коробка великовата: %d клеток, больше %d нельзя", cells, 2000000L));
            } else if (inside(box, pair[0]) && inside(box, pair[1])) {
               Moves.Body body = ModItems.Wand.bodyFor(player, true);
               String tool = player.method_6079().method_7960() ? "" : class_7923.field_41178.method_10221(player.method_6079().method_7909()).toString();
               String name = "срез-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd-HH-mm-ss"));

               try {
                  Cut.Done done = Cut.write(player.method_73183(), box[0], box[1], pair[0], pair[1], body, tool, name);
                  say(player, String.format("записано: %s · %d блоков из %d клеток", done.name(), done.blocks(), done.cells()));
                  McFriend.LOGGER
                     .info(
                        "Рамка: записан срез {} — {} блоков, коробка {} клеток, начало {}, цель {}",
                        new Object[]{done.name(), done.blocks(), done.cells(), pair[0].method_23854(), pair[1].method_23854()}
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

   private static boolean inside(class_2338[] box, class_2338 at) {
      return at.method_10263() >= Math.min(box[0].method_10263(), box[1].method_10263())
         && at.method_10263() <= Math.max(box[0].method_10263(), box[1].method_10263())
         && at.method_10264() >= Math.min(box[0].method_10264(), box[1].method_10264())
         && at.method_10264() <= Math.max(box[0].method_10264(), box[1].method_10264())
         && at.method_10260() >= Math.min(box[0].method_10260(), box[1].method_10260())
         && at.method_10260() <= Math.max(box[0].method_10260(), box[1].method_10260());
   }

   private static String size(class_2338 a, class_2338 b) {
      return String.format(
         "%d×%d×%d = %d клеток",
         Math.abs(a.method_10263() - b.method_10263()) + 1,
         Math.abs(a.method_10264() - b.method_10264()) + 1,
         Math.abs(a.method_10260() - b.method_10260()) + 1,
         Cut.cells(a, b)
      );
   }

   private static void show(class_3222 player) {
      class_2338[] box = BOXES.get(player.method_5667());
      BoxReport report = box == null
         ? BoxReport.none()
         : new BoxReport(box[0] != null, box[0] == null ? class_2338.field_10980 : box[0], box[1] != null, box[1] == null ? class_2338.field_10980 : box[1]);
      ServerPlayNetworking.send(player, report);
   }

   private static void say(class_3222 player, String text) {
      player.method_7353(class_2561.method_43470("[рамка] " + text), true);
   }
}

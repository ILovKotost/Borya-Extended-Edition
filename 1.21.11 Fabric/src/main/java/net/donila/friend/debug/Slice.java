package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.move.Moves;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2350.class_2351;

public final class Slice {
   private static final int WIDE = 4;
   private static final int DOWN = 2;
   private static final int UP = 5;

   private Slice() {
   }

   public static void dump(class_1657 player, class_2338 centre) {
      class_1937 level = player.method_73183();
      class_2350 look = player.method_5735();
      boolean alongX = look.method_10166() == class_2351.field_11048;
      Map<String, String> found = new LinkedHashMap<>();
      McFriend.LOGGER.info("=== СРЕЗ вокруг {} · вдоль {} · смотришь на {} ===", new Object[]{centre.method_23854(), alongX ? "X" : "Z", side(look)});
      StringBuilder head = new StringBuilder("        ");

      for (int d = -4; d <= 4; d++) {
         head.append(String.format("%4d", (alongX ? centre.method_10263() : centre.method_10260()) + d));
      }

      McFriend.LOGGER.info(head.toString());

      for (int y = centre.method_10264() + 5; y >= centre.method_10264() - 2; y--) {
         StringBuilder row = new StringBuilder(String.format("%6d  ", y));

         for (int d = -4; d <= 4; d++) {
            class_2338 pos = alongX
               ? new class_2338(centre.method_10263() + d, y, centre.method_10260())
               : new class_2338(centre.method_10263(), y, centre.method_10260() + d);
            class_2680 state = level.method_8320(pos);
            String mark = mark(level, pos, state);
            if (!state.method_26215()) {
               found.putIfAbsent(mark + " " + state.method_26204().method_9518().getString(), describe(level, pos, state));
            }

            boolean hit = d == 0 && y == centre.method_10264();
            row.append(String.format(hit ? " [%s]" : "  %s ", mark));
         }

         McFriend.LOGGER.info(row.toString());
      }

      McFriend.LOGGER.info("        неподвижная ось: {} = {}", alongX ? "z" : "x", alongX ? centre.method_10260() : centre.method_10263());
      layers(level, centre, found);
      McFriend.LOGGER.info("--- что стоит ---");

      for (Entry<String, String> e : found.entrySet()) {
         McFriend.LOGGER.info("{}  {}", e.getKey(), e.getValue());
      }

      if (found.isEmpty()) {
         McFriend.LOGGER.info("пусто, один воздух");
      }

      McFriend.LOGGER.info("--- знаки ---");
      McFriend.LOGGER.info(".  воздух    ~ проходимо, но не воздух    # полный блок");
      McFriend.LOGGER.info("=  верх 0,5..1    _ низкий, до 0,5    ^ висит сверху    T выше своей клетки");
      player.method_7353(class_2561.method_43470("[срез вокруг " + centre.method_23854() + " — в логе]"), true);
   }

   private static void layers(class_1937 level, class_2338 centre, Map<String, String> found) {
      McFriend.LOGGER.info("--- то же слоями, вид сверху ---");
      McFriend.LOGGER
         .info(
            "столбцы: x от {} до {} · строки: z от {} до {}",
            new Object[]{centre.method_10263() - 4, centre.method_10263() + 4, centre.method_10260() - 4, centre.method_10260() + 4}
         );

      for (int y = centre.method_10264() + 5; y >= centre.method_10264() - 2; y--) {
         McFriend.LOGGER.info("слой y={}:", y);

         for (int z = centre.method_10260() - 4; z <= centre.method_10260() + 4; z++) {
            StringBuilder row = new StringBuilder("  ");

            for (int x = centre.method_10263() - 4; x <= centre.method_10263() + 4; x++) {
               class_2338 pos = new class_2338(x, y, z);
               class_2680 state = level.method_8320(pos);
               String sign = mark(level, pos, state);
               if (!state.method_26215()) {
                  found.putIfAbsent(sign + " " + state.method_26204().method_9518().getString(), describe(level, pos, state));
               }

               row.append(' ').append(sign);
            }

            McFriend.LOGGER.info(row.toString());
         }
      }
   }

   private static String mark(class_1937 level, class_2338 pos, class_2680 state) {
      if (state.method_26215()) {
         return ".";
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return "~";
         } else {
            double top = shape.method_1105(class_2351.field_11052);
            double bottom = shape.method_1091(class_2351.field_11052);
            if (top > 1.0) {
               return "T";
            } else if (bottom > 0.01) {
               return "^";
            } else if (top >= 0.999) {
               return "#";
            } else {
               return top > 0.5 ? "=" : "_";
            }
         }
      }
   }

   private static String describe(class_1937 level, class_2338 pos, class_2680 state) {
      class_265 shape = state.method_26220(level, pos);
      return shape.method_1110()
         ? String.format("прочн %.2f · не держит и не мешает", state.method_26214(level, pos))
         : String.format(
            "прочн %.2f · верх %.2f · низ %.2f%s",
            state.method_26214(level, pos),
            shape.method_1105(class_2351.field_11052),
            shape.method_1091(class_2351.field_11052),
            state.method_26214(level, pos) < 0.0 ? " · НЕ СЛОМАТЬ" : ""
         );
   }

   public static String overJump(class_1937 level, class_2338 from, class_2338 to, Moves.Body body) {
      List<class_2338> blocked = new ArrayList<>(4);
      Moves.corridor(level, from, to, body.height(), body.width(), blocked);
      if (blocked.isEmpty()) {
         return "   коридор чист";
      } else {
         double price = Moves.clearing(level, from, to, body);
         StringBuilder sb = new StringBuilder();

         for (class_2338 cell : blocked) {
            sb.append(sb.length() == 0 ? "" : " · ")
               .append(level.method_8320(cell).method_26204().method_9518().getString())
               .append(' ')
               .append(cell.method_23854());
         }

         return String.format(
            "   коридор: %d помех, убрать %s — %s",
            blocked.size(),
            price >= 1000000.0 ? "НЕЛЬЗЯ (не ломается или не дотянуться)" : String.format("%.1f тиков", price),
            sb
         );
      }
   }

   private static String side(class_2350 look) {
      return switch (look) {
         case field_11043 -> "север";
         case field_11035 -> "юг";
         case field_11039 -> "запад";
         default -> "восток";
      };
   }
}

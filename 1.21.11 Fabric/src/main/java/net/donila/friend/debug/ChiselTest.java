package net.donila.friend.debug;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.move.Breaking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
import net.minecraft.class_5134;

public final class ChiselTest {
   private static boolean measuring;
   private static final Map<String, Long> STARTED = new HashMap<>();
   private static final class_1792[] SAMPLE = new class_1792[]{
      null,
      class_1802.field_8647,
      class_1802.field_8387,
      class_1802.field_8403,
      class_1802.field_8377,
      class_1802.field_22024,
      class_1802.field_8250,
      class_1802.field_8556
   };

   private ChiselTest() {
   }

   public static boolean measuring() {
      return measuring;
   }

   public static boolean toggle(class_1657 player) {
      measuring = !measuring;
      STARTED.clear();
      say(player, measuring ? "зубило: замер включён — бей блоки чем угодно" : "зубило: замер выключен");
      if (player instanceof class_3222 server) {
         ServerPlayNetworking.send(server, new ChiselMode(measuring));
      }

      return measuring;
   }

   private static void tell(class_1657 player, String line) {
      McFriend.LOGGER.info(line);
      player.method_7353(class_2561.method_43470(line), false);
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[" + text + "]"), true);
   }

   private static String key(class_1657 player, class_2338 pos) {
      return player.method_5667() + "@" + pos.method_10063();
   }

   public static void began(class_1657 player, class_1937 level, class_2338 pos) {
      if (measuring && !level.method_8608()) {
         STARTED.put(key(player, pos), level.method_75260());
      }
   }

   public static void broke(class_1657 player, class_1937 level, class_2338 pos, class_2680 state) {
      if (measuring && !level.method_8608()) {
         Long began = STARTED.remove(key(player, pos));
         class_1799 tool = player.method_6047();
         double hardness = state.method_26214(level, pos);
         double speed = tool.method_7960() ? 1.0 : tool.method_7924(state);
         boolean needs = state.method_29291();
         boolean fits = !needs || !tool.method_7960() && tool.method_7951(state);
         double predicted = Breaking.ticks(level, pos, state, player);
         long actual = began == null ? -1L : level.method_75260() - began;
         tell(
            player,
            String.format("=== %s · %s ===", state.method_26204().method_9518().getString(), tool.method_7960() ? "рукой" : tool.method_7964().getString())
         );
         double bonus = player.method_45325(class_5134.field_51581);
         tell(
            player,
            String.format(
               "прочность %.2f | скорость предмета %.1f%s | требует инструмент: %s | годится: %s",
               hardness,
               speed,
               bonus > 0.0 ? String.format(" + %.0f за чары", bonus) : "",
               needs ? "да" : "нет",
               fits ? "да" : "НЕТ, делитель штрафной"
            )
         );
         if (predicted >= 1000000.0) {
            tell(player, "ПРЕДСКАЗАНО: сломать нельзя");
         } else if (actual < 0L) {
            tell(player, String.format("ПРЕДСКАЗАНО %.2f тиков | начало удара не поймано", predicted));
         } else {
            double off = actual - predicted;
            tell(
               player,
               String.format(
                  "ПРЕДСКАЗАНО %.2f | вышло %d | расхождение %+.2f (%s)",
                  predicted,
                  actual,
                  off,
                  predicted < 0.01 ? "мгновенный" : String.format("%+.0f%%", off / predicted * 100.0)
               )
            );
         }

         table(player, level, pos, state);
      }
   }

   private static void table(class_1657 player, class_1937 level, class_2338 pos, class_2680 state) {
      tell(player, "--- чем ломать этот блок ---");

      for (class_1792 item : SAMPLE) {
         class_1799 stack = item == null ? class_1799.field_8037 : new class_1799(item);
         double t = Breaking.ticks(level, pos, state, stack);
         tell(
            player,
            String.format(
               "%-20s %s",
               item == null ? "рукой" : stack.method_7964().getString(),
               t >= 1000000.0 ? "нельзя" : String.format("%7.2f тика = %.2f сек", t, t / 20.0)
            )
         );
      }
   }
}

package net.donila.friend.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_1792.class_1793;

public class Stamp extends class_1792 {
   private static final Path FOLDER = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("mcfriend-debug/stamps");
   private static final Map<UUID, Integer> PICKED = new HashMap<>();
   private static final int MAX_BLOCKS = 20000;

   public Stamp(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      class_1937 level = context.method_8045();
      class_1657 player = context.method_8036();
      if (!level.method_8608() && player != null) {
         List<Path> worlds = worlds(player);
         if (worlds.isEmpty()) {
            return class_1269.field_5812;
         } else if (player.method_5715()) {
            next(player, worlds);
            return class_1269.field_5812;
         } else {
            this.put(level, player, worlds.get(pick(player, worlds)), context.method_8037().method_10084());
            return class_1269.field_5812;
         }
      } else {
         return class_1269.field_5812;
      }
   }

   public net.minecraft.class_1269 method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (level.method_8608()) {
         return net.minecraft.class_1269.field_5812.method_61393(held);
      } else {
         List<Path> worlds = worlds(player);
         if (worlds.isEmpty()) {
            return net.minecraft.class_1269.field_5812.method_61393(held);
         } else {
            int now = pick(player, worlds);
            say(player, "Оттиск. Выбран: " + name(worlds.get(now)), class_124.field_1065);

            for (int i = 0; i < worlds.size(); i++) {
               say(player, (i == now ? "  > " : "    ") + name(worlds.get(i)), i == now ? class_124.field_1054 : class_124.field_1080);
            }

            say(player, "тычок по блоку — поставить, шифт-тычок — следующий", class_124.field_1063);
            return net.minecraft.class_1269.field_5812.method_61393(held);
         }
      }
   }

   private void put(class_1937 level, class_1657 player, Path file, class_2338 where) {
      JsonObject root;
      try {
         root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
      } catch (IOException var21) {
         say(player, "не прочёлся файл: " + var21.getMessage(), class_124.field_1061);
         return;
      }

      JsonArray blocks = root.getAsJsonObject("мир").getAsJsonArray("блоки");
      if (blocks.size() > 20000) {
         say(player, "слишком большой мир: " + blocks.size() + " блоков, предел 20000", class_124.field_1061);
      } else {
         int lowX = Integer.MAX_VALUE;
         int lowY = Integer.MAX_VALUE;
         int lowZ = Integer.MAX_VALUE;

         for (JsonElement each : blocks) {
            JsonArray at = each.getAsJsonObject().getAsJsonArray("м");
            lowX = Math.min(lowX, at.get(0).getAsInt());
            lowY = Math.min(lowY, at.get(1).getAsInt());
            lowZ = Math.min(lowZ, at.get(2).getAsInt());
         }

         int shiftX = where.method_10263() - lowX;
         int shiftY = where.method_10264() - lowY;
         int shiftZ = where.method_10260() - lowZ;
         int placed = 0;
         int failed = 0;

         for (JsonElement each : blocks) {
            JsonObject block = each.getAsJsonObject();
            JsonArray at = block.getAsJsonArray("м");
            class_2338 to = new class_2338(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);
            class_2680 state = state(block);
            if (state == null) {
               failed++;
            } else {
               level.method_8652(to, state, 3);
               placed++;
            }
         }

         mark(level, root, "старт", shiftX, shiftY, shiftZ, class_2246.field_10157);
         mark(level, root, "цель", shiftX, shiftY, shiftZ, class_2246.field_10272);
         say(player, "Поставлен «" + name(file) + "»: блоков " + placed + (failed > 0 ? ", не понял " + failed : ""), class_124.field_1060);
         say(player, "зелёный столбик — начало, красный — цель", class_124.field_1080);
         McFriend.LOGGER.info("Оттиск: {} — {} блоков в {}", new Object[]{name(file), placed, where});
      }
   }

   private static class_2680 state(JsonObject block) {
      if (block.has("состояние")) {
         try {
            return class_2259.method_41957(net.minecraft.class_5455.method_40302(class_7923.field_41167).method_46762(net.minecraft.class_7924.field_41254), block.get("состояние").getAsString(), false).comp_622();
         } catch (Exception var2) {
            return null;
         }
      } else if (!block.has("id")) {
         return null;
      } else {
         Optional<class_2248> found = class_7923.field_41175.method_17966(class_2960.method_60654(block.get("id").getAsString()));
         return found.<class_2680>map(class_2248::method_9564).orElse(null);
      }
   }

   private static void mark(class_1937 level, JsonObject root, String which, int shiftX, int shiftY, int shiftZ, class_2248 glass) {
      JsonObject search = root.getAsJsonObject("поиск");
      if (search != null && search.has(which)) {
         JsonArray at = search.getAsJsonArray(which);
         class_2338 to = new class_2338(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);

         for (int up = 0; up < 3; up++) {
            class_2338 cell = to.method_10086(up);
            if (level.method_8320(cell).method_26215()) {
               level.method_8652(cell, glass.method_9564(), 3);
            }
         }
      }
   }

   private static List<Path> worlds(class_1657 player) {
      List<Path> out = new ArrayList<>();

      try (Stream<Path> list = Files.list(FOLDER)) {
         list.filter(each -> {
            String name = each.getFileName().toString();
            return name.startsWith("след-") && name.endsWith(".json");
         }).sorted().forEach(out::add);
      } catch (IOException var7) {
         say(player, "не читается папка " + FOLDER + ": " + var7.getMessage(), class_124.field_1061);
      }

      if (out.isEmpty()) {
         say(player, "в " + FOLDER + " нет ни одного следа", class_124.field_1061);
      }

      return out;
   }

   private static int pick(class_1657 player, List<Path> worlds) {
      return PICKED.getOrDefault(player.method_5667(), 0) % worlds.size();
   }

   private static void next(class_1657 player, List<Path> worlds) {
      int now = (pick(player, worlds) + 1) % worlds.size();
      PICKED.put(player.method_5667(), now);
      say(player, "Оттиск: выбран «" + name(worlds.get(now)) + "»", class_124.field_1054);
   }

   private static String name(Path file) {
      String full = file.getFileName().toString();
      return full.substring("след-".length(), full.length() - ".json".length());
   }

   private static void say(class_1657 player, String what, class_124 colour) {
      player.method_7353(class_2561.method_43470(what).method_27692(colour), false);
   }
}

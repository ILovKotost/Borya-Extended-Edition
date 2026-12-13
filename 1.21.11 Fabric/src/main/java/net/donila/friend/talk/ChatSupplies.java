package net.donila.friend.talk;

import java.util.regex.Pattern;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Садовничество;
import net.minecraft.*;

final class ChatSupplies {
   private static final Pattern CHEST = Pattern.compile(
      "(?:отдай|дай|принеси|достань)(?: мне)? (?:из сундука (.+)|(.+) из сундука)");
   private static final Pattern BEEF = Pattern.compile("(?:поищи|найди)(?: мне)? (?:сырой )?говядин[уы]");

   private ChatSupplies() {}

   private static String normalize(String text) {
      return ContextMind.normalize(text).replaceFirst("^(боря|борь|боречка|borya) ", "")
         .replaceFirst("^пожалуйста ", "").replaceFirst(" пожалуйста$", "");
   }

   static boolean matches(String text) {
      return text.indexOf('«') < 0 && text.indexOf('"') < 0 && text.indexOf('`') < 0
         && (BEEF.matcher(normalize(text)).matches() || CHEST.matcher(normalize(text)).matches());
   }

   static String execute(class_3222 player, BoryaEntity cat, String question) {
      if (cat.companionOwner() != null && !cat.isCompanionOwner(player)) return "Я принимаю эту просьбу от своего друга.";
      if (cat.злится() || cat.вОбмороке() || cat.погиб() || cat.method_6113()) return "Давай чуть позже.";
      if (net.donila.friend.meter.Tiredness.безСил(cat)) return "Сил пока маловато. Дай передохнуть.";
      String text = normalize(question);
      boolean beef = BEEF.matcher(text).matches();
      var source = CHEST.matcher(text);
      String itemName = beef ? "говядину" : source.matches() ? (source.group(1) != null ? source.group(1) : source.group(2)) : "";
      class_1792 item = switch (itemName) {
         case "деревянную кирку", "деревянная кирка", "wooden pickaxe" -> class_1802.field_8647;
         case "говядину", "сырой говядины", "сырую говядину", "beef" -> class_1802.field_8046;
         default -> null;
      };
      if (item == null) return "Я понимаю «деревянную кирку» и «говядину». Что искать?";
      if (beef && give(player, cat.bag(), item)) return "Нашёл говядину в мешке. Держи!";

      var world = player.method_51469();
      var pos = beef ? null : Садовничество.взгляд(player);
      if (pos == null || !(world.method_8321(pos) instanceof class_2595)) pos = cat.care().assignedPosition(world, "chest");
      if (pos == null || !world.method_8477(pos)) return beef ? "В мешке говядины нет. Покажи, где у нас сундук." : "Наведи прицел на обычный сундук.";
      if (pos.method_19770(cat.method_73189()) > 25 || !world.method_8505(player, pos) || Box.trapped(world, pos)
            || !Box.visible(world, cat.method_33571(), pos) || !(world.method_8321(pos) instanceof class_2595 chest)
            || !chest.method_5443(player) || !chest.method_17489(player) || chest.method_54869() != null) {
         return "Подойдём к открытому и доступному сундуку поближе.";
      }
      return give(player, chest, item) ? "Нашёл в сундуке. Держи!" : "В этом сундуке такого нет или у тебя нет места.";
   }

   private static boolean give(class_3222 player, class_1263 source, class_1792 item) {
      for (int slot = 0; slot < source.method_5439(); slot++) {
         var stack = source.method_5438(slot);
         if (!stack.method_31574(item)) continue;
         var gift = stack.method_7972();
         gift.method_7939(1);
         if (!player.method_31548().method_7394(gift)) return false;
         source.method_5434(slot, 1);
         source.method_5431();
         return true;
      }
      return false;
   }
}

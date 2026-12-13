package net.donila.friend.talk;

import java.util.regex.Pattern;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Садовничество;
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

   static String execute(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String question) {
      if (cat.companionOwner() != null && !cat.isCompanionOwner(player)) return "Я принимаю эту просьбу от своего друга.";
      if (cat.злится() || cat.вОбмороке() || cat.погиб() || cat.isSleeping()) return "Давай чуть позже.";
      if (net.donila.friend.meter.Tiredness.безСил(cat)) return "Сил пока маловато. Дай передохнуть.";
      String text = normalize(question);
      boolean beef = BEEF.matcher(text).matches();
      var source = CHEST.matcher(text);
      String itemName = beef ? "говядину" : source.matches() ? (source.group(1) != null ? source.group(1) : source.group(2)) : "";
      net.minecraft.world.item.Item item = switch (itemName) {
         case "деревянную кирку", "деревянная кирка", "wooden pickaxe" -> net.minecraft.world.item.Items.WOODEN_PICKAXE;
         case "говядину", "сырой говядины", "сырую говядину", "beef" -> net.minecraft.world.item.Items.BEEF;
         default -> null;
      };
      if (item == null) return "Я понимаю «деревянную кирку» и «говядину». Что искать?";
      if (beef && give(player, cat.bag(), item)) return "Нашёл говядину в мешке. Держи!";

      var world = player.level();
      var pos = beef ? null : Садовничество.взгляд(player);
      if (pos == null || !(world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity)) pos = cat.care().assignedPosition(world, "chest");
      if (pos == null || !world.isLoaded(pos)) return beef ? "В мешке говядины нет. Покажи, где у нас сундук." : "Наведи прицел на обычный сундук.";
      if (pos.distToCenterSqr(cat.position()) > 25 || !world.mayInteract(player, pos) || Box.trapped(world, pos)
            || !Box.visible(world, cat.getEyePosition(), pos) || !(world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest)
            || !chest.stillValid(player) || !chest.canOpen(player) || chest.getLootTable() != null) {
         return "Подойдём к открытому и доступному сундуку поближе.";
      }
      return give(player, chest, item) ? "Нашёл в сундуке. Держи!" : "В этом сундуке такого нет или у тебя нет места.";
   }

   private static boolean give(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.Container source, net.minecraft.world.item.Item item) {
      for (int slot = 0; slot < source.getContainerSize(); slot++) {
         var stack = source.getItem(slot);
         if (!stack.is(item)) continue;
         var gift = stack.copy();
         gift.setCount(1);
         if (!player.getInventory().add(gift)) return false;
         source.removeItem(slot, 1);
         source.setChanged();
         return true;
      }
      return false;
   }
}

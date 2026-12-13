package mcfriend.addons.travel;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.*;

public final class Travel implements ModInitializer {
   @Override public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(class_2170.method_9247("borya")
            .then(class_2170.method_9247("camp").executes(c -> camp(c.getSource().method_9207())))
            .then(class_2170.method_9247("carry").executes(c -> carry(c.getSource().method_9207())))));
   }

   private static BoryaEntity ready(class_3222 player) {
      var cat = Wheel.ближний(player);
      return cat != null && cat.isCompanionOwner(player) && !player.method_7325() && cat.method_5858(player) <= 16
         && player.method_6057(cat) && !cat.method_6113() && !cat.вОбмороке() && !cat.погиб() && !cat.дерётсяСейчас()
         && cat.method_5805() ? cat : null;
   }

   private static int camp(class_3222 player) {
      var cat = ready(player);
      if (cat == null || cat.method_5854() != null) return say(player, "Подойди к своему Боре на суше.");
      var world = player.method_51469();
      if (!(player.method_5745(4.0, 1F, false) instanceof class_3965 hit)
         || hit.method_17783() != class_239.class_240.field_1332 || hit.method_17780() != class_2350.field_11036) {
         return say(player, "Посмотри сверху на ровный блок, где поставить костёр.");
      }
      var pos = hit.method_17777().method_10084();
      if (!world.method_8477(pos) || !world.method_8505(player, pos) || !world.method_8320(pos).method_26215()
         || !world.method_8390(class_1309.class, new class_238(pos), entity -> true).isEmpty()) {
         return say(player, "Здесь нет свободного места для костра.");
      }
      var fire = supply(cat, "fire");
      var chest = supply(cat, "chest");
      var bed = supply(cat, "bed");
      if (fire == null || chest == null || bed == null) return say(player, "Дай Боре костёр, обычный сундук и кровать.");

      for (var direction : class_2350.class_2353.field_11062) {
         var foot = pos.method_10093(direction);
         var head = foot.method_10093(direction);
         var box = pos.method_10093(direction.method_10153());
         if (!open(world, player, foot) || !open(world, player, head) || !open(world, player, box)) continue;
         var bedState = bed.block.method_9564().method_11657(class_2244.field_11177, direction);
         var headState = bedState.method_11657(class_2244.field_9967, class_2742.field_12560);
         var fireState = fire.block.method_9564();
         var chestState = chest.block.method_9564();
         if (!fireState.method_26184(world, pos) || !chestState.method_26184(world, box)) continue;
         var positions = java.util.List.of(box, foot, head, pos);
         var states = java.util.List.of(chestState, bedState, headState, fireState);
         var before = positions.stream().map(world::method_8320).toList();
         int placed = 0;
         while (placed < positions.size() && world.method_8652(positions.get(placed), states.get(placed), 2)) placed++;
         if (placed != positions.size()) {
            while (placed > 0) { placed--; world.method_8652(positions.get(placed), before.get(placed), 2); }
            continue;
         }
         for (int i = 0; i < positions.size(); i++) world.method_8452(positions.get(i), states.get(i).method_26204(), null);
         fire.stack.method_7934(1);
         chest.stack.method_7934(1);
         bed.stack.method_7934(1);
         cat.bag().method_5431();
         cat.method_6104(class_1268.field_5808);
         cat.bubble().сказать("Лагерь готов. Отдыхаем, а потом домой.");
         return 1;
      }
      return say(player, "Нужно четыре свободных места рядом. Проверь пол и права на строительство.");
   }

   private record Supply(class_1799 stack, class_2248 block) {}

   private static Supply supply(BoryaEntity cat, String role) {
      for (int slot = 0; slot < cat.bag().method_5439(); slot++) {
         var stack = cat.bag().method_5438(slot);
         if (stack.method_7960() || !(stack.method_7909() instanceof class_1747 item)) continue;
         var block = item.method_7711();
         String id = class_7923.field_41178.method_10221(item).toString();
         boolean matches = switch (role) {
            case "fire" -> id.equals("minecraft:campfire") || id.equals("minecraft:soul_campfire");
            case "bed" -> block instanceof class_2244;
            case "chest" -> id.equals("minecraft:chest");
            default -> false;
         };
         if (matches) return new Supply(stack, block);
      }
      return null;
   }

   private static boolean open(class_3218 world, class_3222 player, class_2338 pos) {
      var floor = pos.method_10074();
      return world.method_8477(pos) && world.method_8505(player, pos) && world.method_8320(pos).method_26215()
         && world.method_8320(floor).method_26234(world, floor)
         && world.method_8390(class_1309.class, new class_238(pos), entity -> true).isEmpty();
   }

   private static int carry(class_3222 player) {
      var cat = ready(player);
      if (cat == null) return say(player, "Подойди к своему Боре.");
      if (cat.method_5854() == player) {
         cat.method_5848();
         cat.bubble().сказать("Фух, снова на своих лапах.");
         return 1;
      }
      if (cat.method_5854() != null || player.method_5854() != null || cat.method_5858(player) > 6
         || !player.method_24828() || cat.relationship() < 5) return say(player, "Нужны доверие 5 и свободное место на суше.");
      cat.stop();
      if (!cat.method_5873(player, true, true)) return 0;
      cat.bubble().сказать("Эй, предупреждать надо! Ладно, отсюда видно дальше.");
      return 1;
   }

   private static int say(class_3222 player, String text) {
      player.method_7353(class_2561.method_43470(text), true);
      return 0;
   }
}

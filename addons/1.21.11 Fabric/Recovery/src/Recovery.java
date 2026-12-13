package mcfriend.addons.recovery;

import net.donila.friend.wheel.Wheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.*;

public final class Recovery implements ModInitializer {
   public static String tag(class_1657 player) { return "mcfriend_death_" + player.method_5667(); }

   private static final java.util.Map<java.util.UUID, Search> searches = new java.util.HashMap<>();
   private record Search(class_3218 world, class_2338 spot, long expires, int route, long retry) {}

   public static void remember(class_3222 player, class_2338 spot) {
      var world = player.method_51469();
      if (searches.size() < 256 || searches.containsKey(player.method_5667())) {
         searches.put(player.method_5667(), new Search(world, spot.method_10062(), world.method_75260() + 3600, -1, 0));
      }
   }

   @Override public void onInitialize() {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.method_3780() % 10 == 0) update();
      });
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> searches.clear());
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(class_2170.method_9247("borya")
            .then(class_2170.method_9247("retrieve").executes(c -> retrieve(c.getSource().method_9207())))));
   }

   private static void update() {
      var iterator = searches.entrySet().iterator();
      while (iterator.hasNext()) {
         var entry = iterator.next();
         var search = entry.getValue();
         var world = search.world;
         long now = world.method_75260();
         if (now >= search.expires) { iterator.remove(); continue; }
         if (now < search.retry || !world.method_8477(search.spot)
            || !(world.method_18470(entry.getKey()) instanceof class_3222 player)
            || !player.method_5805() || player.method_7325() || player.method_31549().field_7477) continue;
         var cat = Wheel.ближний(player);
         if (cat == null || !cat.isCompanionOwner(player) || cat.relationship() < 7 || cat.вОбмороке()
            || cat.дерётсяСейчас() || cat.method_6113() || cat.method_5854() != null) continue;
         var items = world.method_8390(class_1542.class, new class_238(search.spot).method_1014(8), item ->
            item.method_5805() && item.method_5752().contains(tag(player)));
         if (items.isEmpty()) { iterator.remove(); continue; }
         var nearest = items.stream().min(java.util.Comparator.comparingDouble(cat::method_5858)).orElseThrow();
         if (cat.method_5858(nearest) <= 9 && cat.method_5858(player) <= 36 && cat.method_6057(nearest)) {
            retrieve(player);
            entry.setValue(new Search(world, search.spot, search.expires, -1, now + 100));
            continue;
         }
         if (cat.method_5858(nearest) <= 9 || !cat.tasks().безДела() && search.route != cat.trip()) continue;
         var target = net.donila.friend.task.Spots.near(world, net.donila.friend.task.Spots.of(world), nearest.method_24515(),
            1, 2, 2, 2, cat.method_24515(), cat.method_17682());
         if (target != null && cat.sendTo(target, player)) {
            entry.setValue(new Search(world, search.spot, search.expires, cat.trip(), now + 100));
         } else {
            entry.setValue(new Search(world, search.spot, search.expires, -1, now + 100));
         }
      }
   }

   private static int retrieve(class_3222 player) {
      var cat = Wheel.ближний(player);
      if (cat == null || !cat.isCompanionOwner(player) || cat.relationship() < 7 || cat.method_5858(player) > 36
         || player.method_7325() || player.method_31549().field_7477 || cat.вОбмороке() || cat.method_6113()) {
         return tell(player, "Подойди к своему Боре с доверием от 7.", 0);
      }
      var world = player.method_51469();
      int amount = 0;
      for (var drop : world.method_8390(class_1542.class, cat.method_5829().method_1014(3), item ->
           item.method_5805() && item.method_5752().contains(tag(player))
              && cat.method_5858(item) <= 9 && cat.method_6057(item))) {
         var stack = drop.method_6983();
         int count = stack.method_7947();
         var copy = stack.method_7972();
         player.method_31548().method_7394(copy);
         int moved = count - copy.method_7947();
         if (moved <= 0) continue;
         stack.method_7934(moved);
         if (stack.method_7960()) drop.method_31472();
         amount += moved;
      }
      if (amount == 0) return tell(player, "Нужны твои выпавшие вещи в пределах трёх блоков от Бори и место в инвентаре.", 0);
      cat.method_6104(class_1268.field_5808);
      cat.bubble().сказать("Нашёл твои вещи. Держи, и будь осторожнее.");
      return tell(player, "Возвращено предметов: " + amount + ".", 1);
   }

   private static int tell(class_3222 player, String text, int result) {
      player.method_7353(class_2561.method_43470(text), true);
      return result;
   }
}

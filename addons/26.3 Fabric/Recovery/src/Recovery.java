package mcfriend.addons.recovery;

import net.donila.friend.wheel.Wheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public final class Recovery implements ModInitializer {
   public static String tag(net.minecraft.world.entity.player.Player player) { return "mcfriend_death_" + player.getUUID(); }

   private static final java.util.Map<java.util.UUID, Search> searches = new java.util.HashMap<>();
   private record Search(net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos spot, long expires, int route, long retry) {}

   public static void remember(net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos spot) {
      var world = player.level();
      if (searches.size() < 256 || searches.containsKey(player.getUUID())) {
         searches.put(player.getUUID(), new Search(world, spot.immutable(), world.getGameTime() + 3600, -1, 0));
      }
   }

   @Override public void onInitialize() {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (server.getTickCount() % 10 == 0) update();
      });
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> searches.clear());
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(net.minecraft.commands.Commands.literal("borya")
            .then(net.minecraft.commands.Commands.literal("retrieve").executes(c -> retrieve(c.getSource().getPlayerOrException())))));
   }

   private static void update() {
      var iterator = searches.entrySet().iterator();
      while (iterator.hasNext()) {
         var entry = iterator.next();
         var search = entry.getValue();
         var world = search.world;
         long now = world.getGameTime();
         if (now >= search.expires) { iterator.remove(); continue; }
         if (now < search.retry || !world.isLoaded(search.spot)
            || !(world.getPlayerByUUID(entry.getKey()) instanceof net.minecraft.server.level.ServerPlayer player)
            || !player.isAlive() || player.isSpectator() || player.getAbilities().instabuild) continue;
         var cat = Wheel.ближний(player);
         if (cat == null || !cat.isCompanionOwner(player) || cat.relationship() < 7 || cat.вОбмороке()
            || cat.дерётсяСейчас() || cat.isSleeping() || cat.getVehicle() != null) continue;
         var items = world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(search.spot).inflate(8), item ->
            item.isAlive() && item.entityTags().contains(tag(player)));
         if (items.isEmpty()) { iterator.remove(); continue; }
         var nearest = items.stream().min(java.util.Comparator.comparingDouble(cat::distanceToSqr)).orElseThrow();
         if (cat.distanceToSqr(nearest) <= 9 && cat.distanceToSqr(player) <= 36 && cat.hasLineOfSight(nearest)) {
            retrieve(player);
            entry.setValue(new Search(world, search.spot, search.expires, -1, now + 100));
            continue;
         }
         if (cat.distanceToSqr(nearest) <= 9 || !cat.tasks().безДела() && search.route != cat.trip()) continue;
         var target = net.donila.friend.task.Spots.near(world, net.donila.friend.task.Spots.of(world), nearest.blockPosition(),
            1, 2, 2, 2, cat.blockPosition(), cat.getBbHeight());
         if (target != null && cat.sendTo(target, player)) {
            entry.setValue(new Search(world, search.spot, search.expires, cat.trip(), now + 100));
         } else {
            entry.setValue(new Search(world, search.spot, search.expires, -1, now + 100));
         }
      }
   }

   private static int retrieve(net.minecraft.server.level.ServerPlayer player) {
      var cat = Wheel.ближний(player);
      if (cat == null || !cat.isCompanionOwner(player) || cat.relationship() < 7 || cat.distanceToSqr(player) > 36
         || player.isSpectator() || player.getAbilities().instabuild || cat.вОбмороке() || cat.isSleeping()) {
         return tell(player, "Подойди к своему Боре с доверием от 7.", 0);
      }
      var world = player.level();
      int amount = 0;
      for (var drop : world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, cat.getBoundingBox().inflate(3), item ->
           item.isAlive() && item.entityTags().contains(tag(player))
              && cat.distanceToSqr(item) <= 9 && cat.hasLineOfSight(item))) {
         var stack = drop.getItem();
         int count = stack.getCount();
         var copy = stack.copy();
         player.getInventory().add(copy);
         int moved = count - copy.getCount();
         if (moved <= 0) continue;
         stack.shrink(moved);
         if (stack.isEmpty()) drop.discard();
         amount += moved;
      }
      if (amount == 0) return tell(player, "Нужны твои выпавшие вещи в пределах трёх блоков от Бори и место в инвентаре.", 0);
      cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      cat.bubble().сказать("Нашёл твои вещи. Держи, и будь осторожнее.");
      return tell(player, "Возвращено предметов: " + amount + ".", 1);
   }

   private static int tell(net.minecraft.server.level.ServerPlayer player, String text, int result) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(text));
      return result;
   }
}

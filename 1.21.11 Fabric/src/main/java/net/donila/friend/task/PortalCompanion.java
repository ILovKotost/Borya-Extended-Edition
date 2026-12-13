package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;

public final class PortalCompanion {
   private PortalCompanion() {}

   public static void register() {
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(PortalCompanion::follow);
   }

   private static void follow(class_3222 player, class_3218 from, class_3218 to) {
      if (player.method_7325() || !BoryaEntity.allowedWorld(to)) return;
      String dimension = to.method_27983().method_29177().toString();
      String origin = from.method_27983().method_29177().toString();
      boolean nether = dimension.equals("minecraft:the_nether") || origin.equals("minecraft:the_nether");
      boolean end = dimension.equals("minecraft:the_end") || origin.equals("minecraft:the_end");
      if (nether && !FabricLoader.getInstance().isModLoaded("mcfriend_nether_addon")
         || end && !FabricLoader.getInstance().isModLoaded("mcfriend_end_addon") || !nether && !end) return;
      for (var cat : from.method_18198(ModEntities.BORYA, entity -> entity.isCompanionOwner(player)
         && entity.switched("ходить за мной") && entity.method_5805() && entity.method_5854() == null
         && !entity.вОбмороке() && !entity.method_6113() && !entity.дерётсяСейчас())) {
         if (!nearPortal(from, cat, nether)) continue;
         var at = player.method_24515();
         var safe = Spots.near(to, Spots.of(to), at, 1, 3, 2, 2, at, cat.method_17682());
         if (safe == null || !to.method_8477(safe) || Terrain.wet(to, safe)) continue;
         cat.stop();
         var destination = new class_243(safe.method_10263() + .5, Terrain.footHeight(to, safe), safe.method_10260() + .5);
         if (cat.method_5731(new class_5454(to, destination, class_243.field_1353,
               player.method_36454(), 0, class_5454.field_52245)) instanceof BoryaEntity arrived) {
            arrived.bubble().сказать(nether && dimension.equals("minecraft:the_nether")
               ? "Горячо тут. Если увидишь пиглинов, не спеши к ним." : end && dimension.equals("minecraft:the_end")
               ? "Странное место. Держись подальше от края." : "Вот мы снова на знакомой земле.");
         }
         break;
      }
   }

   private static boolean nearPortal(class_3218 world, BoryaEntity cat, boolean nether) {
      var center = cat.method_24515();
      for (var pos : class_2338.method_10097(center.method_10069(-3,-2,-3), center.method_10069(3,2,3))) {
         if (!world.method_8477(pos)) continue;
         var block = world.method_8320(pos).method_26204();
         String id = class_7923.field_41175.method_10221(block).toString();
         if (id.equals(nether ? "minecraft:nether_portal" : "minecraft:end_portal")) return true;
      }
      return false;
   }
}

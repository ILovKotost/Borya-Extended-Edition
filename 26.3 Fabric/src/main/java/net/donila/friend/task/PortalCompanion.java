package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.loader.api.FabricLoader;
public final class PortalCompanion {
   private PortalCompanion() {}

   public static void register() {
      ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(PortalCompanion::follow);
   }

   private static void follow(net.minecraft.server.level.ServerPlayer player, net.minecraft.server.level.ServerLevel from, net.minecraft.server.level.ServerLevel to) {
      if (player.isSpectator() || !BoryaEntity.allowedWorld(to)) return;
      String dimension = to.dimension().identifier().toString();
      String origin = from.dimension().identifier().toString();
      boolean nether = dimension.equals("minecraft:the_nether") || origin.equals("minecraft:the_nether");
      boolean end = dimension.equals("minecraft:the_end") || origin.equals("minecraft:the_end");
      if (nether && !FabricLoader.getInstance().isModLoaded("mcfriend_nether_addon")
         || end && !FabricLoader.getInstance().isModLoaded("mcfriend_end_addon") || !nether && !end) return;
      for (var cat : from.getEntities(ModEntities.BORYA, entity -> entity.isCompanionOwner(player)
         && entity.switched("ходить за мной") && entity.isAlive() && entity.getVehicle() == null
         && !entity.вОбмороке() && !entity.isSleeping() && !entity.дерётсяСейчас())) {
         if (!nearPortal(from, cat, nether)) continue;
         var at = player.blockPosition();
         var safe = Spots.near(to, Spots.of(to), at, 1, 3, 2, 2, at, cat.getBbHeight());
         if (safe == null || !to.isLoaded(safe) || Terrain.wet(to, safe)) continue;
         cat.stop();
         var destination = new net.minecraft.world.phys.Vec3(safe.getX() + .5, Terrain.footHeight(to, safe), safe.getZ() + .5);
         if (cat.teleport(new net.minecraft.world.level.portal.TeleportTransition(to, destination, net.minecraft.world.phys.Vec3.ZERO,
               player.getYRot(), 0, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING)) instanceof BoryaEntity arrived) {
            arrived.bubble().сказать(nether && dimension.equals("minecraft:the_nether")
               ? "Горячо тут. Если увидишь пиглинов, не спеши к ним." : end && dimension.equals("minecraft:the_end")
               ? "Странное место. Держись подальше от края." : "Вот мы снова на знакомой земле.");
         }
         break;
      }
   }

   private static boolean nearPortal(net.minecraft.server.level.ServerLevel world, BoryaEntity cat, boolean nether) {
      var center = cat.blockPosition();
      for (var pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-3,-2,-3), center.offset(3,2,3))) {
         if (!world.isLoaded(pos)) continue;
         var block = world.getBlockState(pos).getBlock();
         String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).toString();
         if (id.equals(nether ? "minecraft:nether_portal" : "minecraft:end_portal")) return true;
      }
      return false;
   }
}

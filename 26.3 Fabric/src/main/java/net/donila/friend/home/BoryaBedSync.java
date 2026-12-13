package net.donila.friend.home;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class BoryaBedSync {
   private static final int КАЖДЫЕ = 20;
   private static final Map<UUID, long[]> ПОСЛАНО = new HashMap<>();

   private BoryaBedSync() {
   }

   public static void тик(MinecraftServer server) {
      if (server.getTickCount() % 20 == 0) {
         for (net.minecraft.server.level.ServerLevel мир : server.getAllLevels()) {
            List<net.minecraft.server.level.ServerPlayer> игроки = мир.players();
            if (!игроки.isEmpty()) {
               long[] кровати = кровати(мир);

               for (net.minecraft.server.level.ServerPlayer игрок : игроки) {
                  if (!Arrays.equals(ПОСЛАНО.get(игрок.getUUID()), кровати) && ServerPlayNetworking.canSend(игрок, BoryaBeds.TYPE)) {
                     ServerPlayNetworking.send(игрок, new BoryaBeds(кровати));
                     ПОСЛАНО.put(игрок.getUUID(), кровати);
                  }
               }
            }
         }
      }
   }

   public static void забыть(net.minecraft.server.level.ServerPlayer игрок) {
      ПОСЛАНО.remove(игрок.getUUID());
   }

   public static long[] кровати(net.minecraft.server.level.ServerLevel мир) {
      return мир.getEntities(ModEntities.BORYA, net.minecraft.world.entity.LivingEntity::isAlive)
         .stream()
         .map(боря -> боря.кровать().где())
         .filter(где -> где != null && мир.isLoaded(где) && BoryaBed.изголовье(мир, где))
         .mapToLong(net.minecraft.core.BlockPos::asLong)
         .sorted()
         .distinct()
         .toArray();
   }
}

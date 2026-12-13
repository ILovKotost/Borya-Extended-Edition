package net.donila.friend.home;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class BoryaBedSync {
   private static final int КАЖДЫЕ = 20;
   private static final Map<UUID, long[]> ПОСЛАНО = new HashMap<>();

   private BoryaBedSync() {
   }

   public static void тик(MinecraftServer server) {
      if (server.method_3780() % 20 == 0) {
         for (class_3218 мир : server.method_3738()) {
            List<class_3222> игроки = мир.method_18456();
            if (!игроки.isEmpty()) {
               long[] кровати = кровати(мир);

               for (class_3222 игрок : игроки) {
                  if (!Arrays.equals(ПОСЛАНО.get(игрок.method_5667()), кровати) && ServerPlayNetworking.canSend(игрок, BoryaBeds.TYPE)) {
                     ServerPlayNetworking.send(игрок, new BoryaBeds(кровати));
                     ПОСЛАНО.put(игрок.method_5667(), кровати);
                  }
               }
            }
         }
      }
   }

   public static void забыть(class_3222 игрок) {
      ПОСЛАНО.remove(игрок.method_5667());
   }

   public static long[] кровати(class_3218 мир) {
      return мир.method_18198(ModEntities.BORYA, class_1309::method_5805)
         .stream()
         .map(боря -> боря.кровать().где())
         .filter(где -> где != null && мир.method_8477(где) && BoryaBed.изголовье(мир, где))
         .mapToLong(class_2338::method_10063)
         .sorted()
         .distinct()
         .toArray();
   }
}

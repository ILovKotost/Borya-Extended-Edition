package net.donila.friend.entity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Уход;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_18;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3730;

import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class Появление extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_borya_appeared";
   private static final net.donila.friend.port.LegacyState.Factory<Появление> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Появление::new, Появление::load, null);
   private static final long ПЕРВЫЕ_ДНИ = 1L;
   public static boolean первыеДниНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final long НОВЫЙ_МИР = 1200L;
   private boolean решено;
   private static final Set<UUID> ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();

   public static boolean первыеДни(class_1937 мир) {
      return (!СТЕНД || первыеДниНаСтенде) && мир.method_8532() / 24000L < 1L;
   }

   private Появление() {
   }

   private static Появление load(class_2487 тег) {
      Появление память = new Появление();
      память.решено = тег.method_10577("решено").orElse(false);
      return память;
   }

   public class_2487 method_75(class_2487 тег) {
      тег.method_10556("решено", this.решено);
      return тег;
   }

   public static void register() {
      ServerPlayConnectionEvents.JOIN.register((Join)(связь, отправитель, сервер) -> вошёл(связь.method_32311(), сервер));
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(связь, сервер) -> ЗАГРУЖЕНЫ.remove(связь.method_32311().method_5667()));
      PayloadTypeRegistry.playC2S().register(МирЗагружен.TYPE, МирЗагружен.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(МирЗагружен.TYPE, (знак, context) -> context.server().execute(() -> загрузился(context.player())));
   }

   public static void загрузился(class_3222 игрок) {
      if (игрок != null) {
         ЗАГРУЖЕНЫ.add(игрок.method_5667());
      }
   }

   static boolean загружен(class_1657 игрок) {
      return ЗАГРУЖЕНЫ.contains(игрок.method_5667());
   }

   public static void поздороваться(BoryaEntity боря) {
      if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
         боря.поздороваться(false);
      } else {
         for (class_1657 игрок : боря.method_73183().method_18456()) {
            if (игрок.method_5805()
               && !игрок.method_7325()
               && загружен(игрок)
               && Teleport.наЭкране(игрок, боря)
               && Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) {
               боря.поздороваться(false);
               McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
               return;
            }
         }
      }
   }

   private static void вошёл(class_3222 игрок, MinecraftServer сервер) {
      ЗАГРУЖЕНЫ.remove(игрок.method_5667());
      if (System.getProperty("fabric-api.gametest") == null) {
         class_3218 мир = сервер.method_30002();
         Появление память = (Появление)мир.method_17983().method_17924(FACTORY.type("mcfriend_borya_appeared"));
         if (!память.решено) {
            память.решено = true;
            память.method_80();
            if (мир.method_75260() < 1200L && игрок.method_51469() == мир) {
               BoryaEntity боря = появиться(игрок);
               if (боря != null) {
                  боря.поздороваться(true);
               }
            }
         }
      }
   }

   public static BoryaEntity появиться(class_3222 игрок) {
      return spawnFor(игрок, false);
   }

   public static BoryaEntity spawnFor(class_3222 игрок, boolean personal) {
      class_3218 мир = игрок.method_51469();
      if (!personal && Уход.ушёл(мир)) {
         McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
         return null;
      } else {
         BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.method_5883(мир, net.minecraft.class_3730.field_16459);
         if (боря == null) {
            return null;
         } else {
            боря.bag().method_5447(35, new class_1799(class_1802.field_8831, 64));
            боря.bag().method_5447(36, new class_1799(class_1802.field_8831, 64));
            боря.bag().method_5447(27, КиркаХозяйки.новая());
            class_2338 я = игрок.method_24515();
            class_2338 место = Spots.near(мир, Spots.of(мир), я, 2, 4, 4, 3, я, боря.method_17682());
            class_243 где = class_243.method_24955(место != null ? место : я);
            float поворот = (float)(Math.atan2(игрок.method_23321() - где.field_1350, игрок.method_23317() - где.field_1352) * 180.0 / Math.PI) - 90.0F;
            боря.method_5808(где.field_1352, где.field_1351, где.field_1350, поворот, 0.0F);
            боря.method_5847(поворот);
            боря.method_5943(мир, мир.method_8404(боря.method_24515()), class_3730.field_16462, null);
            if (personal) боря.bindCompanion(игрок.method_5667());
            if (!мир.method_8649(боря)) return null;
            McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", боря.method_24515().method_23854());
            return боря;
         }
      }
   }
}

package net.donila.friend.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.class_18;
import net.minecraft.class_1923;
import net.minecraft.class_2487;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3230;
import net.minecraft.class_1297.class_5529;

import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class OwnLoading extends net.donila.friend.port.LegacyState {
   private static final String ИМЯ = "mcfriend_own_loading";
   public static final net.donila.friend.port.LegacyState.Factory<OwnLoading> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(OwnLoading::new, OwnLoading::load, null);
   public static final class_3230 БИЛЕТ = net.donila.friend.port.CompanionTickets.type(0);
   private static final int БУДИТЬ = 1200;
   public static final class_3230 БУДИЛЬНИК = net.donila.friend.port.CompanionTickets.type(БУДИТЬ);
   private final Map<UUID, Long> где = new HashMap<>();
   private UUID sharedCompanion;

   public class_1923 lastChunk(UUID companion) {
      Long packed = где.get(companion);
      return packed == null ? null : new class_1923(packed);
   }

   public UUID sharedCompanion() { return sharedCompanion; }

   public static OwnLoading of(class_3218 level) {
      return (OwnLoading)level.method_17983().method_17924(FACTORY.type("mcfriend_own_loading"));
   }

   public static void register() {
      ServerLifecycleEvents.SERVER_STARTED.register(OwnLoading::разбудить);
   }

   private static void разбудить(MinecraftServer server) {
      int радиус = Settings.get().ownLoading();

      for (class_3218 level : server.method_3738()) {
         for (Entry<UUID, Long> е : of(level).где.entrySet()) {
            class_1923 кусок = new class_1923(е.getValue());
            level.method_14178().method_66009(БУДИЛЬНИК, кусок, радиус);
            McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.method_27983().method_29177(), кусок});
         }
      }
   }

   static void держать(BoryaEntity боря) {
      class_3218 level = (class_3218)боря.method_73183();
      class_1923 здесь = боря.method_31476();
      int радиус = Settings.get().ownLoading();
      if (!здесь.equals(боря.билетГде) || радиус != боря.билетРадиус) {
         class_3215 куски = level.method_14178();
         net.donila.friend.port.CompanionTickets.acquire(куски, БИЛЕТ, здесь, радиус);
         if (боря.билетГде != null) {
            net.donila.friend.port.CompanionTickets.release(куски, БИЛЕТ, боря.билетГде, боря.билетРадиус);
         }

         боря.билетГде = здесь;
         боря.билетРадиус = радиус;
         OwnLoading данные = of(level);
         данные.где.put(боря.method_5667(), здесь.method_8324());
         if (боря.companionOwner() == null && данные.sharedCompanion == null) {
            данные.sharedCompanion = боря.method_5667();
         }
         данные.method_80();
      }
   }

   static void отпустить(BoryaEntity боря, class_5529 почему) {
      class_3218 level = (class_3218)боря.method_73183();
      if (боря.билетГде != null) {
         net.donila.friend.port.CompanionTickets.release(level.method_14178(), БИЛЕТ, боря.билетГде, боря.билетРадиус);
         боря.билетГде = null;
      }

      if (почему != class_5529.field_27000 && почему != class_5529.field_27001) {
         OwnLoading данные = of(level);
         if (боря.method_5667().equals(данные.sharedCompanion)) {
            данные.sharedCompanion = null;
            данные.method_80();
         }
         if (данные.где.remove(боря.method_5667()) != null) {
            данные.method_80();
         }
      }
   }

   public class_2487 method_75(class_2487 tag) {
      class_2487 все = new class_2487();

      for (Entry<UUID, Long> е : this.где.entrySet()) {
         все.method_10544(е.getKey().toString(), е.getValue());
      }

      tag.method_10566("borya", все);
      if (sharedCompanion != null) tag.method_67494("recallShared", net.minecraft.class_4844.field_40825, sharedCompanion);
      return tag;
   }

   public static OwnLoading load(class_2487 tag) {
      OwnLoading данные = new OwnLoading();
      class_2487 все = tag.method_68568("borya");
      данные.sharedCompanion = tag.method_67491("recallShared", net.minecraft.class_4844.field_40825).isPresent() ? tag.method_67491("recallShared", net.minecraft.class_4844.field_40825).orElseThrow() : null;

      for (String ключ : все.method_10541()) {
         try {
            данные.где.put(UUID.fromString(ключ), все.method_10537(ключ).orElse(0L));
         } catch (IllegalArgumentException var7) {
         }
      }

      return данные;
   }
}

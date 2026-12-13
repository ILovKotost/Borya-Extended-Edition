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
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class OwnLoading extends class_18 {
   private static final String ИМЯ = "mcfriend_own_loading";
   public static final class_8645<OwnLoading> FACTORY = new class_8645<>(OwnLoading::new, OwnLoading::load, null);
   public static final class_3230<class_1923> БИЛЕТ = class_3230.method_14291("mcfriend_borya", Comparator.comparingLong(class_1923::method_8324));
   private static final int БУДИТЬ = 1200;
   public static final class_3230<class_1923> БУДИЛЬНИК = class_3230.method_20628(
      "mcfriend_borya_wake", Comparator.comparingLong(class_1923::method_8324), 1200
   );
   private final Map<UUID, Long> где = new HashMap<>();
   private UUID sharedCompanion;

   public class_1923 lastChunk(UUID companion) {
      Long packed = где.get(companion);
      return packed == null ? null : new class_1923(packed);
   }

   public UUID sharedCompanion() { return sharedCompanion; }

   public static OwnLoading of(class_3218 level) {
      return (OwnLoading)level.method_17983().method_17924(FACTORY, "mcfriend_own_loading");
   }

   public static void register() {
      ServerLifecycleEvents.SERVER_STARTED.register(OwnLoading::разбудить);
   }

   private static void разбудить(MinecraftServer server) {
      int радиус = Settings.get().ownLoading();

      for (class_3218 level : server.method_3738()) {
         for (Entry<UUID, Long> е : of(level).где.entrySet()) {
            class_1923 кусок = new class_1923(е.getValue());
            level.method_14178().method_17297(БУДИЛЬНИК, кусок, радиус, кусок);
            McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{е.getKey(), level.method_27983().method_29177(), кусок});
         }
      }
   }

   static void держать(BoryaEntity боря) {
      class_3218 level = (class_3218)боря.method_37908();
      class_1923 здесь = боря.method_31476();
      int радиус = Settings.get().ownLoading();
      if (!здесь.equals(боря.билетГде) || радиус != боря.билетРадиус) {
         class_3215 куски = level.method_14178();
         куски.method_17297(БИЛЕТ, здесь, радиус, здесь);
         if (боря.билетГде != null) {
            куски.method_17300(БИЛЕТ, боря.билетГде, боря.билетРадиус, боря.билетГде);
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
      class_3218 level = (class_3218)боря.method_37908();
      if (боря.билетГде != null) {
         level.method_14178().method_17300(БИЛЕТ, боря.билетГде, боря.билетРадиус, боря.билетГде);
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

   public class_2487 method_75(class_2487 tag, class_7874 registries) {
      class_2487 все = new class_2487();

      for (Entry<UUID, Long> е : this.где.entrySet()) {
         все.method_10544(е.getKey().toString(), е.getValue());
      }

      tag.method_10566("borya", все);
      if (sharedCompanion != null) tag.method_25927("recallShared", sharedCompanion);
      return tag;
   }

   public static OwnLoading load(class_2487 tag, class_7874 registries) {
      OwnLoading данные = new OwnLoading();
      class_2487 все = tag.method_10562("borya");
      данные.sharedCompanion = tag.method_25928("recallShared") ? tag.method_25926("recallShared") : null;

      for (String ключ : все.method_10541()) {
         try {
            данные.где.put(UUID.fromString(ключ), все.method_10537(ключ));
         } catch (IllegalArgumentException var7) {
         }
      }

      return данные;
   }
}

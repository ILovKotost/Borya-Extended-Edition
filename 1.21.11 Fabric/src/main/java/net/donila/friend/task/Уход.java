package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.minecraft.class_124;
import net.minecraft.class_1299;
import net.minecraft.class_1538;
import net.minecraft.class_1657;
import net.minecraft.class_18;
import net.minecraft.class_1937;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class Уход extends net.donila.friend.port.LegacyState {
   public static final boolean ВКЛЮЧЁН = true;
   static final int ЧАСТИЦ = 320;
   private static final String ИМЯ = "mcfriend_borya_left";
   private static final net.donila.friend.port.LegacyState.Factory<Уход> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Уход::new, Уход::load, null);
   private boolean ушёл;

   private Уход() {
   }

   private static Уход load(class_2487 тег) {
      Уход у = new Уход();
      у.ушёл = тег.method_10577("ушёл").orElse(false);
      return у;
   }

   public class_2487 method_75(class_2487 тег) {
      тег.method_10556("ушёл", this.ушёл);
      return тег;
   }

   private static Уход of(MinecraftServer сервер) {
      return (Уход)сервер.method_30002().method_17983().method_17924(FACTORY.type("mcfriend_borya_left"));
   }

   public static boolean ушёл(class_1937 мир) {
      return мир instanceof class_3218 с && of(с.method_8503()).ушёл;
   }

   public static void забытьДляПроверки(class_3218 мир) {
      Уход у = of(мир.method_8503());
      у.ушёл = false;
      у.method_80();
   }

   public static void register() {
      ServerEntityEvents.ENTITY_LOAD.register((Load)(сущность, мир) -> {
         if (сущность instanceof BoryaEntity cat && cat.companionOwner() == null && ушёл(мир)) {
            McFriend.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
            сущность.method_31472();
         }
      });
   }

   static void предупредить(BoryaEntity who, class_1657 ты) {
      McFriend.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, Set.of(), ты);
         ты.method_7353(class_2561.method_43471("mcfriend.walled.warn").method_27692(class_124.field_1061), false);
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ);
      }
   }

   static void сказатьПрощай(BoryaEntity who, class_1657 ты) {
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_УХОЖУ, Set.of(), ты);
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_УХОЖУ);
      }
   }

   static void уйти(BoryaEntity who, class_3218 мир) {
      if (!who.method_31481()) {
         class_243 где = who.method_73189();
         мир.method_14199(class_2398.field_11214, false, false, где.field_1352, где.field_1351 + who.method_17682() * 0.5, где.field_1350, 320, 0.6, who.method_17682() * 0.5, 0.6, 0.8);
         мир.method_43128(null, где.field_1352, где.field_1351, где.field_1350, class_3417.field_14879, class_3419.field_15254, 1.0F, 1.0F);
         class_1538 молния = (class_1538)class_1299.field_6112.method_5883(мир, net.minecraft.class_3730.field_16461);
         if (молния != null) {
            молния.method_24203(где.field_1352, где.field_1351, где.field_1350);
            мир.method_8649(молния);
         }

         for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
            if (!who.allowsCompanionUse(игрок)) continue;
            игрок.method_7353(class_2561.method_43471("mcfriend.walled.left").method_27692(class_124.field_1061), false);
         }

         if (who.companionOwner() == null) {
            Уход у = of(мир.method_8503());
            у.ушёл = true;
            у.method_80();
         } else {
            net.donila.friend.debug.PersonalCompanionCommand.forget(мир, who.companionOwner(), who.method_5667());
         }
         McFriend.LOGGER
            .info(
               "Боря: ушёл из этого мира навсегда, у {} {} {}",
               new Object[]{Math.round(где.field_1352), Math.round(где.field_1351), Math.round(где.field_1350)}
            );
         who.method_31472();
      }
   }
}

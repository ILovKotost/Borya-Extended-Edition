package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload;
import net.minecraft.class_1510;
import net.minecraft.class_1657;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7134;
import net.minecraft.class_1297.class_5529;

public final class ДругойМир {
   static final double ДОГНАЛ = 10.0;
   static final double ДОШЁЛ = 5.0;
   static final int ДЕРЖАТЬ = 1;
   private boolean домойПешком;
   private class_2338 куда;
   private boolean тыВернулся;
   private final Set<Long> держу = new HashSet<>();
   private boolean драконПобеждён;
   public static boolean ТЫ_ВНЕ_ДЛЯ_СТЕНДА;

   public boolean домойПешком() {
      return this.домойПешком;
   }

   public class_2338 куда() {
      return this.куда;
   }

   public static boolean верхний(class_1937 мир) {
      return ДругойМир.Мир.какой(мир) == ДругойМир.Мир.ВЕРХ;
   }

   public static void подключить() {
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((AfterPlayerChange)(ты, откуда, куда) -> {
         for (class_3218 мир : ты.method_51469().method_8503().method_3738()) {
            if (верхний(мир)) {
               for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                  боря.другойМир().тыПерешёл(боря, ДругойМир.Мир.какой(откуда), ДругойМир.Мир.какой(куда));
               }
            }
         }
      });
      ServerEntityEvents.ENTITY_UNLOAD
         .register(
            (Unload)(кто, край) -> {
               if (кто instanceof class_1510
                  && кто.method_35049() == class_5529.field_26998
                  && ДругойМир.Мир.какой(край) == ДругойМир.Мир.КРАЙ
                  && !край.method_18456().isEmpty()) {
                  for (class_3218 мир : край.method_8503().method_3738()) {
                     if (верхний(мир)) {
                        for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                           if (боря.met().встреч(Lines.ШАХТА_ДРАКОН) == 0) {
                              боря.другойМир().драконПобеждён = true;
                              McFriend.LOGGER.info("Боря: дракон в Крае убит, пока ты там — при встрече порадуюсь");
                           }
                        }
                     }
                  }
               }
            }
         );
   }

   public void тыПерешёл(BoryaEntity who, ДругойМир.Мир откуда, ДругойМир.Мир куда) {
      if (куда == ДругойМир.Мир.ВЕРХ) {
         if (this.домойПешком && откуда != ДругойМир.Мир.ВЕРХ) {
            this.тыВернулся = true;
            McFriend.LOGGER.info("Боря: ты вернулся из {}, я иду домой — догонишь, пойду с тобой", откуда == ДругойМир.Мир.АД ? "ада" : "Края");
         }
      } else if (откуда == ДругойМир.Мир.ВЕРХ) {
         boolean кнопка = who.switched("ходить за мной");
         boolean вместеВШахте = who.шахта().заперта();
         boolean провожали = who.проводить() != BoryaEntity.Проводить.НЕТ && Теснота.подЗемлёй(who.method_73183(), who.method_24515());
         if (кнопка) {
            who.flip("ходить за мной", false);
         }

         class_2338 домой = this.домой(who);
         if (куда == ДругойМир.Мир.КРАЙ) {
            this.домойПешком = false;
            this.тыВернулся = false;
            boolean перенёс = Teleport.вМир(who, домой, "ты ушёл в Край — сразу " + (who.дом().дом() != null ? "домой" : "к точке появления мира"));
            McFriend.LOGGER.info("Боря: ты в Крае — кнопка {}, {}", кнопка ? "погасла" : "не была", перенёс ? "перенёсся" : "перенестись не вышло");
            this.держатьСразу(who);
         } else {
            if (!кнопка && !вместеВШахте && !провожали) {
               McFriend.LOGGER.info("Боря: ты ушёл в ад — живу, как жил");
            } else {
               this.домойПешком = true;
               this.куда = домой;
               this.тыВернулся = false;
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.stop();
               McFriend.LOGGER
                  .info(
                     "Боря: ты ушёл в ад ({}) — иду {} пешком, {}",
                     new Object[]{
                        кнопка ? "с кнопкой" : (вместеВШахте ? "шахта вместе" : "проводы"),
                        who.дом().дом() != null ? "домой" : "к точке появления",
                        домой.method_23854()
                     }
                  );
            }

            this.держатьСразу(who);
         }
      }
   }

   private void держатьСразу(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         this.держать(мир, who);
      }
   }

   private class_2338 домой(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null ? class_2338.method_49637(дом.x(), дом.низ(), дом.z()) : who.method_73183().method_74854().method_74897();
   }

   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         if (who.field_6012 % 10 == 0 && this.домойПешком) {
            this.дорогаДомой(мир, who);
         }

         if (who.field_6012 % 20 == 0) {
            this.держать(мир, who);
            this.радоватьсяПобеде(мир, who);
         }
      }
   }

   private void радоватьсяПобеде(class_3218 мир, BoryaEntity who) {
      if (this.драконПобеждён) {
         if (who.met().встреч(Lines.ШАХТА_ДРАКОН) > 0) {
            this.драконПобеждён = false;
         } else if (!who.method_6113() && !who.вОбмороке()) {
            class_1657 ты = мир.method_18460(who, 10.0);
            if (ты != null && !ты.method_7325() && ты.method_5805() && who.method_6057(ты)) {
               if (Remark.сказать(who, Lines.ШАХТА_ДРАКОН, null)) {
                  who.met().встретил(Lines.ШАХТА_ДРАКОН);
                  this.драконПобеждён = false;
                  McFriend.LOGGER.info("Боря: ты вернулся из Края с победой — радуюсь");
               }
            }
         }
      }
   }

   private void дорогаДомой(class_3218 мир, BoryaEntity who) {
      if (this.куда == null) {
         this.домойПешком = false;
      } else {
         double dx = this.куда.method_10263() + 0.5 - who.method_23317();
         double dz = this.куда.method_10260() + 0.5 - who.method_23321();
         if (Math.sqrt(dx * dx + dz * dz) <= 5.0) {
            this.домойПешком = false;
            this.тыВернулся = false;
            who.stop();
            McFriend.LOGGER.info("Боря: дошёл {} пешком", who.дом().дом() != null ? "домой" : "до точки появления");
         } else if (this.тыВернулся) {
            class_1657 ты = мир.method_18460(who, 10.0);
            if (ты != null && !ты.method_7325() && ты.method_5805() && who.method_6057(ты)) {
               this.домойПешком = false;
               this.тыВернулся = false;
               who.stop();
               who.flip("ходить за мной", true);
               who.заМнойОтсюда(ты.method_24515(), мир.method_75260());
               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ВЕРНУЛСЯ, null);
               McFriend.LOGGER.info("Боря: ты догнал меня по дороге домой — снова «иди за мной»{}", сказал ? ", рад" : "");
            }
         }
      }
   }

   private void держать(class_3218 мир, BoryaEntity who) {
      boolean надо = this.домойПешком;

      for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
         if (!верхний(игрок.method_73183())) {
            надо = true;
         }
      }

      if (ТЫ_ВНЕ_ДЛЯ_СТЕНДА) {
         надо = true;
      }

      Set<Long> куски = new HashSet<>();
      if (надо && верхний(мир)) {
         class_1923 ц = who.method_31476();

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               куски.add(class_1923.method_8331(ц.field_9181 + dx, ц.field_9180 + dz));
            }
         }
      }

      for (long к : куски) {
         if (!this.держу.contains(к) && !мир.method_17984().contains(к)) {
            мир.method_17988(class_1923.method_8325(к), class_1923.method_8332(к), true);
            this.держу.add(к);
         }
      }

      for (long кx : Set.copyOf(this.держу)) {
         if (!куски.contains(кx)) {
            мир.method_17988(class_1923.method_8325(кx), class_1923.method_8332(кx), false);
            this.держу.remove(кx);
         }
      }
   }

   public void отпустить(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         for (long к : this.держу) {
            мир.method_17988(class_1923.method_8325(к), class_1923.method_8332(к), false);
         }

         this.держу.clear();
      }
   }

   public int держим() {
      return this.держу.size();
   }

   public void save(class_2487 tag) {
      class_2487 моё = new class_2487();
      моё.method_10556("домойПешком", this.домойПешком);
      моё.method_10556("тыВернулся", this.тыВернулся);
      моё.method_10556("драконПобеждён", this.драконПобеждён);
      if (this.куда != null) {
         моё.method_10544("куда", this.куда.method_10063());
      }

      моё.method_10564("держу", this.держу.stream().mapToLong(Long::longValue).toArray());
      tag.method_10566("mcfriend_другой_мир", моё);
   }

   public void load(class_2487 tag) {
      if (tag.method_10545("mcfriend_другой_мир")) {
         class_2487 моё = tag.method_68568("mcfriend_другой_мир");
         this.домойПешком = моё.method_10577("домойПешком").orElse(false);
         this.тыВернулся = моё.method_10577("тыВернулся").orElse(false);
         this.драконПобеждён = моё.method_10577("драконПобеждён").orElse(false);
         this.куда = моё.method_10545("куда") ? class_2338.method_10092(моё.method_10537("куда").orElse(0L)) : null;
         this.держу.clear();

         for (long к : моё.method_10565("держу").orElse(new long[0])) {
            this.держу.add(к);
         }
      }
   }

   public static enum Мир {
      ВЕРХ,
      АД,
      КРАЙ;

      public static ДругойМир.Мир какой(class_1937 мир) {
         return мир.method_40134().method_40225(class_7134.field_37667) ? АД : (мир.method_40134().method_40225(class_7134.field_37668) ? КРАЙ : ВЕРХ);
      }
   }
}

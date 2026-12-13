package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1277;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;

public final class УчитсяКопать implements Task {
   static final int RANK = 12;
   static final int СМОТРЕТЬ = 15;
   static final int ДОЛЬШЕ = 600;
   private УчитсяКопать.Шаг шаг = УчитсяКопать.Шаг.ДОСТАЁТ;
   private class_1657 ты;
   private int с;
   private boolean кончил;
   private boolean научился;
   private boolean окно;
   private class_243 рука;
   public static volatile int эффектов;

   @Override
   public String name() {
      return "учится копать";
   }

   @Override
   public String doing() {
      return this.шаг == УчитсяКопать.Шаг.ДОСТАЁТ ? "достаёт кирку хозяйки" : "научился копать";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (Кирка.пораУчиться() && who.method_73183() instanceof class_3218 мир) {
         class_1657 var4 = Кирка.ты(мир, who, 20.0);
         return Кирка.вместе(мир, who, var4) && ПодЗемлёй.свободен(who) && !who.bubble().говорит() && who.method_24828() && !who.method_5799();
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.шаг = УчитсяКопать.Шаг.ДОСТАЁТ;
      this.с = who.field_6012;
      this.кончил = false;
      this.научился = false;
      this.окно = false;
      this.ты = who.method_73183() instanceof class_3218 мир ? Кирка.ты(мир, who, 28.0) : null;
      who.stop();
      class_1799 кирка = найтиКирку(who);
      if (!кирка.method_7960()) {
         class_1799 вПравой = who.method_6047();
         if (!вПравой.method_7960() && who.bag() instanceof class_1277 мешок) {
            class_1799 не = мешок.method_5491(вПравой.method_7972());
            who.method_6122(class_1268.field_5808, не.method_7960() ? class_1799.field_8037 : не);
         }

         who.method_5673(class_1304.field_6171, кирка.method_46651(1));
         who.method_5946(class_1304.field_6171, 0.0F);
         who.показывать(true);
      }

      this.рука = гдеРука(who);
      who.eyes().смотреть(this.рука, false);
      McFriend.LOGGER.info("Боря: учёба кирке — достаю кирку {}", кирка.method_7960() ? "(кирки нет)" : кирка.method_7964().getString());
   }

   static class_1799 найтиКирку(BoryaEntity who) {
      class_1799 люба = class_1799.field_8037;
      if (КиркаХозяйки.она(who.method_6047())) {
         return who.method_6047();
      } else {
         if (who.method_6047().method_31573(net.minecraft.class_3489.field_42614)) {
            люба = who.method_6047();
         }

         for (int i = 0; i < who.bag().method_5439(); i++) {
            class_1799 s = who.bag().method_5438(i);
            if (КиркаХозяйки.она(s)) {
               return s;
            }

            if (люба.method_7960() && s.method_31573(net.minecraft.class_3489.field_42614)) {
               люба = s;
            }
         }

         return люба;
      }
   }

   static class_243 гдеРука(BoryaEntity who) {
      float угол = who.field_6283 * (float) (Math.PI / 180.0);
      double вперёд = 0.55;
      double влево = 0.3;
      return new class_243(
         who.method_23317() - class_3532.method_15374(угол) * вперёд + class_3532.method_15362(угол) * влево,
         who.method_23318() + who.method_17682() * 0.58,
         who.method_23321() + class_3532.method_15362(угол) * вперёд + class_3532.method_15374(угол) * влево
      );
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         if (who.field_6012 - this.с > 600) {
            this.кончил = true;
         } else {
            who.eyes().смотреть(this.рука, false);
            if (this.шаг == УчитсяКопать.Шаг.ДОСТАЁТ) {
               if (who.field_6012 - this.с >= 15) {
                  this.научиться(who);
               }
            } else {
               if (!who.bubble().моя(this)) {
                  this.открытьОкно(who);
                  this.кончил = true;
               }
            }
         }
      }
   }

   private void научиться(BoryaEntity who) {
      this.шаг = УчитсяКопать.Шаг.ГОВОРИТ;
      if (!Кирка.умеет()) {
         if (MineProgress.показСтенки() == null || MineProgress.показУзлы() == null) {
            MineProgress.показать(List.of(), List.of("к1"));
         }

         MineProgress.плюсУровень();
         if (this.ты instanceof class_3222 игрок && ServerPlayNetworking.canSend(игрок, ОкноШахты.TYPE)) {
            MineProgress.ждатьПервоеКопание();
         }
      }

      this.научился = true;
      if (who.method_73183() instanceof class_3218 мир) {
         мир.method_14199(class_2398.field_11211, false, false, who.method_23317(), who.method_23318() + 1.0, who.method_23321(), 40, 0.5, 0.9, 0.5, 0.05);
      }

      who.показалУровень();
      if (this.ты != null) {
         this.ты.method_7353(class_2561.method_43469("mcfriend.mine.level", new Object[]{MineProgress.уровень()}), true);
         net.donila.friend.port.PlayerSounds.play(this.ты, class_3417.field_26980, class_3419.field_15248, 1.0F, 1.0F);
         net.donila.friend.port.PlayerSounds.play(this.ты, (class_3414)class_3417.field_14793.comp_349(), class_3419.field_15248, 0.8F, 1.0F);
         this.ты.method_7353(class_2561.method_43471("mcfriend.mine.learned").method_27692(class_124.field_1060), false);
      }

      эффектов++;
      McFriend.LOGGER.info("Боря: учёба кирке — как новый уровень: искры, звук, строка «уровень шахты {}», зелёная надпись", MineProgress.уровень());
      McFriend.LOGGER
         .info(
            "Боря: учёба кирке — научился копать: «Деревянная кирка» открыта, уровень шахты {}, вместе {} мин, руды {}",
            new Object[]{MineProgress.уровень(), MineProgress.вместеВШахте() / 1200L, MineProgress.рудыУчёбы()}
         );
      if (!Remark.сказать(who, Lines.ШАХТА_НАУЧИЛСЯ, this)) {
         this.открытьОкно(who);
         this.кончил = true;
      }
   }

   private void открытьОкно(BoryaEntity who) {
      if (!this.окно) {
         this.окно = true;
         who.кирка().окноЖдёт = false;
         послатьОкно(this.ты);
      }
   }

   static void послатьОкно(class_1657 ты) {
      if (ты instanceof class_3222 игрок && ServerPlayNetworking.canSend(игрок, ОкноШахты.TYPE)) {
         ServerPlayNetworking.send(игрок, new ОкноШахты());
         McFriend.LOGGER.info("Боря: учёба кирке — окно шахты у тебя");
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      who.показывать(false);
      Получил.убратьИзРуки(who);
      who.инструментДля(class_2246.field_10418.method_9564());
      Gaze.отпустить(who, this.рука);
      if (this.научился && !this.окно) {
         who.кирка().окноЖдёт = true;
      }

      this.ты = null;
      this.рука = null;
   }

   private static enum Шаг {
      ДОСТАЁТ,
      ГОВОРИТ;
   }
}

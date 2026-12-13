package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2384;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class КопаетКамень implements Task {
   static final int RANK = 1;
   static final int ДО_КАМНЯ = 8;
   static final int ВБОК = 10;
   static final double ИСКАТЬ_ДО = 64.0;
   static final int ДОЙТИ = 1200;
   static final int БЕЗ_ТОЛКУ = 600;
   static final double ИДУ_ОТОШЁЛ = 1.5;
   static final int РЯДОМ_СКАЗАТЬ_СНОВА = 600;
   static final int ВБОК_РЯДОМ = 8;
   static final int МЕСТ_ИСКАТЬ = 150;
   static final double ЗАПАС_ОТ_ДОМА = 3.0;
   static final double ТЫ_УШЁЛ = 8.0;
   public static BiConsumer<class_2338, class_2680> копнул;
   private КопаетКамень.Шаг шаг;
   private boolean кончил;
   private class_1657 ты;
   private class_2338 верх;
   private class_2350 куда;
   private int ступеней;
   private final List<class_2338> клетки = new ArrayList<>();
   private Set<Long> свои = new HashSet<>();
   private String почемуНет = "";
   private final List<class_2338> стоять = new ArrayList<>();
   private int номер;
   private class_2338 цель;
   private class_2338 стать;
   private int trip = -1;
   private class_2338 послан;
   private long идтиНеРаньше;
   private int неВышло;
   private long шагС;
   private long выкопалВ;
   private int выкопал;
   private int камняВыкопал;
   private int камняБыло;
   private int надо;
   private class_243 идуОткуда;
   private long рядомСказалВ = -600L;

   @Override
   public String name() {
      return this.шаг == КопаетКамень.Шаг.ИДТИ ? "идёт за камнем" : "копает себе камень";
   }

   @Override
   public String doing() {
      return (this.ты != null ? "рядом с тобой, " : "")
         + "надо "
         + this.надо
         + ", выкопал камня "
         + this.камняВыкопал
         + " (блоков "
         + this.выкопал
         + "), клетка "
         + this.номер
         + "/"
         + this.клетки.size()
         + (this.цель == null ? "" : " " + this.цель.method_23854());
   }

   @Override
   public int rank() {
      return 1;
   }

   static boolean копаетРядомСТобой(BoryaEntity who) {
      return who.tasks().current() instanceof КопаетКамень к && к.ты != null;
   }

   static boolean тыУшёл(BoryaEntity who) {
      return who.tasks().current() instanceof КопаетКамень к && к.тыДалеко(who);
   }

   private boolean тыДалеко(BoryaEntity who) {
      return this.ты != null
         && this.верх != null
         && who.method_5739(this.ты) > 8.0
         && this.ты.method_73189().method_1022(class_243.method_24955(this.верх)) > 8.0;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир
         && ДеревянныеВещи.добыча()
         && !who.ordered()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && !who.злится()
         && Кирка.ступеньКирки() >= 1
         && who.естьКирка()) {
         ЗапасДерева з = who.запасДерева();
         if (who.дом().дом() == null) {
            this.ты = з.камняРядом() ? з.тыСтоишь() : null;
            return this.ты != null;
         } else if (з.копатьКамня() <= 0) {
            return false;
         } else {
            Task сейчас = who.tasks().current();
            if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
               return false;
            } else if (ЗапасБлоков.днём(мир) && !Wood.дождь(мир, who) && !Sleep.тыЛёг(мир, who) && !(who.meters().value("энергия") < 5.0)) {
               this.ты = null;
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.номер = 0;
      this.цель = null;
      this.стать = null;
      this.trip = -1;
      this.послан = null;
      this.неВышло = 0;
      this.идтиНеРаньше = 0L;
      this.выкопал = 0;
      this.камняВыкопал = 0;
      this.идуОткуда = null;
      this.клетки.clear();
      this.стоять.clear();
      if (who.method_73183() instanceof class_3218 мир) {
         ЗапасДерева var5 = who.запасДерева();
         this.шагС = мир.method_75260();
         this.выкопалВ = this.шагС;
         this.камняБыло = ДеревянныеВещи.камняУНего(who);
         int решил = var5.копатьКамня();
         this.надо = решил > 0 ? решил : ДеревянныеВещи.камняНа(ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), this.камняБыло));
         var5.копатьКамня(0);
         if (this.ты != null && this.надо <= 0) {
            McFriend.LOGGER.info("Боря: камень — рядом с тобой: камня уже хватает ({}), не копаю", this.камняБыло);
            var5.камняРядомХватит();
            this.кончил = true;
         } else {
            who.строить(who.естьЧемСтроить());
            who.копатьЗаБлоками(true);
            if (this.ты != null) {
               if (!this.лесенкаРядом(мир, who)) {
                  McFriend.LOGGER.info("Боря: камень — рядом с тобой до {} вниз камня нет, тут не копаю", 8);
                  var5.камняРядомПусто();
                  this.кончил = true;
                  return;
               }

               this.шаг = КопаетКамень.Шаг.КОПАТЬ;
               if (this.шагС - this.рядомСказалВ >= 600L) {
                  this.рядомСказалВ = this.шагС;
                  who.ответить(Lines.КАМЕНЬ_РЯДОМ, this.ты);
               }
            } else {
               if (!this.лесенкаДома(мир, who)) {
                  this.кончил = true;
                  return;
               }

               this.шаг = КопаетКамень.Шаг.ИДТИ;
               this.идуОткуда = who.method_73189();
            }

            McFriend.LOGGER
               .info(
                  "Боря: камень — {}: копаю себе {} камня, лесенка от {} на {}, ступеней {}, клеток в плане {}",
                  new Object[]{
                     this.ты != null ? "рядом с тобой" : "дома",
                     this.надо,
                     this.верх.method_23854(),
                     this.куда,
                     this.ступеней == 0 ? "до камня" : this.ступеней,
                     this.клетки.size()
                  }
               );
         }
      } else {
         this.кончил = true;
      }
   }

   private boolean лесенкаДома(class_3218 мир, BoryaEntity who) {
      ЗапасДерева з = who.запасДерева();
      HomeMemory.Дом дом = who.дом().дом();
      if (з.лесенка() != null) {
         class_2338 б = з.лесенка();
         boolean загружена = мир.method_8477(б);
         boolean неУДома = ЗапасБлоков.отКраяДома(дом, б.method_10263() + 0.5, б.method_10260() + 0.5) > 32.0;
         boolean план = загружена && неУДома && this.спланировать(мир, б, з.лесенкаКуда(), дом, з.лесенкаГлубже());
         boolean естьЧто = план && this.естьЧтоКопать(мир);
         if (естьЧто) {
            return true;
         }

         McFriend.LOGGER
            .info(
               "Боря: камень — своя лесенка {} больше не годится ({}), ищу другое место",
               б.method_23854(),
               !загружена
                  ? "не загружена"
                  : (!неУДома ? "у дома" : (!план ? "план не вышел: " + this.почемуНет : "всё выкопано, клеток " + this.клетки.size()))
            );
         з.безКамня.add(б);
         з.лесенка(null, class_2350.field_11043, 0);
      }

      ЗапасБлоков.Яма место = who.запасБлоков().место(who, мир, дом);
      if (место != null && this.попробовать(мир, who, дом, верх(мир, место.центр.method_10263(), место.центр.method_10260()))) {
         return true;
      } else {
         int cx = (int)Math.floor(дом.x());
         int cz = (int)Math.floor(дом.z());
         List<class_2338> места = new ArrayList<>();
         int даль = 88;

         for (int dx = -даль; dx <= даль; dx += 4) {
            for (int dz = -даль; dz <= даль; dz += 4) {
               int x = cx + dx;
               int z = cz + dz;
               double от = ЗапасБлоков.отКраяДома(дом, x + 0.5, z + 0.5);
               if (от > 35.0 && от <= 64.0 && мир.method_22340(new class_2338(x, 0, z))) {
                  места.add(new class_2338(x, 0, z));
               }
            }
         }

         места.sort(Comparator.comparingDouble(px -> ЗапасБлоков.отКраяДома(дом, px.method_10263() + 0.5, px.method_10260() + 0.5)));

         for (class_2338 p : места.subList(0, Math.min(места.size(), 150))) {
            class_2338 в = верх(мир, p.method_10263(), p.method_10260());
            if (в != null && this.попробовать(мир, who, дом, в)) {
               return true;
            }
         }

         з.камняНетРядом(мир);
         return false;
      }
   }

   private boolean попробовать(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, class_2338 в) {
      ЗапасДерева з = who.запасДерева();
      if (в != null
         && !з.безКамня.stream().anyMatch(б -> б.method_10262(в) < 16.0)
         && годенВерх(мир, в, дом)
         && !(ЗапасБлоков.отКраяДома(дом, в.method_10263() + 0.5, в.method_10260() + 0.5) <= 35.0)) {
         for (class_2350 d : стороны(в.method_10263() + 0.5 - дом.x(), в.method_10260() + 0.5 - дом.z())) {
            if (this.спланировать(мир, в, d, дом, 0)) {
               з.лесенка(в, d, this.ступеней);
               return true;
            }
         }

         з.безКамня.add(в);
         return false;
      } else {
         return false;
      }
   }

   private boolean лесенкаРядом(class_3218 мир, BoryaEntity who) {
      class_2338 тут = this.ты.method_24515();
      List<class_2338> места = new ArrayList<>();

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            if (Math.abs(dx) > 1 || Math.abs(dz) > 1) {
               class_2338 в = верх(мир, тут.method_10263() + dx, тут.method_10260() + dz);
               if (в != null
                  && Math.abs(в.method_10264() - (тут.method_10264() - 1)) <= 2
                  && годенВерх(мир, в, null)
                  && who.запасДерева().безКамня.stream().noneMatch(б -> б.method_10262(в) < 9.0)) {
                  места.add(в);
               }
            }
         }
      }

      места.sort(Comparator.comparingDouble(p -> p.method_19770(who.method_73189())));

      for (class_2338 в : места) {
         for (class_2350 d : стороны(в.method_10263() + 0.5 - this.ты.method_23317(), в.method_10260() + 0.5 - this.ты.method_23321())) {
            if (this.спланировать(мир, в, d, null, 0)) {
               return true;
            }
         }
      }

      return false;
   }

   private static class_2338 верх(class_3218 мир, int x, int z) {
      if (!мир.method_22340(new class_2338(x, 0, z))) {
         return null;
      } else {
         int y = мир.method_8624(class_2903.field_13203, x, z) - 1;
         return new class_2338(x, y, z);
      }
   }

   private static boolean годенВерх(class_3218 мир, class_2338 в, HomeMemory.Дом дом) {
      class_2680 s = мир.method_8320(в);
      if (s.method_26227().method_15769()
         && !(s.method_26204() instanceof class_2346)
         && (
            s.method_26164(class_3481.field_29822)
               || s.method_26164(class_3481.field_25806)
               || s.method_27852(class_2246.field_10445)
               || s.method_27852(class_2246.field_10491)
         )) {
         return !Placed.of(мир).естьРядом(в, 2) && (дом == null || !BoryaBed.вДоме(дом, в)) ? Terrain.standable(мир, в.method_10084(), 1.8) : false;
      } else {
         return false;
      }
   }

   private static List<class_2350> стороны(double dx, double dz) {
      List<class_2350> все = new ArrayList<>(class_2353.field_11062.method_29716().toList());
      все.sort(Comparator.comparingDouble(d -> -(d.method_10148() * dx + d.method_10165() * dz)));
      return все;
   }

   private boolean спланировать(class_3218 мир, class_2338 в, class_2350 d, HomeMemory.Дом дом, int ступеней) {
      this.клетки.clear();
      this.стоять.clear();
      boolean первый = ступеней <= 0;
      List<class_2338> клетки = new ArrayList<>();
      List<class_2338> стоять = new ArrayList<>();
      List<class_2338> полы = new ArrayList<>();
      class_2338 столб = в;
      int ноги = в.method_10264() + 1;
      int ступ = 0;
      boolean камень = false;

      while (первый ? !камень : ступ < ступеней) {
         if (++ступ > 8) {
            this.почемуНет = "камня до 8 ступеней нет";
            return false;
         }

         class_2338 с = столб.method_10093(d);
         class_2338 стой = new class_2338(столб.method_10263(), ноги, столб.method_10260());
         int н = ноги - 1;
         class_2338 пол = new class_2338(с.method_10263(), н - 1, с.method_10260());

         for (int h = 2; h >= 0; h--) {
            клетки.add(new class_2338(с.method_10263(), н + h, с.method_10260()));
            стоять.add(стой);
            полы.add(пол);
         }

         камень = даётКамень(мир.method_8320(new class_2338(с.method_10263(), н + 1, с.method_10260())));
         столб = с;
         ноги = н;
      }

      int ступенейКлеток = клетки.size();

      for (int j = 0; j < (дом == null ? 8 : 10); j++) {
         class_2338 с = столб.method_10093(d);
         class_2338 стой = new class_2338(столб.method_10263(), ноги, столб.method_10260());
         class_2338 пол = new class_2338(с.method_10263(), ноги - 1, с.method_10260());
         клетки.add(new class_2338(с.method_10263(), ноги + 1, с.method_10260()));
         стоять.add(стой);
         полы.add(пол);
         клетки.add(new class_2338(с.method_10263(), ноги, с.method_10260()));
         стоять.add(стой);
         полы.add(пол);
         столб = с;
      }

      Set<Long> план = new HashSet<>();

      for (class_2338 к : клетки) {
         план.add(к.method_10063());
      }

      Placed поставил = Placed.of(мир);
      int годных = клетки.size();

      for (int i = 0; i < клетки.size(); i++) {
         if (!годна(мир, клетки.get(i), дом, поставил, план, первый) || !твёрдый(мир, полы.get(i))) {
            if (i < ступенейКлеток) {
               this.почемуНет = "ступень "
                  + (i / 3 + 1)
                  + ", клетка "
                  + клетки.get(i).method_23854()
                  + " "
                  + мир.method_8320(клетки.get(i)).method_26204()
                  + ", пол "
                  + мир.method_8320(полы.get(i)).method_26204();
               return false;
            }

            годных = ступенейКлеток + (i - ступенейКлеток) / 2 * 2;
            break;
         }
      }

      this.клетки.addAll(клетки.subList(0, годных));
      this.стоять.addAll(стоять.subList(0, годных));
      this.свои = new HashSet<>();

      for (class_2338 к : this.клетки) {
         this.свои.add(к.method_10063());
      }

      this.верх = в;
      this.куда = d;
      this.ступеней = ступ;
      return true;
   }

   private boolean естьЧтоКопать(class_3218 мир) {
      for (class_2338 к : this.клетки) {
         if (!пусто(мир, к)) {
            return true;
         }
      }

      return false;
   }

   static boolean даётКамень(class_2680 s) {
      return s.method_27852(class_2246.field_10340)
         || s.method_27852(class_2246.field_10445)
         || s.method_27852(class_2246.field_28888)
         || s.method_27852(class_2246.field_29031)
         || s.method_27852(class_2246.field_23869);
   }

   private static boolean пусто(class_3218 мир, class_2338 к) {
      class_2680 s = мир.method_8320(к);
      return s.method_26215() || s.method_45474() && s.method_26227().method_15769() && s.method_26220(мир, к).method_1110();
   }

   private static boolean твёрдый(class_3218 мир, class_2338 к) {
      class_2680 s = мир.method_8320(к);
      return s.method_26227().method_15769() && !s.method_26220(мир, к).method_1110();
   }

   private static boolean надЗемлёй(class_3218 мир, class_2338 к) {
      return к.method_10264() >= мир.method_8624(class_2903.field_13203, к.method_10263(), к.method_10260());
   }

   private static boolean годна(class_3218 мир, class_2338 к, HomeMemory.Дом дом, Placed поставил, Set<Long> план, boolean первый) {
      if (!мир.method_8477(к)) {
         return false;
      } else {
         class_2680 s = мир.method_8320(к);
         if (пусто(мир, к)) {
            return !первый || надЗемлёй(мир, к);
         } else if (s.method_26227().method_15769()
            && !(s.method_26204() instanceof class_2346)
            && !(s.method_26204() instanceof class_2384)
            && !s.method_31709()
            && !поставил.есть(к)
            && (дом == null || !BoryaBed.вДоме(дом, к))) {
            float твёрдость = s.method_26214(мир, к);
            if (!(твёрдость < 0.0F) && !(твёрдость > 3.5F) && (s.method_26164(class_3481.field_33715) || s.method_26164(class_3481.field_33716))) {
               if (мир.method_8320(к.method_10084()).method_26204() instanceof class_2346) {
                  return false;
               } else {
                  for (class_2350 с : class_2350.values()) {
                     class_2338 р = к.method_10093(с);
                     class_2680 rs = мир.method_8320(р);
                     if (!rs.method_26227().method_15769()) {
                        return false;
                     }

                     if (!план.contains(р.method_10063()) && пусто(мир, р) && !надЗемлёй(мир, р)) {
                        return false;
                     }
                  }

                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && !this.кончил) {
         long сейчас = мир.method_75260();
         this.идуСказать(who);
         if (this.цель != null && !пусто(мир, this.цель) && !годна(мир, this.цель, who.дом().дом(), Placed.of(мир), this.свои, false)) {
            McFriend.LOGGER.info("Боря: камень — клетку {} копать уже нельзя, кончаю", this.цель.method_23854());
            мир.method_8517(who.method_5628(), this.цель, -1);
            this.кончил = true;
         } else {
            if (this.цель == null) {
               if (!who.method_24828()) {
                  return;
               }

               if (this.хватает(who)) {
                  McFriend.LOGGER.info("Боря: камень — хватает: выкопал камня {}, у меня {}", this.камняВыкопал, ДеревянныеВещи.камняУНего(who));
                  if (this.ты != null) {
                     who.запасДерева().камняРядомХватит();
                  }

                  this.кончил = true;
                  return;
               }

               if (this.шаг == КопаетКамень.Шаг.КОПАТЬ && сейчас - this.выкопалВ > 600L || this.шаг == КопаетКамень.Шаг.ИДТИ && сейчас - this.шагС > 1200L) {
                  McFriend.LOGGER
                     .info(
                        "Боря: камень — {} с без толку ({}), бросаю это место",
                        (сейчас - Math.max(this.выкопалВ, this.шагС)) / 20L,
                        this.шаг == КопаетКамень.Шаг.ИДТИ ? "не дошёл" : "ни блока"
                     );
                  this.плохое(who);
                  this.кончил = true;
                  return;
               }

               while (this.номер < this.клетки.size() && пусто(мир, this.клетки.get(this.номер))) {
                  this.номер++;
               }

               if (this.номер >= this.клетки.size()) {
                  McFriend.LOGGER.info("Боря: камень — лесенка {} кончилась: выкопал камня {}", this.верх.method_23854(), this.камняВыкопал);
                  who.запасДерева().безКамня.add(this.верх);
                  if (this.ты == null) {
                     who.запасДерева().лесенка(null, class_2350.field_11043, 0);
                  }

                  this.кончил = true;
                  return;
               }

               this.цель = this.клетки.get(this.номер);
               this.стать = this.стоять.get(this.номер);
            }

            class_2338 б = this.цель;

            for (class_1657 игрок : мир.method_18456()) {
               if (игрок.method_5829().method_994(new class_238(б).method_1009(0.0, 1.0, 0.0))) {
                  return;
               }
            }

            if (who.method_24828() && Блоки.достать(мир, who.method_73189(), who.method_33571(), б)) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
               }

               this.trip = -1;
               if (this.шаг == КопаетКамень.Шаг.ИДТИ) {
                  this.шаг = КопаетКамень.Шаг.КОПАТЬ;
                  this.выкопалВ = сейчас;
               }

               who.копаетДелом();
               class_2680 было = мир.method_8320(б);
               boolean камень = даётКамень(было);
               class_1799 рука = who.method_6047();
               if (копнул != null) {
                  копнул.accept(б.method_10062(), было);
               }

               if (Burrow.выкопать(who, мир, б, this)) {
                  this.выкопал++;
                  this.выкопалВ = сейчас;
                  this.цель = null;
                  if (камень) {
                     this.камняВыкопал++;
                  }

                  if (было.method_26164(class_3481.field_33715) && рука == who.method_6047() && рука.method_31573(net.minecraft.class_3489.field_42614)) {
                     рука.method_7970(1, who, class_1304.field_6173);
                  }
               }
            } else {
               this.подойти(who, мир, this.стать, сейчас);
            }
         }
      }
   }

   private boolean хватает(BoryaEntity who) {
      return this.камняВыкопал >= this.надо || ДеревянныеВещи.ждутКамня(ДеревянныеВещи.нужны(who), ДеревянныеВещи.камняУНего(who)).isEmpty();
   }

   private void идуСказать(BoryaEntity who) {
      if (this.идуОткуда != null) {
         if (this.шаг != КопаетКамень.Шаг.ИДТИ) {
            this.идуОткуда = null;
         } else if (!(Math.hypot(who.method_23317() - this.идуОткуда.field_1352, who.method_23321() - this.идуОткуда.field_1350) < 1.5)) {
            this.идуОткуда = null;
            if (ДеревянныеВещи.тыРядом(who) != null) {
               Object знак = new Object();
               who.смотретьПокаГоворит(class_243.method_24953(this.верх.method_10084()), знак);
               Remark.сказать(who, Lines.КАМЕНЬ_ИДУ, знак);
            }
         }
      }
   }

   private void плохое(BoryaEntity who) {
      if (this.ты != null) {
         who.запасДерева().камняРядомПусто();
      } else {
         who.запасДерева().безКамня.add(this.верх);
         who.запасДерева().лесенка(null, class_2350.field_11043, 0);
      }
   }

   private void подойти(BoryaEntity who, class_3218 мир, class_2338 куда, long сейчас) {
      boolean идёт = this.trip >= 0 && who.trip() == this.trip;
      boolean ушла = this.послан == null || !this.послан.equals(куда);
      if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
         if (!идёт && !ушла && this.trip >= 0) {
            this.неВышло++;
         }

         if (this.неВышло >= 3) {
            McFriend.LOGGER.info("Боря: камень — до {} трижды не дошёл, бросаю это место", куда.method_23854());
            this.плохое(who);
            this.кончил = true;
            return;
         }

         who.вплавь(true);
         who.hurry(this.шаг == КопаетКамень.Шаг.ИДТИ && who.method_5707(class_243.method_24953(куда)) > 256.0);
         if (who.sendTo(куда)) {
            this.trip = who.trip();
            this.послан = куда.method_10062();
         } else {
            this.неВышло++;
         }

         this.идтиНеРаньше = сейчас + 20L;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (!(!this.кончил && who.method_73183() instanceof class_3218 мир)) {
         return true;
      } else if (ЗапасБлоков.закат(мир)
         || Sleep.тыЛёг(мир, who)
         || who.meters().value("энергия") < 3.0
         || !who.естьКирка() && this.цель != null && даётКамень(мир.method_8320(this.цель))) {
         return true;
      } else if (мир.method_8419() && мир.method_8520(who.method_24515().method_10084())) {
         return true;
      } else {
         return this.ты == null ? false : !this.ты.method_5805() || this.ты.method_7325() || who.method_5739(this.ты) > 24.0 || this.тыДалеко(who);
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      if (this.цель != null) {
         who.method_73183().method_8517(who.method_5628(), this.цель, -1);
      }

      if (this.ты != null && this.ты.method_5805() && who.method_5739(this.ты) <= 24.0 && this.тыДалеко(who)) {
         who.ответить(Lines.КАМЕНЬ_УБЕЖАЛ, this.ты);
      }

      if (this.выкопал > 0) {
         McFriend.LOGGER
            .info("Боря: камень — выкопал {} блоков, камня {}, у меня камня {}", new Object[]{this.выкопал, this.камняВыкопал, ДеревянныеВещи.камняУНего(who)});
      }

      who.hurry(false);
      who.строить(false);
      who.копатьЗаБлоками(false);
      this.trip = -1;
      this.цель = null;
      this.ты = null;
      this.шаг = null;
   }

   private static enum Шаг {
      ИДТИ,
      КОПАТЬ;
   }
}

package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_5803;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Ягоды implements Task {
   static final int RANK = 11;
   static final int ЛОЗА_ДАЛЬ = 8;
   static final double ДОТЯНЕТСЯ = 2.6;
   static final int ДОЛЬШЕ = 800;
   static final int ПОТОМ_РАЗ_ИЗ = 3;
   static final int СТОЛБ_ДО = 6;
   static final long НЕ_ДОСТАТЬ_ТИКОВ = 1200L;
   private static final Map<class_2338, Long> НЕ_ДОСТАТЬ = new HashMap<>();
   private Ягоды.Шаг шаг = Ягоды.Шаг.ИДЁТ;
   private class_2338 лоза;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean впервые;
   private boolean спросил;
   private boolean засвечусь;
   private boolean съел;
   private boolean кончил;
   private Pillar столб;
   private class_2338 низ;
   private int съедено;
   private boolean ест;
   private int наВерху;
   static final int НА_ВЕРХУ = 15;
   static final int ПОДНЯТЬ_ТИКОВ = 160;
   static final double ПОДНЯТЬ_ДАЛЬ = 6.0;
   static final String ХОЧУ = "ягоды";
   private long сбилВ = -1L;
   private long поднимаетС = -1L;
   private boolean ягодаВнизу;
   private class_1799 вМешке = class_1799.field_8037;
   private class_1799 костюм = class_1799.field_8037;
   private boolean вРуке;
   private int ждал;
   private int пауза;
   private int жевал;
   private int жевать;
   private static final Map<BoryaEntity, long[]> РЯДОМ = new WeakHashMap<>();
   private int искалВ = -1073741824;
   private boolean нашёл;

   @Override
   public String name() {
      return "рвёт ягоды";
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case ИДЁТ -> "идёт к ягодам";
         case СТРОИТ -> "строит столб к ягодам";
         case РВЁТ -> this.съел ? "съел ягоду" : "рвёт";
         case ПОДБИРАЕТ -> "поднимает ягоду";
         case ЖУЁТ -> "жуёт ягоду";
         case РАЗБИРАЕТ -> "разбирает столб";
      };
   }

   @Override
   public int rank() {
      return 11;
   }

   static boolean впервые(BoryaEntity who) {
      return who.met().встреч(Lines.ШАХТА_ЯГОДЫ_ЧТО) == 0;
   }

   static boolean голоден(BoryaEntity who) {
      double сыт = Поесть.сытость(who);
      return сыт < 5.0 && Поесть.выбрать(who, сыт).method_7960();
   }

   static boolean голодКЯгодам(BoryaEntity who, class_3218 мир) {
      if (голоден(who) && Теснота.подЗемлёй(мир, who.method_24515())) {
         long[] было = РЯДОМ.get(who);
         if (было != null && who.field_6012 - было[0] < 10L && who.field_6012 >= было[0]) {
            return было[1] != 0L;
         } else {
            boolean есть = лоза(мир, who) != null;
            РЯДОМ.put(who, new long[]{who.field_6012, есть ? 1L : 0L});
            return есть;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (!(who.method_73183() instanceof class_3218 мир && Теснота.подЗемлёй(мир, who.method_24515()) && ПодЗемлёй.свободен(who))) {
         return false;
      } else if (Lines.ШАХТА_ПЫШНАЯ.equals(ПодЗемлёй.пещера(мир, who.method_24515())) && who.met().встреч(Lines.ШАХТА_ПЫШНАЯ) == 0) {
         return false;
      } else {
         class_1657 ты = ПодЗемлёй.ты(who);
         boolean попробовать = впервые(who) && ты != null && who.method_5739(ты) <= 8.0;
         if (!попробовать && !голоден(who)) {
            return false;
         } else {
            if (who.field_6012 - this.искалВ >= 10 || who.field_6012 < this.искалВ) {
               this.искалВ = who.field_6012;
               this.нашёл = лоза(мир, who) != null;
            }

            return this.нашёл;
         }
      }
   }

   static class_2338 лоза(class_3218 мир, BoryaEntity who) {
      long сейчас = мир.method_75260();
      НЕ_ДОСТАТЬ.values().removeIf(до -> до <= сейчас);
      class_2338 я = who.method_24515();
      class_243 глаза = who.method_33571();
      class_2338 лучшая = null;
      double ближе = Double.MAX_VALUE;

      for (class_2338 к : class_2338.method_10097(я.method_10069(-8, -2, -8), я.method_10069(8, 9, 8))) {
         class_2680 что = мир.method_8320(к);
         if (что.method_26204() instanceof class_5803 && class_5803.method_33618(что) && !НЕ_ДОСТАТЬ.containsKey(к)) {
            class_243 ягода = class_243.method_24953(к);
            double даль = ягода.method_1025(глаза);
            if (!(даль >= ближе)
               && мир.method_17742(new class_3959(глаза, ягода, class_3960.field_17558, class_242.field_1348, who)).method_17783() == class_240.field_1333) {
               ближе = даль;
               лучшая = к.method_10062();
            }
         }
      }

      return лучшая;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.лоза = who.method_73183() instanceof class_3218 мир ? лоза(мир, who) : null;
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.field_6012;
      this.впервые = впервые(who);
      this.ест = голоден(who);
      this.съедено = 0;
      this.кончил = this.лоза == null;
      this.кЛозе();
      if (this.кончил) {
         this.нашёл = false;
         this.искалВ = who.field_6012;
      }

      if (!this.кончил) {
         who.строить(true);
         who.копатьЗаБлоками(true);
         McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", this.впервые ? "впервые вижу" : "голоден", this.лоза.method_23854());
      }
   }

   private void кЛозе() {
      this.шаг = Ягоды.Шаг.ИДЁТ;
      this.посылка.сброс();
      this.trip = -1;
      this.спросил = false;
      this.засвечусь = false;
      this.съел = false;
      this.низ = null;
      this.наВерху = 0;
      this.сбилВ = -1L;
      this.поднимаетС = -1L;
      this.ягодаВнизу = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_73183() instanceof class_3218 мир) {
         if (who.field_6012 - this.с > 800 && this.шаг != Ягоды.Шаг.РАЗБИРАЕТ) {
            this.ест = false;
            if (this.столб != null) {
               this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
            } else {
               this.кончил = true;
            }
         } else if (this.шаг == Ягоды.Шаг.РАЗБИРАЕТ) {
            if (this.столб == null || this.столб.разобрать(who, мир)) {
               this.столб = null;
               if (this.ягодаВнизу) {
                  this.ягодаВнизу = false;
                  this.шаг = Ягоды.Шаг.ПОДБИРАЕТ;
                  this.поднимаетС = мир.method_75260();
                  return;
               }

               this.дальше(who, мир);
            }
         } else if (this.съел) {
            if (!who.bubble().моя(this)) {
               this.слезтьИли(who, мир);
            }
         } else if (this.шаг == Ягоды.Шаг.ПОДБИРАЕТ) {
            this.подбирать(who, мир);
         } else if (this.шаг == Ягоды.Шаг.ЖУЁТ) {
            this.жевать(who, мир);
         } else if (this.впервые && this.ты != null && who.method_5739(this.ты) > 8.0 && !who.bubble().моя(this)) {
            McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", who.method_5739(this.ты)));
            this.бросить(who, мир);
         } else {
            class_2680 что = мир.method_8320(this.лоза);
            if (что.method_26204() instanceof class_5803 && class_5803.method_33618(что)) {
               class_243 ягода = class_243.method_24953(this.лоза);
               Gaze.глазами(who, ягода);
               if (who.method_33571().method_1022(ягода) <= 2.6 && (this.шаг != Ягоды.Шаг.СТРОИТ || who.method_24828())) {
                  this.рвать(who, мир, что);
               } else if (this.шаг == Ягоды.Шаг.СТРОИТ) {
                  if (this.столб.готов()) {
                     this.столб.держать(who);
                     if (++this.наВерху > 15) {
                        this.недостать(who, мир, "достроил столб, а не дотянуться");
                     }
                  } else if (!this.столб.строить(who, мир)) {
                     this.недостать(who, мир, "столб не строится");
                  }
               } else if (this.посылка.пора(who, ягода, 1.5)) {
                  this.посылка.отметить(who);
                  class_2338 к = this.низ == null ? this.гдеВстать(мир, who) : null;
                  if (к != null && who.sendTo(к)) {
                     this.trip = who.trip();
                     this.посылка.послал(who, ягода);
                  } else {
                     if (this.низ == null) {
                        this.низ = this.подЛозой(мир, who);
                        if (this.низ == null) {
                           this.недостать(who, мир, "под лозой встать негде");
                           return;
                        }
                     }

                     if (who.method_24515().equals(this.низ) && who.method_24828()) {
                        int высота = class_3532.method_15384(
                           this.лоза.method_10264() + 0.5 - 2.3000000000000003 - (this.низ.method_10264() + who.method_5751())
                        );
                        this.столб = высота > 6 ? null : Pillar.вверх(who, мир, Math.max(1, высота));
                        if (this.столб == null) {
                           this.недостать(who, мир, высота > 6 ? "высоко, столб в " + высота : "столб не поставить");
                        } else {
                           who.stop();
                           this.шаг = Ягоды.Шаг.СТРОИТ;
                           McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", высота, this.низ.method_23854());
                        }
                     } else if (!who.sendTo(this.низ)) {
                        this.недостать(who, мир, "под лозу не дойти");
                     } else {
                        this.trip = who.trip();
                        this.посылка.послал(who, ягода);
                     }
                  }
               }
            } else {
               this.слезтьИли(who, мир);
            }
         }
      }
   }

   private void рвать(BoryaEntity who, class_3218 мир, class_2680 что) {
      if (this.шаг == Ягоды.Шаг.СТРОИТ && this.столб != null) {
         this.столб.держать(who);
      } else {
         who.stop();
      }

      if (!this.спросил) {
         this.спросил = true;
         if (впервые(who)) {
            this.засвечусь = who.method_59922().method_43048(6) == 0;
            Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
            if (Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_ЧТО, this, метки, метки)) {
               return;
            }

            this.засвечусь = false;
         }
      }

      if (!who.bubble().моя(this)) {
         this.сбить(мир, who, что);
      }
   }

   private void слезтьИли(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.дальше(who, мир);
      }
   }

   private void дальше(BoryaEntity who, class_3218 мир) {
      double сыт = Поесть.сытость(who);
      boolean ещё = this.ест && сыт < 7.0 && Поесть.выбрать(who, сыт).method_7960() && who.field_6012 - this.с < 800;
      class_2338 следующая = ещё ? лоза(мир, who) : null;
      if (следующая == null) {
         this.кончил = true;
      } else {
         this.лоза = следующая;
         this.впервые = false;
         this.кЛозе();
      }
   }

   private void бросить(BoryaEntity who, class_3218 мир) {
      this.впервые = false;
      this.ест = false;
      if (this.столб != null) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.кончил = true;
      }
   }

   private void недостать(BoryaEntity who, class_3218 мир, String почему) {
      НЕ_ДОСТАТЬ.put(this.лоза, мир.method_75260() + 1200L);
      McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.лоза.method_23854(), почему);
      if (this.столб != null && !this.столб.блоки.isEmpty()) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.столб = null;
         this.дальше(who, мир);
      }
   }

   private class_2338 гдеВстать(class_3218 мир, BoryaEntity who) {
      class_2338 лучшая = null;

      for (class_2338 к : class_2338.method_10097(this.лоза.method_10069(-2, -4, -2), this.лоза.method_10069(2, 0, 2))) {
         if (Terrain.standable(мир, к, who.method_17682())
            && !(class_243.method_24955(к).method_1031(0.0, who.method_5751(), 0.0).method_1022(class_243.method_24953(this.лоза)) > 2.4)
            && (лучшая == null || к.method_10262(who.method_24515()) < лучшая.method_10262(who.method_24515()))) {
            лучшая = к.method_10062();
         }
      }

      return лучшая;
   }

   private class_2338 подЛозой(class_3218 мир, BoryaEntity who) {
      for (int dy = 1; dy <= 12; dy++) {
         class_2338 к = this.лоза.method_10087(dy);
         if (Terrain.standable(мир, к, who.method_17682())) {
            return к.method_10062();
         }

         if (!мир.method_8320(к).method_26220(мир, к).method_1110()) {
            return null;
         }
      }

      return null;
   }

   private void сбить(class_3218 мир, BoryaEntity who, class_2680 что) {
      who.method_6104(class_1268.field_5808);
      class_5803.method_33619(who, что, мир, this.лоза);
      this.сбилВ = мир.method_75260();
      this.поднимаетС = this.сбилВ;
      this.ягодаВнизу = false;
      this.шаг = Ягоды.Шаг.ПОДБИРАЕТ;
      class_243 откуда = class_243.method_24953(this.лоза);
      who.хочу("ягоды", лежит -> лежит.method_6983().method_31574(class_1802.field_28659) && лежит.method_73189().method_1022(откуда) <= 6.0, this.сбилВ + 800L);
      McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.лоза.method_23854());
   }

   private class_1542 упавшая(class_3218 мир, BoryaEntity who) {
      class_243 откуда = class_243.method_24953(this.лоза);
      class_1542 лучшая = null;

      for (class_1542 лежит : мир.method_8390(
         class_1542.class,
         new class_238(this.лоза).method_1014(6.0),
         л -> л.method_5805() && л.method_6983().method_31574(class_1802.field_28659) && л.method_73189().method_1022(откуда) <= 6.0
      )) {
         if (лучшая == null || лежит.method_5858(who) < лучшая.method_5858(who)) {
            лучшая = лежит;
         }
      }

      return лучшая;
   }

   private void подбирать(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      BoryaEntity.Подобрал п = who.подобрал();
      if (п != null && п.что().method_31574(class_1802.field_28659) && п.когда() >= this.сбилВ) {
         who.неХочу("ягоды");
         this.начатьЖевать(who, мир);
      } else {
         class_1542 лежит = this.упавшая(мир, who);
         long ждёт = мир.method_75260() - this.поднимаетС;
         if ((лежит != null || ждёт <= 20L) && ждёт <= 160L) {
            if (лежит != null) {
               Gaze.глазами(who, лежит);
               if (лежит.method_24828()) {
                  if (this.столб != null) {
                     if (лежит.method_23318() < who.method_23318() - 0.6) {
                        McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                        this.ягодаВнизу = true;
                        this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
                     }
                  } else {
                     if (who.method_5739(лежит) > 1.2 && this.посылка.пора(who, лежит.method_73189(), 1.5)) {
                        this.посылка.отметить(who);
                        if (who.sendTo(лежит.method_24515())) {
                           this.trip = who.trip();
                           this.посылка.послал(who, лежит.method_73189());
                        }
                     }
                  }
               }
            }
         } else {
            who.неХочу("ягоды");
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", лежит == null ? "её нет" : "не достать, в " + лежит.method_24515().method_23854());
            this.слезтьИли(who, мир);
         }
      }
   }

   private void начатьЖевать(BoryaEntity who, class_3218 мир) {
      this.вМешке = class_1799.field_8037;
      class_1263 мешок = who.bag();

      for (int i = 0; i < мешок.method_5439(); i++) {
         if (мешок.method_5438(i).method_31574(class_1802.field_28659)) {
            this.вМешке = мешок.method_5438(i);
            break;
         }
      }

      if (this.вМешке.method_7960()) {
         McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
         this.слезтьИли(who, мир);
      } else {
         if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
         }

         this.шаг = Ягоды.Шаг.ЖУЁТ;
         this.вРуке = false;
         this.костюм = class_1799.field_8037;
         class_1799 держал = who.method_6047();
         class_1799 неВлезло = держал.method_7960() ? class_1799.field_8037 : who.stow(держал);
         if (неВлезло.method_7960()) {
            this.костюм = this.вМешке.method_46651(1);
            who.method_6122(class_1268.field_5808, this.костюм);
            who.method_5946(class_1304.field_6173, 0.0F);
            this.вРуке = true;
         } else {
            who.method_6122(class_1268.field_5808, неВлезло);
         }

         this.пауза = Settings.get().eatPause();
         this.ждал = 0;
         this.жевал = 0;
         this.жевать = Math.max(1, Food.chewTicks(this.вМешке) - 1);
         McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
      }
   }

   private void жевать(BoryaEntity who, class_3218 мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      if (this.ждал < this.пауза) {
         this.ждал++;
         if (this.ждал == this.пауза && this.вРуке) {
            who.method_6019(class_1268.field_5808);
         }
      } else if (++this.жевал >= this.жевать) {
         if (this.вРуке && !who.method_6115()) {
            this.снятьКостюм(who);
            this.съел = true;
            this.шаг = Ягоды.Шаг.РВЁТ;
         } else {
            if (this.вРуке) {
               who.method_6021();
            }

            double даёт = Food.eat(who.bag(), this.вМешке);
            Meter сытость = who.meters().get("сытость");
            if (сытость != null) {
               сытость.add(даёт);
            }

            who.усталость().поел(who);
            мир.method_43128(null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.4F, 1.0F);
            this.снятьКостюм(who);
            this.съел = true;
            this.съедено++;
            this.шаг = Ягоды.Шаг.РВЁТ;
            McFriend.LOGGER
               .info(
                  "Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}",
                  String.format(Locale.ROOT, "%.1f", даёт),
                  String.format(Locale.ROOT, "%.1f", Поесть.сытость(who))
               );
            boolean послеВопроса = who.met().встреч(Lines.ШАХТА_ЯГОДЫ_СЪЕЛ) == 0 || this.засвечусь;
            if (послеВопроса || who.method_59922().method_43048(3) == 0) {
               Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
               Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_СЪЕЛ, this, метки, метки);
            }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || who.field_6012 - this.с > 800 && this.столб == null;
   }

   private void снятьКостюм(BoryaEntity who) {
      this.вМешке = class_1799.field_8037;
      if (this.вРуке) {
         this.вРуке = false;
         if (who.method_6115()) {
            who.method_6021();
         }

         if (who.method_6047() == this.костюм) {
            who.method_6122(class_1268.field_5808, class_1799.field_8037);
            who.method_5946(class_1304.field_6173, 2.0F);
         } else {
            class_1263 мешок = who.bag();

            for (int i = 0; i < мешок.method_5439(); i++) {
               if (мешок.method_5438(i) == this.костюм) {
                  мешок.method_5447(i, class_1799.field_8037);
                  break;
               }
            }
         }

         this.костюм = class_1799.field_8037;
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.неХочу("ягоды");
      this.снятьКостюм(who);
      who.строить(false);
      who.копатьЗаБлоками(false);
      if (this.лоза != null) {
         Gaze.отпустить(who, class_243.method_24953(this.лоза));
      }

      this.лоза = null;
      this.ты = null;
      this.trip = -1;
      this.столб = null;
      this.низ = null;
   }

   private static enum Шаг {
      ИДЁТ,
      СТРОИТ,
      РВЁТ,
      ПОДБИРАЕТ,
      ЖУЁТ,
      РАЗБИРАЕТ;
   }
}

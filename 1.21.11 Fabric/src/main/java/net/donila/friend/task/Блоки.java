package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Блоки implements Task {
   static final int RANK = 1;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
   static final int ИДТИ_ДОЛЬШЕ = 400;
   static final int ДОЙТИ_ДОЛЬШЕ = 1200;
   static final int МЕСТ = 3;
   static final double РУКА = 4.5;
   static final double ТЫ_УШЁЛ = 8.0;
   static final double ТЫ_ПРОПАЛ = 24.0;
   static final int У_СУНДУКА = 10;
   private Блоки.Шаг шаг;
   private Блоки.Шаг решено;
   private long смотрелВ = -20L;
   private boolean кончил;
   private class_1657 ты;
   private ЗапасБлоков.Яма яма;
   private class_2338 цель;
   private class_2338 стать;
   private int мест;
   private final Set<class_2338> неСтать = new HashSet<>();
   private int trip = -1;
   private class_2338 послан;
   private long идтиДо;
   private long шагС;
   private boolean пришёл;
   private class_2338 сундук;
   private class_2338 открыт;
   private boolean уСундука;
   private boolean переложил;
   private long паузаДо;
   private int выкопал;
   private long выкопалВ;
   static final int БЕЗ_ТОЛКУ = 600;
   private int дойти = 1200;
   private int неВышло;
   private double дальПослал = Double.MAX_VALUE;
   private long идтиНеРаньше;

   @Override
   public String name() {
      if (this.шаг == Блоки.Шаг.ВЗЯТЬ) {
         return "берёт блоки из сундука";
      } else {
         return this.шаг == Блоки.Шаг.ПОЛОЖИТЬ ? "кладёт лишние блоки в сундук" : "копает себе землю";
      }
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public String doing() {
      if (this.шаг == Блоки.Шаг.КОПАТЬ && !this.пришёл) {
         return "идёт на своё место";
      } else if (this.шаг == Блоки.Шаг.ВХОД && !this.пришёл) {
         return "идёт к месту у входа";
      } else {
         return this.цель == null ? "" : "копает " + this.цель.method_23854() + ", выкопал " + this.выкопал;
      }
   }

   static boolean копаетРядомСТобой(BoryaEntity who) {
      return who.tasks().current() instanceof Блоки б && б.шаг == Блоки.Шаг.РЯДОМ && б.ты != null;
   }

   static boolean копаетТут(BoryaEntity who) {
      return who.tasks().current() instanceof Блоки б && б.шаг == Блоки.Шаг.РЯДОМ && б.ты == null;
   }

   static boolean тыУшёл(BoryaEntity who) {
      return who.tasks().current() instanceof Блоки б && б.ты != null && !who.запасБлоков().отпущен() && who.method_5739(б.ты) > 8.0;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (!ЗапасБлоков.выключен()
         && !who.ordered()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && who.method_73183() instanceof class_3218 мир) {
         Task сейчас = who.tasks().current();
         if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода)) {
            return false;
         } else {
            ЗапасБлоков запас = who.запасБлоков();
            if (сейчас instanceof УВхода) {
               this.решено = запас.можноУВхода() ? Блоки.Шаг.ВХОД : null;
               this.ты = null;
               return this.решено != null;
            } else if (запас.можноРядом()) {
               this.решено = Блоки.Шаг.РЯДОМ;
               this.ты = запас.тыБлизко();
               return this.ты != null;
            } else if (запас.можноТут()) {
               this.решено = Блоки.Шаг.РЯДОМ;
               this.ты = null;
               return true;
            } else {
               long t = мир.method_75260();
               if (t - this.смотрелВ >= 20L) {
                  this.смотрелВ = t;
                  this.решено = this.чтоДома(who, мир, запас);
                  this.ты = null;
                  return this.решено != null;
               } else {
                  return this.решено != null && this.решено != Блоки.Шаг.РЯДОМ;
               }
            }
         }
      } else {
         return false;
      }
   }

   private Блоки.Шаг чтоДома(BoryaEntity who, class_3218 мир, ЗапасБлоков запас) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && запас.уСвоегоДома(who) && who.bag() instanceof МешокБори мешок) {
         int var8 = ЗапасБлоков.всего(who);
         if (мешок.блоковВМешке() >= 64 && сундукДома(who, мир, дом, true) != null) {
            return Блоки.Шаг.ПОЛОЖИТЬ;
         } else if (var8 < 128 && мешок.method_27070(new class_1799(class_1802.field_8831)) && сундукДома(who, мир, дом, false) != null) {
            return Блоки.Шаг.ВЗЯТЬ;
         } else if (запас.нужда() && ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && !(who.meters().value("энергия") < 5.0)) {
            ЗапасБлоков.Яма место = запас.место(who, мир, дом);
            return место != null && (!мир.method_8419() || !мир.method_8520(место.центр.method_10086(2))) ? Блоки.Шаг.КОПАТЬ : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.шаг = this.решено == null ? Блоки.Шаг.КОПАТЬ : this.решено;
      this.решено = null;
      this.смотрелВ = -20L;
      this.кончил = false;
      this.новая();
      this.trip = -1;
      this.послан = null;
      this.пришёл = false;
      this.сундук = null;
      this.открыт = null;
      this.уСундука = false;
      this.переложил = false;
      this.выкопал = 0;
      this.выкопалВ = who.method_73183().method_75260();
      this.яма = null;
      this.неВышло = 0;
      this.идтиНеРаньше = 0L;
      this.дойти = 1200;
      this.дальПослал = Double.MAX_VALUE;
      if (who.method_73183() instanceof class_3218 мир) {
         who.строить(who.естьЧемСтроить());
         who.копатьЗаБлоками(true);
         this.шагС = мир.method_75260();
         ЗапасБлоков var6 = who.запасБлоков();
         HomeMemory.Дом дом = who.дом().дом();
         switch (this.шаг) {
            case ВЗЯТЬ:
            case ПОЛОЖИТЬ:
               this.сундук = дом == null ? null : сундукДома(who, мир, дом, this.шаг == Блоки.Шаг.ПОЛОЖИТЬ);
               this.кончил = this.сундук == null;
               McFriend.LOGGER
                  .info(
                     "Боря: блоки — {} {}",
                     this.шаг == Блоки.Шаг.ВЗЯТЬ ? "иду взять из сундука" : "несу лишнее в сундук",
                     this.сундук == null ? "—" : this.сундук.method_23854()
                  );
               break;
            case КОПАТЬ:
               this.яма = дом == null ? null : var6.место(who, мир, дом);
               this.кончил = this.яма == null;
               if (this.яма != null && !var6.сказалУход()) {
                  class_1657 ты = мир.method_18460(who, 16.0);
                  if (ты != null && !ты.method_7325() && who.method_6057(ты)) {
                     who.ответить(var6.переехало() ? Lines.БЛОКИ_ПЕРЕЕХАЛ : Lines.БЛОКИ_ИДУ, ты);
                  }

                  var6.сказалУход(true);
               }

               McFriend.LOGGER
                  .info(
                     "Боря: блоки — иду копать землю на своё место {}, блоков {}",
                     this.яма == null ? "—" : this.яма.центр.method_23854(),
                     ЗапасБлоков.всего(who)
                  );
               break;
            case РЯДОМ:
               class_2338 где = this.ты != null ? this.ты.method_24515() : (var6.тутГде() != null ? var6.тутГде() : who.method_24515());
               this.яма = ЗапасБлоков.Яма.рядом(мир, где);
               if (this.ты != null && var6.рядомСказать(мир.method_75260())) {
                  who.ответить(Lines.БЛОКИ_РЯДОМ, this.ты);
               }

               McFriend.LOGGER.info("Боря: блоки — копаю рядом {}, блоков {}", this.ты != null ? "с тобой" : "с собой: ты отпустил", ЗапасБлоков.всего(who));
               break;
            case ВХОД:
               this.яма = var6.ямаУВхода(мир, who);
               this.кончил = this.яма == null;
               McFriend.LOGGER
                  .info(
                     "Боря: блоки — иду копать у входа в шахту {}, блоков {}", this.яма == null ? "—" : this.яма.центр.method_23854(), ЗапасБлоков.всего(who)
                  );
         }

         class_2338 куда = this.сундук != null ? this.сундук : (this.яма != null ? this.яма.центр : null);
         if (куда != null) {
            this.дойти = Math.max(1200, (int)(Math.sqrt(who.method_5707(class_243.method_24953(куда))) * 10.0));
         }
      } else {
         this.кончил = true;
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && !this.кончил) {
         long сейчас = мир.method_75260();
         switch (this.шаг) {
            case ВЗЯТЬ:
            case ПОЛОЖИТЬ:
               this.уСундука(who, мир, сейчас);
               break;
            case КОПАТЬ:
            case ВХОД:
               this.копатьНаМесте(who, мир, сейчас);
               break;
            case РЯДОМ:
               this.копать(who, мир, сейчас, who.дом().дом());
               if (this.кончил && this.ты != null) {
                  who.запасБлоков().рядомПусто();
               } else if (this.кончил) {
                  who.запасБлоков().тутПусто(who);
               }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (!(!this.кончил && who.method_73183() instanceof class_3218 мир)) {
         return true;
      } else if (this.шаг == Блоки.Шаг.ВЗЯТЬ || this.шаг == Блоки.Шаг.ПОЛОЖИТЬ) {
         return false;
      } else if (ЗапасБлоков.всего(who) >= 128 || ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0) {
         return true;
      } else if (this.шаг == Блоки.Шаг.КОПАТЬ) {
         return this.яма != null && мир.method_8419() && мир.method_8520(this.яма.центр.method_10086(2));
      } else if (this.шаг == Блоки.Шаг.ВХОД) {
         return !who.шахта().ждётУВхода(who) || this.яма != null && мир.method_8419() && мир.method_8520(this.яма.центр.method_10086(2));
      } else {
         if (this.ты != null && who.запасБлоков().отпущен()) {
            if (who.запасБлоков().уСвоегоДома(who)) {
               return true;
            }

            this.ты = null;
            McFriend.LOGGER.info("Боря: блоки — ты отпустил, пока копал рядом с тобой: копаю тут же, молча");
         }

         return this.ты == null
            ? !who.запасБлоков().отпущен() || мир.method_8419() && мир.method_8520(who.method_24515().method_10084())
            : !this.ты.method_5805()
               || this.ты.method_7325()
               || who.method_5739(this.ты) > 24.0
               || мир.method_8419() && мир.method_8520(this.ты.method_24515().method_10084());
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

      if (this.открыт != null) {
         Box.close(who.method_73183(), this.открыт);
         this.открыт = null;
      }

      if (this.шаг == Блоки.Шаг.РЯДОМ && this.ты != null && who.tasks().вытесняет() instanceof Follow) {
         who.ответить(Lines.БЛОКИ_УБЕЖАЛ, this.ты);
      }

      if (this.выкопал > 0) {
         McFriend.LOGGER.info("Боря: блоки — выкопал {}, блоков {}", this.выкопал, ЗапасБлоков.всего(who));
      }

      who.hurry(false);
      who.строить(false);
      who.копатьЗаБлоками(false);
      this.новая();
      this.trip = -1;
      this.ты = null;
      this.яма = null;
   }

   static class_2338 сундукДома(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом, boolean положить) {
      int cx = class_3532.method_15357(дом.x());
      int cz = class_3532.method_15357(дом.z());
      class_2338 лучший = null;
      double ближе = Double.MAX_VALUE;

      for (class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
         if (мир.method_8477(p) && мир.method_8320(p).method_26204() instanceof class_2281 && !Box.trapped(мир, p) && BoryaBed.вДоме(дом, p)) {
            double d = who.method_5707(class_243.method_24953(p));
            if (!(d >= ближе)) {
               class_1263 ящик = Box.at(мир, p);
               if (ящик != null && (положить ? местоЕсть(ящик) : Box.has(ящик, МешокБори::блок))) {
                  лучший = p.method_10062();
                  ближе = d;
               }
            }
         }
      }

      return лучший;
   }

   private static boolean местоЕсть(class_1263 ящик) {
      for (int i = 0; i < ящик.method_5439(); i++) {
         class_1799 s = ящик.method_5438(i);
         if (s.method_7960() || МешокБори.блок(s) && s.method_7947() < s.method_7914()) {
            return true;
         }
      }

      return false;
   }

   private void уСундука(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.сундук == null || !(мир.method_8320(this.сундук).method_26204() instanceof class_2281)) {
         this.кончил = true;
      } else if (this.уСундука) {
         Gaze.глазами(who, class_243.method_24953(this.сундук));
         if (сейчас >= this.паузаДо) {
            if (!this.переложил) {
               class_1263 ящик = Box.at(мир, this.сундук);
               if (ящик != null && who.bag() instanceof МешокБори мешок) {
                  int сколько = this.шаг == Блоки.Шаг.ВЗЯТЬ
                     ? взять(ящик, мешок, 128 - ЗапасБлоков.всего(who))
                     : положить(мешок, ящик, ЗапасБлоков.всего(who) - 128);
                  McFriend.LOGGER
                     .info(
                        "Боря: блоки — {} {} шт., блоков {}",
                        new Object[]{this.шаг == Блоки.Шаг.ВЗЯТЬ ? "взял из сундука" : "положил в сундук", сколько, ЗапасБлоков.всего(who)}
                     );
               }

               who.method_6104(class_1268.field_5808);
               this.переложил = true;
               this.паузаДо = сейчас + 10L;
            } else {
               Box.close(мир, this.сундук);
               this.открыт = null;
               this.кончил = true;
            }
         }
      } else if (this.подойти(who, this.сундук, 1.8)) {
         who.stop();
         this.trip = -1;
         Box.open(мир, this.сундук);
         this.открыт = this.сундук;
         Gaze.глазами(who, class_243.method_24953(this.сундук));
         this.уСундука = true;
         this.паузаДо = сейчас + 10L;
      } else {
         if (сейчас - this.шагС > this.дойти || this.неВышло >= 3) {
            McFriend.LOGGER.info("Боря: блоки — до сундука {} не дошёл", this.сундук.method_23854());
            this.кончил = true;
         }
      }
   }

   private static int взять(class_1263 ящик, МешокБори мешок, int надо) {
      int взял = 0;

      for (int i = 0; i < ящик.method_5439() && взял < надо; i++) {
         class_1799 s = ящик.method_5438(i);
         if (МешокБори.блок(s)) {
            int n = Math.min(s.method_7947(), надо - взял);
            class_1799 часть = s.method_46651(n);
            class_1799 ост = мешок.method_5491(часть);
            int легло = n - ост.method_7947();
            s.method_7934(легло);
            взял += легло;
            if (s.method_7960()) {
               ящик.method_5447(i, class_1799.field_8037);
            }

            if (легло < n) {
               break;
            }
         }
      }

      ящик.method_5431();
      мешок.добратьБлоки();
      return взял;
   }

   private static int положить(МешокБори мешок, class_1263 ящик, int лишнее) {
      int положил = 0;

      for (int i = 0; i < 27 && положил < лишнее; i++) {
         class_1799 s = мешок.method_5438(i);
         if (МешокБори.блок(s)) {
            int n = Math.min(s.method_7947(), лишнее - положил);
            class_1799 часть = s.method_46651(n);
            int легло = n - вЯщик(ящик, часть).method_7947();
            s.method_7934(легло);
            положил += легло;
            if (s.method_7960()) {
               мешок.method_5447(i, class_1799.field_8037);
            }

            if (легло < n) {
               break;
            }
         }
      }

      мешок.method_5431();
      ящик.method_5431();
      return положил;
   }

   private static class_1799 вЯщик(class_1263 ящик, class_1799 s) {
      for (int i = 0; i < ящик.method_5439() && !s.method_7960(); i++) {
         class_1799 там = ящик.method_5438(i);
         if (!там.method_7960() && class_1799.method_31577(там, s) && там.method_7947() < там.method_7914() && ящик.method_5437(i, s)) {
            int n = Math.min(там.method_7914() - там.method_7947(), s.method_7947());
            там.method_7933(n);
            s.method_7934(n);
         }
      }

      for (int ix = 0; ix < ящик.method_5439() && !s.method_7960(); ix++) {
         if (ящик.method_5438(ix).method_7960() && ящик.method_5437(ix, s)) {
            ящик.method_5447(ix, s.method_7972());
            s.method_7939(0);
         }
      }

      return s;
   }

   private void копатьНаМесте(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.яма == null) {
         this.кончил = true;
      } else {
         if (!this.пришёл) {
            double до = Math.hypot(who.method_23317() - (this.яма.центр.method_10263() + 0.5), who.method_23321() - (this.яма.центр.method_10260() + 0.5));
            if (до > this.яма.радиус + 3.0) {
               if (!this.подойти(who, this.яма.центр.method_10084(), this.яма.радиус + 2.0) && (сейчас - this.шагС > this.дойти || this.неВышло >= 3)) {
                  this.плохое(who);
                  this.кончил = true;
               }

               return;
            }

            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
            }

            this.trip = -1;
            this.пришёл = true;
            who.hurry(false);
            this.выкопалВ = сейчас;
         }

         this.копать(who, мир, сейчас, who.дом().дом());
      }
   }

   private void копать(BoryaEntity who, class_3218 мир, long сейчас, HomeMemory.Дом дом) {
      if (this.яма == null) {
         this.кончил = true;
      } else {
         if (this.цель != null && !ЗапасБлоков.Яма.можноКопать(мир, this.цель, дом, this.ты)) {
            мир.method_8517(who.method_5628(), this.цель, -1);
            this.новая();
         }

         if (this.цель == null) {
            if (!who.method_24828()) {
               return;
            }

            if (сейчас - this.выкопалВ > 600L) {
               McFriend.LOGGER.info("Боря: блоки — {} с ни одного блока, тут не выходит", 30);
               this.плохое(who);
               this.кончил = true;
               return;
            }

            this.цель = this.яма.следующая(мир, who, дом, this.ты);
            if (this.цель == null) {
               McFriend.LOGGER.info("Боря: блоки — тут копать больше нечего, {}", this.яма.центр.method_23854());
               this.кончил = true;
               return;
            }
         }

         class_2338 б = this.цель;
         if (who.method_24828() && достать(мир, who.method_73189(), who.method_33571(), б)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
               who.stop();
            }

            this.trip = -1;
            who.копаетДелом();
            if (Burrow.выкопать(who, мир, б, this)) {
               this.выкопал++;
               this.выкопалВ = сейчас;
               this.новая();
            }
         } else if (this.trip < 0 || who.trip() != this.trip || сейчас >= this.идтиДо) {
            if (this.стать != null) {
               if (this.trip >= 0 && who.trip() == this.trip) {
                  who.stop();
               }

               this.неСтать.add(this.стать);
               this.мест++;
            }

            this.trip = -1;
            this.стать = this.мест < 3 ? this.место(мир, who, б) : null;
            if (this.стать == null) {
               this.яма.пропущено.add(б.method_10063());
               this.новая();
            } else {
               who.строить(false);
               who.вплавь(false);
               who.hurry(false);
               if (who.sendTo(this.стать)) {
                  this.trip = who.trip();
               }

               this.идтиДо = сейчас + 400L;
            }
         }
      }
   }

   private void плохое(BoryaEntity who) {
      if (this.шаг == Блоки.Шаг.КОПАТЬ) {
         who.запасБлоков().плохоеМесто();
      } else if (this.шаг == Блоки.Шаг.ВХОД) {
         who.запасБлоков().плохоеУВхода();
      }
   }

   private void новая() {
      this.цель = null;
      this.стать = null;
      this.мест = 0;
      this.неСтать.clear();
   }

   private boolean подойти(BoryaEntity who, class_2338 куда, double близко) {
      double dx = who.method_23317() - (куда.method_10263() + 0.5);
      double dz = who.method_23321() - (куда.method_10260() + 0.5);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.method_23318() - куда.method_10264()) < 2.5) {
         return true;
      } else {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.method_10262(куда) > 9.0;
         long сейчас = who.method_73183().method_75260();
         if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            double даль = Math.hypot(dx, dz);
            if (!идёт && !ушла && this.trip >= 0 && даль > this.дальПослал - 1.0) {
               this.неВышло++;
            }

            who.вплавь(true);
            who.строить(who.естьЧемСтроить());
            who.копатьЗаБлоками(true);
            who.hurry(даль > 16.0);
            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда.method_10062();
            } else {
               this.неВышло++;
            }

            this.дальПослал = даль;
            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   private class_2338 место(class_3218 мир, BoryaEntity who, class_2338 б) {
      double рост = who.method_17682();
      double глаза = who.method_5751();
      class_2338 лучшее = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            for (int dy = -3; dy <= 2; dy++) {
               class_2338 м = б.method_10069(dx, dy, dz);
               if (!this.неСтать.contains(м) && мир.method_22340(м) && !Terrain.wet(мир, м) && Terrain.standable(мир, м, рост)) {
                  class_243 ноги = class_243.method_24955(м);
                  if (достать(мир, ноги, ноги.method_1031(0.0, глаза, 0.0), б)) {
                     double д = who.method_73189().method_1025(ноги);
                     if (д < ближе) {
                        ближе = д;
                        лучшее = м;
                     }
                  }
               }
            }
         }
      }

      return лучшее;
   }

   static boolean достать(class_3218 мир, class_243 ноги, class_243 глаза, class_2338 б) {
      if (глаза.method_1022(class_243.method_24953(б)) > 4.5) {
         return false;
      } else {
         return class_2338.method_49637(ноги.field_1352, ноги.field_1351 - 0.01, ноги.field_1350).equals(б) ? true : видно(мир, глаза, б);
      }
   }

   private static boolean видно(class_3218 мир, class_243 глаза, class_2338 б) {
      double[] к = new double[]{0.05, 0.5, 0.95};

      for (double x : к) {
         for (double y : к) {
            for (double z : к) {
               if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) != 2) {
                  class_243 точка = new class_243(б.method_10263() + x, б.method_10264() + y, б.method_10260() + z);
                  class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1348, class_3726.method_16194()));
                  if (луч.method_17783() == class_240.field_1333 || луч.method_17777().equals(б)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static enum Шаг {
      ВЗЯТЬ,
      ПОЛОЖИТЬ,
      КОПАТЬ,
      РЯДОМ,
      ВХОД;
   }
}

package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_2756;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class ЗапасБлоков {
   public static final int ПОЛНО = 128;
   public static final int МАЛО = 16;
   public static final int СТАК = 64;
   public static boolean наСтенде = Boolean.getBoolean("mcfriend.blocks.stand");
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   static final double ДОМ = 32.0;
   static final double ИСКАТЬ_ДО = 64.0;
   static final int ПРЕДЕЛ_ДОМА = 8;
   static final int РАДИУС_С = 2;
   static final int ПРЕДЕЛ_РЯДОМ = 5;
   static final int ТЫ_СТОИШЬ = 60;
   static final double ТЫ_РЯДОМ = 6.0;
   static final double ТЫ_СДВИНУЛСЯ = 1.0;
   static final long ДНЁМ_ДО = 11000L;
   static final long ЗАКАТ = 11500L;
   static final int ИСКАТЬ_СНОВА = 1200;
   static final int ГОДНЫХ_У_МЕСТА = 15;
   static final int ГОДНЫХ_РЯДОМ = 4;
   static final int РЯДОМ_СКАЗАТЬ_СНОВА = 600;
   private boolean нужда;
   private ЗапасБлоков.Яма место;
   private boolean переехало;
   private boolean сказалУход;
   private boolean негде;
   private boolean неясно;
   private long искалВ = -1200L;
   private final List<class_2338> плохие = new ArrayList<>();
   private boolean просил;
   private BoryaEntity.Подобрал виделПодарок;
   private class_1657 тыБлизко;
   private class_243 тыГде;
   private long тыСтоишьС;
   private boolean рядом;
   private boolean уВхода;
   private boolean тут;
   private class_243 тутПустоГде;
   private long тутВ = -1L;
   private class_2338 тутГде;
   private long тутИскалВ;
   private class_243 рядомПустоГде;
   private long рядомСказалВ = -600L;
   private long отпустилВ;
   private boolean отпущен;
   private ЗапасБлоков.Яма ямаУВхода;
   private class_2338 входЯмы;
   private long искалУВходаВ = -1200L;
   static final long ТУТ_МЕЖДУ = 400L;
   private static final int[][] СОСЕДИ_ТУТ = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {4, -4}, {-4, 4}, {-4, -4}};
   static final int ОБХОД = 60000;

   static boolean выключен() {
      return СТЕНД && !наСтенде;
   }

   public static int всего(BoryaEntity who) {
      if (who.bag() instanceof МешокБори мешок) {
         class_1799 var3 = who.method_6047();
         return мешок.блоковВЯчейке() + мешок.блоковВМешке() + (МешокБори.блок(var3) ? var3.method_7947() : 0);
      } else {
         return 0;
      }
   }

   public boolean нужда() {
      return this.нужда;
   }

   public float доляВОкне(BoryaEntity who) {
      return this.нужда ? Math.min(1.0F, всего(who) / 128.0F) : -1.0F;
   }

   boolean можноРядом() {
      return this.рядом;
   }

   boolean можноУВхода() {
      return this.уВхода;
   }

   boolean отпущен() {
      return this.отпущен;
   }

   boolean можноТут() {
      return this.тут;
   }

   boolean держитТут(long сейчас) {
      return this.отпущен && this.нужда && this.тутВ >= 0L && сейчас - this.тутВ <= 400L;
   }

   void тутПусто(BoryaEntity who) {
      this.тутПустоГде = who.method_73189();
      this.тут = false;
   }

   public void отпустил() {
      this.отпущен = true;
      this.отпустилВ = 0L;
      this.тутВ = -1L;
      McFriend.LOGGER.info("Боря: блоки — ты отпустил: не в походе, рядом с тобой не копаю");
   }

   class_1657 тыБлизко() {
      return this.тыБлизко;
   }

   ЗапасБлоков.Яма место() {
      return this.место;
   }

   boolean переехало() {
      return this.переехало;
   }

   boolean сказалУход() {
      return this.сказалУход;
   }

   void сказалУход(boolean было) {
      this.сказалУход = было;
      this.переехало = false;
   }

   void рядомПусто() {
      this.рядомПустоГде = this.тыГде;
      this.рядом = false;
   }

   boolean рядомСказать(long сейчас) {
      if (сейчас - this.рядомСказалВ < 600L) {
         return false;
      } else {
         this.рядомСказалВ = сейчас;
         return true;
      }
   }

   void плохоеМесто() {
      if (this.место != null) {
         this.плохие.add(this.место.центр);
         McFriend.LOGGER.info("Боря: блоки — до места {} не дойти, ищу другое", this.место.центр.method_23854());
         this.место = null;
         this.искалВ = -1200L;
      }
   }

   void плохоеУВхода() {
      if (this.ямаУВхода != null) {
         this.плохие.add(this.ямаУВхода.центр);
         McFriend.LOGGER.info("Боря: блоки — у входа место {} не выходит, ищу другое", this.ямаУВхода.центр.method_23854());
         this.ямаУВхода = null;
         this.искалУВходаВ = -1200L;
      }
   }

   public void тик(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         if (выключен()) {
            if (who.field_6012 % 10 == 0 && who.bag() instanceof МешокБори мешок) {
               мешок.добратьБлоки();
            }

            this.нужда = false;
            this.рядом = false;
            this.уВхода = false;
            this.тут = false;
         } else {
            BoryaEntity.Подобрал п = who.подобрал();
            if (п != null && п != this.виделПодарок) {
               this.виделПодарок = п;
               this.подарок(who, п);
            }

            if (who.field_6012 % 10 == 0) {
               if (who.bag() instanceof МешокБори мешок) {
                  мешок.добратьБлоки();
               }

               int всего = всего(who);
               if (всего < 16 && !this.нужда) {
                  this.нужда = true;
                  McFriend.LOGGER.info("Боря: блоки — осталось {}, нужны", всего);
               }

               if (всего >= 128 && this.нужда) {
                  this.нужда = false;
                  this.сказалУход = false;
                  McFriend.LOGGER.info("Боря: блоки — полно, {}", всего);
               }

               if (всего >= 16) {
                  this.просил = false;
               }

               if (this.отпущен && this.отпустилВ == 0L) {
                  this.отпустилВ = мир.method_75260();
               }

               if (this.отпущен && (who.switched("ходить за мной") || who.tasks().current() instanceof Follow) && мир.method_75260() - this.отпустилВ > 40L) {
                  this.отпущен = false;
                  McFriend.LOGGER.info("Боря: блоки — снова за тобой: поход");
               }

               if (!who.шахта().ждётУВхода(who)) {
                  this.ямаУВхода = null;
                  this.входЯмы = null;
               }

               long сейчас = мир.method_75260();
               this.тыСтоишь(мир, who, сейчас);
               this.рядом = this.считатьРядом(мир, who, сейчас);
               this.уВхода = this.считатьУВхода(мир, who);
               this.тут = this.считатьТут(мир, who);
               if (this.тут || Блоки.копаетТут(who)) {
                  this.тутВ = сейчас;
               }

               this.попросить(мир, who);
            }
         }
      }
   }

   private boolean считатьТут(class_3218 мир, BoryaEntity who) {
      if (this.нужда && this.отпущен && !this.уСвоегоДома(who) && !who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке()) {
         if (днём(мир)
            && !Sleep.тыЛёг(мир, who)
            && !(who.meters().value("энергия") < 5.0)
            && (!мир.method_8419() || !мир.method_8520(who.method_24515().method_10084()))) {
            Task дело = who.tasks().current();
            if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Блоки)) {
               return false;
            } else {
               class_2338 ноги = who.method_24515();
               if (this.можноТутГде(мир, who, ноги)) {
                  this.тутГде = ноги;
                  return true;
               } else {
                  long сейчас = мир.method_75260();
                  if (сейчас - this.тутИскалВ < 20L) {
                     return false;
                  } else {
                     this.тутИскалВ = сейчас;

                     for (int[] с : СОСЕДИ_ТУТ) {
                        int x = ноги.method_10263() + с[0];
                        int z = ноги.method_10260() + с[1];
                        class_2338 где = new class_2338(x, мир.method_8624(class_2903.field_13203, x, z), z);
                        if (Math.abs(где.method_10264() - ноги.method_10264()) <= 3 && this.можноТутГде(мир, who, где)) {
                           this.тутГде = где;
                           return true;
                        }
                     }

                     return false;
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean можноТутГде(class_3218 мир, BoryaEntity who, class_2338 где) {
      return this.тутПустоГде != null && class_243.method_24955(где).method_1022(this.тутПустоГде) < 3.0
         ? false
         : ЗапасБлоков.Яма.рядом(мир, где).годных(мир, who.дом().дом(), null, 4) >= 4;
   }

   class_2338 тутГде() {
      return this.тутГде;
   }

   private void тыСтоишь(class_3218 мир, BoryaEntity who, long сейчас) {
      class_1657 ты = мир.method_18460(who, 8.0);
      if (ты != null && !ты.method_7325()) {
         if (ты != this.тыБлизко || this.тыГде == null || ты.method_73189().method_1022(this.тыГде) > 1.0) {
            this.тыБлизко = ты;
            this.тыГде = ты.method_73189();
            this.тыСтоишьС = сейчас;
         }
      } else {
         this.тыБлизко = null;
         this.тыГде = null;
      }
   }

   private boolean считатьРядом(class_3218 мир, BoryaEntity who, long сейчас) {
      if (!this.нужда || this.отпущен || this.тыБлизко == null || сейчас - this.тыСтоишьС < 60L || this.тыГде == this.рядомПустоГде) {
         return false;
      } else if (who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке() || this.уСвоегоДома(who) || who.method_5739(this.тыБлизко) > 6.0) {
         return false;
      } else if (днём(мир)
         && !Sleep.тыЛёг(мир, who)
         && !(who.meters().value("энергия") < 5.0)
         && (!мир.method_8419() || !мир.method_8520(this.тыБлизко.method_24515().method_10084()))) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof Блоки || дело instanceof Follow за && за.стоитРядом(who)
            ? ЗапасБлоков.Яма.рядом(мир, this.тыБлизко.method_24515()).годных(мир, who.дом().дом(), this.тыБлизко, 4) >= 4
            : false;
      } else {
         return false;
      }
   }

   private boolean считатьУВхода(class_3218 мир, BoryaEntity who) {
      Task дело = who.tasks().current();
      if (!this.нужда || !(дело instanceof УВхода) && !(дело instanceof Блоки) || !who.шахта().ждётУВхода(who) || who.method_5799()) {
         return false;
      } else {
         return днём(мир) && !(who.meters().value("энергия") < 5.0) && (!мир.method_8419() || !мир.method_8520(who.method_24515().method_10084()))
            ? this.ямаУВхода(мир, who) != null
            : false;
      }
   }

   ЗапасБлоков.Яма ямаУВхода(class_3218 мир, BoryaEntity who) {
      class_2338 вход = who.шахта().вход();
      if (вход == null) {
         return null;
      } else if (this.ямаУВхода != null && вход.equals(this.входЯмы) && !this.ямаУВхода.кончилось) {
         return this.ямаУВхода;
      } else {
         long сейчас = мир.method_75260();
         if (сейчас - this.искалУВходаВ < 1200L) {
            return null;
         } else {
            this.искалУВходаВ = сейчас;
            this.ямаУВхода = null;
            class_2338 ц = this.найтиМесто(мир, who, who.дом().дом(), вход);
            if (ц == null) {
               ЗапасБлоков.Яма тут = ЗапасБлоков.Яма.уНог(мир, who.method_24515(), 8, 2, 2);
               if (тут.годных(мир, who.дом().дом(), null, 4) >= 4) {
                  this.ямаУВхода = тут;
                  this.входЯмы = вход.method_10062();
                  McFriend.LOGGER.info("Боря: блоки — у входа {} места нет, копаю ямой вокруг себя", вход.method_23854());
                  return this.ямаУВхода;
               }
            }

            if (ц == null) {
               if (this.неясно) {
                  this.искалУВходаВ = сейчас - 1200L + 200L;
                  McFriend.LOGGER.info("Боря: блоки — у входа {} не понял, куда дойду, жду", вход.method_23854());
               } else {
                  McFriend.LOGGER.info("Боря: блоки — у входа {} земли до {} блоков нет", вход.method_23854(), 64);
               }

               return null;
            } else {
               this.ямаУВхода = ЗапасБлоков.Яма.снять(мир, ц, 8, 2, 2);
               this.входЯмы = вход.method_10062();
               McFriend.LOGGER
                  .info(
                     "Боря: блоки — место у входа в шахту {}, от входа {} бл",
                     ц.method_23854(),
                     String.format("%.0f", Math.hypot(ц.method_10263() - вход.method_10263(), ц.method_10260() - вход.method_10260()))
                  );
               return this.ямаУВхода;
            }
         }
      }
   }

   private void попросить(class_3218 мир, BoryaEntity who) {
      if (!this.просил && this.негде && всего(who) < 16 && !who.злится() && who.field_6012 % 40 == 0) {
         Task дело = who.tasks().current();
         if (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof Follow) {
            class_1657 ты = мир.method_18460(who, 8.0);
            if (ты instanceof class_3222 && !ты.method_7325() && who.method_6057(ты)) {
               if (who.ответить(Lines.БЛОКИ_ДАЙ, ты)) {
                  this.просил = true;
                  McFriend.LOGGER.info("Боря: блоки — земли рядом нет, попросил у тебя");
               }
            }
         }
      }
   }

   private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
      if (п.от() != null && МешокБори.блок(п.что())) {
         int до = всего(who) - п.что().method_7947();
         if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
            McFriend.LOGGER
               .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за камень на вещи", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
         } else if (who.method_73183() instanceof class_3218 мир && who.запасЖелеза().каменьНаПечку(who, мир, п)) {
            McFriend.LOGGER
               .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за булыжник на печку", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
         } else {
            if (до < 128) {
               who.ответить(Lines.БЛОКИ_СПАСИБО, п.от());
            } else if (до >= 192) {
               who.ответить(Lines.БЛОКИ_МНОГО, п.от());
            }

            McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}", new Object[]{п.что().method_7947(), п.что().method_7909(), до});
         }
      }
   }

   static boolean днём(class_3218 мир) {
      long t = мир.method_8532() % 24000L;
      return t < 11000L || t >= 23460L;
   }

   static boolean закат(class_3218 мир) {
      long t = мир.method_8532() % 24000L;
      return t >= 11500L && t < 23460L;
   }

   boolean уСвоегоДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         return отКраяДома(дом, who.method_23317(), who.method_23321()) <= 32.0
            ? true
            : this.место != null
               && Math.hypot(who.method_23317() - (this.место.центр.method_10263() + 0.5), who.method_23321() - (this.место.центр.method_10260() + 0.5))
                  <= this.место.радиус + 8;
      }
   }

   public static double отКраяДома(HomeMemory.Дом дом, double x, double z) {
      float[] xs = дом.углыX();
      float[] zs = дом.углыZ();
      int n = xs.length;
      if (n < 3) {
         return Math.hypot(x - дом.x(), z - дом.z());
      } else {
         boolean внутри = true;

         for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            if ((xs[j] - xs[i]) * (z - zs[i]) - (zs[j] - zs[i]) * (x - xs[i]) < -1.0E-9) {
               внутри = false;
               break;
            }
         }

         if (внутри) {
            return 0.0;
         } else {
            double ближе = Double.MAX_VALUE;

            for (int ix = 0; ix < n; ix++) {
               int j = (ix + 1) % n;
               double ax = xs[ix];
               double az = zs[ix];
               double bx = xs[j];
               double bz = zs[j];
               double dx = bx - ax;
               double dz = bz - az;
               double длина = dx * dx + dz * dz;
               double t = длина <= 1.0E-9 ? 0.0 : class_3532.method_15350(((x - ax) * dx + (z - az) * dz) / длина, 0.0, 1.0);
               ближе = Math.min(ближе, Math.hypot(x - (ax + t * dx), z - (az + t * dz)));
            }

            return ближе;
         }
      }
   }

   ЗапасБлоков.Яма место(BoryaEntity who, class_3218 мир, HomeMemory.Дом дом) {
      if (this.место != null) {
         if (отКраяДома(дом, this.место.центр.method_10263() + 0.5, this.место.центр.method_10260() + 0.5) <= 32.0) {
            McFriend.LOGGER.info("Боря: блоки — дом подрос, моё место {} теперь у дома, ищу новое", this.место.центр.method_23854());
            this.место = null;
            this.переехало = true;
            this.искалВ = -1200L;
         } else {
            if (!this.место.кончилось) {
               return this.место;
            }

            McFriend.LOGGER.info("Боря: блоки — место {} выкопано, ищу новое", this.место.центр.method_23854());
            this.место = null;
            this.искалВ = -1200L;
         }
      }

      long сейчас = мир.method_75260();
      if (сейчас - this.искалВ < 1200L) {
         return null;
      } else {
         this.искалВ = сейчас;
         class_2338 ц = this.найтиМесто(мир, who, дом, null);
         if (ц == null && this.неясно) {
            this.искалВ = сейчас - 1200L + 200L;
            return null;
         } else if (ц == null) {
            if (!this.негде) {
               McFriend.LOGGER.info("Боря: блоки — земли до {} блоков от дома нет", 64);
            }

            this.негде = true;
            return null;
         } else {
            this.негде = false;
            this.место = ЗапасБлоков.Яма.снять(мир, ц, 8, 2, 2);
            McFriend.LOGGER
               .info(
                  "Боря: блоки — место копать {}, от дома {} бл",
                  ц.method_23854(),
                  String.format("%.0f", отКраяДома(дом, ц.method_10263() + 0.5, ц.method_10260() + 0.5))
               );
            return this.место;
         }
      }
   }

   private class_2338 найтиМесто(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, class_2338 откуда) {
      this.неясно = false;
      class_2338 старт = null;
      if (дом != null && (BoryaBed.вДоме(дом, who.method_24515()) || отКраяДома(дом, who.method_23317(), who.method_23321()) <= 0.0)) {
         старт = заДверью(мир, who, дом);
         if (старт == null) {
            this.неясно = true;
            return null;
         }
      }

      double x0;
      double x1;
      double z0;
      double z1;
      if (откуда != null) {
         x0 = x1 = откуда.method_10263();
         z0 = z1 = откуда.method_10260();
      } else {
         float[] xs = дом.углыX();
         float[] zs = дом.углыZ();
         x0 = дом.x() - 8.0;
         x1 = дом.x() + 8.0;
         z0 = дом.z() - 8.0;
         z1 = дом.z() + 8.0;

         for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, (double)xs[i]);
            x1 = Math.max(x1, (double)xs[i]);
            z0 = Math.min(z0, (double)zs[i]);
            z1 = Math.max(z1, (double)zs[i]);
         }
      }

      int ox0 = class_3532.method_15357(x0 - 64.0 - 8.0);
      int ox1 = class_3532.method_15384(x1 + 64.0 + 8.0);
      int oz0 = class_3532.method_15357(z0 - 64.0 - 8.0);
      int oz1 = class_3532.method_15384(z1 + 64.0 + 8.0);
      LongOpenHashSet дойдёт = откуда != null ? null : обход(мир, who, дом, ox0, ox1, oz0, oz1, старт);
      if (дойдёт != null && дойдёт.size() < 100) {
         this.неясно = true;
         return null;
      } else {
         List<double[]> кандидаты = new ArrayList<>();

         for (int x = class_3532.method_15357(x0 - 64.0); x <= class_3532.method_15384(x1 + 64.0); x += 4) {
            for (int z = class_3532.method_15357(z0 - 64.0); z <= class_3532.method_15384(z1 + 64.0); z += 4) {
               double д = откуда != null ? Math.hypot(x - откуда.method_10263(), z - откуда.method_10260()) : отКраяДома(дом, x + 0.5, z + 0.5);
               boolean уДома = дом != null && (откуда == null ? д : отКраяДома(дом, x + 0.5, z + 0.5)) <= 35.0;
               if (!уДома && !(д > 64.0) && (дойдёт == null || дойдёт.contains(столб(x, z)))) {
                  boolean плохое = false;

                  for (class_2338 п : this.плохие) {
                     if (Math.abs(п.method_10263() - x) <= 8 && Math.abs(п.method_10260() - z) <= 8) {
                        плохое = true;
                        break;
                     }
                  }

                  if (!плохое) {
                     кандидаты.add(new double[]{x, z, д});
                  }
               }
            }
         }

         кандидаты.sort((а, б) -> Double.compare(а[2], б[2]));
         Placed поставил = Placed.of(мир);
         class_2338 лучшее = null;
         double первоеД = 0.0;
         int лучшийСклон = -1;
         int проверено = 0;

         for (double[] к : кандидаты) {
            if (лучшее != null && к[2] > первоеД + 8.0 || ++проверено > 120) {
               break;
            }

            int x = (int)к[0];
            int zx = (int)к[1];
            class_2338 верх = new class_2338(x, ЗапасБлоков.Яма.верхСтолба(мир, x, zx), zx);
            if (ЗапасБлоков.Яма.земля(мир.method_8320(верх))) {
               int годных = 0;
               int низ = Integer.MAX_VALUE;
               int выс = Integer.MIN_VALUE;

               for (int dx = -2; dx <= 2; dx++) {
                  for (int dz = -2; dz <= 2; dz++) {
                     class_2338 клетка = new class_2338(x + dx, ЗапасБлоков.Яма.верхСтолба(мир, x + dx, zx + dz), zx + dz);
                     if (ЗапасБлоков.Яма.можноКопать(мир, клетка, дом, null)) {
                        годных++;
                        низ = Math.min(низ, клетка.method_10264());
                        выс = Math.max(выс, клетка.method_10264());
                     }
                  }
               }

               if (годных >= 15 && !поставил.естьРядом(верх, 8)) {
                  int склон = выс - низ;
                  if (лучшее == null) {
                     первоеД = к[2];
                  }

                  if (лучшее == null || склон > лучшийСклон) {
                     лучшее = верх;
                     лучшийСклон = склон;
                  }
               }
            }
         }

         return лучшее;
      }
   }

   static class_2338 заДверью(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
      float[] xs = дом.углыX();
      float[] zs = дом.углыZ();
      if (xs.length < 3) {
         return null;
      } else {
         int x0 = Integer.MAX_VALUE;
         int x1 = Integer.MIN_VALUE;
         int z0 = Integer.MAX_VALUE;
         int z1 = Integer.MIN_VALUE;

         for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, class_3532.method_15375(xs[i]));
            x1 = Math.max(x1, class_3532.method_15386(xs[i]));
            z0 = Math.min(z0, class_3532.method_15375(zs[i]));
            z1 = Math.max(z1, class_3532.method_15386(zs[i]));
         }

         class_2338 дверь = null;
         class_2338 проём = null;
         double дверьБлиже = Double.MAX_VALUE;
         double проёмБлиже = Double.MAX_VALUE;

         for (int y = дом.низ() - 1; y <= дом.низ() + 2; y++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
               for (int z = z0 - 1; z <= z1 + 1; z++) {
                  class_2338 п = new class_2338(x, y, z);
                  class_2680 s = мир.method_8320(п);
                  if (s.method_26204() instanceof class_2323 && s.method_11654(class_2323.field_10946) == class_2756.field_12607) {
                     class_2350 к = (class_2350)s.method_11654(class_2323.field_10938);

                     for (class_2338 у : new class_2338[]{п.method_10093(к), п.method_10093(к.method_10153())}) {
                        class_2338 ноги = снаружиВстать(мир, дом, у);
                        double д = ноги == null ? Double.MAX_VALUE : who.method_5707(class_243.method_24955(ноги));
                        if (д < дверьБлиже) {
                           дверьБлиже = д;
                           дверь = ноги;
                        }
                     }
                  } else if (дверь == null && BoryaBed.вДоме(дом, п) && встать(мир, п)) {
                     for (class_2350 к : class_2353.field_11062) {
                        class_2338 ноги = снаружиВстать(мир, дом, п.method_10093(к));
                        double д = ноги == null ? Double.MAX_VALUE : who.method_5707(class_243.method_24955(ноги));
                        if (д < проёмБлиже) {
                           проёмБлиже = д;
                           проём = ноги;
                        }
                     }
                  }
               }
            }
         }

         class_2338 где = дверь != null ? дверь : проём;
         if (где != null) {
            McFriend.LOGGER.info("Боря: блоки — я в доме, место ищу от {} {}", дверь != null ? "двери" : "проёма", где.method_23854());
         }

         return где;
      }
   }

   private static class_2338 снаружиВстать(class_3218 мир, HomeMemory.Дом дом, class_2338 у) {
      if (!BoryaBed.вДоме(дом, у) && !(отКраяДома(дом, у.method_10263() + 0.5, у.method_10260() + 0.5) <= 0.0)) {
         for (int вниз = 0; вниз <= 2; вниз++) {
            class_2338 ноги = у.method_10087(вниз);
            if (встать(мир, ноги)) {
               return ноги;
            }

            if (!мир.method_8320(ноги).method_26220(мир, ноги).method_1110()) {
               return null;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean встать(class_3218 мир, class_2338 ноги) {
      return мир.method_8320(ноги).method_26220(мир, ноги).method_1110()
         && мир.method_8316(ноги).method_15769()
         && мир.method_8320(ноги.method_10084()).method_26220(мир, ноги.method_10084()).method_1110()
         && !мир.method_8320(ноги.method_10074()).method_26220(мир, ноги.method_10074()).method_1110();
   }

   private static long столб(int x, int z) {
      return (long)x << 32 | z & 4294967295L;
   }

   private static LongOpenHashSet обход(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, int x0, int x1, int z0, int z1, class_2338 старт) {
      LongOpenHashSet был = new LongOpenHashSet();
      ArrayDeque<int[]> очередь = new ArrayDeque<>();
      int sx = старт != null ? старт.method_10263() : who.method_31477();
      int sz = старт != null ? старт.method_10260() : who.method_31479();
      int sy = старт != null ? старт.method_10264() - 1 : class_3532.method_15357(who.method_23318() + 0.01) - 1;
      был.add(столб(sx, sz));
      очередь.add(new int[]{sx, sz, sy});
      if (мир.method_8624(class_2903.field_13203, sx, sz) - 1 > sy + 1) {
         for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
               int x = sx + dx;
               int z = sz + dz;
               if (x >= x0 && x <= x1 && z >= z0 && z <= z1 && мир.method_22340(new class_2338(x, 0, z))) {
                  int y = мир.method_8624(class_2903.field_13203, x, z) - 1;
                  if (Math.abs(y - sy) <= 1 && был.add(столб(x, z))) {
                     очередь.add(new int[]{x, z, y});
                  }
               }
            }
         }
      }

      int[][] стороны = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      Placed поставил = Placed.of(мир);

      while (!очередь.isEmpty() && был.size() < 60000) {
         int[] к = очередь.poll();

         for (int[] с : стороны) {
            int nx = к[0] + с[0];
            int nz = к[1] + с[1];
            if (nx >= x0 && nx <= x1 && nz >= z0 && nz <= z1 && !был.contains(столб(nx, nz)) && мир.method_22340(new class_2338(nx, 0, nz))) {
               int ny = мир.method_8624(class_2903.field_13203, nx, nz) - 1;
               class_2338 верх = new class_2338(nx, ny, nz);
               if (!мир.method_8316(верх).method_15767(class_3486.field_15518)
                  && (дом == null || !BoryaBed.вДоме(дом, new class_2338(nx, дом.низ(), nz)))
                  && (ny - к[2] <= 1 && к[2] - ny <= 3 || Terrain.natural(мир.method_8320(верх)) && !поставил.есть(верх))) {
                  был.add(столб(nx, nz));
                  очередь.add(new int[]{nx, nz, ny});
               }
            }
         }
      }

      return был;
   }

   public void сохранить(class_2487 tag) {
      tag.method_10556("БлокиНужда", this.нужда);
      tag.method_10556("БлокиСказалУход", this.сказалУход);
      tag.method_10556("БлокиПереехало", this.переехало);
      tag.method_10556("БлокиОтпущен", this.отпущен);
      if (this.место != null) {
         tag.method_10544("БлокиМесто", this.место.центр.method_10063());
         tag.method_10539("БлокиВерх", this.место.верх);
         tag.method_10569("БлокиРадиус", this.место.радиус);
      }
   }

   public void прочитать(class_2487 tag) {
      this.нужда = tag.method_10577("БлокиНужда").orElse(false);
      this.сказалУход = tag.method_10577("БлокиСказалУход").orElse(false);
      this.переехало = tag.method_10577("БлокиПереехало").orElse(false);
      this.отпущен = tag.method_10577("БлокиОтпущен").orElse(false);
      this.отпустилВ = 0L;
      this.место = null;
      if (tag.method_10545("БлокиМесто") && tag.method_10545("БлокиВерх")) {
         int[] верх = tag.method_10561("БлокиВерх").orElse(new int[0]);
         int n = 17;
         if (верх.length == n * n) {
            this.место = new ЗапасБлоков.Яма(class_2338.method_10092(tag.method_10537("БлокиМесто").orElse(0L)), 8, 2, верх, Math.max(2, tag.method_10550("БлокиРадиус").orElse(0)));
         }
      }
   }

   static final class Яма {
      final class_2338 центр;
      final int предел;
      final int слоёв;
      final int[] верх;
      int радиус;
      boolean кончилось;
      final Set<Long> пропущено = new HashSet<>();
      static final int РЯДОМ_ПО_ВЫСОТЕ = 2;

      Яма(class_2338 центр, int предел, int слоёв, int[] верх, int радиус) {
         this.центр = центр.method_10062();
         this.предел = предел;
         this.слоёв = слоёв;
         this.верх = верх;
         this.радиус = Math.min(радиус, предел);
      }

      static ЗапасБлоков.Яма снять(class_3218 мир, class_2338 центр, int предел, int слоёв, int радиус) {
         int n = 2 * предел + 1;
         int[] верх = new int[n * n];

         for (int dx = -предел; dx <= предел; dx++) {
            for (int dz = -предел; dz <= предел; dz++) {
               int x = центр.method_10263() + dx;
               int z = центр.method_10260() + dz;
               верх[(dx + предел) * n + dz + предел] = мир.method_22340(new class_2338(x, 0, z)) ? верхСтолба(мир, x, z) : Integer.MIN_VALUE;
            }
         }

         return new ЗапасБлоков.Яма(центр, предел, слоёв, верх, радиус);
      }

      static ЗапасБлоков.Яма рядом(class_3218 мир, class_2338 где) {
         return уНог(мир, где, 5, 1, 5);
      }

      static ЗапасБлоков.Яма уНог(class_3218 мир, class_2338 где, int предел, int слоёв, int радиус) {
         ЗапасБлоков.Яма я = снять(мир, где, предел, слоёв, радиус);

         for (int i = 0; i < я.верх.length; i++) {
            if (я.верх[i] != Integer.MIN_VALUE && Math.abs(я.верх[i] - (где.method_10264() - 1)) > 2) {
               я.верх[i] = Integer.MIN_VALUE;
            }
         }

         return я;
      }

      static int верхСтолба(class_3218 мир, int x, int z) {
         int y = мир.method_8624(class_2903.field_13203, x, z) - 1;
         if (мир.method_8320(new class_2338(x, y, z)).method_27852(class_2246.field_10477)) {
            y--;
         }

         return y;
      }

      static boolean земля(class_2680 s) {
         return s.method_27852(class_2246.field_10219)
            || s.method_27852(class_2246.field_10566)
            || s.method_27852(class_2246.field_10520)
            || s.method_27852(class_2246.field_10402);
      }

      static boolean сверхуМожно(class_2680 s) {
         return s.method_26215()
            || s.method_27852(class_2246.field_10477)
            || s.method_27852(class_2246.field_10479)
            || s.method_27852(class_2246.field_10214)
            || s.method_27852(class_2246.field_10112)
            || s.method_27852(class_2246.field_10313)
            || s.method_27852(class_2246.field_10428);
      }

      static boolean можноКопать(class_3218 мир, class_2338 к, HomeMemory.Дом дом, class_1657 ты) {
         if (мир.method_8477(к) && земля(мир.method_8320(к)) && сверхуМожно(мир.method_8320(к.method_10084()))) {
            int небо = мир.method_8624(class_2903.field_13197, к.method_10263(), к.method_10260());

            for (int y = к.method_10264() + 2; y < небо && y < к.method_10264() + 24; y++) {
               if (!сверхуМожно(мир.method_8320(new class_2338(к.method_10263(), y, к.method_10260())))) {
                  return false;
               }
            }

            class_2338 под = к.method_10074();
            if (мир.method_8320(под).method_26220(мир, под).method_1110()) {
               return false;
            } else {
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dy = -1; dy <= 1; dy++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        if (!мир.method_8316(к.method_10069(dx, dy, dz)).method_15769()) {
                           return false;
                        }
                     }
                  }
               }

               Placed поставил = Placed.of(мир);
               if (поставил.естьРядом(к, 1)) {
                  return false;
               } else {
                  return дом == null || !BoryaBed.вДоме(дом, к) && !(ЗапасБлоков.отКраяДома(дом, к.method_10263() + 0.5, к.method_10260() + 0.5) <= 32.0)
                     ? ты == null
                        || Math.abs(к.method_10263() + 0.5 - ты.method_23317()) >= 1.3
                        || Math.abs(к.method_10260() + 0.5 - ты.method_23321()) >= 1.3
                        || к.method_10264() >= ты.method_23318()
                        || к.method_10264() < ты.method_23318() - 3.0
                     : false;
               }
            }
         } else {
            return false;
         }
      }

      private int верх(int dx, int dz) {
         int n = 2 * this.предел + 1;
         return this.верх[(dx + this.предел) * n + dz + this.предел];
      }

      class_2338 следующая(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом, class_1657 ты) {
         while (true) {
            class_2338 лучшая = null;
            double ближе = Double.MAX_VALUE;

            for (int слой = 0; слой < this.слоёв; слой++) {
               int r = this.радиус - слой;

               for (int dx = -r; dx <= r; dx++) {
                  for (int dz = -r; dz <= r; dz++) {
                     int в = this.верх(dx, dz);
                     if (в != Integer.MIN_VALUE) {
                        class_2338 к = new class_2338(this.центр.method_10263() + dx, в - слой, this.центр.method_10260() + dz);
                        if (!this.пропущено.contains(к.method_10063()) && можноКопать(мир, к, дом, ты)) {
                           double д = who.method_5707(class_243.method_24953(к));
                           if (д < ближе) {
                              ближе = д;
                              лучшая = к;
                           }
                        }
                     }
                  }
               }
            }

            if (лучшая != null) {
               return лучшая;
            }

            if (this.радиус >= this.предел) {
               this.кончилось = true;
               return null;
            }

            this.радиус++;
         }
      }

      int годных(class_3218 мир, HomeMemory.Дом дом, class_1657 ты, int хватит) {
         int годных = 0;

         for (int слой = 0; слой < this.слоёв; слой++) {
            int r = this.радиус - слой;

            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  int в = this.верх(dx, dz);
                  if (в != Integer.MIN_VALUE
                     && можноКопать(мир, new class_2338(this.центр.method_10263() + dx, в - слой, this.центр.method_10260() + dz), дом, ты)) {
                     if (++годных >= хватит) {
                        return годных;
                     }
                  }
               }
            }
         }

         return годных;
      }
   }
}

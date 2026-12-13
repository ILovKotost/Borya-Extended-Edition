package net.donila.friend.home;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1748;
import net.minecraft.class_1799;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_5712;
import net.minecraft.class_7477;
import net.minecraft.class_7923;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_4153.class_4155;
import net.minecraft.class_5712.class_7397;

public final class BoryaBed {
   public static final String МОЯ = "моя кровать";
   public static final String ЗАНЯЛ = "ты лёг в мою кровать";
   public static final String СЛОМАЛИ = "сломали мою кровать";
   private static final Object ГДЕ_БЫЛА = new Object();
   private static final Object НОВАЯ = new Object();
   public static final String ПЕРЕНЁС = "перенёс кровать";
   public static final String МОКНУ = "сплю под дождём";
   public static final int ПЕРЕНОСОВ = 2;
   private static final int РЯДОМ = 4;
   private static final int ИСКАТЬ = 48;
   private class_2338 где;
   private boolean назначена;
   private class_2338 недоступна;
   private long ночьНедоступна = -1L;
   private class_2248 несу;
   private class_2338 взялОтсюда;
   private class_2338 несуВ;
   private class_2350 несуСмотрит;
   private double мимоСнял = -1.0;
   private double мимоПоставил = -1.0;
   private class_2338 уступил;
   private long уступилДо = -1L;
   private double мимоВорча = -1.0;
   private int трещины = -1;
   private int переносов;
   private long ночьПереносов = -1L;
   static final double ВИДИТ_МЕСТО = 16.0;
   private long целаВидел = -1L;
   static final int НА_ГЛАЗАХ = 40;
   static final double ВПЛОТНУЮ = 2.5;
   private boolean новуюСказать;
   private long новуюС;
   private static final long НОВУЮ_ПОМНИТ = 6000L;
   private static final double НОВУЮ_БЛИЖЕ = 6.0;
   private static final double НОВУЮ_ТЫ_БЛИЖЕ = 16.0;
   private class_2338 замена;
   private long ночьЗамены = -1L;
   private long ночьВорчал = -1L;

   public class_2338 где() {
      return this.где;
   }

   public void уступил(class_2338 где, long до) {
      this.уступил = где == null ? null : где.method_10062();
      this.уступилДо = до;
   }

   public boolean уступлена(class_2338 где, long сейчас) {
      return this.уступил != null && this.уступил.equals(где) && сейчас < this.уступилДо;
   }

   public double мимоСнял() {
      return this.мимоСнял;
   }

   public double мимоПоставил() {
      return this.мимоПоставил;
   }

   public void мимоСнял(double градусов) {
      this.мимоСнял = градусов;
   }

   public void мимоПоставил(double градусов) {
      this.мимоПоставил = градусов;
   }

   public double мимоВорча() {
      return this.мимоВорча;
   }

   public void мимоВорча(double градусов) {
      this.мимоВорча = градусов;
   }

   public int трещины() {
      return this.трещины;
   }

   public void трещины(int стадия) {
      this.трещины = стадия;
   }

   public void недоступна(class_2338 кровать, class_3218 мир) {
      this.недоступна = кровать.method_10062();
      this.ночьНедоступна = мир.method_8532() / 24000L;
   }

   public boolean доступна(class_2338 кровать, class_3218 мир) {
      return !кровать.equals(this.недоступна) || мир.method_8532() / 24000L != this.ночьНедоступна;
   }

   public boolean назначена() {
      return this.назначена;
   }

   public void назначить(BoryaEntity who, class_2338 изголовье) {
      this.где = изголовье.method_10062();
      this.назначена = true;
      this.новуюСказать = false;
      McFriend.LOGGER.info("Боря: моя кровать — {} (назначили)", this.где.method_23854());
      записать(who, "моя кровать", "назначили");
   }

   public void проверить(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && this.несу == null) {
         Set<class_2338> игроков = кроватиИгроков(мир);
         HomeMemory.Дом дом = who.дом().дом();
         if (this.где != null) {
            if (!мир.method_8477(this.где)) return; // Do not forget beds in unloaded chunks.
            if (!изголовье(мир, this.где)) {
               if (мир.method_8477(this.где)) {
                  this.потерял(who, "сломали мою кровать", "сломали");
               }
            } else if (this.назначена || дом != null && вДоме(дом, this.где)) {
               if (!this.назначена && игроков.contains(this.где)) {
                  this.потерял(who, null, "кровать занята игроком");
               }
            } else {
               this.потерял(who, null, "она не в главном доме");
            }
         }

         if (this.где == null && дом != null) {
            class_2338 новая = выбрать(мир, дом, игроков);
            if (новая != null) {
               this.где = новая;
               this.назначена = false;
               this.новуюСказать = true;
               this.новуюС = мир.method_75260();
               McFriend.LOGGER.info("Боря: моя кровать — {} (свободная в доме)", новая.method_23854());
               записать(who, "моя кровать", "свободная в доме");
            }
         }
      }
   }

   public static boolean заметилПропажу(BoryaEntity who, class_2338 где, long целаВидел) {
      double даль = who.method_33571().method_1022(class_243.method_24953(где));
      return даль <= 2.5 ? true : целаВидел >= 0L && who.method_73183().method_75260() - целаВидел <= 40L && видитМесто(who, где);
   }

   public void глядеть(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && this.где != null && this.несу == null && мир.method_8477(this.где)) {
         if (изголовье(мир, this.где)) {
            if (видитМесто(who, this.где)) {
               this.целаВидел = мир.method_75260();
            }
         } else {
            if (мир.method_8477(this.где)) {
               this.потерял(who, "сломали мою кровать", "сломали");
            }
         }
      }
   }

   public static boolean видитМесто(BoryaEntity who, class_2338 где) {
      class_243 середина = class_243.method_24953(где);
      double даль = who.method_33571().method_1022(середина);
      return даль <= 2.5 ? true : даль <= 16.0 && Sights.передГлазами(who, середина) && Sights.видноВКлетке(who, где);
   }

   public void нетНаМесте(BoryaEntity who) {
      if (this.где != null && who.method_73183() instanceof class_3218 мир && !изголовье(мир, this.где)) {
         this.потерял(who, "сломали мою кровать", "сломали — пришёл, а её нет");
      }
   }

   private void потерял(BoryaEntity who, String событие, String почему) {
      McFriend.LOGGER.info("Боря: кровать {} больше не моя — {}", this.где.method_23854(), почему);
      if (событие != null) {
         записать(who, событие, почему);
      }

      if ("сломали мою кровать".equals(событие) && !who.method_6113() && Remark.сказать(who, Lines.КРОВАТЬ_СЛОМАЛИ, ГДЕ_БЫЛА)) {
         who.смотретьПокаГоворит(new class_243(this.где.method_10263() + 0.5, this.где.method_10264() + 0.3, this.где.method_10260() + 0.5), ГДЕ_БЫЛА);
      }

      this.где = null;
      this.назначена = false;
      this.новуюСказать = false;
   }

   public void сказатьПроНовую(BoryaEntity who) {
      if (this.новуюСказать && this.где != null) {
         if (this.где.equals(who.method_18398().orElse(null)) || who.method_73183().method_75260() - this.новуюС > 6000L) {
            this.новуюСказать = false;
         } else if (!who.method_6113() && !who.вОбмороке() && !who.bubble().говорит()) {
            Task дело = who.tasks().current();
            if (!who.злится()
               && !who.fleeing()
               && (дело == null || дело instanceof NothingToDo || дело instanceof Sleep || "ходить за мной".equals(дело.name()))) {
               if (!(this.где.method_19770(who.method_73189()) > 36.0) && who.method_73183().method_18460(who, 16.0) != null) {
                  if (Remark.сказать(who, Lines.НОВАЯ_КРОВАТЬ, НОВАЯ, Set.of("сам"))) {
                     this.новуюСказать = false;
                     who.смотретьПокаГоворит(new class_243(this.где.method_10263() + 0.5, this.где.method_10264() + 0.3, this.где.method_10260() + 0.5), НОВАЯ);
                  }
               }
            }
         }
      }
   }

   private static void записать(BoryaEntity who, String событие, String как) {
      who.diary().write(who.method_73183().method_75260(), событие, как, "кровать", 1, "кровать");
   }

   static int кроватейВДоме(class_3218 мир, HomeMemory.Дом дом) {
      Placed поставил = Placed.of(мир);
      return (int)мир.method_19494()
         .method_30957(
            тип -> тип.method_40225(class_7477.field_39291),
            где -> поставил.есть(где) && изголовье(мир, где) && вДоме(дом, где),
            class_2338.method_49637(дом.x(), дом.низ(), дом.z()),
            48,
            class_4155.field_18489
         )
         .count();
   }

   public static Set<class_2338> кроватиТвои(class_3218 мир, BoryaEntity who) {
      Set<class_2338> твои = new HashSet<>(кроватиИгроков(мир));
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return твои;
      } else {
         class_2338 своя = who.кровать().где();
         Placed поставил = Placed.of(мир);
         мир.method_19494()
            .method_30957(
               тип -> тип.method_40225(class_7477.field_39291),
               где -> поставил.есть(где) && изголовье(мир, где) && вДоме(дом, где) && !где.equals(своя),
               class_2338.method_49637(дом.x(), дом.низ(), дом.z()),
               48,
               class_4155.field_18489
            )
            .forEach(пара -> твои.add((class_2338)пара.getSecond()));
         return твои;
      }
   }

   static class_2338 выбрать(class_3218 мир, HomeMemory.Дом дом, Set<class_2338> игроков) {
      {
         class_2338 от = null;

         for (class_2338 к : игроков) {
            if (вДоме(дом, к)) {
               от = к;
               break;
            }
         }

         if (от == null) {
            от = class_2338.method_49637(дом.x(), дом.низ(), дом.z());
         }

         return мир.method_19494()
            .method_30957(
               тип -> тип.method_40225(class_7477.field_39291),
               где -> !игроков.contains(где) && изголовье(мир, где) && вДоме(дом, где),
               от,
               48,
               class_4155.field_18489
            )
            .map(пара -> (class_2338)пара.getSecond())
            .findFirst()
            .orElse(null);
      }
   }

   public class_2338 замена(class_3218 мир) {
      return мир.method_8532() / 24000L == this.ночьЗамены ? this.замена : null;
   }

   public void замена(class_3218 мир, class_2338 где) {
      this.замена = где.method_10062();
      this.ночьЗамены = мир.method_8532() / 24000L;
   }

   public void ворчит(BoryaEntity who, class_3218 мир, String кто) {
      long ночь = мир.method_8532() / 24000L;
      if (ночь != this.ночьВорчал) {
         this.ночьВорчал = ночь;
         McFriend.LOGGER.info("Боря: в моей кровати {} — ворчу, лягу в другую", кто);
         записать(who, "ты лёг в мою кровать", кто);
      }
   }

   public static String ктоВней(class_3218 мир, class_2338 где) {
      for (class_3222 игрок : мир.method_18456()) {
         if (игрок.method_6113() && где.equals(игрок.method_18398().orElse(null))) {
            return "ты";
         }
      }

      return мир.method_8390(class_1309.class, new class_238(где).method_1014(1.0), е -> е.method_6113() && где.equals(е.method_18398().orElse(null)))
         .stream()
         .map(е -> е.method_5477().getString())
         .findFirst()
         .orElse(null);
   }

   public static Set<class_2338> кроватиИгроков(class_3218 мир) {
      Set<class_2338> все = new HashSet<>();

      for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
         if ((игрок.method_67564() == null ? null : игрок.method_67564().comp_4913().method_74897()) != null && (игрок.method_67564() == null ? null : игрок.method_67564().comp_4913().method_74894()) == мир.method_27983()) {
            все.add((игрок.method_67564() == null ? null : игрок.method_67564().comp_4913().method_74897()));
         }
      }

      return все;
   }

   public static boolean изголовье(class_3218 мир, class_2338 где) {
      class_2680 s = мир.method_8320(где);
      return s.method_26204() instanceof class_2244 && s.method_11654(class_2244.field_9967) == class_2742.field_12560;
   }

   public static boolean вДоме(HomeMemory.Дом дом, class_2338 p) {
      if (p.method_10264() >= дом.низ() - 1 && p.method_10264() <= дом.верх()) {
         float[] x = дом.углыX();
         float[] z = дом.углыZ();
         int n = x.length;
         double px = p.method_10263() + 0.5;
         double pz = p.method_10260() + 0.5;
         if (n < 3) {
            return false;
         } else {
            for (int i = 0; i < n; i++) {
               int j = (i + 1) % n;
               if ((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean подДождём(class_3218 мир, class_2338 голова) {
      class_2680 s = мир.method_8320(голова);
      if (!(s.method_26204() instanceof class_2244)) {
         return false;
      } else {
         class_2338 ноги = голова.method_10093(((class_2350)s.method_11654(class_2244.field_11177)).method_10153());
         return Weather.падает(мир, голова.method_10084()) == class_1963.field_9382 || Weather.падает(мир, ноги.method_10084()) == class_1963.field_9382;
      }
   }

   public boolean несёт() {
      return this.несу != null;
   }

   public class_2248 несу() {
      return this.несу;
   }

   public class_2338 взялОтсюда() {
      return this.взялОтсюда;
   }

   public class_2338 несуВ() {
      return this.несуВ;
   }

   public class_2350 несуСмотрит() {
      return this.несуСмотрит;
   }

   public void несуВ(class_2338 голова, class_2350 смотрит) {
      this.несуВ = голова.method_10062();
      this.несуСмотрит = смотрит;
   }

   public boolean можноПеренести(class_3218 мир) {
      return мир.method_8532() / 24000L != this.ночьПереносов || this.переносов < 2;
   }

   public void взял(BoryaEntity who, class_3218 мир, class_2338 куда, class_2350 смотрит) {
      if (this.где != null && изголовье(мир, this.где)) {
         class_2338 голова = this.где;
         class_2680 s = мир.method_8320(голова);
         class_2338 ноги = голова.method_10093(((class_2350)s.method_11654(class_2244.field_11177)).method_10153());
         class_2680 н = мир.method_8320(ноги);
         long ночь = мир.method_8532() / 24000L;
         if (ночь != this.ночьПереносов) {
            this.ночьПереносов = ночь;
            this.переносов = 0;
         }

         this.переносов++;
         this.несу = s.method_26204();
         this.взялОтсюда = голова.method_10062();
         this.несуВ(куда, смотрит);
         this.где = null;
         this.назначена = false;
         who.method_5673(class_1304.field_6171, new class_1799(this.несу));
         who.method_5946(class_1304.field_6171, 2.0F);
         who.method_6104(class_1268.field_5808);
         мир.method_8651(голова, false, who);
         if (н.method_26204() instanceof class_2244) {
            мир.method_20290(2001, ноги, class_2248.method_9507(н));
            if (мир.method_8320(ноги).method_26204() instanceof class_2244) {
               мир.method_8650(ноги, false);
            }
         }

         McFriend.LOGGER.info("Боря: снял кровать {} — несу под навес в {}", голова.method_23854(), куда.method_23854());
      }
   }

   public void поставил(BoryaEntity who, class_2338 голова, String как) {
      this.где = голова.method_10062();
      this.назначена = true;
      this.несу = null;
      this.взялОтсюда = null;
      this.несуВ = null;
      this.несуСмотрит = null;
      изРук(who);
      McFriend.LOGGER.info("Боря: поставил кровать {} — {}", голова.method_23854(), как);
      записать(who, "перенёс кровать", как);
   }

   public void мокну(BoryaEntity who, String почему) {
      McFriend.LOGGER.info("Боря: сплю под дождём — {}", почему);
      записать(who, "сплю под дождём", почему);
   }

   public static void поставить(class_3218 мир, BoryaEntity who, class_2248 кровать, class_2338 голова, class_2350 смотрит) {
      class_2680 s = (class_2680)кровать.method_9564().method_11657(class_2244.field_11177, смотрит);
      class_2338 ноги = голова.method_10093(смотрит.method_10153());
      мир.method_8652(ноги, (class_2680)s.method_11657(class_2244.field_9967, class_2742.field_12557), 3);
      мир.method_8652(голова, (class_2680)s.method_11657(class_2244.field_9967, class_2742.field_12560), 3);
      class_2498 звук = s.method_26231();
      мир.method_8396(null, голова, звук.method_10598(), class_3419.field_15245, (звук.method_10597() + 1.0F) / 2.0F, звук.method_10599() * 0.8F);
      мир.method_43276(class_5712.field_28164, голова, class_7397.method_43286(who, s));
   }

   public static class_243 середина(class_2338 голова, class_2350 смотрит) {
      return class_243.method_24954(голова).method_1031(0.5 - смотрит.method_10148() * 0.5, 0.5625, 0.5 - смотрит.method_10165() * 0.5);
   }

   public static boolean никого(class_3218 мир, BoryaEntity who, class_2338 голова, class_2338 ноги) {
      class_238 где = new class_238(голова).method_991(new class_238(ноги));
      return мир.method_8390(class_1309.class, где, е -> е != who).isEmpty();
   }

   public void положитьРядом(BoryaEntity who, class_3218 мир, String почему) {
      if (this.несу != null) {
         BoryaBed.Место место = местоРядом(who, мир);
         if (место != null) {
            who.method_6104(class_1268.field_5810);
            поставить(мир, who, this.несу, место.голова(), место.смотрит());
            this.поставил(who, место.голова(), "рядом с собой — " + почему);
         } else {
            изРук(who);
            class_1799 осталось = who.stow(new class_1799(this.несу));
            if (осталось.method_7960()) {
               McFriend.LOGGER.info("Боря: кровать поставить негде — убрал в мешок, поставлю, как найду место ({})", почему);
            } else {
               if (who.method_73183() instanceof net.minecraft.class_3218 dropWorld) who.method_5775(dropWorld, осталось);
               McFriend.LOGGER.info("Боря: кровать поставить негде, мешок полон — бросил под ноги ({})", почему);
            }

            this.несу = null;
            this.взялОтсюда = null;
            this.несуВ = null;
            this.несуСмотрит = null;
         }
      }
   }

   public boolean изМешка(BoryaEntity who, class_3218 мир) {
      if (this.где == null && this.несу == null && !мир.method_8530()) {
         int слот = -1;

         for (int i = 0; i < who.bag().method_5439(); i++) {
            if (who.bag().method_5438(i).method_7909() instanceof class_1748) {
               слот = i;
               break;
            }
         }

         if (слот < 0) {
            return false;
         } else {
            BoryaBed.Место место = местоРядом(who, мир);
            if (место == null) {
               return false;
            } else {
               class_1799 кровать = who.bag().method_5438(слот);
               class_2248 какая = ((class_1748)кровать.method_7909()).method_7711();
               who.method_6104(class_1268.field_5808);
               поставить(мир, who, какая, место.голова(), место.смотрит());
               кровать.method_7934(1);
               who.bag().method_5447(слот, кровать.method_7960() ? class_1799.field_8037 : кровать);
               this.поставил(who, место.голова(), "из мешка");
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static BoryaBed.Место местоРядом(BoryaEntity who, class_3218 мир) {
      class_2338 у = who.method_24515();
      class_2338 лучшая = null;
      class_2350 лучшаяСмотрит = null;
      double лучше = Double.MAX_VALUE;

      for (int dy = -1; dy <= 1; dy++) {
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               class_2338 голова = у.method_10069(dx, dy, dz);

               for (class_2350 смотрит : class_2353.field_11062) {
                  class_2338 ноги = голова.method_10093(смотрит.method_10153());
                  if (влезет(мир, голова) && влезет(мир, ноги) && никого(мир, who, голова, ноги)) {
                     boolean сухо = !подДождёмКлетка(мир, голова) && !подДождёмКлетка(мир, ноги);
                     double даль = голова.method_10262(у) - (сухо ? 10000.0 : 0.0);
                     if (даль < лучше) {
                        лучше = даль;
                        лучшая = голова;
                        лучшаяСмотрит = смотрит;
                     }
                  }
               }
            }
         }
      }

      return лучшая == null ? null : new BoryaBed.Место(лучшая.method_10062(), лучшаяСмотрит);
   }

   private static void изРук(BoryaEntity who) {
      if (who.method_6079().method_7909() instanceof class_1748) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
      }
   }

   private static boolean влезет(class_3218 мир, class_2338 к) {
      class_2680 s = мир.method_8320(к);
      class_2338 под = к.method_10074();
      return s.method_26227().method_15769() && (s.method_26215() || s.method_45474()) && мир.method_8320(под).method_26206(мир, под, class_2350.field_11036);
   }

   private static boolean подДождёмКлетка(class_3218 мир, class_2338 к) {
      return Weather.падает(мир, к) == class_1963.field_9382;
   }

   public void save(class_2487 tag) {
      if (this.где != null || this.несу != null) {
         class_2487 к = new class_2487();
         if (this.где != null) {
            к.method_10544("где", this.где.method_10063());
            к.method_10556("назначена", this.назначена);
         }

         if (this.несу != null) {
            к.method_10582("несу", class_7923.field_41175.method_10221(this.несу).toString());
            if (this.взялОтсюда != null) {
               к.method_10544("откуда", this.взялОтсюда.method_10063());
            }

            if (this.несуВ != null && this.несуСмотрит != null) {
               к.method_10544("куда", this.несуВ.method_10063());
               к.method_10569("смотрит", this.несуСмотрит.method_10161());
            }
         }

         tag.method_10566("Кровать", к);
      }
   }

   public void load(class_2487 tag) {
      if (tag.method_10545("Кровать")) {
         class_2487 к = tag.method_68568("Кровать");
         this.где = к.method_10545("где") ? class_2338.method_10092(к.method_10537("где").orElse(0L)) : null;
         this.назначена = к.method_10577("назначена").orElse(false);
         if (к.method_10545("несу")) {
            class_2248 какая = (class_2248)class_7923.field_41175.method_63535(class_2960.method_60654(к.method_10558("несу").orElse("")));
            this.несу = какая instanceof class_2244 ? какая : class_2246.field_10069;
            this.взялОтсюда = к.method_10545("откуда") ? class_2338.method_10092(к.method_10537("откуда").orElse(0L)) : null;
            if (к.method_10545("куда")) {
               this.несуВ = class_2338.method_10092(к.method_10537("куда").orElse(0L));
               this.несуСмотрит = class_2350.method_10139(к.method_10550("смотрит").orElse(0));
            }
         }
      }
   }

   static {
      Diary.класс("моя кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("ты лёг в мою кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("сломали мою кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("перенёс кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("сплю под дождём", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   private record Место(class_2338 голова, class_2350 смотрит) {
   }
}

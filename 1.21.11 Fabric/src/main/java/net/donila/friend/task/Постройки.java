package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1569;
import net.minecraft.class_1589;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_1693;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_1972;
import net.minecraft.class_2246;
import net.minecraft.class_2333;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2384;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2636;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3195;
import net.minecraft.class_3218;
import net.minecraft.class_3443;
import net.minecraft.class_3449;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3726;
import net.minecraft.class_3773;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5321;
import net.minecraft.class_6862;
import net.minecraft.class_7045;
import net.minecraft.class_7058;
import net.minecraft.class_8960;
import net.minecraft.class_8967;
import net.minecraft.class_9197;
import net.minecraft.class_9206;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Постройки {
   static final int ДАЛЬ = 10;
   static final double ВНУТРИ = 6.0;
   static final long ПАУТИНА_РАЗ_В = 2400L;
   public static final double ОТ_СПАВНЕРА = 5.0;
   static final int КАНЬОН_ГЛУБЖЕ = 12;
   static final double ОГРОМНАЯ_ВВЕРХ = 10.0;
   static final long ЛАВА_РАЗ_В = 3600L;
   static final double ТЫ_СДВИНУЛСЯ = 0.3;
   static final int ТЫ_СТОИШЬ = 60;
   private final Set<String> сказано = new HashSet<>();
   private final Map<Long, String> спавнеры = new HashMap<>();
   private final Set<Long> темницы = new HashSet<>();
   private boolean жеодуВидел;
   private long паутинаВ = -4611686018427387904L;
   private long лаваВ = -4611686018427387904L;
   private final Map<Long, class_2338> вошёл = new HashMap<>();
   private final Map<Long, class_8967> испытания = new HashMap<>();
   private final Map<Long, class_9206> хранилища = new HashMap<>();
   private boolean тьма;
   private boolean присев;
   private Постройки.Обзор обзор = Постройки.Обзор.ПУСТО;
   private boolean естьВстреча;
   private class_243 тыБыл;
   private long тыСтоишьС;
   private List<class_243> линия;
   private double поЛинии;
   private long варденВ = -4611686018427387904L;
   private static final Set<UUID> ТРОНУТЫ = Collections.synchronizedSet(new HashSet<>());
   static final double ЛАВА_ТЫ_БЛИЖЕ = 8.0;
   static final int ОГРОМНАЯ_ШАР = 12;
   static final double ОГРОМНАЯ_ВОЗДУХА = 0.45;
   static final double У_ЖЕОДЫ = 6.0;
   private static final List<Постройки.Ждём> ЖДЁМ = new ArrayList<>();

   public boolean естьВстреча() {
      return this.естьВстреча;
   }

   static class_3449 постройка(class_3218 мир, class_2338 где, class_5321<class_3195> какая) {
      class_3449 s = мир.method_27056().method_41413(где, h -> h.method_40225(какая));
      return s.method_16657() ? s : null;
   }

   static class_3449 постройка(class_3218 мир, class_2338 где, class_6862<class_3195> род) {
      class_3449 s = мир.method_27056().method_57560(где, род);
      return s.method_16657() ? s : null;
   }

   static class_3443 кусок(class_3449 s, class_2338 где) {
      for (class_3443 p : s.method_14963()) {
         if (p.method_14935().method_14662(где)) {
            return p;
         }
      }

      return null;
   }

   static long ключ(class_3449 s) {
      return s.method_34000().method_8324();
   }

   public static boolean вТьме(class_1297 who) {
      return who.method_73183().method_23753(who.method_24515()).method_40225(class_1972.field_37543);
   }

   public static float тише(class_1297 who) {
      return who instanceof BoryaEntity && вТьме(who) ? 0.33333334F : 1.0F;
   }

   public boolean тьма() {
      return this.тьма;
   }

   public boolean присев() {
      return this.присев;
   }

   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         long var6 = мир.method_75260();
         if (who.field_6012 % 10 == 0) {
            boolean была = this.тьма;
            this.тьма = вТьме(who);
            if (была != this.тьма) {
               who.applyDefaultSpeed();
               McFriend.LOGGER.info("Боря: {}", this.тьма ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы");
            }

            this.следитьЗаТобой(who, var6);
            this.отметитьВход(мир, who);
         }

         if (this.тьма) {
            who.eyes().бой(16);
            class_2338 цель = who.цельХода();
            this.присев = цель != null && class_243.method_24955(цель).method_1022(who.method_73189()) <= 6.0;
         } else {
            this.присев = false;
         }

         this.вестиПоРельсам(who);
         if (who.field_6012 % 10 == 0) {
            this.паутина(who, var6);
            this.испытанияИХранилища(мир, who);
            this.факел(мир, who);
         }

         if (who.field_6012 % 20 == 0) {
            if (Теснота.подЗемлёй(мир, who.method_24515()) && ПодЗемлёй.ты(who) != null) {
               this.обзор = this.осмотреть(мир, who);
               this.забытьДальнее(who);
               this.естьВстреча = this.встреча(мир, who) != null;
               if (ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
                  this.сказатьЧтоВидит(мир, who, var6);
               }
            } else {
               this.обзор = Постройки.Обзор.ПУСТО;
               this.естьВстреча = false;
            }
         }
      }
   }

   private void следитьЗаТобой(BoryaEntity who, long сейчас) {
      class_1657 ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         this.тыБыл = null;
      } else {
         if (this.тыБыл == null || ты.method_73189().method_1022(this.тыБыл) > 0.3) {
            this.тыБыл = ты.method_73189();
            this.тыСтоишьС = сейчас;
         }
      }
   }

   public boolean тыСтоишь(BoryaEntity who) {
      return this.тыБыл != null && who.method_73183().method_75260() - this.тыСтоишьС >= 60L;
   }

   private void отметитьВход(class_3218 мир, BoryaEntity who) {
      class_2338 ноги = who.method_24515();

      for (class_5321<class_3195> какая : List.of(class_7058.field_37178, class_7058.field_38428, class_7058.field_47411)) {
         class_3449 s = постройка(мир, ноги, какая);
         if (s != null) {
            this.вошёл.putIfAbsent(ключ(s), ноги);
         }
      }
   }

   private boolean внутри(class_3449 s, BoryaEntity who) {
      class_2338 вход = this.вошёл.get(ключ(s));
      return вход != null && class_243.method_24955(вход).method_1022(who.method_73189()) >= 6.0;
   }

   private void забытьДальнее(BoryaEntity who) {
      class_2338 я = who.method_24515();
      this.вошёл.values().removeIf(где -> где.method_10262(я) > 90000.0);
      this.испытания.keySet().removeIf(к -> class_2338.method_10092(к).method_10262(я) > 4096.0);
      this.хранилища.keySet().removeIf(к -> class_2338.method_10092(к).method_10262(я) > 4096.0);
   }

   private Постройки.Обзор осмотреть(class_3218 мир, BoryaEntity who) {
      class_2338 ц = class_2338.method_49638(who.method_33571());
      List<class_2338> спавнеры = new ArrayList<>();
      List<class_2338> рельсы = new ArrayList<>();
      List<class_2338> подпорки = new ArrayList<>();
      List<class_2338> паутина = new ArrayList<>();
      List<class_2338> полки = new ArrayList<>();
      List<class_2338> рамки = new ArrayList<>();
      List<class_2338> крикуны = new ArrayList<>();
      List<class_2338> испытания = new ArrayList<>();
      List<class_2338> хранилища = new ArrayList<>();
      List<class_2338> кристаллы = new ArrayList<>();
      List<class_2338> аметист = new ArrayList<>();
      List<class_2338> кости = new ArrayList<>();
      List<class_2338> обсидиан = new ArrayList<>();
      List<class_2338> скалк = new ArrayList<>();
      List<class_2338> мох = new ArrayList<>();
      List<class_2338> залы = new ArrayList<>();
      class_2339 к = new class_2339();

      for (int dx = -10; dx <= 10; dx++) {
         for (int dy = -10; dy <= 10; dy++) {
            for (int dz = -10; dz <= 10; dz++) {
               if (dx * dx + dy * dy + dz * dz <= 100) {
                  к.method_10103(ц.method_10263() + dx, ц.method_10264() + dy, ц.method_10260() + dz);
                  class_2680 s = мир.method_8320(к);
                  if (!s.method_26215()) {
                     List<class_2338> куда = s.method_27852(class_2246.field_10260)
                        ? спавнеры
                        : (
                           s.method_26164(class_3481.field_15463)
                              ? рельсы
                              : (
                                 s.method_26164(class_3481.field_17619)
                                    ? подпорки
                                    : (
                                       s.method_27852(class_2246.field_10343)
                                          ? паутина
                                          : (
                                             s.method_27852(class_2246.field_10504)
                                                ? полки
                                                : (
                                                   s.method_27852(class_2246.field_10398)
                                                      ? рамки
                                                      : (
                                                         s.method_27852(class_2246.field_37571)
                                                            ? крикуны
                                                            : (
                                                               s.method_27852(class_2246.field_47336)
                                                                  ? испытания
                                                                  : (
                                                                     s.method_27852(class_2246.field_48851)
                                                                        ? хранилища
                                                                        : (
                                                                           кристалл(s)
                                                                              ? кристаллы
                                                                              : (
                                                                                 s.method_27852(class_2246.field_27159)
                                                                                       || s.method_27852(class_2246.field_27160)
                                                                                    ? аметист
                                                                                    : (
                                                                                       s.method_27852(class_2246.field_10166)
                                                                                          ? кости
                                                                                          : (
                                                                                             s.method_27852(class_2246.field_10540)
                                                                                                   || s.method_27852(class_2246.field_22423)
                                                                                                ? обсидиан
                                                                                                : (
                                                                                                   s.method_27852(class_2246.field_37568)
                                                                                                         || s.method_27852(class_2246.field_28108)
                                                                                                         || s.method_27852(class_2246.field_37570)
                                                                                                         || s.method_27852(class_2246.field_37569)
                                                                                                      ? скалк
                                                                                                      : (
                                                                                                         s.method_27852(class_2246.field_9989)
                                                                                                            ? мох
                                                                                                            : (
                                                                                                               !s.method_27852(class_2246.field_42752)
                                                                                                                     && !s.method_27852(class_2246.field_47076)
                                                                                                                     && !s.method_27852(class_2246.field_47079)
                                                                                                                     && !s.method_27852(class_2246.field_47061)
                                                                                                                     && !s.method_27852(class_2246.field_47034)
                                                                                                                     && !s.method_27852(class_2246.field_47039)
                                                                                                                  ? null
                                                                                                                  : залы
                                                                                                            )
                                                                                                      )
                                                                                                )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        );
                     if (куда != null) {
                        куда.add(к.method_10062());
                     }
                  }
               }
            }
         }
      }

      class_243 глаза = who.method_33571();
      Comparator<class_2338> ближе = Comparator.comparingDouble(р -> class_243.method_24953(р).method_1025(глаза));

      for (List<class_2338> список : List.of(
         спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы
      )) {
         список.sort(ближе);
      }

      return new Постройки.Обзор(
         спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы
      );
   }

   public static boolean кристалл(class_2680 s) {
      return s.method_27852(class_2246.field_27161)
         || s.method_27852(class_2246.field_27162)
         || s.method_27852(class_2246.field_27163)
         || s.method_27852(class_2246.field_27164);
   }

   static List<class_2338> видные(class_3218 мир, BoryaEntity who, List<class_2338> что, int n) {
      List<class_2338> видно = new ArrayList<>();
      class_243 глаза = who.method_33571();

      for (class_2338 р : что) {
         if (видно(мир, who, глаза, р)) {
            видно.add(р);
            if (видно.size() >= n) {
               break;
            }
         }
      }

      return видно;
   }

   static boolean видно(class_1937 мир, class_1297 who, class_243 глаза, class_2338 к) {
      class_3965 удар = мир.method_17742(new class_3959(глаза, class_243.method_24953(к), class_3960.field_17558, class_242.field_1348, who));
      return удар.method_17783() == class_240.field_1333 || удар.method_17777().equals(к);
   }

   ПодЗемлёй.Встреча встреча(class_3218 мир, BoryaEntity who) {
      class_2338 ноги = who.method_24515();
      Met met = who.met();
      class_3449 город = постройка(мир, ноги, class_7058.field_38428);
      if (город != null && met.встреч(Lines.ШАХТА_ГОРОД) == 0 && this.внутри(город, who)) {
         return первая(Lines.ШАХТА_ГОРОД);
      } else if (город == null && this.тьма && met.встреч(Lines.ШАХТА_ТЬМА) == 0) {
         return первая(Lines.ШАХТА_ТЬМА);
      } else {
         class_3449 крепость = постройка(мир, ноги, class_7058.field_37178);
         if (крепость != null && met.встреч(Lines.ШАХТА_КРЕПОСТЬ) == 0 && this.внутри(крепость, who)) {
            return первая(Lines.ШАХТА_КРЕПОСТЬ);
         } else {
            class_3449 залы = постройка(мир, ноги, class_7058.field_47411);
            if (залы != null && met.встреч(Lines.ШАХТА_ЗАЛЫ) == 0 && this.внутри(залы, who)) {
               return первая(Lines.ШАХТА_ЗАЛЫ);
            } else {
               class_3449 шахта = постройка(мир, ноги, class_7045.field_37046);
               if (шахта != null && met.встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) == 0 && !this.цели(мир, who, Lines.ШАХТА_ЗАБРОШЕННАЯ).isEmpty()) {
                  return первая(Lines.ШАХТА_ЗАБРОШЕННАЯ);
               } else if (met.встреч(Lines.ШАХТА_ТЕМНИЦА) == 0 && this.темницаЧиста(мир, who) != null) {
                  return первая(Lines.ШАХТА_ТЕМНИЦА);
               } else if (!this.жеодуВидел
                  && met.встреч(Lines.ШАХТА_ЖЕОДА) == 0
                  && вЖеоде(мир, who)
                  && видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4).size() >= 4) {
                  return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, Lines.ШАХТА_ЖЕОДА, "общее", null, Set.of("первый взгляд"), Set.of("первый взгляд"));
               } else if (met.встреч(Lines.ШАХТА_КОСТИ) == 0 && видные(мир, who, this.обзор.кости(), 2).size() >= 2) {
                  return первая(Lines.ШАХТА_КОСТИ);
               } else if (met.встреч(Lines.ШАХТА_КАНЬОН) == 0 && каньон(мир, who) != null) {
                  return первая(Lines.ШАХТА_КАНЬОН);
               } else if (met.встреч(Lines.ШАХТА_ОГРОМНАЯ) == 0 && город == null && !this.тьма && крепость == null && залы == null && огромная(мир, who)) {
                  return первая(Lines.ШАХТА_ОГРОМНАЯ);
               } else {
                  class_1297 тележка = this.тележка(мир, who);
                  if (тележка == null) {
                     return null;
                  } else {
                     class_3449 её = постройка(мир, тележка.method_24515(), class_7045.field_37046);
                     boolean снова = её != null && this.сказано.contains("m:" + ключ(её));
                     return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, Lines.ШАХТА_ТЕЛЕЖКА, "общее", тележка, снова ? Set.of("снова") : Set.of(), Set.of());
                  }
               }
            }
         }
      }
   }

   private static ПодЗемлёй.Встреча первая(class_2960 вид) {
      return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, "общее", null);
   }

   private static List<class_2338> вместе(List<class_2338> а, List<class_2338> б) {
      List<class_2338> всё = new ArrayList<>(а);
      всё.addAll(б);
      return всё;
   }

   void начато(BoryaEntity who, ПодЗемлёй.Встреча в) {
      if (Lines.ШАХТА_ТЕЛЕЖКА.equals(в.вид()) && в.моб() != null && who.method_73183() instanceof class_3218 мир) {
         this.сказано.add("c:" + в.моб().method_5667());
         class_3449 её = постройка(мир, в.моб().method_24515(), class_7045.field_37046);
         if (её != null) {
            this.сказано.add("m:" + ключ(её));
         }
      }
   }

   boolean засчитать(BoryaEntity who, class_2960 вид) {
      if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         this.жеодуВидел = true;
         return true;
      } else {
         if (Lines.ШАХТА_ГОРОД.equals(вид)) {
            who.met().встретил(Lines.ШАХТА_ТЬМА);
         }

         return false;
      }
   }

   List<class_243> цели(class_3218 мир, BoryaEntity who, class_2960 вид) {
      List<class_2338> что;
      if (Lines.ШАХТА_ЗАБРОШЕННАЯ.equals(вид)) {
         List<class_2338> р = видные(мир, who, this.обзор.рельсы(), 2);
         List<class_2338> п = видные(мир, who, this.обзор.подпорки(), 2);
         List<class_2338> в = видные(мир, who, this.обзор.паутина(), 2);
         что = new ArrayList<>();

         for (int i = 0; i < 2; i++) {
            for (List<class_2338> из : List.of(р, п, в)) {
               if (i < из.size()) {
                  что.add(из.get(i));
               }
            }
         }
      } else if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4);
      } else if (Lines.ШАХТА_КОСТИ.equals(вид)) {
         что = видные(мир, who, this.обзор.кости(), 4);
      } else if (Lines.ШАХТА_ТЕМНИЦА.equals(вид)) {
         что = видные(мир, who, this.обзор.мох(), 4);
      } else if (Lines.ШАХТА_ЗАЛЫ.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.залы(), this.обзор.испытания()), 4);
      } else {
         if (!Lines.ШАХТА_ГОРОД.equals(вид) && !Lines.ШАХТА_ТЬМА.equals(вид)) {
            if (Lines.ШАХТА_КАНЬОН.equals(вид)) {
               class_2338 дно = каньон(мир, who);
               return дно == null ? List.of() : List.of(class_243.method_24953(дно));
            }

            return List.of();
         }

         что = видные(мир, who, вместе(this.обзор.скалк(), this.обзор.крикуны()), 4);
      }

      List<class_243> точки = new ArrayList<>();

      for (class_2338 р : что) {
         точки.add(class_243.method_24953(р));
      }

      return List.copyOf(точки);
   }

   List<class_243> рельсы(class_3218 мир, BoryaEntity who) {
      List<class_243> точки = new ArrayList<>();

      for (class_2338 р : видные(мир, who, this.обзор.рельсы(), 3)) {
         точки.add(class_243.method_24955(р).method_1031(0.0, 0.1, 0.0));
      }

      return точки;
   }

   private class_1297 тележка(class_3218 мир, BoryaEntity who) {
      class_1297 ближняя = null;
      double ближе = Double.MAX_VALUE;

      for (class_1693 т : мир.method_8390(
         class_1693.class, who.method_5829().method_1014(12.0), тx -> тx.method_5805() && тx.method_5864() == class_1299.field_6126
      )) {
         double даль = т.method_5858(who);
         if (!(даль >= ближе)
            && !(даль > 144.0)
            && т.method_42276() != null
            && !ТРОНУТЫ.contains(т.method_5667())
            && !this.сказано.contains("c:" + т.method_5667())
            && ПодЗемлёй.видноЕго(мир, who, т)) {
            ближе = даль;
            ближняя = т;
         }
      }

      return ближняя;
   }

   private class_2338 темницаЧиста(class_3218 мир, BoryaEntity who) {
      for (long к : this.темницы) {
         class_2338 где = class_2338.method_10092(к);
         if (!(где.method_10262(who.method_24515()) > 100.0)
            && !мир.method_8320(где).method_27852(class_2246.field_10260)
            && видно(мир, who, who.method_33571(), где)
            && мир.method_8390(class_1308.class, new class_238(где).method_1014(10.0), м -> м.method_5805() && м instanceof class_1569).isEmpty()) {
            return где;
         }
      }

      return null;
   }

   static class_2338 каньон(class_3218 мир, BoryaEntity who) {
      return who.method_24828() ? каньон(мир, who.method_24515()) : null;
   }

   public static class_2338 каньон(class_3218 мир, class_2338 ноги) {
      class_2338 ближнееДно = обрыв(мир, ноги);
      if (ближнееДно == null) {
         return null;
      } else {
         double sx = 0.0;
         double sz = 0.0;
         double sxx = 0.0;
         double szz = 0.0;
         double sxz = 0.0;
         int n = 0;

         for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
               if (dx * dx + dz * dz <= 144 && дно(мир, ноги.method_10263() + dx, ноги.method_10264(), ноги.method_10260() + dz) != null) {
                  n++;
                  sx += dx;
                  sz += dz;
                  sxx += dx * dx;
                  szz += dz * dz;
                  sxz += dx * dz;
               }
            }
         }

         if (n < 12) {
            return null;
         } else {
            double mx = sx / n;
            double mz = sz / n;
            double a = sxx / n - mx * mx;
            double c = szz / n - mz * mz;
            double b = sxz / n - mx * mz;
            double след = a + c;
            double корень = Math.sqrt(Math.max(0.0, (a - c) * (a - c) / 4.0 + b * b));
            double l1 = след / 2.0 + корень;
            double l2 = след / 2.0 - корень;
            return !(l2 > 9.0) && !(l1 < 4.0 * Math.max(l2, 0.25)) ? ближнееДно : null;
         }
      }
   }

   public static class_2338 обрыв(class_3218 мир, class_2338 ноги) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            class_2338 дно = дно(мир, ноги.method_10263() + dx, ноги.method_10264(), ноги.method_10260() + dz);
            if (дно != null) {
               return дно;
            }
         }
      }

      return null;
   }

   static class_2338 дно(class_3218 мир, int x, int y, int z) {
      class_2339 к = new class_2339(x, y - 1, z);
      int пусто = 0;

      while (пусто < 64 && к.method_10264() > мир.method_31607()) {
         class_2680 s = мир.method_8320(к);
         if (!s.method_26220(мир, к).method_1110() || !s.method_26227().method_15769()) {
            break;
         }

         пусто++;
         к.method_10100(0, -1, 0);
      }

      return пусто >= 12 ? к.method_10062() : null;
   }

   private static class_2338 лаваВнизу(class_3218 мир, BoryaEntity who) {
      return лаваВнизу(мир, who.method_24515(), who.method_33571(), who);
   }

   private static class_2338 лаваВнизу(class_3218 мир, class_2338 ноги, class_243 глаза, class_1297 кто) {
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            class_2338 дно = дно(мир, ноги.method_10263() + dx, ноги.method_10264(), ноги.method_10260() + dz);
            if (дно != null && мир.method_8316(дно).method_15767(class_3486.field_15518)) {
               class_243 верх = class_243.method_24953(дно).method_1031(0.0, 0.6, 0.0);
               if (мир.method_17742(new class_3959(глаза, верх, class_3960.field_17558, class_242.field_1348, кто)).method_17783() == class_240.field_1333) {
                  return дно;
               }
            }
         }
      }

      return null;
   }

   static boolean огромная(class_3218 мир, BoryaEntity who) {
      return огромная(мир, who.method_33571(), who);
   }

   public static boolean огромная(class_3218 мир, class_243 глаза, class_1297 who) {
      if (луч(мир, who, глаза, new class_243(0.0, 1.0, 0.0), 40.0) < 10.0) {
         return false;
      } else {
         class_2338 ц = class_2338.method_49638(глаза);
         class_2339 к = new class_2339();
         int всего = 0;
         int воздуха = 0;
         int r = 12;

         for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -r; dy <= r; dy += 2) {
               for (int dz = -r; dz <= r; dz += 2) {
                  if (dx * dx + dy * dy + dz * dz <= r * r) {
                     всего++;
                     к.method_10103(ц.method_10263() + dx, ц.method_10264() + dy, ц.method_10260() + dz);
                     if (мир.method_8320(к).method_26215()) {
                        воздуха++;
                     }
                  }
               }
            }
         }

         return воздуха >= всего * 0.45;
      }
   }

   private static double луч(class_3218 мир, class_1297 who, class_243 от, class_243 куда, double даль) {
      class_3965 удар = мир.method_17742(
         new class_3959(
            от,
            от.method_1019(куда.method_1021(даль)),
            class_3960.field_17558,
            class_242.field_1348,
            who == null ? class_3726.method_16194() : class_3726.method_16195(who)
         )
      );
      return удар.method_17783() == class_240.field_1333 ? даль : удар.method_17784().method_1022(от);
   }

   private void сказатьЧтоВидит(class_3218 мир, BoryaEntity who, long сейчас) {
      for (class_2338 где : видные(мир, who, this.обзор.спавнеры(), 3)) {
         String чей = чейСпавнер(мир, где);
         this.спавнеры.putIfAbsent(где.method_10063(), чей == null ? "" : чей);
         if (темничный(чей)
            && постройка(мир, где, class_7045.field_37046) == null
            && постройка(мир, где, class_7058.field_37178) == null
            && постройка(мир, где, class_7058.field_47411) == null) {
            this.темницы.add(где.method_10063());
         }

         if (this.сказано.add("s:" + где.method_10063()) && this.проСпавнер(who, где, чей)) {
            return;
         }
      }

      class_3449 шахта = постройка(мир, who.method_24515(), class_7045.field_37046);
      if (шахта != null && who.met().встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) > 0 && !this.сказано.contains("r:" + ключ(шахта))) {
         List<class_243> линия = this.линияРельсов(мир, who);
         if (линия.size() >= 4) {
            this.линия = линия;
            this.поЛинии = 0.0;
            who.смотретьПокаГоворит(линия.get(0), this);
            if (Remark.сказать(who, Lines.ШАХТА_РЕЛЬСЫ, this)) {
               this.сказано.add("r:" + ключ(шахта));
               McFriend.LOGGER
                  .info("Боря: рельсы — гляжу вдоль, {} точек, от {}", линия.size(), class_2338.method_49638((class_2374)линия.get(0)).method_23854());
               return;
            }

            this.линия = null;
         }
      }

      class_3449 крепость = постройка(мир, who.method_24515(), class_7058.field_37178);
      if (крепость != null) {
         class_3443 кусок = кусок(крепость, who.method_24515());
         if (кусок != null && кусок.method_16653() == class_3773.field_16959) {
            String ключ = "l:" + кусок.method_14935().method_22874().method_10063();
            List<class_2338> полки = видные(мир, who, this.обзор.полки(), 5);
            if (полки.size() >= 5 && !this.сказано.contains(ключ)) {
               who.смотретьПокаГоворит(class_243.method_24953((class_2382)полки.get(0)), this);
               if (Remark.сказать(who, Lines.ШАХТА_БИБЛИОТЕКА, this)) {
                  this.сказано.add(ключ);
                  return;
               }
            }
         }
      }

      List<class_2338> рамки = видные(мир, who, this.обзор.рамки(), 12);
      if (рамки.size() >= 2) {
         class_2338 первая = рамки.get(0);
         class_3449 её = постройка(мир, первая, class_7058.field_37178);
         String ключ = "f:" + (её != null ? ключ(её) : первая.method_10063());
         if (!this.сказано.contains(ключ)) {
            who.смотретьПокаГоворит(середина(рамки), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАМКА, this)) {
               this.сказано.add(ключ);
               return;
            }
         }
      }

      if (who.met().встреч(Lines.ШАХТА_КРИКУН) == 0) {
         List<class_2338> крикун = видные(мир, who, this.обзор.крикуны(), 1);
         if (!крикун.isEmpty()) {
            who.смотретьПокаГоворит(class_243.method_24953((class_2382)крикун.get(0)), this);
            if (Remark.сказать(who, Lines.ШАХТА_КРИКУН, this)) {
               who.met().встретил(Lines.ШАХТА_КРИКУН);
               return;
            }
         }
      }

      for (class_2338 камень : видные(мир, who, this.обзор.обсидиан(), 3)) {
         class_3449 портал = постройка(мир, камень, class_7045.field_37048);
         if (портал != null && !this.сказано.contains("p:" + ключ(портал))) {
            who.смотретьПокаГоворит(class_243.method_24953(камень), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, this)) {
               this.сказано.add("p:" + ключ(портал));
               return;
            }
         }
      }

      class_1657 тыЛава = ПодЗемлёй.ты(who);
      if (сейчас - this.лаваВ >= 3600L
         && тыЛава != null
         && тыЛава.method_5739(who) <= 8.0
         && тыЛава.method_24828()
         && обрыв(мир, тыЛава.method_24515()) != null) {
         class_2338 лава = лаваВнизу(мир, тыЛава.method_24515(), тыЛава.method_33571(), тыЛава);
         if (лава == null) {
            лава = лаваВнизу(мир, who.method_24515(), who.method_33571(), who);
         }

         if (лава != null) {
            who.смотретьПокаГоворит(class_243.method_24953(лава), this);
            if (Remark.сказать(who, Lines.ШАХТА_КАНЬОН_ЛАВА, this)) {
               this.лаваВ = сейчас;
            }
         }
      }
   }

   private static class_243 середина(List<class_2338> что) {
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;

      for (class_2338 р : что) {
         x += р.method_10263() + 0.5;
         y += р.method_10264() + 0.5;
         z += р.method_10260() + 0.5;
      }

      return new class_243(x / что.size(), y / что.size(), z / что.size());
   }

   public static String чейСпавнер(class_1937 мир, class_2338 где) {
      return мир.method_8321(где) instanceof class_2636 с ? чей(с) : null;
   }

   static String чей(class_2636 с) {
      var world = с.method_10997();
      if (world == null) return null;
      class_2487 т = с.method_38244(world.method_30349());
      String id = т.method_68568("SpawnData").method_68568("entity").method_10558("id").orElse("");
      return id.isEmpty() ? null : id;
   }

   static boolean темничный(String чей) {
      return "minecraft:zombie".equals(чей) || "minecraft:skeleton".equals(чей) || "minecraft:spider".equals(чей);
   }

   private boolean проСпавнер(BoryaEntity who, class_2338 где, String чей) {
      String var10000;
      if (чей == null) {
         var10000 = null;
      } else {
         switch (чей) {
            case "minecraft:zombie":
               var10000 = "зомби";
               break;
            case "minecraft:skeleton":
               var10000 = "скелет";
               break;
            case "minecraft:spider":
               var10000 = "паук";
               break;
            default:
               var10000 = null;
         }
      }

      String метка = var10000;
      who.смотретьПокаГоворит(class_243.method_24953(где), this);
      boolean сказал = "minecraft:cave_spider".equals(чей)
         ? Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_ПАУКОВ, this)
         : метка != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР, this, Set.of(метка), Set.of(метка));
      McFriend.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{где.method_23854(), чей, сказал ? "сказал" : "фраз нет, молчу"});
      return сказал;
   }

   private void факел(class_3218 мир, BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ФАКЕЛ) <= 0 && ПодЗемлёй.ты(who) != null) {
         class_2338 лезут = this.лезут(мир, who);
         if (лезут != null) {
            who.смотретьПокаГоворит(class_243.method_24953(лезут), this);
            if (Remark.сказать(who, Lines.ШАХТА_ФАКЕЛ, this)) {
               who.met().встретил(Lines.ШАХТА_ФАКЕЛ);
               McFriend.LOGGER.info("Боря: из спавнера {} лезут — про факел", лезут.method_23854());
            }
         }
      }
   }

   private class_2338 лезут(class_3218 мир, BoryaEntity who) {
      for (Entry<Long, String> е : this.спавнеры.entrySet()) {
         class_2338 где = class_2338.method_10092(е.getKey());
         if (!(где.method_10262(who.method_24515()) > 256.0)
            && мир.method_8320(где).method_27852(class_2246.field_10260)
            && !мир.method_8390(class_1308.class, new class_238(где).method_1014(4.0), м -> м.method_5805() && м instanceof class_1569 && м.field_6012 < 60)
               .isEmpty()) {
            return где;
         }
      }

      return null;
   }

   private List<class_243> линияРельсов(class_3218 мир, BoryaEntity who) {
      List<class_2338> видно = видные(мир, who, this.обзор.рельсы(), 1);
      if (видно.isEmpty()) {
         return List.of();
      } else {
         List<class_2338> путь = new ArrayList<>();
         Set<class_2338> было = new HashSet<>();
         class_2338 сейчас = видно.get(0);
         class_243 глаза = who.method_33571();

         while (сейчас != null && путь.size() < 16) {
            путь.add(сейчас);
            было.add(сейчас);
            class_2338 дальше = null;
            double дальшеОт = -1.0;

            for (class_2350 d : class_2353.field_11062) {
               for (int dy = -1; dy <= 1; dy++) {
                  class_2338 р = сейчас.method_10093(d).method_10086(dy);
                  if (!было.contains(р) && мир.method_8320(р).method_26164(class_3481.field_15463) && видно(мир, who, глаза, р)) {
                     double от = class_243.method_24953(р).method_1025(глаза);
                     if (от > дальшеОт) {
                        дальшеОт = от;
                        дальше = р;
                     }
                  }
               }
            }

            сейчас = дальше;
         }

         List<class_243> точки = new ArrayList<>();

         for (class_2338 р : путь) {
            точки.add(class_243.method_24955(р).method_1031(0.0, 0.1, 0.0));
         }

         return точки;
      }
   }

   private void вестиПоРельсам(BoryaEntity who) {
      if (this.линия != null) {
         if (!who.bubble().моя(this) && who.bubble().чья() != this) {
            this.линия = null;
         } else if (who.bubble().чья() == this) {
            this.поЛинии += 0.125;
            int n = this.линия.size();
            double круг = (n - 1) * 2.0;
            double т = this.поЛинии % круг;
            double где = т <= n - 1 ? т : круг - т;
            int i = (int)Math.floor(где);
            class_243 а = this.линия.get(Math.min(i, n - 1));
            class_243 б = this.линия.get(Math.min(i + 1, n - 1));
            who.смотретьДальше(а.method_35590(б, где - i), this);
         }
      }
   }

   private void паутина(BoryaEntity who, long сейчас) {
      if (сейчас - this.паутинаВ >= 2400L && ПодЗемлёй.ты(who) != null) {
         class_2338 ноги = who.method_24515();
         if (who.method_73183().method_8320(ноги).method_27852(class_2246.field_10343)
            || who.method_73183().method_8320(ноги.method_10084()).method_27852(class_2246.field_10343)) {
            if (Remark.сказать(who, Lines.ШАХТА_ПАУТИНА, this)) {
               this.паутинаВ = сейчас;
               McFriend.LOGGER.info("Боря: застрял в паутине");
            }
         }
      }
   }

   private void испытанияИХранилища(class_3218 мир, BoryaEntity who) {
      if (ПодЗемлёй.ты(who) != null) {
         for (class_2338 где : this.обзор.испытания()) {
            class_2680 s = мир.method_8320(где);
            if (s.method_27852(class_2246.field_47336)) {
               class_8967 стало = (class_8967)s.method_11654(class_8960.field_47349);
               class_8967 было = this.испытания.put(где.method_10063(), стало);
               if (было != стало && стало == class_8967.field_47385) {
                  who.смотретьПокаГоворит(class_243.method_24953(где), this);
                  Remark.сказать(who, Lines.ШАХТА_ИСПЫТАНИЕ, this);
                  McFriend.LOGGER.info("Боря: испытательный спавнер {} ожил", где.method_23854());
                  return;
               }
            }
         }

         for (class_2338 гдеx : this.обзор.хранилища()) {
            class_2680 s = мир.method_8320(гдеx);
            if (s.method_27852(class_2246.field_48851)) {
               class_9206 стало = (class_9206)s.method_11654(class_9197.field_48857);
               class_9206 было = this.хранилища.put(гдеx.method_10063(), стало);
               if (было != null && было != стало && стало == class_9206.field_48901) {
                  who.смотретьПокаГоворит(class_243.method_24953(гдеx), this);
                  Remark.сказать(who, Lines.ШАХТА_ХРАНИЛИЩЕ, this);
                  McFriend.LOGGER.info("Боря: хранилище {} открылось ключом", гдеx.method_23854());
                  return;
               }
            }
         }
      }
   }

   public boolean звенеть(BoryaEntity who) {
      if (this.жеодуВидел && who.met().встреч(Lines.ШАХТА_ЖЕОДА) <= 0 && who.method_24828()) {
         class_2680 под = who.method_73183().method_8320(who.method_24515().method_10074());
         return под.method_27852(class_2246.field_27159) || под.method_27852(class_2246.field_27160);
      } else {
         return false;
      }
   }

   public boolean играть(BoryaEntity who) {
      return who.met().встреч(Lines.ШАХТА_ЖЕОДА) > 0
         && this.тыУЖеоды(who)
         && !this.обзор.кристаллы().isEmpty()
         && who.method_73183() instanceof class_3218 мир
         && !видные(мир, who, this.обзор.кристаллы(), 1).isEmpty();
   }

   public boolean тыУЖеоды(BoryaEntity who) {
      class_1657 ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         return false;
      } else {
         for (List<class_2338> что : List.of(this.обзор.кристаллы(), this.обзор.аметист())) {
            for (class_2338 к : что) {
               if (class_243.method_24953(к).method_1022(ты.method_73189()) <= 6.0) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   static boolean вЖеоде(class_3218 мир, BoryaEntity who) {
      class_2338 ноги = who.method_24515();
      if (!блокЖеоды(мир.method_8320(ноги.method_10074())) && !блокЖеоды(мир.method_8320(ноги))) {
         class_2338 голова = ноги.method_10084();
         int стен = 0;

         for (class_2350 d : class_2350.values()) {
            for (int i = 1; i <= 5; i++) {
               class_2680 s = мир.method_8320(голова.method_10079(d, i));
               if (!s.method_26215()) {
                  if (блокЖеоды(s)) {
                     стен++;
                  }
                  break;
               }
            }
         }

         return стен >= 4;
      } else {
         return true;
      }
   }

   static boolean блокЖеоды(class_2680 s) {
      return s.method_27852(class_2246.field_27159)
         || s.method_27852(class_2246.field_27160)
         || s.method_27852(class_2246.field_27114)
         || s.method_27852(class_2246.field_29032)
         || кристалл(s);
   }

   public List<class_2338> кристаллы(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир ? видные(мир, who, this.обзор.кристаллы(), 6) : List.of();
   }

   public List<class_2338> аметист() {
      return this.обзор.аметист();
   }

   public static boolean заметил(BoryaEntity who, class_1308 м, Object чья) {
      class_2960 вид = м instanceof class_1621 && !(м instanceof class_1589)
         ? Lines.ШАХТА_СЛИЗЕНЬ
         : (м.method_5864() == class_1299.field_47244 ? Lines.ШАХТА_БРИЗ : (м.method_5864() == class_1299.field_38095 ? Lines.ШАХТА_ВАРДЕН : null));
      if (вид == null) {
         return false;
      } else {
         long сейчас = who.method_73183().method_75260();
         if (Lines.ШАХТА_ВАРДЕН.equals(вид)) {
            if (сейчас - who.постройки().варденВ >= 200L && Remark.сказать(who, вид, чья)) {
               who.постройки().варденВ = сейчас;
               McFriend.LOGGER.info("Боря: Варден — «уходим»");
            }

            who.подЗемлёй().сказалПро(м);
            return true;
         } else if (who.met().встреч(вид) > 0) {
            return false;
         } else if (Remark.сказать(who, вид, null)) {
            who.met().встретил(вид);
            who.подЗемлёй().сказалПро(м);
            McFriend.LOGGER.info("Боря: {} впервые", вид.method_12832());
            return true;
         } else {
            return false;
         }
      }
   }

   void спавнерСломан(BoryaEntity who, class_2338 где, String чей) {
      this.спавнеры.remove(где.method_10063());
      if (who.method_73183() instanceof class_3218 мир
         && темничный(чей)
         && постройка(мир, где, class_7045.field_37046) == null
         && постройка(мир, где, class_7058.field_37178) == null) {
         this.темницы.add(где.method_10063());
      }

      if (ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_СЛОМАН, this)) {
         McFriend.LOGGER.info("Боря: ты сломал спавнер {} ({}) — рад", где.method_23854(), чей);
      }
   }

   void чешуйница(BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ЧЕШУЙНИЦА) == 0 && ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_ЧЕШУЙНИЦА, this)) {
         who.met().встретил(Lines.ШАХТА_ЧЕШУЙНИЦА);
         McFriend.LOGGER.info("Боря: чешуйница из камня в крепости");
      }
   }

   void портал(BoryaEntity who, boolean край, class_2338 где) {
      if (ПодЗемлёй.ты(who) != null) {
         who.смотретьПокаГоворит(class_243.method_24953(где), this);
         boolean дом = who.дом().дом() != null;
         boolean сказал = край
            ? Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_КРАЙ, this, дом ? Set.of("дом") : Set.of())
            : Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_АД, this);
         McFriend.LOGGER
            .info("Боря: портал {} открылся у {} — {}", new Object[]{край ? "в Край" : "в ад", где.method_23854(), сказал ? "сказал" : "не сказал"});
      }
   }

   public static void подключить() {
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof class_3218 сервер && !ты.method_7325()) {
            if (что.method_27852(class_2246.field_10260)) {
               String чей = блок instanceof class_2636 с ? чей(с) : null;

               for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(24.0))) {
                  боря.постройки().спавнерСломан(боря, где, чей);
               }
            }

            if (что.method_26204() instanceof class_2384 && постройка(сервер, где, class_7058.field_37178) != null) {
               for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, new class_238(где).method_1014(16.0))) {
                  боря.постройки().чешуйница(боря);
               }
            }
         }
      });
      UseBlockCallback.EVENT.register((UseBlockCallback)(ты, мир, рука, удар) -> {
         if (!мир.method_8608() && мир instanceof class_3218 сервер && !ты.method_7325()) {
            class_1799 вРуке = ты.method_5998(рука);
            class_2338 где = удар.method_17777();
            class_2680 s = мир.method_8320(где);
            if (s.method_27852(class_2246.field_10398) && вРуке.method_31574(class_1802.field_8449) && !(Boolean)s.method_11654(class_2333.field_10958)) {
               ЖДЁМ.add(new Постройки.Ждём(сервер, где, true, сервер.method_75260() + 5L));
            } else if (вРуке.method_31574(class_1802.field_8884) || вРуке.method_31574(class_1802.field_8814)) {
               ЖДЁМ.add(new Постройки.Ждём(сервер, где.method_10093(удар.method_17780()), false, сервер.method_75260() + 5L));
            }

            return class_1269.field_5811;
         } else {
            return class_1269.field_5811;
         }
      });
      UseEntityCallback.EVENT.register((UseEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.method_8608() && кто.method_5864() == class_1299.field_6126) {
            ТРОНУТЫ.add(кто.method_5667());
         }

         return class_1269.field_5811;
      });
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.method_8608() && кто.method_5864() == class_1299.field_6126) {
            ТРОНУТЫ.add(кто.method_5667());
         }

         return class_1269.field_5811;
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> {
         if (!ЖДЁМ.isEmpty()) {
            for (Постройки.Ждём ж : List.copyOf(ЖДЁМ)) {
               class_2338 портал = найтиПортал(ж.мир(), ж.где(), ж.край());
               if (портал != null) {
                  ЖДЁМ.remove(ж);

                  for (BoryaEntity боря : ж.мир().method_18467(BoryaEntity.class, new class_238(портал).method_1014(32.0))) {
                     боря.постройки().портал(боря, ж.край(), портал);
                  }
               } else if (ж.мир().method_75260() > ж.до()) {
                  ЖДЁМ.remove(ж);
               }
            }
         }
      });
   }

   private static class_2338 найтиПортал(class_3218 мир, class_2338 где, boolean край) {
      int r = край ? 3 : 2;

      for (class_2338 р : class_2338.method_10097(где.method_10069(-r, -r, -r), где.method_10069(r, r, r))) {
         class_2680 s = мир.method_8320(р);
         if (край ? s.method_27852(class_2246.field_10027) : s.method_27852(class_2246.field_10316)) {
            return р.method_10062();
         }
      }

      return null;
   }

   public static boolean уСпавнера(BoryaEntity who, class_2338 место) {
      for (long к : who.постройки().спавнеры.keySet()) {
         class_2338 где = class_2338.method_10092(к);
         if (class_243.method_24953(где).method_1022(class_243.method_24955(место)) < 5.0
            && who.method_73183().method_8320(где).method_27852(class_2246.field_10260)) {
            return true;
         }
      }

      return false;
   }

   public void save(class_2487 tag) {
      class_2487 моё = new class_2487();
      class_2499 сказано = new class_2499();

      for (String с : this.сказано) {
         сказано.add(class_2519.method_23256(с));
      }

      моё.method_10566("сказано", сказано);
      class_2499 спавнеры = new class_2499();

      for (Entry<Long, String> е : this.спавнеры.entrySet()) {
         class_2487 с = new class_2487();
         с.method_10544("где", е.getKey());
         с.method_10582("чей", е.getValue());
         спавнеры.add(с);
      }

      моё.method_10566("спавнеры", спавнеры);
      моё.method_10564("темницы", this.темницы.stream().mapToLong(Long::longValue).toArray());
      моё.method_10556("жеодуВидел", this.жеодуВидел);
      tag.method_10566("mcfriend_постройки", моё);
   }

   public void load(class_2487 tag) {
      if (tag.method_10545("mcfriend_постройки")) {
         class_2487 моё = tag.method_68568("mcfriend_постройки");
         this.сказано.clear();

         for (class_2520 с : моё.method_68569("сказано")) {
            this.сказано.add(с.method_68658().orElse(""));
         }

         this.спавнеры.clear();

         for (class_2520 т : моё.method_68569("спавнеры")) {
            class_2487 с = (class_2487)т;
            this.спавнеры.put(с.method_10537("где").orElse(0L), с.method_10558("чей").orElse(""));
         }

         this.темницы.clear();

         for (long к : моё.method_10565("темницы").orElse(new long[0])) {
            this.темницы.add(к);
         }

         this.жеодуВидел = моё.method_10577("жеодуВидел").orElse(false);
      }
   }

   public void забыть() {
      this.сказано.clear();
      this.спавнеры.clear();
      this.темницы.clear();
      this.жеодуВидел = false;
      this.вошёл.clear();
      this.паутинаВ = -4611686018427387904L;
      this.лаваВ = -4611686018427387904L;
      this.варденВ = -4611686018427387904L;
   }

   public String обзорСтрокой() {
      Постройки.Обзор о = this.обзор;
      return "спавнеров "
         + о.спавнеры().size()
         + ", рельсов "
         + о.рельсы().size()
         + ", подпорок "
         + о.подпорки().size()
         + ", паутины "
         + о.паутина().size()
         + ", полок "
         + о.полки().size()
         + ", рамок "
         + о.рамки().size()
         + ", крикунов "
         + о.крикуны().size()
         + ", кристаллов "
         + о.кристаллы().size()
         + ", аметиста "
         + о.аметист().size()
         + ", костей "
         + о.кости().size()
         + ", обсидиана "
         + о.обсидиан().size()
         + ", скалка "
         + о.скалк().size()
         + (this.тьма ? ", тьма" : "");
   }

   private record Ждём(class_3218 мир, class_2338 где, boolean край, long до) {
   }

   record Обзор(
      List<class_2338> спавнеры,
      List<class_2338> рельсы,
      List<class_2338> подпорки,
      List<class_2338> паутина,
      List<class_2338> полки,
      List<class_2338> рамки,
      List<class_2338> крикуны,
      List<class_2338> испытания,
      List<class_2338> хранилища,
      List<class_2338> кристаллы,
      List<class_2338> аметист,
      List<class_2338> кости,
      List<class_2338> обсидиан,
      List<class_2338> скалк,
      List<class_2338> мох,
      List<class_2338> залы
   ) {
      static final Постройки.Обзор ПУСТО = new Постройки.Обзор(
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of()
      );
   }
}

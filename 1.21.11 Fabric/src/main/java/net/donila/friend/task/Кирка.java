package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.Placed;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.class_1301;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Кирка {
   public static final long ВМЕСТЕ_НАДО = 12000L;
   public static final long ВМЕСТЕ_САМ = 36000L;
   public static final double ВМЕСТЕ_БЛИЖЕ = 20.0;
   public static final int РУД_НАДО = 2;
   static final long ПОМНИТ_ПОКАЗ = 24000L;
   static final int ПОКАЗАННЫХ = 32;
   static final String ЖЕЛЕЗНАЯ = "к3";
   private final List<Кирка.Показанная> показал = new ArrayList<>();
   boolean окноЖдёт;
   private final Map<class_1792, Integer> своя = new LinkedHashMap<>();
   class_2338 самОт;
   static final double ПОВОДОК = 16.0;
   static final int ЖИЛА_ТИКОВ = 600;
   static final double ОТ_ТЕБЯ = 24.0;
   static final long ТЫ_ВСКРЫЛ_ЖДЁТ = 100L;
   static final long БРОСИЛ_НЕ_ТРОГАЕТ = 3600L;
   static final long НЕ_ДОСТАТЬ = 1200L;
   static final int ЛАВА_ВОКРУГ = 2;
   static final int ЛАВА_ПОД = 4;
   long грустьДо = -1L;
   Кирка.Жила жила;
   final Set<class_2338> полВыбит = new LinkedHashSet<>();
   final Set<class_2338> местаУЛавы = new HashSet<>();
   boolean трещалаСказал;
   private final Map<class_2338, Long> неТрогать = new HashMap<>();
   final Set<class_2338> мои = new HashSet<>();
   final Set<Long> плохиеМеста = new HashSet<>();
   private final List<Кирка.ТыСломал> тыСломал = new ArrayList<>();
   private int искалВ = -1073741824;
   private class_2338 нашёл;
   public static boolean навыкНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   boolean другойКиркой;
   private static final double[] ТОЧКИ_ГРАНИ = new double[]{0.0, -0.35, 0.35};
   static final double БЛИЗКО = 2.5;
   static final double РУКА_СТРОЯ = 3.7;
   private String самЛог;
   private int самЛогВ = -1073741824;
   private final Map<class_2338, int[]> запретОт = new HashMap<>();
   private final Map<class_2338, Integer> отложены = new HashMap<>();
   class_1792 показано;
   private boolean послеЗагрузки = true;
   long рудуТебеВ = -1L;
   UUID рудуТебеКому;
   static final long ПРОСИТ_ЧЕРЕЗ = 1200L;
   long сломаласьВ = -1L;
   boolean просилЗаСпуск;
   private boolean былаХозяйкина;
   static final int КРОВАТЬ_РЯДОМ = 8;
   static final long КРОВАТЬ_СВЕЖАЯ = 2400L;
   static final double ТЫ_ТУТ = 8.0;
   class_2338 кроватьПослеСна;
   boolean тыБылТут;
   long проснулсяВ = -1L;
   boolean несётКровать;
   public class_2338 поблагодарилЗа;
   private boolean сказалНетВторой;

   static class_1657 ты(class_3218 мир, BoryaEntity who, double ближе) {
      return мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), ближе, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   static boolean вместе(class_3218 мир, BoryaEntity who, class_1657 ты) {
      return ты != null && who.method_5739(ты) <= 20.0 && Where.вШахте(мир, who.method_24515()) && Where.вШахте(мир, ты.method_24515());
   }

   public static boolean умеет() {
      return MineProgress.взят("к1");
   }

   public static boolean пораУчиться() {
      if (!умеет() && OpenSkills.шахта()) {
         long вместе = MineProgress.вместеВШахте();
         return вместе >= 36000L || вместе >= 12000L && MineProgress.рудыУчёбы().size() >= 2;
      } else {
         return false;
      }
   }

   public void tick(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && who.field_6012 % 20 == 0) {
         if (OpenSkills.шахта() && !умеет()) {
            class_1657 ты = ты(мир, who, 20.0);
            if (вместе(мир, who, ты)) {
               boolean было = пораУчиться();
               long стало = MineProgress.плюсВместе(20L);
               if (стало % 1200L < 20L) {
                  McFriend.LOGGER
                     .info(
                        "Боря: учёба кирке — вместе в шахте {} мин, руд {} {}",
                        new Object[]{стало / 1200L, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()}
                     );
               }

               if (!было && пораУчиться()) {
                  McFriend.LOGGER.info("Боря: учёба кирке — пора: вместе {} мин, руды {}", стало / 1200L, MineProgress.рудыУчёбы());
               }
            }
         }

         this.показал.removeIf(п -> мир.method_75260() - п.когда() > 24000L);
         if (!this.мои.isEmpty() && !who.шахта().заперта()) {
            this.мои.clear();
         }

         this.проситьКирку(мир, who);
         this.нетВторой(мир, who);
         if (this.послеЗагрузки) {
            this.послеЗагрузки = false;
            if (показная(who.method_6079()) && !(who.tasks().current() instanceof Добывает)) {
               this.показано = who.method_6079().method_7909();
               убратьПоказ(who);
            }
         }

         if (this.окноЖдёт && ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
            class_1657 ты = ты(мир, who, 64.0);
            if (ты != null) {
               this.окноЖдёт = false;
               УчитсяКопать.послатьОкно(ты);
            }
         }
      }
   }

   public void показал(BoryaEntity who, class_2338 где, ПодЗемлёй.Руда какая) {
      if (где != null && какая != null && !умеет()) {
         this.показал.add(new Кирка.Показанная(где.method_10062(), какая, who.method_73183().method_75260()));

         while (this.показал.size() > 32) {
            this.показал.remove(0);
         }
      }
   }

   public static void подключить() {
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof class_3218 сервер && !ты.method_7325()) {
            boolean руда = рудаЛюбая(что);

            for (BoryaEntity боря : сервер.method_18467(BoryaEntity.class, ты.method_5829().method_1014(24.0))) {
               боря.кирка().тыСломалБлок(сервер, где);
               if (руда) {
                  боря.кирка().тыДобыл(сервер, боря, ты, где, что);
               }
            }
         }
      });
   }

   static boolean рудаЛюбая(class_2680 s) {
      return s.method_26164(class_3481.field_29193)
         || s.method_26164(class_3481.field_28988)
         || s.method_26164(class_3481.field_29195)
         || s.method_26164(class_3481.field_23062)
         || s.method_26164(class_3481.field_28990)
         || s.method_26164(class_3481.field_28991)
         || s.method_26164(class_3481.field_28989)
         || s.method_26164(class_3481.field_29194);
   }

   void тыДобыл(class_3218 мир, BoryaEntity who, class_1657 ты, class_2338 где, class_2680 что) {
      if (OpenSkills.шахта() && вместе(мир, who, ты)) {
         if (!MineProgress.взят("к3")) {
            int уровень = MineProgress.добавитьОпыт(1);
            McFriend.LOGGER
               .info(
                  "Боря: шахта — ты добыл руду при мне, +1 опыта ({} из {}{})",
                  new Object[]{MineProgress.опыт(), MineProgress.нужноОпыта(), уровень > 0 ? ", уровень " + уровень : ""}
               );
         }

         ПодЗемлёй.Руда какая = ПодЗемлёй.руда(что);
         if (какая != null && !умеет()) {
            for (Кирка.Показанная п : this.показал) {
               if (п.какая() == какая && близко(п.где(), где)) {
                  if (MineProgress.плюсРуда(какая.метка)) {
                     McFriend.LOGGER
                        .info(
                           "Боря: учёба кирке — ты добыл руду, что я показал: {} (всего {} {})",
                           new Object[]{какая.метка, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()}
                        );
                  }

                  return;
               }
            }
         }
      }
   }

   private static boolean близко(class_2338 показанный, class_2338 где) {
      return показанный.method_10262(где) <= 64.0;
   }

   public void добыл(class_1792 что, int сколько) {
      if (сколько > 0) {
         this.своя.merge(что, сколько, Integer::sum);
      }
   }

   public int своя(BoryaEntity who, class_1792 что) {
      Integer n = this.своя.get(что);
      return n == null ? 0 : Math.min(n, сколькоУНего(who, что));
   }

   public Map<class_1792, Integer> своя(BoryaEntity who) {
      Map<class_1792, Integer> есть = new LinkedHashMap<>();

      for (class_1792 что : this.своя.keySet()) {
         int n = this.своя(who, что);
         if (n > 0) {
            есть.put(что, n);
         }
      }

      return есть;
   }

   public void отдал(class_1792 что, int сколько) {
      Integer n = this.своя.get(что);
      if (n != null) {
         if (n - сколько <= 0) {
            this.своя.remove(что);
         } else {
            this.своя.put(что, n - сколько);
         }
      }
   }

   static int сколькоУНего(BoryaEntity who, class_1792 что) {
      int n = 0;
      if (who.method_6047().method_31574(что)) {
         n += who.method_6047().method_7947();
      }

      for (int i = 0; i < who.bag().method_5439(); i++) {
         if (who.bag().method_5438(i).method_31574(что)) {
            n += who.bag().method_5438(i).method_7947();
         }
      }

      return n;
   }

   boolean сам() {
      return this.самОт != null;
   }

   boolean мояЖила(class_2338 где) {
      return this.мои.stream().anyMatch(м -> м.method_10262(где) <= 9.0);
   }

   public static int ступеньКирки() {
      if (!какВИгре()) {
         return 5;
      } else if (MineProgress.взят("к5")) {
         return 5;
      } else if (MineProgress.взят("к4")) {
         return 4;
      } else if (MineProgress.взят("к3")) {
         return 3;
      } else if (MineProgress.взят("к2")) {
         return 2;
      } else {
         return умеет() ? 1 : 0;
      }
   }

   public static boolean какВИгре() {
      return !СТЕНД || навыкНаСтенде;
   }

   public static boolean хозяйкинаВДеле(BoryaEntity who) {
      return какВИгре() && умеет() && естьХозяйкина(who) && !who.кирка().другойКиркой;
   }

   static boolean хозяйкинаНеБерёт(BoryaEntity who, class_2680 s) {
      return какВИгре() && умеет() && естьХозяйкина(who) && !КиркаХозяйки.новая().method_7951(s);
   }

   static class_1799 эталон() {
      if (MineProgress.взят("к5")) {
         return new class_1799(class_1802.field_22024);
      } else if (MineProgress.взят("к4")) {
         return new class_1799(class_1802.field_8377);
      } else if (MineProgress.взят("к3")) {
         return new class_1799(class_1802.field_8403);
      } else if (MineProgress.взят("к2")) {
         return new class_1799(class_1802.field_8387);
      } else {
         return умеет() ? new class_1799(class_1802.field_8647) : class_1799.field_8037;
      }
   }

   static boolean поНавыку(class_2680 s) {
      class_1799 э = эталон();
      return !э.method_7960() && ПодЗемлёй.руда(s) != null && э.method_7951(s);
   }

   static boolean естьЧем(BoryaEntity who, class_2680 s) {
      if (годна(who.method_6047(), s)) {
         return true;
      } else {
         for (int i = 0; i < who.bag().method_5439(); i++) {
            if (годна(who.bag().method_5438(i), s)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean годна(class_1799 к, class_2680 s) {
      return к.method_31573(net.minecraft.class_3489.field_42614) && !КиркаХозяйки.спрятана(к) && МешокБори.поСилам(к) && к.method_7951(s);
   }

   static String какаяНужна(class_2680 s) {
      if (new class_1799(class_1802.field_8647).method_7951(s)) {
         return "деревянная кирка";
      } else if (new class_1799(class_1802.field_8387).method_7951(s)) {
         return "каменная кирка";
      } else {
         return new class_1799(class_1802.field_8403).method_7951(s) ? "железная кирка" : "алмазная кирка";
      }
   }

   static String какойУмеет() {
      if (MineProgress.взят("к5")) {
         return "незеритовая кирка";
      } else if (MineProgress.взят("к4")) {
         return "алмазная кирка";
      } else if (MineProgress.взят("к3")) {
         return "железная кирка";
      } else {
         return MineProgress.взят("к2") ? "каменная кирка" : "деревянная кирка";
      }
   }

   static boolean былаБы(BoryaEntity who, class_2680 s) {
      return умеет() && поНавыку(s) && !естьЧем(who, s);
   }

   static Кирка.Решение вместоПоказа(class_3218 мир, BoryaEntity who, class_1657 ты, class_2338 б) {
      class_2680 s = мир.method_8320(б);
      return поНавыку(s) && естьЧем(who, s) && !Tiredness.устал(who) && ты != null && !(class_243.method_24953(б).method_1022(ты.method_73189()) > 24.0)
         ? решитьЖилу(мир, who, б)
         : null;
   }

   static Кирка.Решение решитьЖилу(class_3218 мир, BoryaEntity who, class_2338 б) {
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.method_8320(б));
      if (какая == null) {
         return Кирка.Решение.МОЛЧА;
      } else {
         Set<class_2338> жила = ПодЗемлёй.жила(мир, б, какая);
         Boolean лава = null;

         for (class_2338 к : жила) {
            Boolean л = лаваУ(мир, who, к);
            if (л != null) {
               лава = л || лава != null && лава;
               if (лава) {
                  break;
               }
            }
         }

         if (лава != null) {
            return лава ? Кирка.Решение.ЛАВА_У : Кирка.Решение.ЛАВА_ЗА;
         } else {
            for (class_2338 кx : жила) {
               if (водаУ(мир, кx)) {
                  return Кирка.Решение.МОЛЧА;
               }
            }

            return Кирка.Решение.ДОБУДЕТ;
         }
      }
   }

   static Boolean лаваУ(class_3218 мир, BoryaEntity who, class_2338 руда) {
      Boolean видна = null;
      class_243 глаза = who.method_33571();
      int лучей = 0;

      for (class_2338 к : опасныеКлетки(мир, руда)) {
         if (лава(мир, к)) {
            if (видна == null) {
               видна = false;
            }

            if (!видна && лучей++ < 24) {
               double верх = мир.method_8316(к).method_15763(мир, к);
               видна = виднаТочка(
                     мир, who, глаза, new class_243(к.method_10263() + 0.5, к.method_10264() + Math.max(0.05, верх - 0.05), к.method_10260() + 0.5)
                  )
                  || виднаТочка(мир, who, глаза, class_243.method_24953(к));
            }
         }
      }

      return видна;
   }

   static List<class_2338> опасныеКлетки(class_3218 мир, class_2338 руда) {
      List<class_2338> клетки = new ArrayList<>();

      for (class_2350 d : class_2350.values()) {
         клетки.add(руда.method_10093(d));
      }

      клетки.add(руда.method_10087(2));
      return клетки;
   }

   static boolean лава(class_3218 мир, class_2338 к) {
      return мир.method_8316(к).method_15767(class_3486.field_15518);
   }

   static boolean лаваПод(class_3218 мир, class_2338 руда) {
      return лава(мир, руда.method_10074()) || лава(мир, руда.method_10087(2));
   }

   static boolean жилаНадЛавой(class_3218 мир, class_2338 б) {
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.method_8320(б));
      if (какая == null) {
         return false;
      } else {
         for (class_2338 к : ПодЗемлёй.жила(мир, б, какая)) {
            if (лаваПод(мир, к)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean виднаТочка(class_3218 мир, BoryaEntity who, class_243 глаза, class_243 точка) {
      class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1347, who));
      return луч.method_17783() != class_240.field_1333 && мир.method_8316(луч.method_17777()).method_15767(class_3486.field_15518);
   }

   static boolean водаУ(class_3218 мир, class_2338 руда) {
      for (class_2350 d : class_2350.values()) {
         if (мир.method_8316(руда.method_10093(d)).method_15767(class_3486.field_15517)) {
            return true;
         }
      }

      return false;
   }

   static boolean сыплетсяСверху(class_3218 мир, class_2338 руда) {
      return мир.method_8320(руда.method_10084()).method_26204() instanceof class_2346;
   }

   static boolean рудаЛи(class_3218 мир, class_2338 б, ПодЗемлёй.Руда какая) {
      return ПодЗемлёй.руда(мир.method_8320(б)) == какая;
   }

   static boolean открыт(class_3218 мир, class_2338 б) {
      for (class_2350 d : class_2350.values()) {
         class_2338 перед = б.method_10093(d);
         if (мир.method_8320(перед).method_26220(мир, перед).method_1110() && мир.method_8316(перед).method_15769()) {
            return true;
         }
      }

      return false;
   }

   static boolean можноПодСобой(class_3218 мир, class_2338 руда) {
      class_2338 под = руда.method_10074();
      return class_2248.method_9614(мир.method_8320(под).method_26220(мир, под)) && мир.method_8316(под).method_15769() && !лаваПод(мир, руда);
   }

   static boolean подТобой(class_1657 ты, class_2338 б) {
      if (ты == null) {
         return false;
      } else {
         class_238 тело = ты.method_5829();
         class_238 под = new class_238(тело.field_1323, тело.field_1322 - 0.6, тело.field_1321, тело.field_1320, тело.field_1322, тело.field_1324);
         return под.method_994(new class_238(б));
      }
   }

   static boolean дотянется(class_3218 мир, BoryaEntity who, class_243 глаза, class_2338 б) {
      return дотянется(мир, who, глаза, б, 4.5);
   }

   static boolean дотянется(class_3218 мир, BoryaEntity who, class_243 глаза, class_2338 б, double рука) {
      if (new class_238(б).method_49271(глаза) > рука * рука) {
         return false;
      } else {
         for (class_2350 d : class_2350.values()) {
            class_2338 перед = б.method_10093(d);
            if (мир.method_8320(перед).method_26220(мир, перед).method_1110()) {
               class_243 нормаль = new class_243(d.method_10148(), d.method_10164(), d.method_10165());
               class_243 у = d.method_10166() == class_2351.field_11052 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
               class_243 в = d.method_10166() == class_2351.field_11051 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 0.0, 1.0);

               for (double а : ТОЧКИ_ГРАНИ) {
                  for (double бб : ТОЧКИ_ГРАНИ) {
                     class_243 точка = class_243.method_24953(б)
                        .method_1019(нормаль.method_1021(0.45))
                        .method_1019(у.method_1021(а))
                        .method_1019(в.method_1021(бб));
                     if (!(глаза.method_1020(точка).method_1026(нормаль) <= 0.0)) {
                        class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1348, who));
                        if (луч.method_17783() == class_240.field_1333 || луч.method_17777().equals(б)) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   static class_2338 гдеСтоит(class_3218 мир, BoryaEntity who) {
      class_2338 я = who.method_24515();
      if (who.method_24828() && !Terrain.standable(мир, я, who.method_17682())) {
         class_238 коробка = who.method_5829();
         class_2338 лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (int x = class_3532.method_15357(коробка.field_1323 + 0.001); x <= class_3532.method_15357(коробка.field_1320 - 0.001); x++) {
            for (int z = class_3532.method_15357(коробка.field_1321 + 0.001); z <= class_3532.method_15357(коробка.field_1324 - 0.001); z++) {
               class_2338 клетка = new class_2338(x, я.method_10264(), z);
               if (Terrain.standable(мир, клетка, who.method_17682())) {
                  double даль = who.method_5649(x + 0.5, who.method_23318(), z + 0.5);
                  if (даль < ближе) {
                     ближе = даль;
                     лучшая = клетка;
                  }
               }
            }
         }

         return лучшая != null ? лучшая : я;
      } else {
         return я;
      }
   }

   static class_243 глазаВ(BoryaEntity who, class_2338 ноги) {
      return class_243.method_24955(ноги).method_1031(0.0, who.method_5751(), 0.0);
   }

   static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 б) {
      Heat жар = Heat.of(мир);
      boolean[] уЛавы = new boolean[1];
      class_2338 близко = гдеВстать(мир, who, б, 2.5, жар, уЛавы);
      return близко == null && !уЛавы[0] ? гдеВстать(мир, who, б, 4.2, жар, уЛавы) : близко;
   }

   static boolean местоУЛавы(class_3218 мир, BoryaEntity who, class_2338 б) {
      Heat жар = Heat.of(мир);
      boolean[] уЛавы = new boolean[1];
      if (гдеВстать(мир, who, б, 2.5, жар, уЛавы) != null) {
         return false;
      } else if (уЛавы[0]) {
         return true;
      } else if (гдеВстать(мир, who, б, 4.2, жар, уЛавы) != null) {
         return false;
      } else if (уЛавы[0]) {
         return true;
      } else {
         boolean[] точкаУЛавы = new boolean[1];
         return гдеСтроить(мир, who, б, who.кирка().плохиеМеста, жар, точкаУЛавы) == null && точкаУЛавы[0];
      }
   }

   void уЛавы(class_3218 мир, class_2338 б) {
      if (this.местаУЛавы.size() > 256) {
         this.местаУЛавы.clear();
      }

      this.местаУЛавы.add(б.method_10062());
      this.недостать(мир, б);
   }

   static boolean близко(BoryaEntity who, class_2338 место, class_2338 б) {
      return new class_238(б).method_49271(глазаВ(who, место)) <= 6.250001;
   }

   private static class_2338 гдеВстать(class_3218 мир, BoryaEntity who, class_2338 б, double дальше, Heat жар, boolean[] уЛавы) {
      boolean сыплется = сыплетсяСверху(мир, б);
      Set<Long> плохие = who.кирка().плохиеМеста;
      class_2338 лучшая = null;
      double лучше = Double.MAX_VALUE;
      double рука = дальше * дальше;

      for (class_2338 к : class_2338.method_10097(б.method_10069(-4, -6, -4), б.method_10069(4, 1, 4))) {
         if (!к.equals(б)
            && !к.method_10074().equals(б)
            && !плохие.contains(к.method_10063())
            && !лава(мир, к.method_10074())
            && !лава(мир, к.method_10087(2))
            && (!сыплется || к.method_10263() != б.method_10263() || к.method_10260() != б.method_10260() || к.method_10264() >= б.method_10264())) {
            class_243 глаза = глазаВ(who, к);
            if (!(new class_238(б).method_49271(глаза) > рука)) {
               double оценка = к.method_10262(who.method_24515()) + 0.5 * class_243.method_24953(б).method_1025(глаза);
               boolean горячо = жар.body(к) < 3;
               if ((горячо ? !уЛавы[0] : !(оценка >= лучше)) && Terrain.standable(мир, к, who.method_17682()) && дотянется(мир, who, глаза, б)) {
                  if (горячо) {
                     уЛавы[0] = true;
                  } else {
                     лучшая = к.method_10062();
                     лучше = оценка;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б) {
      return гдеСтроить(мир, who, б, who.кирка().плохиеМеста);
   }

   private static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б, Set<Long> плохие) {
      return гдеСтроить(мир, who, б, плохие, Heat.of(мир), new boolean[1]);
   }

   private static class_2338 гдеСтроить(class_3218 мир, BoryaEntity who, class_2338 б, Set<Long> плохие, Heat жар, boolean[] уЛавы) {
      if (!who.естьЧемСтроить()) {
         return null;
      } else {
         boolean сыплется = сыплетсяСверху(мир, б);
         int рост = class_3532.method_15386(who.method_17682());
         double рука = 13.690000000000001;
         List<class_2338> годные = new ArrayList<>();
         List<class_2338> горячие = new ArrayList<>();

         for (class_2338 к : class_2338.method_10097(б.method_10069(-4, -6, -4), б.method_10069(4, 2, 4))) {
            if (!к.equals(б)
               && !к.method_10074().equals(б)
               && !плохие.contains(к.method_10063())
               && (к.method_10263() != б.method_10263() || к.method_10260() != б.method_10260() || к.method_10264() <= б.method_10264())
               && (!сыплется || к.method_10263() != б.method_10263() || к.method_10260() != б.method_10260() || к.method_10264() >= б.method_10264())
               && !(new class_238(б).method_49271(глазаВ(who, к)) > рука)
               && !лава(мир, к.method_10074())
               && !лава(мир, к.method_10087(2))) {
               boolean пусто = true;

               for (int y = 0; y < рост && пусто; y++) {
                  class_2338 клетка = к.method_10086(y);
                  пусто = мир.method_8320(клетка).method_26220(мир, клетка).method_1110() && мир.method_8316(клетка).method_15769();
               }

               if (пусто && !Terrain.standable(мир, к, who.method_17682())) {
                  (жар.body(к) < 3 ? горячие : годные).add(к.method_10062());
               }
            }
         }

         class_2338 я = who.method_24515();
         годные.sort(Comparator.comparingDouble(кx -> кx.method_10262(я) + 0.5 * class_243.method_24953(б).method_1025(глазаВ(who, кx))));

         for (class_2338 кx : годные) {
            if (дотянется(мир, who, глазаВ(who, кx), б, 3.7)) {
               return кx;
            }
         }

         for (class_2338 кxx : горячие) {
            if (дотянется(мир, who, глазаВ(who, кxx), б, 3.7)) {
               уЛавы[0] = true;
               break;
            }
         }

         return null;
      }
   }

   class_2338 найти(class_3218 мир, BoryaEntity who) {
      if (who.field_6012 - this.искалВ < 20 && who.field_6012 >= this.искалВ) {
         return this.нашёл;
      } else {
         this.искалВ = who.field_6012;
         this.нашёл = this.искать(мир, who);
         return this.нашёл;
      }
   }

   static int приоритетРуды(ПодЗемлёй.Руда руда) {
      if (руда == null || руда == ПодЗемлёй.Руда.МЕДЬ) return 3;
      if (руда == ПодЗемлёй.Руда.УГОЛЬ) return 2;
      if (руда == ПодЗемлёй.Руда.ЖЕЛЕЗО) return 1;
      return 0;
   }

   private class_2338 искать(class_3218 мир, BoryaEntity who) {
      boolean сам = this.сам();
      if (умеет() && !Tiredness.устал(who) && (сам || Теснота.подЗемлёй(мир, who.method_24515())) && !(who.method_6032() <= who.method_6063() / 2.0F)) {
         class_1657 ты = ты(мир, who, 40.0);
         if (ты == null && !сам) {
            return null;
         } else {
            long сейчас = мир.method_75260();
            this.неТрогать.values().removeIf(до -> до <= сейчас);
            this.снятьЗапретыПоМесту();
            this.тыСломал.removeIf(т -> сейчас - т.когда() > 100L);
            class_243 глаза = who.method_33571();
            class_2338 центр = class_2338.method_49638(глаза);
            int r = 16;
            List<class_2338> годные = new ArrayList<>();
            class_2339 к = new class_2339();

            for (int dx = -r; dx <= r; dx++) {
               for (int dy = -r; dy <= r; dy++) {
                  for (int dz = -r; dz <= r; dz++) {
                     if (dx * dx + dy * dy + dz * dz <= r * r) {
                        к.method_10103(центр.method_10263() + dx, центр.method_10264() + dy, центр.method_10260() + dz);
                        if (!мир.method_8477(к)
                            || (сам ? к.method_10262(this.самОт) > 256.0 : class_243.method_24953(к).method_1025(ты.method_73189()) > 576.0)) continue;
                        class_2680 s = мир.method_8320(к);
                        if (поНавыку(s)
                           && !this.неТрогать.containsKey(к)) {
                           годные.add(к.method_10062());
                        }
                     }
                  }
               }
            }

            годные.sort(Comparator.<class_2338>comparingInt(б -> приоритетРуды(ПодЗемлёй.руда(мир.method_8320(б))))
               .thenComparingDouble(б -> class_243.method_24953(б).method_1025(глаза)));
            Set<class_2338> мимо = new HashSet<>();
            int неВижу = 0;
            int неБерёт = 0;
            int лаваВода = 0;

            for (class_2338 б : годные) {
               if (мимо.contains(б)) {
                  лаваВода++;
               } else {
                  class_2680 s = мир.method_8320(б);
                  if (!естьЧем(who, s)) {
                     неБерёт++;
                  } else if (!ПодЗемлёй.видит(мир, who, б)) {
                     неВижу++;
                  } else if (!who.подЗемлёй().тыЛомалЖилу(б) && !подТобой(ты, б) && !Placed.of(мир).есть(б) && !this.тыВскрылНедавно(б)) {
                     Кирка.Решение р = решитьЖилу(мир, who, б);
                     if (р == Кирка.Решение.ДОБУДЕТ) {
                        return б;
                     }

                     мимо.addAll(ПодЗемлёй.жила(мир, б, ПодЗемлёй.руда(s)));
                     лаваВода++;
                     if (!сам && (р == Кирка.Решение.ЛАВА_У || р == Кирка.Решение.ЛАВА_ЗА) && who.подЗемлёй().лаваПоказ(мир, who, б, р)) {
                        return null;
                     }
                  }
               }
            }

            if (сам && !годные.isEmpty()) {
               String итог = годные.size() + " бл, не вижу " + неВижу + ", у лавы или воды " + лаваВода + ", кирка не берёт " + неБерёт;
               if (!итог.equals(this.самЛог) && who.field_6012 - this.самЛогВ >= 200) {
                  this.самЛог = итог;
                  this.самЛогВ = who.field_6012;
                  McFriend.LOGGER
                     .info(
                        "Боря: добыча — руда не дальше {} бл от моего хода: {}; не беру; я в {}, смотрю от {}",
                        new Object[]{16, итог, who.method_24515().method_23854(), this.самОт.method_23854()}
                     );
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private boolean тыВскрылНедавно(class_2338 б) {
      for (Кирка.ТыСломал т : this.тыСломал) {
         if (т.где().method_10262(б) <= 3.0) {
            return true;
         }
      }

      return false;
   }

   void тыСломалБлок(class_3218 мир, class_2338 где) {
      this.тыСломал.add(new Кирка.ТыСломал(где.method_10062(), мир.method_75260()));

      while (this.тыСломал.size() > 32) {
         this.тыСломал.remove(0);
      }
   }

   boolean начать(class_3218 мир, BoryaEntity who, class_2338 начало) {
      class_2680 s = мир.method_8320(начало);
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
      if (какая == null) {
         return false;
      } else {
         this.жила = new Кирка.Жила(ПодЗемлёй.жила(мир, начало, какая), какая, s);
         this.мои.addAll(this.жила.блоки);
         this.плохиеМеста.clear();
         this.отложены.clear();
         this.нашёл = null;
         this.искалВ = -1073741824;
         McFriend.LOGGER
            .info(
               "Боря: добыча — беру жилу: {} в {}, блоков {}, ты в {} бл",
               new Object[]{
                  какая.метка,
                  начало.method_23854(),
                  this.жила.блоки.size(),
                  String.format(Locale.ROOT, "%.0f", Math.sqrt(начало.method_19770(who.method_73189())))
               }
            );
         return true;
      }
   }

   class_2338 следующий(class_3218 мир, BoryaEntity who, class_2338 прошлая) {
      if (this.жила == null) {
         return null;
      } else {
         class_1657 ты = ты(мир, who, 64.0);
         class_243 глаза = who.method_33571();
         class_2338 лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (class_2338 б : this.жила.блоки) {
            double д = class_243.method_24953(б).method_1025(глаза);
            if (!(д >= ближе)
               && рудаЛи(мир, б, this.жила.какая)
               && открыт(мир, б)
               && ПодЗемлёй.видит(мир, who, б)
               && !this.неТрогать.containsKey(б)
               && !подТобой(ты, б)
               && !Placed.of(мир).есть(б)
               && лаваУ(мир, who, б) == null
               && !водаУ(мир, б)
               && !this.отложен(б)) {
               лучшая = б;
               ближе = д;
            }
         }

         return лучшая;
      }
   }

   int осталось(class_3218 мир) {
      if (this.жила == null) {
         return 0;
      } else {
         int n = 0;

         for (class_2338 б : this.жила.блоки) {
            if (рудаЛи(мир, б, this.жила.какая)) {
               n++;
            }
         }

         return n;
      }
   }

   boolean докопать(class_3218 мир, BoryaEntity who) {
      return this.жила != null
         && (this.сам() || ты(мир, who, 24.0) != null)
         && who.method_6032() > who.method_6063() / 2.0F
         && !Tiredness.устал(who)
         && естьЧем(who, this.жила.образец)
         && this.осталось(мир) > 0
         && this.жила.безТебя <= 600;
   }

   void бросить(class_3218 мир, String почему) {
      if (this.жила != null) {
         long до = мир.method_75260() + (this.сам() ? 24000L : 3600L);

         for (class_2338 б : this.жила.блоки) {
            this.неТрогать.put(б, до);
         }

         McFriend.LOGGER
            .info(
               "Боря: добыча — бросаю жилу ({}): {}, добыл {}, копал {} с", new Object[]{почему, this.жила.какая.метка, this.жила.добыто, this.жила.тиков / 20}
            );
         this.отложены.clear();
         this.жила = null;
      }
   }

   void докопал(class_3218 мир) {
      if (this.жила != null) {
         for (class_2338 б : this.отложены.keySet()) {
            if (рудаЛи(мир, б, this.жила.какая)) {
               this.недостать(мир, б);
            }
         }
      }

      this.отложены.clear();
      this.жила = null;
   }

   void недостать(class_3218 мир, class_2338 б) {
      this.неТрогать.put(б.method_10062(), мир.method_75260() + (this.сам() ? 24000L : 1200L));
      if (this.сам()) {
         int[] было = this.запретОт.get(б);
         this.запретОт
            .put(б.method_10062(), new int[]{this.самОт.method_10263(), this.самОт.method_10264(), this.самОт.method_10260(), было == null ? 0 : было[3] + 1});
      }
   }

   private void снятьЗапретыПоМесту() {
      if (this.сам() && !this.запретОт.isEmpty()) {
         for (Entry<class_2338, int[]> е : this.запретОт.entrySet()) {
            int[] о = е.getValue();
            if (о[3] < 2 && this.самОт.method_10262(new class_2338(о[0], о[1], о[2])) >= 9.0) {
               this.неТрогать.remove(е.getKey());
               о[3]++;
               о[0] = -536870912;
            }
         }
      }
   }

   void отложить(class_2338 б) {
      if (this.жила != null) {
         this.отложены.put(б.method_10062(), this.жила.добыто);
      }
   }

   private boolean отложен(class_2338 б) {
      Integer было = this.отложены.get(б);
      return было != null && this.жила != null && было >= this.жила.добыто;
   }

   static class_2338 помеха(class_3218 мир, BoryaEntity who, class_2338 б) {
      class_243 глаза = who.method_33571();
      if (new class_238(б).method_49271(глаза) > 20.25) {
         return null;
      } else {
         double[] сдвиги = ТОЧКИ_ГРАНИ;
         class_2338 лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (class_2350 d : class_2350.values()) {
            class_2338 перед = б.method_10093(d);
            if (мир.method_8320(перед).method_26220(мир, перед).method_1110()) {
               class_243 нормаль = new class_243(d.method_10148(), d.method_10164(), d.method_10165());
               class_243 у = d.method_10166() == class_2351.field_11052 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
               class_243 в = d.method_10166() == class_2351.field_11051 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 0.0, 1.0);

               for (double а : сдвиги) {
                  for (double бб : сдвиги) {
                     class_243 точка = class_243.method_24953(б)
                        .method_1019(нормаль.method_1021(0.45))
                        .method_1019(у.method_1021(а))
                        .method_1019(в.method_1021(бб));
                     if (!(глаза.method_1020(точка).method_1026(нормаль) <= 0.0)) {
                        class_3965 луч = мир.method_17742(new class_3959(глаза, точка, class_3960.field_17558, class_242.field_1348, who));
                        if (луч.method_17783() != class_240.field_1333 && !луч.method_17777().equals(б)) {
                           class_2338 к = луч.method_17777();
                           double даль = к.method_10262(б);
                           if (даль < ближе && годнаПомеха(мир, who, к, глаза)) {
                              ближе = даль;
                              лучшая = к.method_10062();
                           }
                        }
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   static class_2338 заслон(class_3218 мир, BoryaEntity who, class_2338 б) {
      class_243 глаза = who.method_33571();
      if (new class_238(б).method_49271(глаза) > 20.25) {
         return null;
      } else {
         class_1657 ты = ты(мир, who, 64.0);
         class_2338 лучший = null;
         double ближе = Double.MAX_VALUE;

         for (class_2350 d : class_2350.values()) {
            class_243 нормаль = new class_243(d.method_10148(), d.method_10164(), d.method_10165());
            if (!(глаза.method_1020(class_243.method_24953(б).method_1019(нормаль.method_1021(0.5))).method_1026(нормаль) <= 0.0)) {
               class_2338 к = б.method_10093(d);
               class_2680 s = мир.method_8320(к);
               if (!s.method_26220(мир, к).method_1110() && ПодЗемлёй.руда(s) == null && !подТобой(ты, к) && годнаПомеха(мир, who, к, глаза)) {
                  class_3965 луч = мир.method_17742(new class_3959(глаза, class_243.method_24953(к), class_3960.field_17558, class_242.field_1348, who));
                  if (луч.method_17783() != class_240.field_1333 && луч.method_17777().equals(к)) {
                     double даль = class_243.method_24953(к).method_1025(глаза);
                     if (даль < ближе) {
                        ближе = даль;
                        лучший = к.method_10062();
                     }
                  }
               }
            }
         }

         return лучший;
      }
   }

   private static boolean годнаПомеха(class_3218 мир, BoryaEntity who, class_2338 к, class_243 глаза) {
      class_2680 s = мир.method_8320(к);
      if (Terrain.natural(s)
         && !(s.method_26214(мир, к) < 0.0F)
         && !(new class_238(к).method_49271(глаза) > 20.25)
         && !who.свояШахта().пол(к)
         && !к.equals(who.method_24515().method_10074())
         && !Placed.of(мир).есть(к)
         && !(мир.method_8320(к.method_10084()).method_26204() instanceof class_2346)) {
         for (class_2350 d : class_2350.values()) {
            if (!мир.method_8316(к.method_10093(d)).method_15769()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static class_2338 гдеВстатьБезЛуча(class_3218 мир, BoryaEntity who, class_2338 б) {
      Heat жар = Heat.of(мир);
      class_2338 лучшая = null;
      double лучше = Double.MAX_VALUE;
      double рука = 16.0;

      for (class_2338 к : class_2338.method_10097(б.method_10069(-4, -5, -4), б.method_10069(4, 1, 4))) {
         if (!к.equals(б)
            && !к.method_10074().equals(б)
            && !лава(мир, к.method_10074())
            && !лава(мир, к.method_10087(2))
            && жар.body(к) >= 3
            && !(new class_238(б).method_49271(глазаВ(who, к)) > рука)) {
            double оценка = к.method_10262(who.method_24515()) + 0.5 * class_243.method_24953(б).method_1025(глазаВ(who, к));
            if (оценка < лучше && Terrain.standable(мир, к, who.method_17682())) {
               лучшая = к.method_10062();
               лучше = оценка;
            }
         }
      }

      return лучшая;
   }

   static String почемуОстался(class_3218 мир, BoryaEntity who, class_2338 б) {
      String почему = почемуОсталсяБлок(мир, who, б);
      return who.свояШахта().пол(б) ? "в полу его хода; " + почему : почему;
   }

   private static String почемуОсталсяБлок(class_3218 мир, BoryaEntity who, class_2338 б) {
      if (лаваУ(мир, who, б) == null && !водаУ(мир, б)) {
         if (who.кирка().местаУЛавы.contains(б)) {
            return "у лавы или воды (не берёт по правилу): встать можно только ближе трёх клеток к лаве";
         } else {
            class_2338 поПравилу = null;
            double ближе = Double.MAX_VALUE;

            for (class_2338 к : class_2338.method_10097(б.method_10069(-4, -6, -4), б.method_10069(4, 2, 4))) {
               if (!к.equals(б) && !к.method_10074().equals(б) && Terrain.standable(мир, к, who.method_17682())) {
                  class_243 глаза = глазаВ(who, к);
                  double даль = new class_238(б).method_49271(глаза);
                  if (даль < ближе && даль <= 20.25 && дотянется(мир, who, глаза, б)) {
                     ближе = даль;
                     поПравилу = к.method_10062();
                  }
               }
            }

            if (поПравилу != null) {
               return String.format(
                  Locale.ROOT, "место есть в %s, оттуда достаёт (%.1f бл): не дошёл или место записано плохим", поПравилу.method_23854(), Math.sqrt(ближе)
               );
            } else if (!who.естьЧемСтроить()) {
               return "готового места нет, а строить нечем";
            } else {
               class_2338 точка = гдеСтроить(мир, who, б, Set.of());
               return точка != null
                  ? "точка для стройки есть в "
                     + точка.method_23854()
                     + (
                        who.кирка().плохиеМеста.contains(точка.method_10063())
                           ? ": записана плохой (ходок к ней не дошёл или оттуда не достал)"
                           : ": к ней не шёл или не дошёл"
                     )
                  : "ни готового места, ни точки для стройки (грань в тесной щели или под точкой лава)";
            }
         }
      } else {
         return "у лавы или воды (не берёт по правилу)";
      }
   }

   static int[] осталосьОткрыто(class_3218 мир, BoryaEntity who, Кирка.Жила жила) {
      int[] счёт = new int[3];

      for (class_2338 б : жила.блоки) {
         if (рудаЛи(мир, б, жила.какая)) {
            счёт[0]++;
            if (открыт(мир, б)) {
               счёт[1]++;
               if (лаваУ(мир, who, б) != null || водаУ(мир, б) || who.кирка().местаУЛавы.contains(б)) {
                  счёт[2]++;
               }
            }
         }
      }

      return счёт;
   }

   void плохоеМесто(class_2338 к) {
      this.плохиеМеста.add(к.method_10063());
   }

   static Map<class_1792, Integer> рудноеУНего(BoryaEntity who) {
      Map<class_1792, Integer> есть = new HashMap<>();
      if (ПодЗемлёй.рудное(who.method_6047())) {
         есть.merge(who.method_6047().method_7909(), who.method_6047().method_7947(), Integer::sum);
      }

      for (int i = 0; i < who.bag().method_5439(); i++) {
         class_1799 s = who.bag().method_5438(i);
         if (ПодЗемлёй.рудное(s)) {
            есть.merge(s.method_7909(), s.method_7947(), Integer::sum);
         }
      }

      return есть;
   }

   static boolean показная(class_1799 s) {
      return Добывает.показывает(s);
   }

   static void убратьПоказ(BoryaEntity who) {
      who.показывать(false);
      Получил.убратьИзРуки(who);
      Кирка к = who.кирка();
      if (к.показано != null && who.method_6079().method_31574(к.показано)) {
         who.method_5673(class_1304.field_6171, class_1799.field_8037);
         who.method_5946(class_1304.field_6171, 0.085F);
      }

      к.показано = null;
   }

   class_1657 рудуТебе(BoryaEntity who) {
      class_1657 ты = this.рудуТебеКому == null ? null : who.method_73183().method_18470(this.рудуТебеКому);
      return ты != null && ты.method_5805() && !ты.method_7325() && who.method_5739(ты) <= 64.0 ? ты : null;
   }

   static boolean естьХозяйкина(BoryaEntity who) {
      if (КиркаХозяйки.она(who.method_6047())) {
         return true;
      } else {
         for (int i = 0; i < who.bag().method_5439(); i++) {
            if (КиркаХозяйки.она(who.bag().method_5438(i))) {
               return true;
            }
         }

         return false;
      }
   }

   public void сломалась(BoryaEntity who, class_1792 что) {
      if (что.method_7854().method_31573(net.minecraft.class_3489.field_42614) && who.method_73183() instanceof class_3218 мир) {
         boolean хозяйкина = this.былаХозяйкина && !естьХозяйкина(who);
         this.былаХозяйкина = естьХозяйкина(who);
         this.сломаласьВ = мир.method_75260();
         if (хозяйкина) {
            this.грустьДо = мир.method_75260() + 60L;
         }

         Remark.сказать(who, хозяйкина ? Lines.ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ : Lines.ШАХТА_КИРКА_ВСЁ, null);
         McFriend.LOGGER.info("Боря: кирка сломалась — {}", хозяйкина ? "кирка хозяйки" : что);
      }
   }

   private void проситьКирку(class_3218 мир, BoryaEntity who) {
      this.былаХозяйкина = естьХозяйкина(who);
      if (!who.шахта().заперта()) {
         this.просилЗаСпуск = false;
      }

      if (this.сломаласьВ >= 0L) {
         if (who.естьКирка()) {
            this.сломаласьВ = -1L;
         } else if (умеет()
            && who.шахта().заперта()
            && !this.просилЗаСпуск
            && мир.method_75260() - this.сломаласьВ >= 1200L
            && ПодЗемлёй.свободен(who)
            && !who.bubble().говорит()
            && ты(мир, who, 24.0) != null) {
            if (Remark.сказать(who, Lines.ШАХТА_ДАЙ_КИРКУ, null, Set.of(), Set.of(), Map.of("кирка", какойУмеет()))) {
               this.просилЗаСпуск = true;
               McFriend.LOGGER.info("Боря: кирка сломалась минуту назад, новой нет — прошу у тебя ({})", какойУмеет());
            }
         }
      }
   }

   public class_2338 тыПоставилКровать(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         for (class_2338 p : Placed.of(мир).свежие(who.method_24515(), 8, мир.method_75260() - 2400L)) {
            class_2680 s = мир.method_8320(p);
            if (s.method_26204() instanceof class_2244) {
               return ПослеСна.изголовье(p, s);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void проснулсяВШахте(BoryaEntity who, class_3218 мир, class_2338 кровать) {
      class_1657 ты = ты(мир, who, 512.0);
      this.кроватьПослеСна = кровать == null ? null : кровать.method_10062();
      this.тыБылТут = ты != null && who.method_5739(ты) <= 8.0;
      this.проснулсяВ = мир.method_75260();
      McFriend.LOGGER.info("Боря: сон в шахте — выспался до 7, ты {}", ты == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", who.method_5739(ты)));
   }

   private void нетВторой(class_3218 мир, BoryaEntity who) {
      if (!who.шахта().заперта() || who.method_6113() || !Sleep.тыЛёг(мир, who)) {
         this.сказалНетВторой = false;
      } else if (!this.сказалНетВторой && Sleep.кудаЛечь(мир, who) == null && !who.bubble().говорит()) {
         this.сказалНетВторой = Remark.сказать(who, Lines.СОН_НЕТ_ВТОРОЙ, null);
         if (this.сказалНетВторой) {
            McFriend.LOGGER.info("Боря: сон в шахте — ты лёг, а второй кровати рядом нет");
         }
      }
   }

   public void save(class_2487 tag) {
      class_2499 список = new class_2499();

      for (Entry<class_1792, Integer> е : this.своя.entrySet()) {
         class_2487 т = new class_2487();
         т.method_10582("id", class_7923.field_41178.method_10221(е.getKey()).toString());
         т.method_10569("n", е.getValue());
         список.add(т);
      }

      tag.method_10566("КиркаСвояРуда", список);
      class_2499 показал = new class_2499();

      for (Кирка.Показанная п : this.показал) {
         class_2487 т = new class_2487();
         т.method_10544("где", п.где().method_10063());
         т.method_10582("руда", п.какая().name());
         т.method_10544("когда", п.когда());
         показал.add(т);
      }

      tag.method_10566("КиркаПоказал", показал);
      tag.method_10556("КиркаОкноЖдёт", this.окноЖдёт);
      tag.method_10556("КиркаТрещала", this.трещалаСказал);
      tag.method_10544("КиркаСломалась", this.сломаласьВ);
      tag.method_10556("КиркаПросил", this.просилЗаСпуск);
      if (this.кроватьПослеСна != null) {
         tag.method_10544("КиркаКроватьСна", this.кроватьПослеСна.method_10063());
      }

      tag.method_10556("КиркаТыБылТут", this.тыБылТут);
      tag.method_10544("КиркаПроснулся", this.проснулсяВ);
      tag.method_10556("КиркаНесётКровать", this.несётКровать);
   }

   public void load(class_2487 tag) {
      this.своя.clear();

      for (class_2520 т : tag.method_68569("КиркаСвояРуда")) {
         class_2487 к = (class_2487)т;
         class_2960 id = class_2960.method_12829(к.method_10558("id").orElse(""));
         if (id != null && class_7923.field_41178.method_10250(id) && к.method_10550("n").orElse(0) > 0) {
            this.своя.merge((class_1792)class_7923.field_41178.method_63535(id), к.method_10550("n").orElse(0), Integer::sum);
         }
      }

      this.показал.clear();

      for (class_2520 тx : tag.method_68569("КиркаПоказал")) {
         class_2487 к = (class_2487)тx;

         try {
            this.показал
               .add(
                  new Кирка.Показанная(class_2338.method_10092(к.method_10537("где").orElse(0L)), ПодЗемлёй.Руда.valueOf(к.method_10558("руда").orElse("")), к.method_10537("когда").orElse(0L))
               );
         } catch (IllegalArgumentException var6) {
         }
      }

      this.окноЖдёт = tag.method_10577("КиркаОкноЖдёт").orElse(false);
      this.трещалаСказал = tag.method_10577("КиркаТрещала").orElse(false);
      this.сломаласьВ = tag.method_10545("КиркаСломалась") ? tag.method_10537("КиркаСломалась").orElse(0L) : -1L;
      this.просилЗаСпуск = tag.method_10577("КиркаПросил").orElse(false);
      this.кроватьПослеСна = tag.method_10545("КиркаКроватьСна") ? class_2338.method_10092(tag.method_10537("КиркаКроватьСна").orElse(0L)) : null;
      this.тыБылТут = tag.method_10577("КиркаТыБылТут").orElse(false);
      this.проснулсяВ = tag.method_10545("КиркаПроснулся") ? tag.method_10537("КиркаПроснулся").orElse(0L) : -1L;
      this.несётКровать = tag.method_10577("КиркаНесётКровать").orElse(false);
   }

   static final class Жила {
      final Set<class_2338> блоки;
      final ПодЗемлёй.Руда какая;
      final class_2680 образец;
      int тиков;
      int безТебя;
      int добыто;

      Жила(Set<class_2338> блоки, ПодЗемлёй.Руда какая, class_2680 образец) {
         this.блоки = блоки;
         this.какая = какая;
         this.образец = образец;
      }

      class_2680 руда() {
         return this.образец;
      }
   }

   private record Показанная(class_2338 где, ПодЗемлёй.Руда какая, long когда) {
   }

   public static enum Решение {
      ДОБУДЕТ,
      ЛАВА_ЗА,
      ЛАВА_У,
      МОЛЧА;
   }

   private record ТыСломал(class_2338 где, long когда) {
   }
}

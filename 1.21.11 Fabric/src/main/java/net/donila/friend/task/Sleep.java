package net.donila.friend.task;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Sounds;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1646;
import net.minecraft.class_1657;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_4140;
import net.minecraft.class_7477;
import net.minecraft.class_4153.class_4155;

public final class Sleep implements Task {
   static final int RANK = 3;
   private final СоннаяПасхалка пасхалка = new СоннаяПасхалка();
   static final int ДАЛЬ = 48;
   static final double ЛЕЧЬ = 2.0;
   static final double ЛЕЧЬ_ПО_ВЫСОТЕ = 1.5;
   static final long НОЧЬ_С = 12542L;
   static final long НОЧЬ_ДО = 23460L;
   public static final int ПРОВЕРЯТЬ = 20;
   static final int ИДТИ = 1200;
   private int идтиТиков = 1200;
   static final int ИСКАТЬ = 300;
   private final BedShelter навес = new BedShelter();
   private boolean ищет;
   private int искал;
   private int смотрел;
   static final int ПРИЦЕЛ = 8;
   static final int ЛОМАТЬ = 30;
   static final int ВЗМАХ = 6;
   private int ломал = -1;
   private boolean чужая;
   private long чужаяЦелаВидел = -1L;
   private int ворчал = -1;
   static final int ВОРЧАТЬ = 40;
   private Object взгляд;
   private long лёгВ = -1L;
   private boolean заТобойЛёг;
   private boolean лёгСТобой;
   public static final int ДОМ_ОЧЕНЬ_ДАЛЕКО = 300;
   private boolean лёгДнём;
   private boolean лёгВПути;
   private boolean вШахте;
   private boolean тыПоставил;
   static final double ВШАХТЕ_ДО = 7.0;
   private static final Object ИДУ_СПАТЬ_ЧЬЯ = new Object();
   private boolean лёгСухим;
   private boolean промок;
   public static final double ЖДАТЬ_У_КРОВАТИ = 16.0;
   public static final long РАЗБУДИЛИ = 1200L;
   static final long РАЗБУДИЛИ_БЕЗ_СИЛ = 200L;
   static final double ВЫСПАЛСЯ = 9.0;
   private boolean желает;
   private boolean пожелал;
   private boolean мокнет;
   private boolean мокнетБезСил;
   static final double СИЛ_НЕСТИ = 1.0;
   private boolean уступает;
   private class_1657 уступаетКому;
   private long уступилДо = -1L;
   private boolean уступилСказал;
   private class_1657 уступилКому;
   private class_2338 уступил;
   static final int УСТУПИЛ_ЖДАТЬ = 160;
   private int гонит = -1;
   static final int ГНАТЬ = 30;
   static final long УСТУПИТЬ = 200L;
   private BedShelter.Место куда;
   private class_2338 кровать;
   private class_2338 найдена;
   private boolean лёг;
   private boolean кончил;
   private int trip = -1;
   private int шёл;
   private final Set<class_2338> плохие = new HashSet<>();
   private long ночьПлохих = -1L;
   static final int РЯДОМ_НИЧЬЯ = 24;
   static final int СПИТ_ДОЛГО = 100;
   private boolean немогуЛечь;
   static final double МОНСТРЫ_ВБОК = 8.0;
   static final double МОНСТРЫ_ВЫСОТА = 5.0;
   static final double ПОЖЕЛАТЬ_РЯДОМ = 16.0;
   static final double УШЁЛ = 6.0;
   private class_1657 ворчалСтоя;

   static boolean неЛожится(class_3218 мир, BoryaEntity who) {
      long в = who.разбудилиВ();
      if (в < 0L) {
         return false;
      } else {
         double сил = who.meters().value("энергия");
         long прошло = мир.method_75260() - в;
         if (сил < 3.0 || who.разбудилиБезСил()) {
            return прошло < 200L;
         } else if (сил < 9.0 || !who.разбудилиДоУтра()) {
            return прошло < 1200L;
         } else if (мир.method_8530()) {
            who.разбудилиЗабыть();
            return false;
         } else {
            return true;
         }
      }
   }

   @Override
   public String name() {
      return "спать";
   }

   private boolean playerInBed;

   void updatePriority(BoryaEntity who) {
      playerInBed = who.method_73183() instanceof class_3218 world && тыЛёг(world, who);
   }

   @Override
   public int rank() {
      return playerInBed && !this.лёг ? 16 : this.лёг ? 50 : (this.занятКроватью() ? 15 : 3);
   }

   @Override
   public String doing() {
      if (this.лёг) {
         return "спит";
      } else if (this.ворчал >= 0) {
         return "ворчит: в его кровати лежат";
      } else if (this.гонит >= 0) {
         return "прогоняет жителя из своей кровати";
      } else {
         return this.кровать == null ? "" : (this.чужая ? "идёт в другую кровать " : "идёт к кровати ") + this.кровать.method_23854();
      }
   }

   boolean занятКроватью() {
      return this.ищет || this.ломал >= 0 || this.ворчал >= 0 || this.гонит >= 0 || this.уступилДо >= 0L;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.method_6113()) {
         return true;
      } else if (!(who.field_6012 % 5 == 0 && who.method_73183() instanceof class_3218 мир)) {
         return false;
      } else if (who.вПутиДомой() && !Tiredness.устал(who)) {
         return false;
      } else if (who.field_6235 > 0) {
         return false;
      } else {
         class_2338 ждал = who.ждётНочиУ();
         if (ждал != null && (!Tiredness.устал(who) || !(мир.method_8320(ждал).method_26204() instanceof class_2244))) {
            who.ждётНочиУ(null);
         }

         if (!пораПоВремени(мир, who)) {
            return false;
         } else if (who.ждётНочиУ() != null && !пораЛечь(мир, who) && (ждётРядом(who) || who.tasks().current() instanceof Hide)) {
            return false;
         } else if (мир.method_75260() < who.обиделсяДо()) {
            return false;
         } else if (неЛожится(мир, who) && !тыЛёг(мир, who)) {
            return false;
         } else {
            Task сейчас = who.tasks().current();
            if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !Tiredness.устал(who) && !тыЛёг(мир, who)) {
               return false;
            } else {
               who.кровать().проверить(who);
               who.кровать().изМешка(who, мир);
               class_2338 куда = кудаЛечь(мир, who);
               if (куда != null && !this.плохие(мир).contains(куда) && пораСпать(who)) {
                  this.найдена = куда;
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   static boolean можноСпать(class_3218 мир) {
      return !мир.method_8530();
   }

   public static boolean ждётРядом(BoryaEntity who) {
      class_2338 кровать = who.ждётНочиУ();
      if (кровать == null) {
         return false;
      } else {
         class_243 к = class_243.method_24955(кровать);
         double dx = who.method_23317() - к.field_1352;
         double dz = who.method_23321() - к.field_1350;
         return dx * dx + dz * dz <= 256.0;
      }
   }

   static boolean тыЛёг(class_3218 мир, BoryaEntity who) {
      for (class_3222 игрок : мир.method_18456()) {
         if (игрок.method_6113() && игрок.method_5858(who) <= 2304.0) {
            return true;
         }
      }

      return false;
   }

   static boolean пораПоВремени(class_3218 мир, BoryaEntity who) {
      if (who.свояШахта().вПоходе()) {
         return Tiredness.отдыхает(who);
      } else if (!who.шахта().заперта() && !who.заМнойДалеко()) {
         boolean заМной = who.switched("ходить за мной");
         if (!Tiredness.отдыхает(who) && (!Tiredness.устал(who) || заМной)) {
            return !можноСпать(мир) ? false : ночь(мир) && !заМной && !who.шахта().сам().тренировочнаяНочь(who) || тыЛёг(мир, who);
         } else {
            return true;
         }
      } else {
         return кроватьВШахте(мир, who) != null || можноСпать(мир) && тыЛёг(мир, who);
      }
   }

   static boolean вПутиДалеко(BoryaEntity who) {
      HomeMemory.Дом д = who.дом().дом();
      return who.вПутиДомой() && д != null && Math.hypot(who.method_23317() - д.x(), who.method_23321() - д.z()) > 32.0;
   }

   static boolean пораЛечь(class_3218 мир, BoryaEntity who) {
      if (!who.шахта().заперта() && !who.заМнойДалеко()) {
         if (вПутиДалеко(who) && Tiredness.устал(who)) {
            return true;
         } else if (Tiredness.отдыхает(who)) {
            return true;
         } else if (!можноСпать(мир)) {
            return false;
         } else {
            boolean заМной = who.switched("ходить за мной");
            return ночь(мир) && !заМной && (!who.шахта().сам().тренировочнаяНочь(who) || Tiredness.устал(who)) || тыЛёг(мир, who);
         }
      } else {
         return кроватьВШахте(мир, who) != null || можноСпать(мир) && тыЛёг(мир, who);
      }
   }

   public static boolean естьГдеЛечь(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && кудаЛечь(мир, who) != null;
   }

   public static boolean домОченьДалеко(BoryaEntity who) {
      class_2338 своя = who.кровать().где();
      return своя != null && своя.method_10262(who.method_24515()) > 90000.0;
   }

   static String случайСна(BoryaEntity who, boolean сТобой) {
      double сил = who.meters().value("энергия");
      return сТобой ? "лёг с тобой" : (сил <= 1.0 ? "без сил" : (сил < 5.0 ? "уставший" : "бодрый"));
   }

   static class_2338 кудаЛечь(class_3218 мир, BoryaEntity who) {
      class_2338 своя = who.кровать().где();
      long сейчас = мир.method_75260();
      if (who.шахта().заперта()) {
         class_2338 вШахте = кроватьВШахте(мир, who);
         if (вШахте != null) {
            return вШахте;
         } else if (!тыЛёг(мир, who)) {
            return null;
         } else {
            class_2338 ничья = ничьяРядом(мир, who, сейчас, 24, false, true);
            return ничья != null ? ничья : сЖителемРядом(мир, who, сейчас, 24);
         }
      } else if (своя == null
         || !who.кровать().доступна(своя, мир)
         || who.кровать().уступлена(своя, сейчас)
         || !(своя.method_10262(who.method_24515()) <= 2304.0)
         || !свободна(мир, своя)
            && !занятаЖителем(мир, своя)
            && BoryaBed.изголовье(мир, своя)
            && (!занятаИгроком(мир, своя) || кудаВместо(мир, who, своя) == null)) {
         boolean своейНет = своя == null || !who.кровать().доступна(своя, мир) || своя.method_10262(who.method_24515()) > 2304.0;
         if (Tiredness.устал(who)) {
            class_2338 рядом = ничьяРядом(мир, who, сейчас, 48, Tiredness.безСил(who), true);
            if (рядом != null) {
               return рядом;
            } else {
               class_2338 сЖителем = сЖителемРядом(мир, who, сейчас, 48);
               if (сЖителем != null) {
                  return сЖителем;
               } else if (вПутиДалеко(who)) {
                  return null;
               } else {
                  return своя == null
                        || !who.кровать().доступна(своя, мир)
                        || who.кровать().уступлена(своя, сейчас)
                        || !(своя.method_10262(who.method_24515()) <= 90000.0)
                        || !свободна(мир, своя) && !занятаЖителем(мир, своя) && BoryaBed.изголовье(мир, своя)
                     ? null
                     : своя;
               }
            }
         } else if (своейНет || who.switched("ходить за мной") && тыЛёг(мир, who)) {
            class_2338 ничья = ничьяРядом(мир, who, сейчас);
            if (ничья == null) {
               ничья = ничьяРядом(мир, who, сейчас, 24, false, true);
            }

            return ничья != null ? ничья : сЖителемРядом(мир, who, сейчас, 24);
         } else {
            return null;
         }
      } else {
         return своя;
      }
   }

   public static class_2338 кроватьВШахте(class_3218 мир, BoryaEntity who) {
      if (who.шахта().заперта() && Tiredness.устал(who)) {
         class_2338 твоя = who.кирка().тыПоставилКровать(who);
         if (твоя != null && свободна(мир, твоя) && who.кровать().доступна(твоя, мир)) {
            return твоя;
         } else {
            return Tiredness.безСил(who) ? ничьяРядом(мир, who, мир.method_75260(), 24, false, false) : null;
         }
      } else {
         return null;
      }
   }

   static class_2338 ничьяРядом(class_3218 мир, BoryaEntity who, long сейчас) {
      return ничьяРядом(мир, who, сейчас, 24, false, false);
   }

   static class_2338 ничьяРядом(class_3218 мир, BoryaEntity who, long сейчас, int даль, boolean твоюМожно, boolean жителяМожно) {
      Set<class_2338> игроков = твоюМожно ? Set.of() : BoryaBed.кроватиТвои(мир, who);
      return (class_2338)мир.method_19494()
         .method_34712(
            тип -> тип.method_40225(class_7477.field_39291),
            где -> свободна(мир, где) && !игроков.contains(где) && who.кровать().доступна(где, мир) && !who.кровать().уступлена(где, сейчас),
            who.method_24515(),
            даль,
            жителяМожно ? class_4155.field_18489 : class_4155.field_18487
         )
         .orElse(null);
   }

   static class_2338 сЖителемРядом(class_3218 мир, BoryaEntity who, long сейчас, int даль) {
      Set<class_2338> игроков = BoryaBed.кроватиТвои(мир, who);
      return (class_2338)мир.method_19494()
         .method_34712(
            тип -> тип.method_40225(class_7477.field_39291),
            где -> занятаЖителем(мир, где) && !игроков.contains(где) && who.кровать().доступна(где, мир) && !who.кровать().уступлена(где, сейчас),
            who.method_24515(),
            даль,
            class_4155.field_18489
         )
         .orElse(null);
   }

   static boolean занятаЖителем(class_3218 мир, class_2338 где) {
      return занявший(мир, где) instanceof class_1646;
   }

   public static boolean спитДолго(BoryaEntity who) {
      return who.method_6113()
         && who.tasks().current() instanceof Sleep сон
         && сон.лёг
         && сон.лёгВ >= 0L
         && who.method_73183().method_75260() - сон.лёгВ >= 100L;
   }

   public static boolean идётСпать(BoryaEntity who) {
      Task сейчас = who.tasks().current();
      return who.method_6113() || сейчас instanceof Sleep || сейчас instanceof BedCarry || пораСпать(who);
   }

   public static boolean пораСпать(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && !who.ordered() && !who.method_6113() && пораПоВремени(мир, who)
         ? кудаЛечь(мир, who) != null
         : false;
   }

   static class_2338 кудаВместо(class_3218 мир, BoryaEntity who, class_2338 своя) {
      class_2338 пара = парная(мир, своя);
      if (пара != null && свободна(мир, пара)) {
         return пара;
      } else {
         long сейчас = мир.method_75260();
         class_2338 свободная = (class_2338)мир.method_19494()
            .method_34712(
               тип -> тип.method_40225(class_7477.field_39291),
               где -> !где.equals(своя) && свободна(мир, где) && who.кровать().доступна(где, мир) && !who.кровать().уступлена(где, сейчас),
               своя,
               48,
               class_4155.field_18487
            )
            .orElse(null);
         if (свободная != null) {
            return свободная;
         } else {
            return пара != null && занятаЖителем(мир, пара)
               ? пара
               : (class_2338)мир.method_19494()
                  .method_34712(
                     тип -> тип.method_40225(class_7477.field_39291),
                     где -> !где.equals(своя) && занятаЖителем(мир, где) && who.кровать().доступна(где, мир) && !who.кровать().уступлена(где, сейчас),
                     своя,
                     48,
                     class_4155.field_18489
                  )
                  .orElse(null);
         }
      }
   }

   static class_2338 парная(class_3218 мир, class_2338 голова) {
      class_2680 s = мир.method_8320(голова);
      if (!(s.method_26204() instanceof class_2244)) {
         return null;
      } else {
         class_2350 смотрит = (class_2350)s.method_11654(class_2244.field_11177);

         for (class_2350 бок : new class_2350[]{смотрит.method_10170(), смотрит.method_10160()}) {
            class_2338 рядом = голова.method_10093(бок);
            class_2680 т = мир.method_8320(рядом);
            if (т.method_26204() instanceof class_2244
               && т.method_11654(class_2244.field_9967) == class_2742.field_12560
               && т.method_11654(class_2244.field_11177) == смотрит) {
               return рядом;
            }
         }

         return null;
      }
   }

   static class_1309 занявший(class_3218 мир, class_2338 где) {
      for (class_3222 игрок : мир.method_18456()) {
         if (игрок.method_6113() && где.equals(игрок.method_18398().orElse(null))) {
            return игрок;
         }
      }

      return (class_1309)мир.method_8390(
            class_1309.class, new class_238(где).method_1014(1.0), е -> е.method_6113() && где.equals(е.method_18398().orElse(null))
         )
         .stream()
         .findFirst()
         .orElse(null);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.немогуЛечь = false;
      this.шёл = 0;
      this.trip = -1;
      this.ищет = false;
      this.ломал = -1;
      this.гонит = -1;
      this.желает = false;
      this.пожелал = false;
      this.мокнет = false;
      this.мокнетБезСил = false;
      this.уступает = false;
      this.уступаетКому = null;
      this.уступилДо = -1L;
      this.уступилКому = null;
      this.уступил = null;
      this.заТобойЛёг = false;
      this.лёгСТобой = false;
      if (Tiredness.отдыхает(who) && who.switched("ходить за мной") && естьГдеЛечь(who) && !who.шахта().заперта() && !who.заМнойДалеко()) {
         who.flip("ходить за мной", false);
         McFriend.LOGGER.info("Боря: сил нет — иду спать, «ходи за мной» снял");
      }

      this.лёг = who.method_6113();
      if (this.лёг) {
         this.кровать = (class_2338)who.method_18398().orElse(null);
         this.лёгВ = who.method_73183().method_75260();
         this.лёгДнём = who.method_73183().method_8530();
         this.лёгВПути = вПутиДалеко(who);
         this.заТобойЛёг = who.switched("ходить за мной") && !Tiredness.отдыхает(who);
         this.лёгСТобой = this.заТобойЛёг || мирГроза(who) && тыЛёгРядом(who);
         this.вШахте = who.шахта().заперта() && Tiredness.устал(who) && !тыЛёгРядом(who);
         if (this.вШахте) {
            this.заТобойЛёг = false;
            this.лёгСТобой = false;
         }

         this.тыПоставил = false;
         who.bubble().спит(true);
         McFriend.LOGGER.info("Боря: сплю дальше");
      } else {
         this.кровать = this.найдена;
         this.лёгВ = -1L;
         class_2338 вШахте = who.method_73183() instanceof class_3218 мирШ ? кроватьВШахте(мирШ, who) : null;
         this.вШахте = вШахте != null && вШахте.equals(this.кровать) && !тыЛёгРядом(who);
         this.тыПоставил = this.вШахте && who.кирка().тыПоставилКровать(who) != null && this.кровать.equals(who.кирка().тыПоставилКровать(who));
         this.чужая = this.кровать != null && !this.кровать.equals(who.кровать().где());
         this.ворчал = -1;
         if (this.кровать != null && who.method_73183() instanceof class_3218 мир) {
            if (BoryaBed.изголовье(мир, this.кровать) && !свободна(мир, this.кровать)) {
               class_2338 пара = парная(мир, this.кровать);
               if (пара != null && свободна(мир, пара) && !занятаЖителем(мир, this.кровать)) {
                  McFriend.LOGGER.info("Боря: на моей половине двойной лежат — лягу на другую {}", пара.method_23854());
                  this.кровать = пара;
                  this.чужая = true;
                  who.кровать().замена(мир, пара);
               } else if (!занятаИгроком(мир, this.кровать) && !занятаЖителем(мир, this.кровать)) {
                  this.кончил = true;
                  return;
               }
            } else if (this.чужая) {
               who.кровать().замена(мир, this.кровать);
            }

            who.безЛопаты(true);
            who.вплавь(true);
            if (!who.sendTo(this.кровать)) {
               this.неПройти(who, "ноги не взяли цель");
            } else {
               this.trip = who.trip();
               this.идтиТиков = 1200 + (int)(Math.sqrt(this.кровать.method_10262(who.method_24515())) / 3.0 * 20.0);
               if (Tiredness.безСил(who)) {
                  this.пожелал = this.пожелал | Remark.сказать(who, Lines.БЕЗ_СИЛ, null);
               } else if (Tiredness.устал(who) && мир.method_8520(who.method_24515().method_10084())) {
                  this.пожелал = this.пожелал | Remark.сказать(who, Lines.СПАТЬ_ПОД_ДОЖДЁМ, null);
               } else if (ночь(мир) && кому(мир, who) == null) {
                  this.пожелал = this.пожелал | Remark.сказать(who, Lines.ИДУ_СПАТЬ, ИДУ_СПАТЬ_ЧЬЯ);
               }

               McFriend.LOGGER.info("Боря: иду спать — кровать {}", this.кровать.method_23854());
            }
         } else {
            this.кончил = true;
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.кровать != null && who.method_73183() instanceof class_3218 мир) {
         if (this.лёг && who.method_6113()) {
            class_1657 игрок = this.пасхалка.заметить(мир, this.кровать);
            if (игрок != null) {
               double энергия = who.meters().value("энергия");
               who.разбудили(мир.method_75260(), энергия >= 9.0, энергия < 3.0);
               who.method_18400();
               this.встал(who, "шум на кровати");
               СоннаяПасхалка.ответить(who, игрок);
               return;
            }
         } else {
            this.пасхалка.очистить();
         }
         if (!this.лёг) {
            if (this.уступилДо >= 0L) {
               this.уступилИдти(who, мир);
            } else if (!пораПоВремени(мир, who)) {
               if (this.идёт(who)) {
                  who.stop();
               }

               this.навес.бросить();
               this.кончил = true;
               McFriend.LOGGER.info("Боря: не пора спать — не иду (утро, или ты встал)");
            } else {
               if (this.желает) {
                  if (who.bubble().моя(this)) {
                     return;
                  }

                  this.желает = false;
               }

               if (this.гонит >= 0) {
                  this.гнать(who, мир);
               } else if (this.ломал >= 0) {
                  this.ломать(who, мир);
               } else if (this.ищет) {
                  this.искатьНавес(who, мир);
               } else if (this.ворчал >= 0) {
                  this.ворчать(who, мир);
               } else if (!this.ворчитСтоя(who)) {
                  if (!this.чужая && who.field_6012 % 20 == 0) {
                     who.кровать().проверить(who);
                     if (!this.кровать.equals(who.кровать().где())) {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        this.кончил = true;
                        if (who.кровать().где() != null) {
                           Remark.сказать(who, Lines.КРОВАТЬ_СМЕНИЛАСЬ_В_ПУТИ, null);
                        }

                        McFriend.LOGGER.info("Боря: кровать {} больше не моя — иду к своей", this.кровать.method_23854());
                        return;
                     }
                  }

                  if (BoryaBed.изголовье(мир, this.кровать) && this.чужая && BoryaBed.видитМесто(who, this.кровать)) {
                     this.чужаяЦелаВидел = мир.method_75260();
                  }

                  if (!BoryaBed.изголовье(мир, this.кровать)) {
                     if (this.чужая && BoryaBed.заметилПропажу(who, this.кровать, this.чужаяЦелаВидел)) {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        if (!this.вместо(who, мир)) {
                           this.неДошёл(who, "кровать на ночь сломали, другой нет");
                        }

                        return;
                     }
                  } else if (!свободна(мир, this.кровать)) {
                     if (this.чужая && !занятаЖителем(мир, this.кровать)) {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        if (!this.вместо(who, мир)) {
                           this.неДошёл(who, "и эту кровать заняли, другой нет");
                        }

                        return;
                     }

                     if (!занятаИгроком(мир, this.кровать) && !занятаЖителем(мир, this.кровать)) {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        this.неДошёл(who, "кровать занята или её нет");
                        return;
                     }
                  }

                  if (рядом(who, this.кровать)) {
                     if (this.идёт(who)) {
                        who.stop();
                     }

                     if (!BoryaBed.изголовье(мир, this.кровать)) {
                        if (this.чужая) {
                           if (!this.вместо(who, мир)) {
                              this.неДошёл(who, "кровать на ночь сломали, другой нет");
                           }
                        } else {
                           who.кровать().нетНаМесте(who);
                           this.кончил = true;
                        }
                     } else if (!пораЛечь(мир, who)) {
                        this.ждать(who);
                     } else if (!this.чужая && занятаИгроком(мир, this.кровать)) {
                        this.ворчал = 0;
                     } else if (занятаЖителем(мир, this.кровать)) {
                        this.гонит = 0;
                     } else {
                        if (!this.чужая && !this.мокнет && BoryaBed.подДождём(мир, this.кровать)) {
                           if (who.meters().value("энергия") < 1.0) {
                              who.кровать().мокну(who, "сил нет переносить");
                              this.мокнет = true;
                              this.мокнетБезСил = true;
                           } else if (who.кровать().можноПеренести(мир)) {
                              this.ищет = true;
                              this.искал = 0;
                              this.смотрел = 0;
                              this.навес.искать(who, this.кровать, Set.of());
                              McFriend.LOGGER.info("Боря: на кровать {} льёт — ищу навес", this.кровать.method_23854());
                              return;
                           }
                        }

                        this.лечь(who);
                     }
                  } else if (!this.идёт(who)) {
                     this.неПройти(
                        who,
                        String.format(Locale.ROOT, "ноги встали в %.1f бл от кровати", who.method_73189().method_1022(class_243.method_24955(this.кровать)))
                     );
                  } else {
                     if (++this.шёл > this.идтиТиков) {
                        who.stop();
                        this.неПройти(who, "за " + this.идтиТиков / 20 + " с не дошёл");
                     }
                  }
               }
            }
         } else if (!who.method_6113()) {
            this.встал(who, "разбудили");
            if (who.field_6235 > 0) {
               Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of(случайСна(who, this.лёгСТобой)));
            }
         } else if (this.уступает) {
            this.уступить(who, мир);
         } else if (this.заТобойЛёг && who.switched("ходить за мной") && тыУшёл(мир, who)) {
            who.method_18400();
            this.встал(who, "ты встал и ушёл — иду за тобой");
            this.сказатьВставая(who, мир);
         } else if (this.вШахте) {
            if (who.meters().value("энергия") >= 7.0) {
               who.method_18400();
               this.встал(who, "в шахте выспался до 7");
               who.кирка().проснулсяВШахте(who, мир, this.кровать);
            }
         } else {
            if (this.лёгДнём && ночь(мир)) {
               this.лёгДнём = false;
            }

            if (!this.промок && this.лёгСухим && who.field_6012 % 20 == 0 && BoryaBed.подДождём(мир, this.кровать)) {
               this.промок = true;
            }

            if (мир.method_8530()) {
               if (this.лёгДнём && (Tiredness.отдыхает(who) || this.лёгВПути && who.meters().value("энергия") < 5.0)) {
                  return;
               }

               who.method_18400();
               this.встал(who, this.лёгДнём ? "отдохнул до 5" : "утро");
               if (!this.лёгДнём) {
                  boolean невыспался = !this.промок && who.meters().value("энергия") < 5.0;
                  who.обУсталости().утром(who, невыспался ? Lines.НЕ_ВЫСПАЛСЯ : (this.промок ? Lines.ПРОМОК_ВО_СНЕ : Lines.УТРО));
               }
            }
         }
      }
   }

   private void искатьНавес(BoryaEntity who, class_3218 мир) {
      if (!свободна(мир, this.кровать)) {
         this.ищет = false;
         this.навес.бросить();
         this.неДошёл(who, "кровать занята или её нет");
      } else if (!BoryaBed.подДождём(мир, this.кровать)) {
         this.ищет = false;
         this.навес.бросить();
         McFriend.LOGGER.info("Боря: дождь над кроватью кончился — ложусь");
         this.лечь(who);
      } else {
         class_2680 s = мир.method_8320(this.кровать);
         class_243 середина = BoryaBed.середина(this.кровать, (class_2350)s.method_11654(class_2244.field_11177));
         this.глядеть(who, середина);
         this.смотрел++;
         this.навес.tick(who);
         BedShelter.Место место = this.навес.место();
         if (место == null || this.смотрел >= 8 && !(Gaze.вбокДо(who, середина) > 15.0) || this.смотрел >= 30) {
            if (место != null) {
               this.ищет = false;
               this.куда = место;
               this.ломал = 0;
               Remark.сказать(who, Lines.НЕСУ_КРОВАТЬ, null);
            } else {
               if (this.навес.нет() || ++this.искал > 300) {
                  String почему = this.навес.нет() ? this.навес.итог() : "искал 15 с";
                  this.ищет = false;
                  this.навес.бросить();
                  who.кровать().мокну(who, почему);
                  this.мокнет = true;
                  this.лечь(who);
               }
            }
         }
      }
   }

   private void ломать(BoryaEntity who, class_3218 мир) {
      if (!свободна(мир, this.кровать)) {
         this.трещиныПрочь(who, мир);
         this.ломал = -1;
         this.неДошёл(who, "кровать занята или её нет");
      } else {
         class_2680 s = мир.method_8320(this.кровать);
         class_2350 смотрит = (class_2350)s.method_11654(class_2244.field_11177);
         class_2338 ноги = this.кровать.method_10093(смотрит.method_10153());
         this.глядеть(who, BoryaBed.середина(this.кровать, смотрит));
         if (this.ломал % 6 == 0) {
            who.method_6104(class_1268.field_5808);
            class_2498 звук = s.method_26231();
            мир.method_8396(null, this.кровать, звук.method_10596(), class_3419.field_15245, (звук.method_10597() + 1.0F) / 8.0F, звук.method_10599() * 0.5F);
            class_243 середина = BoryaBed.середина(this.кровать, смотрит);
            мир.method_14199(new class_2388(class_2398.field_11217, s), false, false, середина.field_1352, середина.field_1351 + 0.1, середина.field_1350, 6, 0.3, 0.05, 0.3, 0.02);
         }

         this.ломал++;
         int стадия = Math.min(9, this.ломал * 10 / 30);
         мир.method_8517(who.method_5628(), this.кровать, стадия);
         мир.method_8517(-1 - who.method_5628(), ноги, стадия);
         who.кровать().трещины(стадия);
         if (this.ломал >= 30) {
            this.трещиныПрочь(who, мир);
            this.ломал = -1;
            who.кровать().проверить(who);
            if (!this.кровать.equals(who.кровать().где())) {
               this.ужеНеМоя(who);
            } else {
               who.кровать().мимоСнял(Gaze.вбокДо(who, BoryaBed.середина(this.кровать, смотрит)));
               who.кровать().взял(who, мир, this.куда.голова(), this.куда.смотрит());
               this.неГлядеть(who);
               this.кровать = null;
               this.кончил = true;
            }
         }
      }
   }

   private void трещиныПрочь(BoryaEntity who, class_3218 мир) {
      мир.method_8517(who.method_5628(), this.кровать, -1);
      class_2680 s = мир.method_8320(this.кровать);
      if (s.method_26204() instanceof class_2244) {
         мир.method_8517(-1 - who.method_5628(), this.кровать.method_10093(((class_2350)s.method_11654(class_2244.field_11177)).method_10153()), -1);
      }

      who.кровать().трещины(-1);
   }

   private void ворчать(BoryaEntity who, class_3218 мир) {
      class_1309 кто = занявший(мир, this.кровать);
      class_2680 s = мир.method_8320(this.кровать);
      class_243 смотреть = кто != null
         ? кто.method_33571()
         : (
            s.method_26204() instanceof class_2244
               ? BoryaBed.середина(this.кровать, (class_2350)s.method_11654(class_2244.field_11177))
               : class_243.method_24953(this.кровать)
         );
      if (кто != null) {
         this.глядеть(who, кто);
      } else {
         this.глядеть(who, смотреть);
      }

      if (this.ворчал == 0) {
         who.кровать().ворчит(who, мир, кто == null ? "кто-то" : (кто instanceof class_3222 ? "ты" : кто.method_5477().getString()));
         if (!Remark.сказать(who, Lines.КРОВАТЬ_ЗАНЯЛ, this)) {
            Sounds.голосом(who, "ворчит");
         }
      }

      if (++this.ворчал >= 40) {
         this.ворчал = -1;
         who.кровать().мимоВорча(Gaze.вбокДо(who, смотреть));
         this.неГлядеть(who);
         if (!свободна(мир, this.кровать)) {
            if (!this.вместо(who, мир)) {
               this.кончил = true;
               McFriend.LOGGER.info("Боря: в моей кровати лежат, а другой свободной нет — не сплю");
            }
         }
      }
   }

   private boolean вместо(BoryaEntity who, class_3218 мир) {
      class_2338 своя = who.кровать().где();
      class_2338 куда = своя == null ? null : кудаВместо(мир, who, своя);
      if (куда != null && !this.плохие(мир).contains(куда)) {
         this.кровать = куда;
         this.чужая = true;
         this.шёл = 0;
         who.кровать().замена(мир, куда);
         if (!who.sendTo(куда)) {
            return false;
         } else {
            this.trip = who.trip();
            McFriend.LOGGER.info("Боря: иду спать в другую — {}", куда.method_23854());
            return true;
         }
      } else {
         return false;
      }
   }

   private class_1308 монстрУКровати(BoryaEntity who) {
      return who.method_73183()
         .method_8390(class_1308.class, new class_238(this.кровать).method_1009(8.0, 5.0, 8.0), Enemies::злой)
         .stream()
         .min(Comparator.comparingDouble(who::method_5858))
         .orElse(null);
   }

   private void лечь(BoryaEntity who) {
      class_1308 монстр = this.монстрУКровати(who);
      if (монстр != null) {
         if (!this.немогуЛечь) {
            this.немогуЛечь = true;
            McFriend.LOGGER.info("Боря: у кровати {} — не могу лечь", монстр.method_5864().method_5897().getString());
            Remark.сказать(who, Lines.БОЙ_НЕ_ЛЕЧЬ, this);
         }

         if (who.field_6012 % 60 < 20) {
            this.глядеть(who, монстр.method_33571());
         } else {
            this.неГлядеть(who);
         }
      } else {
         if (this.немогуЛечь) {
            this.немогуЛечь = false;
            this.неГлядеть(who);
            McFriend.LOGGER.info("Боря: монстры ушли — ложусь");
         }

         if (!this.чужая) {
            who.кровать().проверить(who);
            if (!this.кровать.equals(who.кровать().где())) {
               this.ужеНеМоя(who);
               return;
            }
         }

         if (!this.пожелал && this.мокнет && Remark.сказать(who, this.мокнетБезСил ? Lines.МОКНУ_БЕЗ_СИЛ : Lines.МОКНУ, this)) {
            this.пожелал = true;
            this.желает = true;
         } else if (!this.пожелал && who.method_73183().method_8530() && Tiredness.отдыхает(who) && Remark.сказать(who, Lines.СПЛЮ_ДНЁМ, this)) {
            this.пожелал = true;
            this.желает = true;
         } else {
            boolean своё = who.bubble().моя(this);
            if (who.bubble().говорит() && !своё) who.bubble().замолчать();
            {
               boolean спасибо = this.тыПоставил
                  && !своё
                  && !this.пожелал
                  && !this.кровать.equals(who.кирка().поблагодарилЗа)
                  && Remark.сказать(who, Lines.СОН_ТЫ_ПОСТАВИЛ, this);
               if (спасибо) {
                  who.кирка().поблагодарилЗа = this.кровать.method_10062();
               }

               this.пожелал |= спасибо;
               boolean желаю = !спасибо && !своё && !this.пожелал && this.пожелать(who);
               this.пожелал |= желаю;
               this.неГлядеть(who);
               who.method_18403(this.кровать);
               who.разбудилиЗабыть();
               who.bubble().спит(true, желаю || своё || спасибо);
               this.лёг = true;
               this.лёгСТобой = !this.вШахте && who.switched("ходить за мной") && !Tiredness.отдыхает(who) || мирГроза(who) && тыЛёгРядом(who);
               this.лёгВ = who.method_73183().method_75260();
               this.заТобойЛёг = !this.вШахте && who.switched("ходить за мной") && !Tiredness.отдыхает(who);
               this.лёгДнём = who.method_73183().method_8530();
               this.лёгВПути = вПутиДалеко(who);
               this.лёгСухим = !(who.method_73183() instanceof class_3218 м && BoryaBed.подДождём(м, this.кровать));
               this.промок = false;
               who.ждётНочиУ(null);
               McFriend.LOGGER.info("Боря: лёг спать — кровать {}", this.кровать.method_23854());
            }
         }
      }
   }

   private boolean пожелать(BoryaEntity who) {
      if (!(who.method_73183() instanceof class_3218 мир)) {
         return false;
      } else {
         class_3222 var10 = кому(мир, who);
         long сейчас = мир.method_75260();
         class_2338 пара = парная(мир, this.кровать);
         boolean рядомНаДвойной = false;

         for (class_3222 игрок : мир.method_18456()) {
            if (пара != null && игрок.method_6113() && пара.equals(игрок.method_18398().orElse(null))) {
               var10 = игрок;
               рядомНаДвойной = true;
               break;
            }
         }

         class_2960 вид = рядомНаДвойной ? Lines.ДВОЙНАЯ : (мир.method_8546() && !ночь(мир) ? Lines.ГРОЗА_ДНЁМ : Lines.СПОКОЙНОЙ_НОЧИ);
         if (who.шахта().сам().хотелДраться(who)) {
            вид = Lines.БОЙ_ХОТЕЛ_ДРАТЬСЯ;
         }

         if (var10 != null && Lines.знаем(вид) && who.said().можно(вид, сейчас)) {
            Lines.Фраза фраза = Lines.про(вид, who, who.met(), who.method_59922());
            if (фраза.пусто()) {
               return false;
            } else {
               who.said().сказал(вид, сейчас);
               who.met().встретил(вид);
               who.bubble().сказатьСЛицом(фраза, this);
               who.diary().write(сейчас, "сказал игроку", "«" + фраза.текст() + "»", "", 1, this.name(), "ты уже лёг спать, и я лёг");
               McFriend.LOGGER.info("Боря: «{}» — ты уже лежишь", фраза.текст());
               return true;
            }
         } else {
            return false;
         }
      }
   }

   private static class_3222 кому(class_3218 мир, BoryaEntity who) {
      for (class_3222 игрок : мир.method_18456()) {
         if (игрок.method_6113() && игрок.method_5739(who) <= 16.0) {
            return игрок;
         }
      }

      return null;
   }

   private void гнать(BoryaEntity who, class_3218 мир) {
      if (занявший(мир, this.кровать) instanceof class_1646 житель) {
         this.глядеть(who, житель);
         if (this.гонит == 0) {
            this.сказатьЖителю(who, мир);
         }

         if (++this.гонит >= 30) {
            житель.method_18400();
            житель.method_18868()
               .method_18904(class_4140.field_18438)
               .filter(дом -> дом.comp_2208().equals(this.кровать) && дом.comp_2207() == мир.method_27983())
               .ifPresent(дом -> {
                  житель.method_18868().method_18875(class_4140.field_18438);
                  мир.method_19494().method_19129(this.кровать);
               });
            this.гонит = -1;
            this.неГлядеть(who);
            McFriend.LOGGER.info("Боря: прогнал жителя из {} кровати {}", this.чужая ? "чужой" : "своей", this.кровать.method_23854());
         }
      } else {
         this.гонит = -1;
         this.неГлядеть(who);
      }
   }

   private void ждать(BoryaEntity who) {
      boolean уже = this.кровать.equals(who.ждётНочиУ());
      who.ждётНочиУ(this.кровать);
      this.неГлядеть(who);
      this.кончил = true;
      McFriend.LOGGER.info("Боря: устал — жду ночи у кровати {}, брожу рядом", this.кровать.method_23854());
      if (!уже) {
         Remark.сказать(who, Lines.ЖДУ_НОЧИ, null);
      }
   }

   public static boolean разбудить(BoryaEntity who, class_1657 ты) {
      if (who.method_6113() && who.tasks().current() instanceof Sleep сон) {
         double var5 = who.meters().value("энергия");
         who.разбудили(who.method_73183().method_75260(), var5 >= 9.0, var5 < 3.0);
         who.method_18400();
         сон.встал(who, "разбудил ты — колесом");
         who.ворчать(Lines.РАЗБУДИЛ, Set.of(Lines.меткаЭнергии(var5)), ты);
         return true;
      } else {
         return false;
      }
   }

   static boolean тыУшёл(class_3218 мир, BoryaEntity who) {
      class_3222 ближний = null;
      double ближе = Double.MAX_VALUE;

      for (class_3222 игрок : мир.method_18456()) {
         double даль = игрок.method_5858(who);
         if (!игрок.method_7325() && даль < ближе) {
            ближе = даль;
            ближний = игрок;
         }
      }

      return ближний != null && !ближний.method_6113() && ближе > 36.0;
   }

   private void сказатьВставая(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_75260();
      if (Lines.знаем(Lines.ВСТАЛ_ЗА_ТОБОЙ) && who.said().можно(Lines.ВСТАЛ_ЗА_ТОБОЙ, сейчас)) {
         Lines.Фраза фраза = Lines.про(Lines.ВСТАЛ_ЗА_ТОБОЙ, who, who.met(), who.method_59922());
         if (!фраза.пусто()) {
            who.said().сказал(Lines.ВСТАЛ_ЗА_ТОБОЙ, сейчас);
            who.met().встретил(Lines.ВСТАЛ_ЗА_ТОБОЙ);
            who.bubble().сказатьСЛицом(фраза, this);
         }
      }
   }

   private void сказатьЖителю(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_75260();
      class_2960 вид = this.чужая ? Lines.ЖИТЕЛЬ_В_ЧУЖОЙ : Lines.ЖИТЕЛЬ_В_КРОВАТИ;
      if (Lines.знаем(вид) && who.said().можно(вид, сейчас)) {
         Lines.Фраза фраза = Lines.про(вид, who, who.met(), who.method_59922());
         if (!фраза.пусто()) {
            who.said().сказал(вид, сейчас);
            who.met().встретил(вид);
            who.bubble().сказатьСЛицом(фраза, this);
            return;
         }
      }

      Sounds.голосом(who, "ворчит");
   }

   public static boolean уступить(BoryaEntity who, class_2338 кровать, class_1657 ты) {
      if (who.method_6113() && кровать.equals(who.method_18398().orElse(null)) && who.tasks().current() instanceof Sleep сон && сон.лёг) {
         сон.уступает = true;
         сон.уступаетКому = ты;
         return true;
      } else {
         return false;
      }
   }

   private void уступить(BoryaEntity who, class_3218 мир) {
      this.уступает = false;
      this.желает = false;
      class_2338 была = this.кровать;
      who.method_18400();
      who.bubble().спит(false);
      this.лёг = false;
      this.лёгВ = -1L;
      String чья = была.equals(who.кровать().где()) ? "своя" : (BoryaBed.кроватиИгроков(мир).contains(была) ? "твоя" : "ничья");
      class_1657 ты = this.уступаетКому;
      this.уступаетКому = null;
      boolean сказал = ты != null ? who.ворчать(Lines.УСТУПИЛ, Set.of(чья), ты) : Remark.сказать(who, Lines.УСТУПИЛ, this, Set.of(чья));
      if (!сказал) {
         Sounds.голосом(who, "ворчит");
      }

      long сейчас = мир.method_75260();
      who.кровать().уступил(была, сейчас + 200L);
      this.уступилДо = сейчас + (сказал ? 160 : 20);
      this.уступилСказал = сказал;
      this.уступилКому = ты;
      this.уступил = была;
      if (ты != null) {
         this.глядеть(who, ты);
      }
   }

   private void уступилИдти(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_75260();
      if (сейчас >= this.уступилДо || this.уступилСказал && who.ворчитНа() == null) {
         class_2338 была = this.уступил;
         this.уступилДо = -1L;
         this.уступилКому = null;
         this.уступил = null;
         this.неГлядеть(who);
         class_2338 другая = (class_2338)мир.method_19494()
            .method_34712(
               тип -> тип.method_40225(class_7477.field_39291),
               где -> !где.equals(была)
                  && свободна(мир, где)
                  && who.кровать().доступна(где, мир)
                  && !who.кровать().уступлена(где, сейчас)
                  && !this.плохие(мир).contains(где),
               была,
               48,
               class_4155.field_18487
            )
            .orElse(null);
         McFriend.LOGGER
            .info(
               "Боря: ты хочешь в кровать {}, где я сплю, — уступаю, {}",
               была.method_23854(),
               другая == null ? "другой нет, стою" : "иду в " + другая.method_23854()
            );
         if (другая != null && who.sendTo(другая)) {
            this.кровать = другая;
            this.чужая = !другая.equals(who.кровать().где());
            this.шёл = 0;
            this.trip = who.trip();
            if (this.чужая) {
               who.кровать().замена(мир, другая);
            }
         } else {
            this.кончил = true;
         }
      } else {
         if (this.уступилКому != null && this.уступилКому.method_5805()) {
            this.глядеть(who, this.уступилКому);
         }
      }
   }

   private void встал(BoryaEntity who, String почему) {
      who.bubble().спит(false);
      this.лёг = false;
      this.кончил = true;
      McFriend.LOGGER.info("Боря: проснулся — {}", почему);
   }

   private void глядеть(BoryaEntity who, class_243 куда) {
      Gaze.глазами(who, куда);
      this.взгляд = who.eyes().точка();
   }

   private void глядеть(BoryaEntity who, class_1297 кто) {
      Gaze.глазами(who, кто);
      this.взгляд = кто;
   }

   private void неГлядеть(BoryaEntity who) {
      Gaze.отпустить(who, this.взгляд);
      this.взгляд = null;
   }

   private void неПройти(BoryaEntity who, String почему) {
      Remark.сказать(who, Lines.КРОВАТЬ_НЕ_ПРОЙТИ, null);
      this.неДошёл(who, почему);
   }

   private void ужеНеМоя(BoryaEntity who) {
      this.кончил = true;
      if (who.кровать().где() != null) {
         Remark.сказать(who, Lines.КРОВАТЬ_УЖЕ_НЕ_МОЯ, null);
      }

      McFriend.LOGGER.info("Боря: у самой кровати {} — уже не моя", this.кровать.method_23854());
   }

   private void неДошёл(BoryaEntity who, String почему) {
      this.неГлядеть(who);
      this.кончил = true;
      this.плохие.add(this.кровать);
      if (who.method_73183() instanceof class_3218 мир && this.кровать.equals(who.кровать().где())) {
         who.кровать().недоступна(this.кровать, мир);
      }

      McFriend.LOGGER.info("Боря: до кровати {} не дошёл — {}", this.кровать.method_23854(), почему);
   }

   @Override
   public void end(BoryaEntity who) {
      this.пасхалка.очистить();
      if (who.method_6113()) {
         who.method_18400();
      }

      who.bubble().спит(false);
      who.bubble().оборвать(ИДУ_СПАТЬ_ЧЬЯ);
      if (this.лёг && who.field_6235 > 0) {
         long сейчас = who.method_73183().method_75260();
         if (who.method_6065() instanceof class_1657 ты && who.ударВоСне(сейчас) >= 3) {
            who.ударыВоСнеЗабыть();
            who.обиделсяДо(сейчас + 1200L);
            who.ворчать(Lines.ДАЛ_СДАЧИ, Set.of(), ты);
            who.датьСдачи(ты);
         } else {
            Remark.сказать(who, Lines.УДАРИЛИ_СОННОГО, null, Set.of(случайСна(who, this.лёгСТобой)));
         }
      }

      if (this.идёт(who)) {
         who.stop();
      }

      this.навес.бросить();
      this.ищет = false;
      if (this.ломал >= 0 && this.кровать != null && who.method_73183() instanceof class_3218 мир) {
         this.трещиныПрочь(who, мир);
      }

      this.ломал = -1;
      this.ворчал = -1;
      this.гонит = -1;
      this.желает = false;
      this.уступает = false;
      this.уступаетКому = null;
      this.уступилДо = -1L;
      this.уступилКому = null;
      this.уступил = null;
      this.лёгВ = -1L;
      this.чужая = false;
      this.неГлядеть(who);
      who.безЛопаты(false);
      who.вплавь(false);
      this.лёг = false;
      this.trip = -1;
      this.кровать = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private boolean ворчитСтоя(BoryaEntity who) {
      class_1657 ты = who.ворчитНа();
      if (ты != null && who.bubble().чья() == who.ворчание()) {
         if (this.ворчалСтоя == null) {
            this.ворчалСтоя = ты;
            if (this.идёт(who)) {
               who.stop();
            }
         }

         Gaze.глазами(who, ты);
         return true;
      } else if (this.ворчалСтоя == null) {
         return false;
      } else {
         Gaze.отпустить(who, this.ворчалСтоя);
         this.ворчалСтоя = null;
         if (!this.идёт(who) && !рядом(who, this.кровать)) {
            if (!who.sendTo(this.кровать)) {
               this.неПройти(who, "договорил — а ноги не взяли цель");
               return true;
            }

            this.trip = who.trip();
         }

         return false;
      }
   }

   private Set<class_2338> плохие(class_3218 мир) {
      long ночьСейчас = мир.method_8532() / 24000L;
      if (ночьСейчас != this.ночьПлохих) {
         this.плохие.clear();
         this.ночьПлохих = ночьСейчас;
      }

      return this.плохие;
   }

   class_2338 любаяРядом(class_3218 мир, BoryaEntity who) {
      Set<class_2338> игроков = BoryaBed.кроватиИгроков(мир);
      Set<class_2338> не = this.плохие(мир);
      return (class_2338)мир.method_19494()
         .method_34712(
            тип -> тип.method_40225(class_7477.field_39291),
            где -> !игроков.contains(где) && !не.contains(где) && свободна(мир, где),
            who.method_24515(),
            48,
            class_4155.field_18487
         )
         .orElse(null);
   }

   static boolean занятаИгроком(class_3218 мир, class_2338 где) {
      return занявший(мир, где) instanceof class_3222;
   }

   static boolean свободна(class_3218 мир, class_2338 где) {
      class_2680 s = мир.method_8320(где);
      return s.method_26204() instanceof class_2244
         && s.method_11654(class_2244.field_9967) == class_2742.field_12560
         && !(Boolean)s.method_11654(class_2244.field_9968);
   }

   static boolean рядом(BoryaEntity who, class_2338 кровать) {
      if (близко(who, кровать)) {
         return true;
      } else {
         class_2680 s = who.method_73183().method_8320(кровать);
         return s.method_26204() instanceof class_2244 && s.method_28498(class_2244.field_11177)
            ? близко(who, кровать.method_10093(((class_2350)s.method_11654(class_2244.field_11177)).method_10153()))
            : false;
      }
   }

   private static boolean близко(BoryaEntity who, class_2338 клетка) {
      class_243 к = class_243.method_24955(клетка);
      double dx = who.method_23317() - к.field_1352;
      double dz = who.method_23321() - к.field_1350;
      return Math.sqrt(dx * dx + dz * dz) <= 2.0 && Math.abs(who.method_23318() - к.field_1351) <= 1.5;
   }

   private static boolean мирГроза(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && мир.method_8546() && !ночь(мир);
   }

   private static boolean тыЛёгРядом(BoryaEntity who) {
      return who.method_73183() instanceof class_3218 мир && тыЛёг(мир, who);
   }

   static boolean ночь(class_3218 мир) {
      long t = мир.method_8532() % 24000L;
      return t >= 12542L && t < 23460L;
   }
}

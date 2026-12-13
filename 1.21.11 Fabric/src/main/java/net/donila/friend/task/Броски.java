package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ПробаПодарка;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_9334;

public final class Броски {
   public static final double ПОРОГ = 0.65;
   static final double ОСНОВА = -3.0;
   static final double ВЗГЛЯД = 2.5;
   static final double БЛИЗКО = 1.5;
   static final double УПАЛА = 1.5;
   static final double СТОЯЛ = 1.0;
   static final double УГОЛ_ДА = 15.0;
   static final double УГОЛ_НЕТ = 60.0;
   static final double ДАЛЬ_ДА = 3.0;
   static final double ДАЛЬ_НЕТ = 8.0;
   static final double УПАЛА_ДА = 1.5;
   static final double УПАЛА_НЕТ = 3.5;
   static final double СКОРОСТЬ_ДА = 1.0;
   static final double СКОРОСТЬ_НЕТ = 5.0;
   static final double ЗАМЕЧАЕТ = 16.0;
   static final int ЛЕЧЬ_ДОЛЬШЕ = 30;
   static final int ГЛЯНУТЬ = 20;
   static final double ЗАБЫТЬ_ДАЛЬ = 24.0;
   static final int ЗАБЫТЬ_ПОСЛЕ = 6000;
   static final int СЛЕД = 6;
   private final Map<UUID, Броски.Бросок> все = new LinkedHashMap<>();
   private final Map<UUID, ArrayDeque<class_243>> следы = new HashMap<>();

   public void тик(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         long var12 = мир.method_75260();

         for (class_1657 ты : мир.method_18456()) {
            ArrayDeque<class_243> след = this.следы.computeIfAbsent(ты.method_5667(), u -> new ArrayDeque<>());
            if (ты.method_5739(who) > 32.0) {
               след.clear();
            } else {
               след.addLast(ты.method_73189());

               while (след.size() > 6) {
                  след.removeFirst();
               }
            }
         }

         for (class_1542 e : мир.method_8390(
            class_1542.class, who.method_5829().method_1014(16.0), в -> в.method_5805() && в.method_6985() <= 2 && в.method_24921() instanceof class_1657
         )) {
            if (!this.все.containsKey(e.method_5667()) && e.method_24921() instanceof class_1657 тыx && !тыx.method_7325()) {
               Броски.Суд суд = просьба(who, e.method_6983(), var12) ? Броски.Суд.ПРОСЬБА : Броски.Суд.ЛЕТИТ;
               this.все.put(e.method_5667(), new Броски.Бросок(e, тыx, угол(тыx, who), тыx.method_5739(who), this.скорость(тыx), суд, var12));
               if (суд == Броски.Суд.ПРОСЬБА) {
                  boolean ищет = who.tasks().current() instanceof Поесть поесть && !поесть.просит() && поесть.ищетСебе(who);
                  McFriend.LOGGER
                     .info("Боря: {} от тебя — {}, беру без суда", e.method_6983().method_7964().getString(), ищет ? "голоден, ищу еду" : "это я сам просил");
               }
            }
         }

         Iterator<Entry<UUID, Броски.Бросок>> it = this.все.entrySet().iterator();

         while (it.hasNext()) {
            Броски.Бросок б = it.next().getValue();
            class_1542 ex = б.вещь;
            if (!ex.method_5805() || ex.method_73183() != мир || ex.method_5739(who) > 24.0 || ex.method_6985() > 6000) {
               it.remove();
            } else if (б.суд == Броски.Суд.ЛЕТИТ) {
               boolean легла = ex.method_24828()
                  || ex.method_5799()
                  || ex.method_6985() > 5 && ex.method_18798().method_1027() < 4.0E-4
                  || ex.method_6985() >= 30
                  || !ex.method_6977();
               if (легла) {
                  this.судить(who, б, var12);
               }
            }
         }
      }
   }

   private void судить(BoryaEntity who, Броски.Бросок б, long сейчас) {
      double dx = б.вещь.method_23317() - who.method_23317();
      double dz = б.вещь.method_23321() - who.method_23321();
      б.упала = Math.sqrt(dx * dx + dz * dz);
      double взгляд = 2.5 * доля(б.угол, 15.0, 60.0);
      double близко = 1.5 * доля(б.даль, 3.0, 8.0);
      double рядом = 1.5 * доля(б.упала, 1.5, 3.5);
      double стоял = 1.0 * доля(б.скорость, 1.0, 5.0);
      б.процент = 1.0 / (1.0 + Math.exp(-(-3.0 + взгляд + близко + рядом + стоял)));
      б.суд = б.процент >= 0.65 ? Броски.Суд.ПОДАРОК : Броски.Суд.МУСОР;
      б.судилВ = сейчас;
      String что = б.вещь.method_6983().method_7964().getString();
      McFriend.LOGGER
         .info(
            "Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)",
            new Object[]{
               что,
               б.суд == Броски.Суд.ПОДАРОК ? "подарок" : "мусор, не беру",
               Math.round(б.процент * 100.0),
               String.format(Locale.ROOT, "%.0f", б.угол),
               String.format(Locale.ROOT, "%.1f", б.даль),
               String.format(Locale.ROOT, "%.1f", б.упала),
               String.format(Locale.ROOT, "%.1f", б.скорость)
            }
         );
      if (who.method_5752().contains("mcfriend.proba_podarka")) {
         ПробаПодарка.сказать(б.кто, что, б.процент, б.суд == Броски.Суд.ПОДАРОК, б.угол, взгляд, б.даль, близко, б.упала, рядом, б.скорость, стоял);
      }
   }

   static boolean просьба(BoryaEntity who, class_1799 s, long сейчас) {
      if (!s.method_57826(class_9334.field_50075)
         || !(who.tasks().current() instanceof Поесть поесть && (поесть.просит() || поесть.ищетСебе(who) && Поесть.можноИзРук(s)))
            && !who.голод().кусочекЖдёт(сейчас)) {
         if (s.method_31573(class_3489.field_42612) && Инструменты.ждётТопор(who)) {
            return true;
         } else if (who.запасДерева().просит(who, s) || who.запасЖелеза().просит(who, s)) {
            return true;
         } else {
            return !who.снаряжение().ждёт()
                  || (who.снаряжение().ждётБроню() ? !(net.donila.friend.port.ArmorKinds.isArmor(s)) : !s.method_31573(class_3489.field_42611))
               ? Рыба.рыба(s) && who.рыба().ждёт(сейчас)
               : true;
         }
      } else {
         return true;
      }
   }

   static double угол(class_1657 ты, class_1297 к) {
      double dx = к.method_23317() - ты.method_23317();
      double dz = к.method_23321() - ты.method_23321();
      if (dx * dx + dz * dz < 1.0E-4) {
         return 0.0;
      } else {
         double надо = Math.toDegrees(Math.atan2(-dx, dz));
         return Math.abs(class_3532.method_15338(ты.method_36454() - надо));
      }
   }

   double скорость(class_1657 ты) {
      ArrayDeque<class_243> след = this.следы.get(ты.method_5667());
      if (след != null && след.size() >= 2) {
         class_243 было = след.peekFirst();
         class_243 стало = след.peekLast();
         double dx = стало.field_1352 - было.field_1352;
         double dz = стало.field_1350 - было.field_1350;
         return Math.sqrt(dx * dx + dz * dz) * 20.0 / (след.size() - 1);
      } else {
         return 0.0;
      }
   }

   static double доля(double x, double да, double нет) {
      return class_3532.method_15350((нет - x) / (нет - да), 0.0, 1.0);
   }

   public boolean мусор(class_1542 e) {
      Броски.Бросок б = this.все.get(e.method_5667());
      return б != null && б.суд == Броски.Суд.МУСОР;
   }

   public boolean ждётСуда(class_1542 e) {
      Броски.Бросок б = this.все.get(e.method_5667());
      return б != null && б.суд == Броски.Суд.ЛЕТИТ;
   }

   public Boolean судил(class_1542 e) {
      Броски.Бросок б = this.все.get(e.method_5667());
      return б != null && б.суд != Броски.Суд.ЛЕТИТ ? б.взять() : null;
   }

   public class_1542 ближнийПодарок(BoryaEntity who, Predicate<class_1799> какой) {
      class_1542 ближний = null;

      for (Броски.Бросок б : this.все.values()) {
         class_1542 e = б.вещь;
         if (б.взять()
            && !б.недойти
            && e.method_5805()
            && какой.test(e.method_6983())
            && Pickup.лежит(e)
            && !Pickup.достаёт(who, e)
            && !(e.method_5739(who) > 8.0)
            && (ближний == null || e.method_5858(who) < ближний.method_5858(who))) {
            ближний = e;
         }
      }

      return ближний;
   }

   public void недойти(class_1542 e) {
      Броски.Бросок б = this.все.get(e.method_5667());
      if (б != null) {
         б.недойти = true;
      }
   }

   public class_1542 глядеть(long сейчас) {
      Броски.Бросок последний = null;

      for (Броски.Бросок б : this.все.values()) {
         boolean глядит = б.суд == Броски.Суд.ЛЕТИТ || б.суд == Броски.Суд.ПРОСЬБА && сейчас - б.бросилВ <= 50L || б.судилВ >= 0L && сейчас - б.судилВ <= 20L;
         if (глядит && б.вещь.method_5805() && (последний == null || б.бросилВ >= последний.бросилВ)) {
            последний = б;
         }
      }

      return последний != null ? последний.вещь : null;
   }

   public boolean мусорРядом(class_1657 ты, BoryaEntity who) {
      for (Броски.Бросок б : this.все.values()) {
         if (б.суд == Броски.Суд.МУСОР && б.кто == ты && б.вещь.method_5805() && б.вещь.method_5739(who) <= 8.0) {
            return true;
         }
      }

      return false;
   }

   public int этоТебе(class_1657 ты, BoryaEntity who) {
      int стало = 0;

      for (Броски.Бросок б : this.все.values()) {
         if (б.суд == Броски.Суд.МУСОР && б.кто == ты && б.вещь.method_5805() && б.вещь.method_5739(who) <= 8.0) {
            б.суд = Броски.Суд.ПОДАРОК;
            б.недойти = false;
            стало++;
         }
      }

      McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", стало);
      return стало;
   }

   public static final class Бросок {
      final class_1542 вещь;
      final class_1657 кто;
      final double угол;
      final double даль;
      final double скорость;
      Броски.Суд суд;
      double процент = -1.0;
      double упала = -1.0;
      long судилВ = -1L;
      long бросилВ;
      boolean недойти;

      Бросок(class_1542 вещь, class_1657 кто, double угол, double даль, double скорость, Броски.Суд суд, long бросилВ) {
         this.вещь = вещь;
         this.кто = кто;
         this.угол = угол;
         this.даль = даль;
         this.скорость = скорость;
         this.суд = суд;
         this.бросилВ = бросилВ;
      }

      boolean взять() {
         return this.суд == Броски.Суд.ПОДАРОК || this.суд == Броски.Суд.ПРОСЬБА;
      }
   }

   public static enum Суд {
      ЛЕТИТ,
      ПОДАРОК,
      МУСОР,
      ПРОСЬБА;
   }
}

package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.minecraft.class_1308;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class HomeIdle implements Task {
   static final int RANK = 0;
   public static final double ВОКРУГ = 32.0;
   private static final int СТОЯТЬ_ОТ = 100;
   private static final int СТОЯТЬ_ДО = 400;
   private int trip = -1;
   private long стоитДо;
   private long идтиНеРаньше;
   private int неВышло;
   private String делает = "";
   private final NothingToDo жизнь = new NothingToDo(true);
   private boolean живёт;
   private boolean сперваДомой;
   private Set<UUID> обходил;
   private long обходилВ;
   private static final double НОВЫЙ_ЗЛОЙ = 24.0;
   private static final long ПЕРЕСЧЁТ_В_КРУГЕ = 40L;
   private static final double ДОШЁЛ = 6.0;

   public HomeIdle() {
      this.жизнь.хозяин(this);
      this.обходил = Set.of();
   }

   boolean живёт() {
      return this.живёт;
   }

   private void броситьЖизнь(BoryaEntity who) {
      if (this.живёт) {
         this.живёт = false;
         this.жизнь.end(who);
      }
   }

   private static Set<UUID> знаетЗлых(BoryaEntity who) {
      Set<UUID> кто = new HashSet<>();

      for (class_1308 м : who.враги().злые()) {
         if (м.method_5805() && !м.method_31481() && м.method_5739(who) <= 24.0 && who.враги().знает(м)) {
            кто.add(м.method_5667());
         }
      }

      return кто;
   }

   private boolean обойтиЗаново(BoryaEntity who, long сейчас) {
      boolean вКруге = false;

      for (class_1308 м : who.враги().злые()) {
         if (м.method_5805() && !м.method_31481() && !(м.method_5739(who) > 24.0) && who.враги().знает(м)) {
            if (!this.обходил.contains(м.method_5667())) {
               return true;
            }

            вКруге |= м.method_5739(who) < 16.0;
         }
      }

      return вКруге && сейчас - this.обходилВ >= 40L;
   }

   @Override
   public String name() {
      return "дома";
   }

   @Override
   public int rank() {
      return 0;
   }

   @Override
   public String doing() {
      return this.живёт ? this.жизнь.doing() : this.делает;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.уДома() && who.дом().дом() != null && !who.method_6113() && !who.вОбмороке();
   }

   @Override
   public void begin(BoryaEntity who) {
      this.trip = -1;
      this.стоитДо = 0L;
      this.делает = "";
      this.сперваДомой = true;
      this.неВышло = 0;
      this.живёт = false;
      who.домДошёл(false);
      McFriend.LOGGER.info("Боря: дома — тебя рядом нет, я у дома");
   }

   @Override
   public void tick(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && who.method_73183() instanceof class_3218 мир) {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         int способ = WalkerEntity.СПОСОБ_ЗЛЫЕ;
         if (способ >= 1 && who.ищетДорогу()) {
            this.обходилВ = мир.method_75260();
         }

         if (способ <= 2
            && идёт
            && who.field_6012 % 10 == 0
            && who.вПутиДомой()
            && (способ < 1 || !who.ищетДорогу())
            && this.обойтиЗаново(who, мир.method_75260())) {
            this.trip = -1;
            this.идтиНеРаньше = 0L;
            идёт = false;
         }

         double отДома = Math.hypot(who.method_23317() - дом.x(), who.method_23321() - дом.z());
         if (отДома <= 6.0 || отДома <= 32.0 && this.неВышло > 1) {
            this.сперваДомой = false;
            who.домДошёл(true);
         }

         if (!(отДома > 32.0) && !this.сперваДомой) {
            this.неВышло = 0;
            if (!идёт || this.живёт) {
               if (!this.живёт) {
                  this.живёт = true;
                  this.trip = -1;
                  who.hurry(false);
                  who.вплавь(false);
                  this.жизнь.begin(who);
               }

               this.жизнь.tick(who);
            }
         } else {
            this.броситьЖизнь(who);
            if (мир.method_75260() % 20L == 0L && (this.неВышло > 1 || who.шахта().нельзяЗаТобой() && who.шахта().онГлубоко()) && Teleport.выбраться(who, дом)) {
               this.trip = -1;
               this.неВышло = 0;
               this.идтиНеРаньше = 0L;
            } else {
               if (!идёт && мир.method_75260() >= this.идтиНеРаньше) {
                  class_2338 куда = class_2338.method_49637(дом.x(), дом.низ(), дом.z());
                  if (this.trip >= 0) {
                     this.неВышло++;
                  }

                  who.hurry(true);
                  who.вплавь(!Tiredness.устал(who));
                  this.обходил = знаетЗлых(who);
                  this.обходилВ = мир.method_75260();
                  this.trip = who.sendTo(куда) ? who.trip() : -1;
                  if (this.trip < 0) {
                     this.неВышло++;
                  }

                  this.идтиНеРаньше = мир.method_75260() + (this.неВышло > 1 ? 200 : 40);
                  this.делает = this.неВышло > 1 ? "не может дойти домой" : "идёт домой";
               }
            }
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      this.броситьЖизнь(who);
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.hurry(false);
      who.вплавь(false);
      this.trip = -1;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return !this.claims(who);
   }
}

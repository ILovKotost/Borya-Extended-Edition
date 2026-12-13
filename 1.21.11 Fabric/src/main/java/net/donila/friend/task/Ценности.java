package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

public final class Ценности {
   public static final long ПЕРЕРЫВ = 1200L;
   static final long ЖДАТЬ_СВОБОДЫ = 600L;
   static final String ЗОЛОТОЕ = "золотое яблоко";
   private final Deque<Ценности.Подарок> ждут = new ArrayDeque<>();
   private final Map<String, Long> фразаВ = new HashMap<>();

   public static String метка(class_1799 s) {
      if (s.method_7960()) {
         return null;
      } else if (s.method_31574(class_1802.field_8367)) {
         return "зачарованное яблоко";
      } else if (s.method_31574(class_1802.field_8463)) {
         return "золотое яблоко";
      } else if (s.method_31574(class_1802.field_8477)) {
         return "алмаз";
      } else if (s.method_31574(class_1802.field_8687)) {
         return "изумруд";
      } else if (s.method_31574(class_1802.field_22020)) {
         return "незерит";
      } else if (s.method_31574(class_1802.field_8288)) {
         return "тотем";
      } else {
         return s.method_31574(class_1802.field_8833) ? "элитры" : null;
      }
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      String метка = метка(взято.what());
      if (метка != null && взято.from() != null) {
         boolean яблоко = взято.what().method_31574(class_1802.field_8463) || взято.what().method_31574(class_1802.field_8367);
         if (!яблоко || !who.голод().ждётОтвета() && !(who.tasks().current() instanceof Поесть п && п.просит())) {
            long сейчас = who.method_73183().method_75260();
            if (Цветы.беда(who) || Инструменты.молча(who)) {
               McFriend.LOGGER.info("Боря: ценное {} от тебя — молча, беда", метка);
            } else if (this.наПерерыве(метка, сейчас)) {
               who.eyes().выходка(9, 1.5F);
               McFriend.LOGGER.info("Боря: ценное {} от тебя — перерыв, молча и с улыбкой", метка);
            } else {
               this.ждут.add(new Ценности.Подарок(взято.what().method_46651(1), метка, взято.from(), сейчас));
               McFriend.LOGGER.info("Боря: ценное {} от тебя — поднял, скажу", метка);
            }
         }
      }
   }

   Ценности.Подарок первый(BoryaEntity who) {
      long сейчас = who.method_73183().method_75260();

      while (!this.ждут.isEmpty()) {
         Ценности.Подарок п = this.ждут.peek();
         if (сейчас - п.когда() <= 600L && !this.наПерерыве(п.метка(), сейчас) && п.от() != null && п.от().method_5805()) {
            return п;
         }

         this.ждут.poll();
         McFriend.LOGGER.info("Боря: ценное {} — так и не сказал, молча", п.метка());
      }

      return null;
   }

   void сказал(Ценности.Подарок п, long сейчас) {
      this.ждут.remove(п);
      this.фразаВ.put(п.метка(), сейчас);
   }

   void забыть(Ценности.Подарок п) {
      this.ждут.remove(п);
   }

   static class_2960 вид(Ценности.Подарок п) {
      return "золотое яблоко".equals(п.метка()) ? Lines.ЕДА_ЗОЛОТО : Lines.ЦЕННОЕ;
   }

   static Set<String> метки(Ценности.Подарок п) {
      return "золотое яблоко".equals(п.метка()) ? Set.of() : Set.of(п.метка());
   }

   private boolean наПерерыве(String метка, long сейчас) {
      Long было = this.фразаВ.get(метка);
      return было != null && сейчас - было < 1200L;
   }

   public void безПерерыва() {
      this.фразаВ.clear();
      this.ждут.clear();
   }

   record Подарок(class_1799 вещь, String метка, class_1657 от, long когда) {
   }
}

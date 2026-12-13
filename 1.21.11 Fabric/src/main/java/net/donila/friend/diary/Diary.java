package net.donila.friend.diary;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.class_2487;
import net.minecraft.class_2499;

public final class Diary {
   public static final long СУТКИ = 24000L;
   private static final Map<String, Diary.Класс> КЛАССЫ = new ConcurrentHashMap<>();
   private Supplier<Diary.Обстановка> обстановка = () -> Diary.Обстановка.НЕ_ЗНАЕМ;
   private final Deque<Diary.Entry> entries = new ArrayDeque<>();
   private long nextId = 1L;
   private final Trifles мелочи = new Trifles();
   private Diary.Обстановка обстановкаМелочей = Diary.Обстановка.НЕ_ЗНАЕМ;

   public static void класс(String what, Diary.Класс класс) {
      КЛАССЫ.put(what, класс);
   }

   public static Diary.Класс классСобытия(String what) {
      return КЛАССЫ.getOrDefault(what, Diary.Класс.ПРОЧЕЕ);
   }

   public static long life(String what) {
      return классСобытия(what).срок;
   }

   public void обстановка(Supplier<Diary.Обстановка> откуда) {
      this.обстановка = откуда;
   }

   private Diary.Обстановка сейчас() {
      try {
         Diary.Обстановка о = this.обстановка.get();
         return о == null ? Diary.Обстановка.НЕ_ЗНАЕМ : о;
      } catch (RuntimeException var2) {
         return Diary.Обстановка.НЕ_ЗНАЕМ;
      }
   }

   public void write(long now, String what, String detail, String thing, int count, String chapter) {
      this.write(now, what, detail, thing, count, chapter, "");
   }

   public void write(long now, String what, String detail, String thing, int count, String chapter, String why) {
      this.write(now, what, detail, thing, count, chapter, why, "");
   }

   public void write(long now, String what, String detail, String thing, int count, String chapter, String why, String whom) {
      this.сводка();
      Diary.Обстановка о = this.сейчас();
      this.entries
         .addLast(
            new Diary.Entry(
               this.nextId++,
               now,
               what,
               detail == null ? "" : detail,
               thing == null ? "" : thing,
               Math.max(1, count),
               chapter == null ? "" : chapter,
               why == null ? "" : why,
               whom == null ? "" : whom,
               о.где(),
               о.когда()
            )
         );
      this.forget(now);
   }

   public void write(long now, String what, String detail, String thing, String chapter) {
      this.write(now, what, detail, thing, 1, chapter);
   }

   public void мелочь(long now, String что, String про, String глава) {
      if (this.мелочи.начало() >= 0L && now - this.мелочи.начало() >= 6000L) {
         this.сводка();
      }

      if (this.мелочи.начало() < 0L) {
         this.обстановкаМелочей = this.сейчас();
      }

      this.мелочи.тик(now, что, про, глава);
   }

   public void сводка() {
      long начало = this.мелочи.начало();
      String глава = this.мелочи.глава();
      String строка = this.мелочи.сжать();
      if (строка != null) {
         this.entries
            .addLast(
               new Diary.Entry(this.nextId++, начало, "мелочи", строка, "", 1, глава, "", "", this.обстановкаМелочей.где(), this.обстановкаМелочей.когда())
            );
      }
   }

   public boolean drop(long id) {
      return this.entries.removeIf(entry -> entry.id() == id);
   }

   public boolean happened(long now, String what, long within) {
      return this.times(now, what, within) > 0;
   }

   public boolean happened(long now, String what, long within, Predicate<Diary.Entry> fits) {
      return this.times(now, what, within, fits) > 0;
   }

   public int times(long now, String what, long within) {
      return this.times(now, what, within, entry -> true);
   }

   public int times(long now, String what, long within, Predicate<Diary.Entry> fits) {
      if (within > life(what)) {
         throw new IllegalArgumentException(
            "спросили про «" + what + "» за " + within + " тиков, а журнал помнит его " + life(what) + ". Ответ был бы враньём — удлини память события"
         );
      } else {
         long since = now - within;
         int count = 0;

         for (Diary.Entry entry : this.entries) {
            if (entry.when() >= since && entry.what().equals(what) && fits.test(entry)) {
               count++;
            }
         }

         return count;
      }
   }

   public int amount(long now, String what, long within) {
      long since = now - within;
      int sum = 0;

      for (Diary.Entry entry : this.entries) {
         if (entry.when() >= since && entry.what().equals(what)) {
            sum += entry.count();
         }
      }

      return sum;
   }

   public Diary.Entry last(String what) {
      Diary.Entry found = null;

      for (Diary.Entry entry : this.entries) {
         if (entry.what().equals(what)) {
            found = entry;
         }
      }

      return found;
   }

   public List<Diary.Entry> all(long now) {
      this.forget(now);
      List<Diary.Entry> out = new ArrayList<>(this.entries);
      Collections.reverse(out);
      return out;
   }

   public void forget(long now) {
      this.entries.removeIf(entry -> now - entry.when() > life(entry.what()));
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public void save(class_2487 tag) {
      if (!this.entries.isEmpty()) {
         class_2499 list = new class_2499();

         for (Diary.Entry entry : this.entries) {
            class_2487 one = new class_2487();
            one.method_10544("номер", entry.id());
            one.method_10544("когда", entry.when());
            one.method_10582("что", entry.what());
            if (!entry.detail().isEmpty()) {
               one.method_10582("с", entry.detail());
            }

            if (!entry.thing().isEmpty()) {
               one.method_10582("вещь", entry.thing());
            }

            if (entry.count() > 1) {
               one.method_10569("сколько", entry.count());
            }

            if (!entry.chapter().isEmpty()) {
               one.method_10582("дело", entry.chapter());
            }

            if (!entry.why().isEmpty()) {
               one.method_10582("почему", entry.why());
            }

            if (!entry.whom().isEmpty()) {
               one.method_10582("кому", entry.whom());
            }

            if (!entry.place().isEmpty()) {
               one.method_10582("где", entry.place());
            }

            if (!entry.daytime().isEmpty()) {
               one.method_10582("когда", entry.daytime());
            }

            list.add(one);
         }

         tag.method_10566("Журнал", list);
      }
   }

   public void load(class_2487 tag) {
      this.entries.clear();
      if (tag.method_10545("Журнал")) {
         class_2499 list = tag.method_68569("Журнал");

         for (int i = 0; i < list.size(); i++) {
            class_2487 one = list.method_68582(i);
            long id = one.method_10537("номер").orElse(0L);
            this.entries
               .addLast(
                  new Diary.Entry(
                     id,
                     one.method_10537("когда").orElse(0L),
                     one.method_10558("что").orElse(""),
                     one.method_10558("с").orElse(""),
                     one.method_10558("вещь").orElse(""),
                     Math.max(1, one.method_10550("сколько").orElse(0)),
                     one.method_10558("дело").orElse(""),
                     one.method_10558("почему").orElse(""),
                     one.method_10558("кому").orElse(""),
                     one.method_10558("где").orElse(""),
                     one.method_10558("когда").orElse("")
                  )
               );
            if (id >= this.nextId) {
               this.nextId = id + 1L;
            }
         }
      }
   }

   static {
      КЛАССЫ.put("мелочи", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   public record Entry(
      long id, long when, String what, String detail, String thing, int count, String chapter, String why, String whom, String place, String daytime
   ) {
   }

   public static enum Класс {
      ПРОЧЕЕ("прочее", 24000L),
      ТЫ_И_ОН("ты и он", 24000L),
      ВПЕЧАТЛЕНИЯ("впечатления", 24000L),
      ОПАСНОСТЬ("опасность", 24000L);

      public final String имя;
      public final long срок;

      private Класс(String имя, long срок) {
         if (срок > 24000L) {
            throw new IllegalArgumentException("«" + имя + "» помнит дольше суток, а можно не больше одного дня");
         } else {
            this.имя = имя;
            this.срок = срок;
         }
      }
   }

   public record Обстановка(String где, String когда) {
      public static final Diary.Обстановка НЕ_ЗНАЕМ = new Diary.Обстановка("", "");
   }
}

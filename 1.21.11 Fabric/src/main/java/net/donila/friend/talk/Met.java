package net.donila.friend.talk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2960;

public final class Met {
   private final Map<class_2960, Integer> сколько = new LinkedHashMap<>();
   private final Set<String> сказаноРаз = new HashSet<>();
   private final Map<class_2960, Set<String>> колода = new LinkedHashMap<>();
   private final Map<class_2960, String> прошлая = new LinkedHashMap<>();
   private boolean молчит;

   public Set<String> колода(class_2960 вид) {
      return this.колода.computeIfAbsent(вид, любой -> new HashSet<>());
   }

   public String прошлая(class_2960 вид) {
      return this.прошлая.get(вид);
   }

   public void молчит(boolean да) {
      this.молчит = да;
   }

   public void прошлая(class_2960 вид, String текст) {
      if (!this.молчит) {
         this.прошлая.put(вид, текст);
      }
   }

   public int встреч(class_2960 вид) {
      return this.сколько.getOrDefault(вид, 0);
   }

   public void встретил(class_2960 вид) {
      if (!this.молчит) {
         this.сколько.merge(вид, 1, Integer::sum);
      }
   }

   public boolean сказанаРаз(class_2960 вид, String текст) {
      return this.сказаноРаз.contains(ключ(вид, текст));
   }

   public void сказалРаз(class_2960 вид, String текст) {
      if (!this.молчит) {
         this.сказаноРаз.add(ключ(вид, текст));
      }
   }

   public void забыть(class_2960 вид) {
      this.сколько.remove(вид);
      this.сказаноРаз.removeIf(к -> к.startsWith(вид + "|"));
      this.колода.remove(вид);
      this.прошлая.remove(вид);
   }

   public Map<class_2960, Integer> снимок() {
      return new LinkedHashMap<>(this.сколько);
   }

   private static String ключ(class_2960 вид, String текст) {
      return вид + "|" + текст;
   }

   public void save(class_2487 tag) {
      class_2487 встречи = new class_2487();

      for (Entry<class_2960, Integer> одна : this.сколько.entrySet()) {
         встречи.method_10569(одна.getKey().toString(), одна.getValue());
      }

      class_2499 раз = new class_2499();

      for (String к : this.сказаноРаз) {
         раз.add(class_2519.method_23256(к));
      }

      class_2487 колоды = new class_2487();

      for (Entry<class_2960, Set<String>> одна : this.колода.entrySet()) {
         class_2499 сказано = new class_2499();

         for (String текст : одна.getValue()) {
            сказано.add(class_2519.method_23256(текст));
         }

         колоды.method_10566(одна.getKey().toString(), сказано);
      }

      class_2487 последние = new class_2487();

      for (Entry<class_2960, String> одна : this.прошлая.entrySet()) {
         последние.method_10582(одна.getKey().toString(), одна.getValue());
      }

      class_2487 всё = new class_2487();
      всё.method_10566("сколько", встречи);
      всё.method_10566("один раз", раз);
      всё.method_10566("колода", колоды);
      всё.method_10566("прошлая", последние);
      tag.method_10566("Встречи", всё);
   }

   public void load(class_2487 tag) {
      this.сколько.clear();
      this.сказаноРаз.clear();
      this.колода.clear();
      this.прошлая.clear();
      if (tag.method_10545("Встречи")) {
         class_2487 всё = tag.method_68568("Встречи");
         class_2487 встречи = всё.method_68568("сколько");

         for (String вид : встречи.method_10541()) {
            class_2960 кто = class_2960.method_12829(вид);
            if (кто != null) {
               this.сколько.put(кто, встречи.method_10550(вид).orElse(0));
            }
         }

         class_2499 раз = всё.method_68569("один раз");

         for (int i = 0; i < раз.size(); i++) {
            this.сказаноРаз.add(раз.method_10608(i).orElse(""));
         }

         class_2487 колоды = всё.method_68568("колода");

         for (String видx : колоды.method_10541()) {
            class_2960 кто = class_2960.method_12829(видx);
            if (кто != null) {
               class_2499 сказано = колоды.method_68569(видx);

               for (int i = 0; i < сказано.size(); i++) {
                  this.колода(кто).add(сказано.method_10608(i).orElse(""));
               }
            }
         }

         class_2487 последние = всё.method_68568("прошлая");

         for (String видxx : последние.method_10541()) {
            class_2960 кто = class_2960.method_12829(видxx);
            if (кто != null) {
               this.прошлая.put(кто, последние.method_10558(видxx).orElse(""));
            }
         }
      }
   }
}

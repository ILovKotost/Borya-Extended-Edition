package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2397;
import net.minecraft.class_2404;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_4076;

public final class Trees {
   private static final int БРЁВЕН_МАКС = 400;
   private static final int ВБОК = 12;
   private static final int ЛИСТВЫ_МИН = 4;
   private static final int УЛЕЙ = 4;
   private static final int КРОНА = 6;

   private Trees() {
   }

   public static boolean бревно(class_2680 s) {
      return s.method_26164(class_3481.field_15475);
   }

   public static boolean живаяЛиства(class_2680 s) {
      return s.method_26204() instanceof class_2397 && s.method_28498(class_2397.field_11200) && !(Boolean)s.method_11654(class_2397.field_11200);
   }

   public static Trees.Дерево разглядеть(class_3218 мир, class_2338 бревно, StringBuilder почему) {
      return разглядеть(мир, бревно, почему, false);
   }

   public static Trees.Дерево разглядеть(class_3218 мир, class_2338 бревно, StringBuilder почему, boolean начатое) {
      class_2680 первое = мир.method_8320(бревно);
      if (!бревно(первое)) {
         return отказ(почему, "не бревно");
      } else {
         class_2248 порода = первое.method_26204();
         LongOpenHashSet видел = new LongOpenHashSet();
         ArrayDeque<class_2338> очередь = new ArrayDeque<>();
         List<class_2338> брёвна = new ArrayList<>();
         очередь.add(бревно.method_10062());
         видел.add(бревно.method_10063());

         while (!очередь.isEmpty()) {
            class_2338 б = очередь.poll();
            брёвна.add(б);
            if (брёвна.size() > 400) {
               return отказ(почему, "брёвен больше 400 — не дерево");
            }

            for (int dx = -1; dx <= 1; dx++) {
               for (int dy = -1; dy <= 1; dy++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     class_2338 с = б.method_10069(dx, dy, dz);
                     if (Math.abs(с.method_10263() - бревно.method_10263()) <= 12
                        && Math.abs(с.method_10260() - бревно.method_10260()) <= 12
                        && видел.add(с.method_10063())
                        && мир.method_8477(с)
                        && мир.method_8320(с).method_27852(порода)) {
                        очередь.add(с);
                     }
                  }
               }
            }
         }

         брёвна.sort(Comparator.<class_2338>comparingInt(б -> б.method_10264()).thenComparingInt(б -> б.method_10263()).thenComparingInt(б -> б.method_10260()));
         class_2338 низ = брёвна.get(0);
         class_2680 под = мир.method_8320(низ.method_10074());
         boolean висит = под.method_26215() || под.method_26204() instanceof class_2404;
         Placed отметки = Placed.of(мир);
         boolean твоё = false;
         int листвы = 0;

         for (class_2338 б : брёвна) {
            if (отметки.есть(б)) {
               return отказ(почему, "бревно поставил игрок: " + б.method_23854());
            }

            твоё |= отметки.выросло(б);

            for (class_2350 к : class_2350.values()) {
               class_2338 с = б.method_10093(к);
               if (отметки.есть(с) && !мир.method_8320(с).method_26164(class_3481.field_15462) && !факел(мир.method_8320(с))) {
                  return отказ(почему, "к дереву прижат блок игрока: " + с.method_23854());
               }

               if (живаяЛиства(мир.method_8320(с))) {
                  листвы++;
               }
            }
         }

         if (листвы < 4 && !начатое) {
            return отказ(почему, висит ? "ствол не на земле, живой листвы " + листвы + " — остатки" : "живой листвы у брёвен " + листвы + " — не дерево");
         } else {
            class_2338 наКроне = твоёНаКроне(мир, отметки, брёвна);
            if (наКроне != null) {
               return отказ(почему, "на кроне твоя постройка: " + наКроне.method_23854());
            } else if (вПостройке(мир, брёвна) && касаетсяПостройки(мир, брёвна)) {
               return отказ(почему, "в постройке игры");
            } else if (улейРядом(мир, брёвна)) {
               return отказ(почему, "рядом улей");
            } else {
               boolean гигант = false;

               for (class_2338 б : брёвна) {
                  if (б.method_10264() > низ.method_10264() + 3) {
                     break;
                  }

                  if (мир.method_8320(б.method_10078()).method_27852(порода)
                     && мир.method_8320(б.method_10072()).method_27852(порода)
                     && мир.method_8320(б.method_10078().method_10072()).method_27852(порода)) {
                     гигант = true;
                     низ = б;
                     break;
                  }
               }

               return new Trees.Дерево(низ, порода, List.copyOf(брёвна), гигант, твоё);
            }
         }
      }
   }

   private static class_2338 твоёНаКроне(class_3218 мир, Placed отметки, List<class_2338> брёвна) {
      int x0 = Integer.MAX_VALUE;
      int y0 = Integer.MAX_VALUE;
      int z0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int y1 = Integer.MIN_VALUE;
      int z1 = Integer.MIN_VALUE;
      LongOpenHashSet свои = new LongOpenHashSet();

      for (class_2338 б : брёвна) {
         x0 = Math.min(x0, б.method_10263());
         y0 = Math.min(y0, б.method_10264());
         z0 = Math.min(z0, б.method_10260());
         x1 = Math.max(x1, б.method_10263());
         y1 = Math.max(y1, б.method_10264());
         z1 = Math.max(z1, б.method_10260());
         свои.add(б.method_10063());
      }

      int д = 7;
      class_2338 центр = new class_2338((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
      int радиус = Math.max(Math.max(x1 - x0, y1 - y0), z1 - z0) / 2 + д + 1;

      for (long к : отметки.рядом(центр, радиус)) {
         class_2338 твоё = class_2338.method_10092(к);
         if (твоё.method_10263() >= x0 - д
            && твоё.method_10263() <= x1 + д
            && твоё.method_10264() >= y0 - д
            && твоё.method_10264() <= y1 + д
            && твоё.method_10260() >= z0 - д
            && твоё.method_10260() <= z1 + д) {
            class_2680 s = мир.method_8320(твоё);
            if (!s.method_26215() && !s.method_26164(class_3481.field_15462) && !факел(s)) {
               for (class_2350 сторона : class_2350.values()) {
                  class_2338 с = твоё.method_10093(сторона);
                  if (!отметки.есть(с) && живаяЛиства(мир.method_8320(с)) && держится(мир, с, свои)) {
                     return твоё;
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean держится(class_3218 мир, class_2338 лист, LongOpenHashSet свои) {
      LongOpenHashSet видел = new LongOpenHashSet();
      ArrayDeque<class_2338> очередь = new ArrayDeque<>();
      ArrayDeque<Integer> шаги = new ArrayDeque<>();
      видел.add(лист.method_10063());
      очередь.add(лист);
      шаги.add(0);

      while (!очередь.isEmpty()) {
         class_2338 б = очередь.poll();
         int шаг = шаги.poll();

         for (class_2350 сторона : class_2350.values()) {
            class_2338 с = б.method_10093(сторона);
            if (свои.contains(с.method_10063())) {
               return true;
            }

            if (шаг + 1 < 6 && видел.add(с.method_10063()) && мир.method_8477(с) && мир.method_8320(с).method_26204() instanceof class_2397) {
               очередь.add(с);
               шаги.add(шаг + 1);
            }
         }
      }

      return false;
   }

   private static Trees.Дерево отказ(StringBuilder почему, String что) {
      if (почему != null) {
         почему.setLength(0);
         почему.append(что);
      }

      return null;
   }

   private static boolean вПостройке(class_3218 мир, List<class_2338> брёвна) {
      for (class_2338 б : брёвна) {
         if (Structures.естьЧасть(мир, б)) {
            return true;
         }
      }

      return false;
   }

   private static boolean касаетсяПостройки(class_3218 мир, List<class_2338> брёвна) {
      for (class_2338 б : брёвна) {
         for (class_2350 к : class_2350.values()) {
            if (стройка(мир.method_8320(б.method_10093(к)))) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean стройка(class_2680 s) {
      return !s.method_26215()
         && !s.method_26164(class_3481.field_15475)
         && !s.method_26164(class_3481.field_15503)
         && !s.method_45474()
         && !s.method_26164(class_3481.field_29822)
         && !s.method_26164(class_3481.field_15466)
         && !s.method_26164(class_3481.field_25806)
         && !s.method_26164(class_3481.field_15462)
         && !s.method_26164(class_3481.field_20339)
         && !s.method_26164(class_3481.field_20341)
         && s.method_26227().method_15769()
         && !s.method_27852(class_2246.field_10255)
         && !s.method_27852(class_2246.field_10362)
         && !s.method_27852(class_2246.field_10194)
         && !s.method_27852(class_2246.field_10491)
         && !s.method_27852(class_2246.field_10295)
         && !s.method_27852(class_2246.field_10597)
         && !s.method_27852(class_2246.field_10302)
         && !s.method_27852(class_2246.field_20421);
   }

   static boolean факел(class_2680 s) {
      return s.method_27852(class_2246.field_10336)
         || s.method_27852(class_2246.field_10099)
         || s.method_27852(class_2246.field_22092)
         || s.method_27852(class_2246.field_22093);
   }

   private static boolean улейРядом(class_3218 мир, List<class_2338> брёвна) {
      class_2338 низ = брёвна.get(0);
      class_2338 верх = брёвна.get(брёвна.size() - 1);
      int x0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z0 = Integer.MAX_VALUE;
      int z1 = Integer.MIN_VALUE;

      for (class_2338 б : брёвна) {
         x0 = Math.min(x0, б.method_10263());
         x1 = Math.max(x1, б.method_10263());
         z0 = Math.min(z0, б.method_10260());
         z1 = Math.max(z1, б.method_10260());
      }

      for (class_2338 с : class_2338.method_10094(x0 - 4 - 2, низ.method_10264() - 1, z0 - 4 - 2, x1 + 4 + 2, верх.method_10264() + 4, z1 + 4 + 2)) {
         if (мир.method_8477(с) && мир.method_8320(с).method_26164(class_3481.field_20340)) {
            return true;
         }
      }

      return false;
   }

   public record Дерево(class_2338 низ, class_2248 порода, List<class_2338> брёвна, boolean гигант, boolean твоё) {
      public int осталось(class_3218 мир) {
         int n = 0;

         for (class_2338 б : this.брёвна) {
            if (мир.method_8320(б).method_27852(this.порода)) {
               n++;
            }
         }

         return n;
      }

      public class_238 рамка() {
         class_238 р = new class_238(this.низ);

         for (class_2338 б : this.брёвна) {
            р = р.method_991(new class_238(б));
         }

         return р.method_1009(4.0, 3.0, 4.0);
      }
   }

   public static final class Поиск {
      static final int ЗА_ТИК = 12;
      private final class_2338 центр;
      private final int радиус;
      private final List<class_1923> куски = new ArrayList<>();
      private int следующий;
      private final LongOpenHashSet стволы = new LongOpenHashSet();
      private final List<Trees.Дерево> найдено = new ArrayList<>();
      private final Map<String, Integer> негодные = new TreeMap<>();

      public Поиск(class_2338 центр, int радиус) {
         this.центр = центр.method_10062();
         this.радиус = радиус;
         int к = (радиус >> 4) + 1;
         class_1923 середина = new class_1923(центр);

         for (int dx = -к; dx <= к; dx++) {
            for (int dz = -к; dz <= к; dz++) {
               this.куски.add(new class_1923(середина.field_9181 + dx, середина.field_9180 + dz));
            }
         }

         this.куски.sort(Comparator.comparingDouble(ч -> Math.hypot(ч.method_33940() - центр.method_10263(), ч.method_33942() - центр.method_10260())));
      }

      public boolean шаг(class_3218 мир) {
         for (int n = 0; n < 12 && this.следующий < this.куски.size(); n++) {
            this.кусок(мир, this.куски.get(this.следующий++));
         }

         return this.готов();
      }

      public boolean готов() {
         return this.следующий >= this.куски.size();
      }

      public List<Trees.Дерево> найдено() {
         return this.найдено;
      }

      public String негодные() {
         return this.негодные.toString();
      }

      private void кусок(class_3218 мир, class_1923 ч) {
         class_2818 кусок = мир.method_14178().method_21730(ч.field_9181, ч.field_9180);
         if (кусок != null) {
            class_2826[] секции = кусок.method_12006();

            for (int i = 0; i < секции.length; i++) {
               class_2826 секция = секции[i];
               if (секция != null && !секция.method_38292() && секция.method_19523(Trees::бревно)) {
                  int y0 = class_4076.method_18688(кусок.method_31604(i));

                  for (int y = 0; y < 16; y++) {
                     for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                           class_2680 s = секция.method_12254(x, y, z);
                           if (Trees.бревно(s)) {
                              class_2338 где = new class_2338(ч.method_8326() + x, y0 + y, ч.method_8328() + z);
                              if (!(Math.hypot(где.method_10263() - this.центр.method_10263(), где.method_10260() - this.центр.method_10260()) > this.радиус)
                                 && !мир.method_8320(где.method_10074()).method_27852(s.method_26204())) {
                                 this.ствол(мир, где);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      private void ствол(class_3218 мир, class_2338 где) {
         if (!this.стволы.contains(где.method_10063())) {
            StringBuilder почему = new StringBuilder();
            Trees.Дерево д = Trees.разглядеть(мир, где, почему);
            if (д == null) {
               this.стволы.add(где.method_10063());
               this.негодные.merge(почему.toString().replaceAll(":.*$", ""), 1, Integer::sum);
            } else {
               for (class_2338 б : д.брёвна()) {
                  if (!мир.method_8320(б.method_10074()).method_27852(д.порода())) {
                     this.стволы.add(б.method_10063());
                  }
               }

               this.найдено.add(д);
            }
         }
      }
   }
}

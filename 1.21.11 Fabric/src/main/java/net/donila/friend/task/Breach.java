package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Terrain;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2756;
import net.minecraft.class_3218;
import net.minecraft.class_2350.class_2353;

public final class Breach {
   static final double РОСТ = 1.95;
   static final double ШИРИНА = 0.6;
   static final double ШАГ = 0.6;
   static final double ПРЫЖОК = 1.125;
   static final int УЛИЦА = 8;
   static final int КЛЕТОК = 20000;

   private Breach() {
   }

   public static Breach.Итог найти(class_3218 мир, class_2338 боря, Set<class_2338> дом, List<class_2338> злые, int падение, Set<class_2338> мимо) {
      if (дом.isEmpty()) {
         return new Breach.Итог(Breach.Вид.ЗАКРЫТО, null, null, 0);
      } else {
         int x0 = Integer.MAX_VALUE;
         int x1 = Integer.MIN_VALUE;
         int y0 = Integer.MAX_VALUE;
         int y1 = Integer.MIN_VALUE;
         int z0 = Integer.MAX_VALUE;
         int z1 = Integer.MIN_VALUE;

         for (class_2338 п : дом) {
            x0 = Math.min(x0, п.method_10263());
            x1 = Math.max(x1, п.method_10263());
            y0 = Math.min(y0, п.method_10264());
            y1 = Math.max(y1, п.method_10264());
            z0 = Math.min(z0, п.method_10260());
            z1 = Math.max(z1, п.method_10260());
         }

         int[] пределы = new int[]{x0 - 8, x1 + 8, y0 - 8, y1 + 8, z0 - 8, z1 + 8};
         Long2IntOpenHashMap цена = new Long2IntOpenHashMap();
         цена.defaultReturnValue(Integer.MAX_VALUE);
         Long2LongOpenHashMap откуда = new Long2LongOpenHashMap();
         Long2DoubleOpenHashMap ноги = new Long2DoubleOpenHashMap();
         LongOpenHashSet готово = new LongOpenHashSet();
         LongArrayFIFOQueue очередь = new LongArrayFIFOQueue();
         long старт = боря.method_10063();
         цена.put(старт, 0);
         ноги.put(старт, Terrain.footHeight(мир, боря));
         очередь.enqueue(старт);

         while (!очередь.isEmpty()) {
            long к = очередь.dequeueLong();
            if (готово.add(к)) {
               class_2338 сюда = class_2338.method_10092(к);
               int ц = цена.get(к);
               if (готово.size() > 20000 || улица(мир, сюда, пределы, злые)) {
                  return итог(мир, к, ц, откуда, дом, готово.size(), цена);
               }

               double ногиСюда = ноги.get(к);

               for (class_2350 ход : class_2353.field_11062) {
                  if (!дверьМешает(мир, сюда, ход, true)) {
                     class_2338 колонна = сюда.method_10093(ход.method_10153());

                     for (int dy = -1; dy <= падение + 1 && (dy < 2 || Terrain.clearBand(мир, сюда, ногиСюда, сюда.method_10264() + dy + 1.95)); dy++) {
                        class_2338 оттуда = колонна.method_10086(dy);
                        long о = оттуда.method_10063();
                        if (!готово.contains(о) && !мимо.contains(оттуда)) {
                           double ногиОттуда;
                           if (ноги.containsKey(о)) {
                              ногиОттуда = ноги.get(о);
                           } else {
                              ногиОттуда = ноги(мир, оттуда);
                              ноги.put(о, ногиОттуда);
                           }

                           if (!Double.isNaN(ногиОттуда)) {
                              double h = ногиСюда - ногиОттуда;
                              if (!(h > 1.125)
                                 && (!(h > 0.6) || Terrain.clearBand(мир, оттуда, ногиОттуда, ногиСюда + 1.95))
                                 && !(-h > падение)
                                 && (!(-h > 0.6) || Terrain.clearBand(мир, сюда, ногиСюда, ногиОттуда + 1.95))
                                 && !дверьМешает(мир, оттуда, ход, false)) {
                                 int новая = ц + (дверьДома(мир, оттуда, дом) ? 1 : 0);
                                 if (новая < цена.get(о)) {
                                    цена.put(о, новая);
                                    откуда.put(о, к);
                                    if (новая == ц) {
                                       очередь.enqueueFirst(о);
                                    } else {
                                       очередь.enqueue(о);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return new Breach.Итог(Breach.Вид.ЗАКРЫТО, null, null, готово.size());
      }
   }

   private static Breach.Итог итог(class_3218 мир, long конец, int цена, Long2LongOpenHashMap откуда, Set<class_2338> дом, int клеток, Long2IntOpenHashMap цены) {
      if (цена == 0) {
         return new Breach.Итог(Breach.Вид.ДЫРЯВЫЙ, null, null, клеток);
      } else {
         long к = конец;

         while (откуда.containsKey(к)) {
            class_2338 где = class_2338.method_10092(к);
            class_2338 изнутри = дверьДома(мир, где, дом) ? изнутри(мир, где, дом, цены) : null;
            if (изнутри != null) {
               return new Breach.Итог(Breach.Вид.ДВЕРЬ, где, изнутри, клеток);
            }

            к = откуда.get(к);
         }

         return new Breach.Итог(Breach.Вид.ДЫРЯВЫЙ, null, null, клеток);
      }
   }

   private static class_2338 изнутри(class_3218 мир, class_2338 дверь, Set<class_2338> дом, Long2IntOpenHashMap цены) {
      class_2350 вдоль = (class_2350)мир.method_8320(дверь).method_11654(class_2323.field_10938);
      int своя = цены.get(дверь.method_10063());
      class_2338 лучшая = null;
      int дешевле = своя;

      for (class_2338 рядом : new class_2338[]{дверь.method_10093(вдоль), дверь.method_10093(вдоль.method_10153())}) {
         int ц = цены.get(рядом.method_10063());
         if (дом.contains(рядом) && ц < дешевле) {
            дешевле = ц;
            лучшая = рядом;
         }
      }

      return лучшая;
   }

   private static boolean улица(class_3218 мир, class_2338 где, int[] пределы, List<class_2338> злые) {
      int x = где.method_10263();
      int y = где.method_10264();
      int z = где.method_10260();
      if (x >= пределы[0] && x <= пределы[1] && y >= пределы[2] && y <= пределы[3] && z >= пределы[4] && z <= пределы[5]) {
         for (class_2338 з : злые) {
            if (Math.abs(x - з.method_10263()) <= 1 && Math.abs(z - з.method_10260()) <= 1 && Math.abs(y - з.method_10264()) <= 2) {
               return true;
            }
         }

         for (class_2350 к : class_2353.field_11062) {
            if (мир.method_14178().method_21730(x + к.method_10148() >> 4, z + к.method_10165() >> 4) == null) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static double ноги(class_3218 мир, class_2338 где) {
      class_2680 s = мир.method_8320(где);
      if (!закрытаяКалитка(s)
         && !закрытаяКалитка(мир.method_8320(где.method_10084()))
         && (!(s.method_26204() instanceof class_2323) || s.method_11654(class_2323.field_10946) != class_2756.field_12609)
         && !(мир.method_8320(где.method_10074()).method_26204() instanceof class_2323)) {
         boolean можно = Terrain.wet(s)
            ? !Terrain.wet(мир, где.method_10084()) && Terrain.fits(мир, где, 1.95, s)
            : Terrain.fits(мир, где, 1.95, s) && Terrain.supported(мир, где, s);
         return можно ? Terrain.footHeight(мир, где, s) : Double.NaN;
      } else {
         return Double.NaN;
      }
   }

   private static boolean закрытаяКалитка(class_2680 s) {
      return s.method_26204() instanceof class_2349 && !(Boolean)s.method_11654(class_2349.field_11026);
   }

   private static boolean дверьМешает(class_3218 мир, class_2338 клетка, class_2350 ход, boolean входит) {
      return Terrain.doorBars(мир, клетка, ход, входит, 0.6) || Terrain.doorBars(мир, клетка.method_10084(), ход, входит, 0.6);
   }

   static boolean дверьДома(class_3218 мир, class_2338 где, Set<class_2338> дом) {
      class_2680 s = мир.method_8320(где);
      if (Terrain.openableDoor(s) && s.method_11654(class_2323.field_10946) == class_2756.field_12607 && (Boolean)s.method_11654(class_2323.field_10945)) {
         class_2350 вдоль = (class_2350)s.method_11654(class_2323.field_10938);
         return дом.contains(где.method_10093(вдоль)) || дом.contains(где.method_10093(вдоль.method_10153()));
      } else {
         return false;
      }
   }

   public static enum Вид {
      ЗАКРЫТО,
      ДЫРЯВЫЙ,
      ДВЕРЬ;
   }

   public record Итог(Breach.Вид вид, class_2338 дверь, class_2338 изнутри, int клеток) {
   }
}

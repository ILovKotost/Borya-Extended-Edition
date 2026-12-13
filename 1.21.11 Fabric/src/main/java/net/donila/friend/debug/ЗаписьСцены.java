package net.donila.friend.debug;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.СвояШахта;
import net.minecraft.class_1308;
import net.minecraft.class_1569;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;

final class ЗаписьСцены {
   private static final int ВБОК_X = 18;
   private static final int ВБОК_Z = 14;
   private static final int ВНИЗ = 6;
   private static final int ВВЕРХ = 32;
   private static int сцен;
   private static Writer файл;
   private static class_2338 угол;
   private static int dx;
   private static int dy;
   private static int dz;
   private static char[] было;
   private static int запретовБыло = -1;
   private static long начало;

   private ЗаписьСцены() {
   }

   static void начать(class_3218 мир, BoryaEntity б) {
      String путь = System.getenv("SAM_ZAPIS");
      if (путь != null && !путь.isBlank()) {
         закрыть();
         сцен++;

         try {
            Path куда = Path.of(путь.trim() + "-" + сцен + ".jsonl");
            if (куда.getParent() != null) {
               Files.createDirectories(куда.getParent());
            }

            файл = Files.newBufferedWriter(куда, StandardCharsets.UTF_8);
         } catch (IOException var4) {
            McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: файл {} не открыть: {}", путь, var4.toString());
            файл = null;
            return;
         }

         class_2338 я = б.method_24515();
         угол = new class_2338(я.method_10263() - 18, я.method_10264() - 6, я.method_10260() - 14);
         dx = 37;
         dy = 39;
         dz = 29;
         было = new char[dx * dy * dz];
         запретовБыло = -1;
         начало = мир.method_75260();
         строка(
            String.format(
               Locale.ROOT,
               "{\"вид\":\"шапка\",\"угол\":[%d,%d,%d],\"размер\":[%d,%d,%d],\"z\":%d}",
               угол.method_10263(),
               угол.method_10264(),
               угол.method_10260(),
               dx,
               dy,
               dz,
               я.method_10260()
            )
         );
         блоки(мир, б, true);
         McFriend.LOGGER.info("ПРОВЕРКА | запись сцены {} начата: коробка от {} размером {}×{}×{}", new Object[]{сцен, угол.method_23854(), dx, dy, dz});
         Проверка.ждать(кто -> {
            тик(мир, кто);
            return false;
         }, кто -> {});
      }
   }

   private static void тик(class_3218 мир, BoryaEntity б) {
      if (файл != null) {
         long t = мир.method_75260() - начало;
         if (t % 2L == 0L) {
            if (t % 4L == 0L) {
               блоки(мир, б, false);
               запреты(б, t);
            }

            StringBuilder с = new StringBuilder(160);
            с.append(
               String.format(
                  Locale.ROOT,
                  "{\"вид\":\"кадр\",\"t\":%d,\"б\":[%.2f,%.2f,%.2f],\"hp\":%.0f,\"дело\":\"%s\",\"злые\":[",
                  t,
                  б.method_23317(),
                  б.method_23318(),
                  б.method_23321(),
                  б.method_6032(),
                  б.tasks().now().replace("\\", "/").replace("\"", "'")
               )
            );
            boolean первый = true;

            for (class_1308 м : мир.method_8390(class_1308.class, б.method_5829().method_1014(48.0), кто -> кто instanceof class_1569 && кто.method_5805())) {
               с.append(первый ? "" : ",")
                  .append(
                     String.format(
                        Locale.ROOT,
                        "[%.2f,%.2f,%.2f,\"%s\"]",
                        м.method_23317(),
                        м.method_23318(),
                        м.method_23321(),
                        class_7923.field_41177.method_10221(м.method_5864()).method_12832()
                     )
                  );
               первый = false;
            }

            строка(с.append("]}").toString());
         }
      }
   }

   private static void блоки(class_3218 мир, BoryaEntity б, boolean все) {
      Set<class_2338> стены = new HashSet<>(б.свояШахта().стены());
      StringBuilder с = new StringBuilder();
      class_2339 к = new class_2339();
      int i = 0;

      for (int z = 0; z < dz; z++) {
         for (int y = 0; y < dy; y++) {
            for (int x = 0; x < dx; i++) {
               к.method_10103(угол.method_10263() + x, угол.method_10264() + y, угол.method_10260() + z);
               class_2680 блок = мир.method_8320(к);
               char знак = (char)(стены.contains(к) && !блок.method_26215()
                  ? 87
                  : (!блок.method_26227().method_15769() ? 126 : (блок.method_26220(мир, к).method_1110() ? 46 : 35)));
               if (все) {
                  было[i] = знак;
               } else if (было[i] != знак) {
                  было[i] = знак;
                  с.append(с.length() == 0 ? "" : ",").append("[").append(i).append(",\"").append(знак).append("\"]");
               }

               x++;
            }
         }
      }

      if (все) {
         строка("{\"вид\":\"блоки\",\"t\":0,\"все\":\"" + new String(было) + "\"}");
      } else if (с.length() > 0) {
         строка("{\"вид\":\"блоки\",\"t\":" + (мир.method_75260() - начало) + ",\"смена\":[" + с + "]}");
      }
   }

   private static void запреты(BoryaEntity б, long t) {
      СвояШахта ш = б.свояШахта();
      int сейчас = ш.неКопать().size();
      if (сейчас != запретовБыло) {
         запретовБыло = сейчас;
         StringBuilder с = new StringBuilder();

         for (class_2338 к : ш.неКопать()) {
            int x = к.method_10263() - угол.method_10263();
            int y = к.method_10264() - угол.method_10264();
            int z = к.method_10260() - угол.method_10260();
            if (x >= 0 && x < dx && y >= 0 && y < dy && z >= 0 && z < dz) {
               с.append(с.length() == 0 ? "" : ",").append(z * dx * dy + y * dx + x);
            }
         }

         строка("{\"вид\":\"запреты\",\"t\":" + t + ",\"всего\":" + сейчас + ",\"клетки\":[" + с + "]}");
      }
   }

   private static void строка(String что) {
      try {
         файл.write(что);
         файл.write(10);
         файл.flush();
      } catch (IOException var2) {
         McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: не пишется: {}", var2.toString());
         закрыть();
      }
   }

   private static void закрыть() {
      if (файл != null) {
         try {
            файл.close();
         } catch (IOException var1) {
         }

         файл = null;
      }
   }
}

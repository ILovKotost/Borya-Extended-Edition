package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.mind.Settings;
import net.minecraft.class_1267;
import net.minecraft.class_1308;
import net.minecraft.class_1311;
import net.minecraft.class_1923;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_1948;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ЗлыеВокругБори {
   private static final double ИГРОК_БЛИЗКО = 128.0;
   private static final int КУСКОВ_НА_ПРЕДЕЛ = 289;
   private static final Map<class_3218, List<class_243>> ГДЕ = new WeakHashMap<>();
   public static long дал;

   private ЗлыеВокругБори() {
   }

   public static double ближе(double игроку, class_1937 мир, double x, double y, double z) {
      List<class_243> бори = мир instanceof class_3218 с ? ГДЕ.get(с) : null;
      if (бори == null) {
         return игроку;
      } else {
         double d = игроку;

         for (class_243 б : бори) {
            d = Math.min(d, б.method_1028(x, y, z));
         }

         return d;
      }
   }

   public static void тик(class_3218 мир) {
      List<? extends BoryaEntity> бори = мир.method_18198(ModEntities.BORYA, б -> б.method_5805());
      if (бори.isEmpty()) {
         ГДЕ.remove(мир);
      } else {
         List<class_243> где = new ArrayList<>(бори.size());

         for (BoryaEntity б : бори) {
            где.add(б.method_73189());
         }

         ГДЕ.put(мир, где);
         if (мир.method_64395().method_76185(class_1928.field_19390) && мир.method_8407() != class_1267.field_5801) {
            Set<Long> куски = куски(мир, бори);
            if (!куски.isEmpty()) {
               int предел = class_1311.field_6302.method_6134() * куски.size() / 289;
               int[] злых = new int[]{злых(мир, куски)};
               if (злых[0] < предел) {
                  List<Long> порядок = new ArrayList<>(куски);
                  Collections.shuffle(порядок, new Random(мир.field_9229.method_43055()));

                  for (long к : порядок) {
                     if (злых[0] >= предел) {
                        break;
                     }

                     class_2818 кусок = мир.method_14178().method_21730(class_1923.method_8325(к), class_1923.method_8332(к));
                     if (кусок != null) {
                        class_1948.method_8663(class_1311.field_6302, мир, кусок, (тип, место, ч) -> злых[0] < предел, (моб, ч) -> {
                           злых[0]++;
                           дал++;
                        });
                     }
                  }
               }
            }
         }
      }
   }

   public static Set<Long> куски(class_3218 мир, List<? extends BoryaEntity> бори) {
      int радиус = Math.max(0, Settings.get().ownLoading() - 2);
      Set<Long> куски = new LinkedHashSet<>();

      for (BoryaEntity б : бори) {
         class_1923 ц = б.method_31476();

         for (int dx = -радиус; dx <= радиус; dx++) {
            for (int dz = -радиус; dz <= радиус; dz++) {
               class_1923 к = new class_1923(ц.field_9181 + dx, ц.field_9180 + dz);
               if (!игрокБлизко(мир, к) && мир.method_67504(к) && мир.method_8621().method_11951(к)) {
                  куски.add(к.method_8324());
               }
            }
         }
      }

      return куски;
   }

   private static boolean игрокБлизко(class_3218 мир, class_1923 к) {
      double x = к.method_33940();
      double z = к.method_33942();

      for (class_3222 игрок : мир.method_18456()) {
         double dx = x - игрок.method_23317();
         double dz = z - игрок.method_23321();
         if (!игрок.method_7325() && dx * dx + dz * dz < 16384.0) {
            return true;
         }
      }

      return false;
   }

   public static int злых(class_3218 мир, Set<Long> куски) {
      int x0 = Integer.MAX_VALUE;
      int z0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z1 = Integer.MIN_VALUE;

      for (long к : куски) {
         x0 = Math.min(x0, class_1923.method_8325(к));
         z0 = Math.min(z0, class_1923.method_8332(к));
         x1 = Math.max(x1, class_1923.method_8325(к));
         z1 = Math.max(z1, class_1923.method_8332(к));
      }

      class_238 рамка = new class_238(x0 * 16.0, мир.method_31607(), z0 * 16.0, (x1 + 1) * 16.0, мир.method_31600(), (z1 + 1) * 16.0);
      return мир.method_8390(
            class_1308.class,
            рамка,
            м -> м.method_5864().method_5891() == class_1311.field_6302
               && !м.method_5947()
               && !м.method_17326()
               && куски.contains(class_1923.method_37232(м.method_24515()))
         )
         .size();
   }
}

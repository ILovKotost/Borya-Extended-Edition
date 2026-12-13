package net.donila.friend.client.okno;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.ОкноБориСущества;
import net.donila.friend.okno.ОкноБориФигура;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1530;
import net.minecraft.class_1540;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_745;
import net.minecraft.class_7923;
import net.minecraft.class_2945.class_2946;
import net.minecraft.class_2945.class_7834;

@Environment(EnvType.CLIENT)
public final class СуществаВОкне {
   private static final Int2ObjectOpenHashMap<class_1297> КОПИИ = new Int2ObjectOpenHashMap();
   private static List<ОкноБориСущества.Существо> последние = List.of();
   private static final ArrayDeque<ОкноБориСущества> ЖДУТ = new ArrayDeque<>();

   private СуществаВОкне() {
   }

   static void принять(ОкноБориСущества пакет) {
      ЖДУТ.add(пакет);

      while (ЖДУТ.size() > 3) {
         ЖДУТ.poll();
      }
   }

   static void тик() {
      ОкноБориСущества пакет = ЖДУТ.poll();
      if (пакет != null) {
         применитьПакет(пакет);
      }
   }

   private static void применитьПакет(ОкноБориСущества пакет) {
      class_310 игра = class_310.method_1551();
      if (игра.field_1687 != null && игра.field_1755 instanceof ОкноБориScreen) {
         IntOpenHashSet есть = new IntOpenHashSet();

         for (ОкноБориСущества.Существо с : пакет.кто()) {
            есть.add(с.номер());
            class_1297 копия = (class_1297)КОПИИ.get(с.номер());
            boolean новая = копия == null
               || копия.method_73183() != игра.field_1687
               || !class_7923.field_41177.method_10221(копия.method_5864()).equals(с.вид());
            if (новая) {
               копия = сделать(с, игра.field_1687);
               if (копия == null) {
                  КОПИИ.remove(с.номер());
                  continue;
               }

               КОПИИ.put(с.номер(), копия);
            }

            применить(копия, с, новая);
         }

         КОПИИ.keySet().retainAll(есть);
         последние = пакет.кто();
      }
   }

   private static class_1297 сделать(ОкноБориСущества.Существо с, class_638 мир) {
      if (с.профиль() != null) {
         return new class_745(мир, с.профиль());
      } else {
         class_1299<?> вид = (class_1299<?>)class_7923.field_41177.method_63535(с.вид());

         try {
            class_1297 копия = вид.method_5883(мир, net.minecraft.class_3730.field_52444);
            if (копия instanceof class_1540) {
               ((FallingBlockAccess)копия).mcfriend$блок(class_2248.method_9531(с.особое()));
            } else if (копия instanceof class_1530) {
               ((HangingAccess)копия).mcfriend$сторона(class_2350.method_10143(с.особое()));
            } else if (копия instanceof class_1303) {
               копия = new class_1303(мир, 0, 0, 0, с.особое());
            }

            return копия;
         } catch (RuntimeException var4) {
            return null;
         }
      }
   }

   private static void применить(class_1297 копия, ОкноБориСущества.Существо с, boolean новая) {
      if (копия instanceof class_1309 живое) {
         for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < с.вещи().size(); i++) {
            class_1304 место = ОкноБориФигура.МЕСТА.get(i);
            class_1799 пришла = с.вещи().get(i);
            if (!class_1799.method_7973(живое.method_6118(место), пришла)) {
               живое.method_5673(место, пришла.method_7972());
            }
         }
      }

      class_2946<?>[] мои = ((SynchedEntityDataAccess)копия.method_5841()).mcfriend$все();
      List<class_7834<?>> новые = new ArrayList<>();

      for (class_7834<?> ч : с.числа()) {
         class_2946<?> моё = ч.comp_1115() >= 0 && ч.comp_1115() < мои.length ? мои[ч.comp_1115()] : null;
         if (моё != null && моё.method_12797().comp_2328() == ч.comp_1116() && !равны(моё.method_12794(), ч.comp_1117())) {
            новые.add(ч);
         }
      }

      if (!новые.isEmpty()) {
         копия.method_5841().method_12779(новые);
      }

      копия.field_6014 = новая ? с.x() : копия.method_23317();
      копия.field_6036 = новая ? с.y() : копия.method_23318();
      копия.field_5969 = новая ? с.z() : копия.method_23321();
      копия.field_5982 = новая ? с.поворот() : копия.method_36454();
      копия.field_6004 = новая ? с.наклон() : копия.method_36455();
      копия.method_5814(с.x(), с.y(), с.z());
      копия.method_36456(с.поворот());
      копия.method_36457(с.наклон());
      копия.field_6012 = с.тик();
      if (копия instanceof class_1542 предмет) {
         ((ItemAgeAccess)предмет).mcfriend$возраст(с.тик());
      }

      if (копия instanceof class_1309 живое) {
         живое.field_6220 = новая ? с.тело() : живое.field_6283;
         живое.field_6259 = новая ? с.голова() : живое.field_6241;
         живое.field_6283 = с.тело();
         живое.field_6241 = с.голова();
         живое.method_29242(false);
         живое.field_6229 = новая ? с.замах() : живое.field_6251;
         живое.field_6251 = с.замах();
         живое.field_6266 = с.правой() ? class_1268.field_5808 : class_1268.field_5810;
         живое.field_6235 = с.боль();
         живое.field_6213 = с.смерть();
      }
   }

   private static boolean равны(Object было, Object пришло) {
      return было instanceof class_1799 а && пришло instanceof class_1799 б ? class_1799.method_7973(а, б) : Objects.equals(было, пришло);
   }

   static List<class_1297> кого() {
      class_310 игра = class_310.method_1551();
      List<class_1297> кого = new ArrayList<>();
      if (игра.field_1687 == null) {
         return кого;
      } else {
         for (ОкноБориСущества.Существо с : последние) {
            class_1297 само = игра.field_1687.method_8469(с.номер());
            if (само != null && class_7923.field_41177.method_10221(само.method_5864()).equals(с.вид())) {
               кого.add(само);
            } else if (КОПИИ.get(с.номер()) != null) {
               кого.add((class_1297)КОПИИ.get(с.номер()));
            }
         }

         return кого;
      }
   }

   static void очистить() {
      ЖДУТ.clear();
      ОкноБориScreen.забытьКуклу();
      КОПИИ.clear();
      последние = List.of();
   }
}

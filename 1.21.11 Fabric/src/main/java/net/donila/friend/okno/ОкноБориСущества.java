package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1530;
import net.minecraft.class_1540;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_238;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_8710;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;
import net.minecraft.class_2945.class_2946;
import net.minecraft.class_2945.class_7834;
import net.minecraft.class_8710.class_9154;

public record ОкноБориСущества(List<ОкноБориСущества.Существо> кто) implements class_8710 {
   public static final class_9154<ОкноБориСущества> TYPE = new class_9154(McFriend.id("borya_window_beings"));
   public static final class_9139<class_9129, ОкноБориСущества> CODEC = class_9139.method_56437(ОкноБориСущества::записать, ОкноБориСущества::прочитать);
   public static final double ВОКРУГ = 30.0;
   public static final int НЕ_БОЛЬШЕ = 48;
   private static final int КОНЕЦ = 255;

   public static ОкноБориСущества из(BoryaEntity боря) {
      class_238 где = боря.method_5829().method_1014(30.0);
      List<class_1297> рядом = боря.method_73183()
         .method_8333(
            боря,
            где,
            ex -> !ex.method_31481()
               && !ex.method_7325()
               && ex.method_5864() != class_1299.field_33456
               && ex.method_5864() != class_1299.field_42623
               && ex.method_5864() != class_1299.field_6083
               && МирВокругБори.видноБоре(боря, ex.method_23317(), ex.method_23318() + 0.1, ex.method_23321())
         );
      рядом.sort(Comparator.<class_1297>comparingInt(ex -> ex instanceof class_1309 ? 0 : 1).thenComparingDouble(боря::method_5858));
      List<ОкноБориСущества.Существо> кто = new ArrayList<>();

      for (class_1297 e : рядом.subList(0, Math.min(48, рядом.size()))) {
         кто.add(снять(e));
      }

      return new ОкноБориСущества(кто);
   }

   static ОкноБориСущества.Существо снять(class_1297 e) {
      if (e instanceof class_1309 живое) {
         return снятьЖивое(живое);
      } else {
         List<class_7834<?>> числа = new ArrayList<>();

         for (class_2946<?> ч : ((SynchedEntityDataAccess)e.method_5841()).mcfriend$все()) {
            if (ч != null) {
               числа.add(ч.method_46359());
            }
         }

         List<class_1799> пусто = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
            пусто.add(class_1799.field_8037);
         }

         return new ОкноБориСущества.Существо(
            e.method_5628(),
            class_7923.field_41177.method_10221(e.method_5864()),
            e.method_23317(),
            e.method_23318(),
            e.method_23321(),
            e.method_36454(),
            e.method_36455(),
            e.method_36454(),
            e.method_36454(),
            e.field_6012,
            числа,
            пусто,
            0.0F,
            true,
            0,
            0,
            null,
            особое(e)
         );
      }
   }

   static int особое(class_1297 e) {
      if (e instanceof class_1540 падает) {
         return class_2248.method_9507(падает.method_6962());
      } else if (e instanceof class_1530 висит) {
         return висит.method_5735().method_10146();
      } else {
         return e instanceof class_1303 шарик ? шарик.method_5919() : 0;
      }
   }

   static ОкноБориСущества.Существо снятьЖивое(class_1309 e) {
      List<class_7834<?>> числа = new ArrayList<>();

      for (class_2946<?> ч : ((SynchedEntityDataAccess)e.method_5841()).mcfriend$все()) {
         if (ч != null) {
            числа.add(ч.method_46359());
         }
      }

      List<class_1799> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

      for (class_1304 место : ОкноБориФигура.МЕСТА) {
         вещи.add(e.method_6118(место).method_7972());
      }

      return new ОкноБориСущества.Существо(
         e.method_5628(),
         class_7923.field_41177.method_10221(e.method_5864()),
         e.method_23317(),
         e.method_23318(),
         e.method_23321(),
         e.method_36454(),
         e.method_36455(),
         e.field_6283,
         e.field_6241,
         e.field_6012,
         числа,
         вещи,
         e.field_6251,
         e.field_6266 != class_1268.field_5810,
         e.field_6235,
         e.field_6213,
         e instanceof class_1657 игрок ? игрок.method_7334() : null,
         0
      );
   }

   private static void записать(class_9129 buf, ОкноБориСущества с) {
      buf.method_10804(с.кто.size());

      for (ОкноБориСущества.Существо к : с.кто) {
         buf.method_10804(к.номер);
         buf.method_10812(к.вид);
         buf.method_52940(к.x);
         buf.method_52940(к.y);
         buf.method_52940(к.z);
         buf.method_52941(к.поворот);
         buf.method_52941(к.наклон);
         buf.method_52941(к.тело);
         buf.method_52941(к.голова);
         buf.method_10804(к.тик);

         for (class_7834<?> ч : к.числа) {
            ч.method_46361(buf);
         }

         buf.method_52997(255);

         for (class_1799 вещь : к.вещи) {
            class_1799.field_49268.encode(buf, вещь);
         }

         buf.method_52941(к.замах);
         buf.method_52964(к.правой);
         buf.method_10804(к.боль);
         buf.method_10804(к.смерть);
         buf.method_52964(к.профиль != null);
         if (к.профиль != null) {
            class_9135.field_49679.encode(buf, к.профиль);
         }

         buf.method_10804(к.особое);
      }
   }

   private static ОкноБориСущества прочитать(class_9129 buf) {
      int сколько = buf.method_10816();
      List<ОкноБориСущества.Существо> кто = new ArrayList<>(сколько);

      for (int n = 0; n < сколько; n++) {
         int номер = buf.method_10816();
         class_2960 вид = buf.method_10810();
         double x = buf.readDouble();
         double y = buf.readDouble();
         double z = buf.readDouble();
         float поворот = buf.readFloat();
         float наклон = buf.readFloat();
         float тело = buf.readFloat();
         float голова = buf.readFloat();
         int тик = buf.method_10816();
         List<class_7834<?>> числа = new ArrayList<>();

         for (int номерЧисла = buf.readUnsignedByte(); номерЧисла != 255; номерЧисла = buf.readUnsignedByte()) {
            числа.add(class_7834.method_46362(buf, номерЧисла));
         }

         List<class_1799> вещи = new ArrayList<>(ОкноБориФигура.МЕСТА.size());

         for (int i = 0; i < ОкноБориФигура.МЕСТА.size(); i++) {
            вещи.add((class_1799)class_1799.field_49268.decode(buf));
         }

         float замах = buf.readFloat();
         boolean правой = buf.readBoolean();
         int боль = buf.method_10816();
         int смерть = buf.method_10816();
         GameProfile профиль = buf.readBoolean() ? (GameProfile)class_9135.field_49679.decode(buf) : null;
         int особое = buf.method_10816();
         кто.add(
            new ОкноБориСущества.Существо(номер, вид, x, y, z, поворот, наклон, тело, голова, тик, числа, вещи, замах, правой, боль, смерть, профиль, особое)
         );
      }

      return new ОкноБориСущества(кто);
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   public record Существо(
      int номер,
      class_2960 вид,
      double x,
      double y,
      double z,
      float поворот,
      float наклон,
      float тело,
      float голова,
      int тик,
      List<class_7834<?>> числа,
      List<class_1799> вещи,
      float замах,
      boolean правой,
      int боль,
      int смерть,
      GameProfile профиль,
      int особое
   ) {
   }
}

package net.donila.friend.task;

import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.minecraft.class_1263;
import net.minecraft.class_1301;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_8934;

final class ДомЖителя {
   static final int ДАЛЬ_С_КНОПКОЙ = 32;
   static final int ДАЛЬ = 64;
   static final int ВЫШЕ_НИЖЕ = 4;
   static final double ЗЛЫЕ = 24.0;
   static final int ДОЙТИ = 300;
   static final int ВЕСЬ_С_КНОПКОЙ = 600;
   static final long НЕ_ИДТИ = 6000L;
   static final double К_ТЕБЕ_БЕГОМ = 32.0;

   private ДомЖителя() {
   }

   static boolean погода(class_3218 мир) {
      return мир.method_8530() && !Sleep.ночь(мир) && !мир.method_8419() && !мир.method_8546();
   }

   static boolean злыеРядом(class_3218 мир, class_243 где) {
      return !мир.method_8390(class_1308.class, new class_238(где, где).method_1014(24.0), м -> Enemies.злой(м) && м.method_5707(где) <= 576.0).isEmpty();
   }

   static ДомЖителя.Сундук найти(BoryaEntity who, class_3218 мир, boolean кнопка, Map<Long, Long> недостать, long сейчас) {
      if (погода(мир) && !злыеРядом(мир, who.method_73189())) {
         недостать.values().removeIf(до -> до < сейчас);
         int даль = кнопка ? 32 : 64;
         HomeMemory.Дом дом = who.дом().дом();
         class_2338 я = who.method_24515();
         Placed поставлено = Placed.of(мир);
         ДомЖителя.Сундук лучший = null;
         double ближе = (double)даль * даль;

         for (int cx = я.method_10263() - даль >> 4; cx <= я.method_10263() + даль >> 4; cx++) {
            for (int cz = я.method_10260() - даль >> 4; cz <= я.method_10260() + даль >> 4; cz++) {
               class_2818 кусок = мир.method_14178().method_21730(cx, cz);
               if (кусок != null) {
                  for (class_2586 ящикВМире : кусок.method_12214().values()) {
                     if (ящикВМире instanceof class_2595) {
                        class_2338 p = ящикВМире.method_11016();
                        double d = who.method_5707(class_243.method_24953(p));
                        if (Math.abs(p.method_10264() - я.method_10264()) <= 4
                           && !(d > ближе)
                           && !недостать.containsKey(p.method_10063())
                           && !Box.trapped(мир, p)
                           && (дом == null || !BoryaBed.вДоме(дом, p))
                           && who.шахта().можноТуда(who, p)
                           && Structures.естьЧасть(мир, p)) {
                           Structures.Постройка чья = Structures.какая(мир, p);
                           if (чья != null && "деревня".equals(чья.группа()) && !злыеРядом(мир, class_243.method_24953(p))) {
                              if (ящикВМире instanceof class_8934 добыча) {
                                 добыча.method_54873(null);
                              }

                              class_1263 ящик = Box.at(мир, p);
                              if (ящик != null && Box.has(ящик, Поесть::можноСамому)) {
                                 лучший = new ДомЖителя.Сундук(p.method_10062(), поставлено.есть(p));
                                 ближе = d;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return лучший;
      } else {
         return null;
      }
   }

   static void кТебе(BoryaEntity who) {
      class_1657 ты = who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
      if (ты != null && who.method_5739(ты) > 32.0 && Teleport.поближе(who, ты)) {
         McFriend.LOGGER.info("Боря: в деревне злой, а ты далеко — к тебе, незаметно");
      }
   }

   record Сундук(class_2338 где, boolean твой) {
   }
}

package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1268;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_2350.class_2353;

final class Bunker {
   static final int СТАВИТЬ = 4;
   static final int СТАВИТЬ_ВПЛОТНУЮ = 2;
   static final double ВПЛОТНУЮ = 3.0;
   static final int ЖДЁТ_КЛЕТКУ = 20;
   static final int ОТТОЛКНУТЬ_РАЗ = 2;
   static final int ОТТОЛКНУТЬ_КАЖДЫЕ = 12;
   static final double НА_МЕСТЕ = 0.8;
   final class_2338 низ;
   private final List<class_2338> надо = new ArrayList<>();
   final List<class_2338> поставлено = new ArrayList<>();
   private final List<class_2350> стороны = new ArrayList<>();
   private int верх;
   private long ставитьВ;
   private int ждал;
   private int неНаЗемле;
   int толкнул;
   private long толкнутьВ;

   private Bunker(class_2338 низ) {
      this.низ = низ.method_10062();
   }

   static Bunker вокруг(BoryaEntity who, class_3218 мир, class_1308 от) {
      if (!who.method_5799() && !who.method_5771()) {
         class_2338 низ = who.method_24515();

         for (int i = 0; i < 3 && пусто(мир, низ.method_10074()); i++) {
            низ = низ.method_10074();
         }

         if (!пусто(мир, низ.method_10074()) && (низ.equals(who.method_24515()) || мир.method_8316(низ).method_15769())) {
            Bunker коробка = new Bunker(низ);
            return коробка.расчёт(who, мир, от) && !коробка.надо.isEmpty() && Burrow.блоков(who) >= коробка.надо.size() ? коробка : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean пусто(class_3218 мир, class_2338 где) {
      return мир.method_8320(где).method_26220(мир, где).method_1110();
   }

   private boolean расчёт(BoryaEntity who, class_3218 мир, class_1308 от) {
      this.надо.clear();
      this.стороны.clear();
      double ноги = who.method_24828() && this.низ.equals(who.method_24515()) ? who.method_23318() : Terrain.footHeight(мир, this.низ);
      this.верх = class_3532.method_15357(ноги + who.method_17682() - 0.001);
      this.стороны.addAll(class_2353.field_11062.method_29716().toList());
      if (от != null) {
         double dx = от.method_23317() - (this.низ.method_10263() + 0.5);
         double dz = от.method_23321() - (this.низ.method_10260() + 0.5);
         this.стороны.sort(Comparator.comparingDouble(к -> -(к.method_10148() * dx + к.method_10165() * dz)));
      }

      for (class_2350 сторона : this.стороны) {
         class_2338 рядом = this.низ.method_10093(сторона);

         for (int y = this.низ.method_10264(); y <= this.верх; y++) {
            if (!this.учесть(мир, new class_2338(рядом.method_10263(), y, рядом.method_10260()))) {
               return false;
            }
         }
      }

      return this.учесть(мир, new class_2338(this.низ.method_10263(), this.верх + 1, this.низ.method_10260()));
   }

   private boolean учесть(class_3218 мир, class_2338 где) {
      class_2680 s = мир.method_8320(где);
      if (s.method_26234(мир, где)) {
         return true;
      } else if (!s.method_26215() && !s.method_45474()) {
         return false;
      } else {
         this.надо.add(где);
         return true;
      }
   }

   boolean ждёт() {
      return this.ждал > 0;
   }

   boolean готов() {
      return this.надо.isEmpty();
   }

   boolean наМесте(BoryaEntity who) {
      double dx = who.method_23317() - (this.низ.method_10263() + 0.5);
      double dz = who.method_23321() - (this.низ.method_10260() + 0.5);
      double dy = who.method_23318() - this.низ.method_10264();
      return dx * dx + dz * dz <= 0.6400000000000001 && dy >= -1.5 && dy <= 3.5;
   }

   void держать(BoryaEntity who) {
      class_243 v = who.method_18798();
      who.method_18800(0.0, v.field_1351, 0.0);
      who.method_5808(this.низ.method_10263() + 0.5, who.method_23318(), this.низ.method_10260() + 0.5, who.method_36454(), who.method_36455());
   }

   boolean строить(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_75260();
      this.держать(who);
      if (сейчас < this.ставитьВ) {
         return true;
      } else {
         this.надо.removeIf(гдеx -> мир.method_8320(гдеx).method_26234(мир, гдеx));
         if (this.надо.isEmpty()) {
            return true;
         } else {
            class_1308 злой = who.враги().нацелился(who);
            class_2338 куда = null;
            double ближе = Double.MAX_VALUE;

            for (class_2338 где : this.надо) {
               if (!занята(who, мир, где)) {
                  boolean крыша = где.method_10263() == this.низ.method_10263() && где.method_10260() == this.низ.method_10260();
                  double даль = злой != null && !крыша ? злой.method_5707(class_243.method_24953(где)) : 8.988465674311579E307;
                  if (куда == null || даль < ближе) {
                     куда = где;
                     ближе = даль;
                  }
               }
            }

            if (куда == null) {
               this.оттолкнуть(who, мир, сейчас);
               return ++this.ждал < 20;
            } else if (!who.method_24828()
               && куда.method_10263() == this.низ.method_10263()
               && куда.method_10260() == this.низ.method_10260()
               && this.неНаЗемле++ < 20) {
               return true;
            } else {
               this.ждал = 0;
               if (!Burrow.поставить(who, мир, куда)) {
                  return false;
               } else {
                  this.надо.remove(куда);
                  this.поставлено.add(куда);
                  this.ставитьВ = сейчас + (who.враги().рядом(who, 3.0) ? 2 : 4);
                  return true;
               }
            }
         }
      }
   }

   private void оттолкнуть(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.толкнул < 2 && сейчас >= this.толкнутьВ) {
         for (class_2338 где : this.надо) {
            Iterator var7 = мир.method_8390(class_1308.class, new class_238(где), кто -> кто.method_5805() && Enemies.злой(кто)).iterator();
            if (var7.hasNext()) {
               class_1308 злой = (class_1308)var7.next();
               this.толкнул++;
               this.толкнутьВ = сейчас + 12L;
               оттолкнуть(who, злой);
               return;
            }
         }
      }
   }

   static void оттолкнуть(BoryaEntity who, class_1308 злой) {
      who.method_6104(class_1268.field_5808);
      who.method_5783(class_3417.field_14625, 1.0F, 1.0F);
      Gaze.глазами(who, злой);
      злой.method_64420(who.method_48923().method_48812(who), 2.0F);
      McFriend.LOGGER.info("Боря: {} мешает спрятаться — ударил, чтобы отлетел", злой.method_5864().method_5897().getString());
   }

   private static boolean занята(BoryaEntity who, class_3218 мир, class_2338 где) {
      return !мир.method_8390(class_1309.class, new class_238(где), кто -> кто.method_5805() && !кто.method_7325()).isEmpty();
   }

   List<class_2338> чтоЛомать(BoryaEntity who, class_3218 мир) {
      List<class_2338> выход = new ArrayList<>();

      for (int i = this.стороны.size() - 1; i >= 0 && выход.isEmpty(); i--) {
         class_2338 рядом = this.низ.method_10093(this.стороны.get(i));
         List<class_2338> сторона = new ArrayList<>();

         for (int y = this.верх; y >= this.низ.method_10264(); y--) {
            сторона.add(new class_2338(рядом.method_10263(), y, рядом.method_10260()));
         }

         if (this.поставлено.containsAll(сторона)) {
            выход.addAll(сторона);
         }
      }

      List<class_2338> что = new ArrayList<>(выход);

      for (class_2338 где : this.поставлено) {
         class_2680 s = мир.method_8320(где);
         if (!что.contains(где) && Breaking.ticks(мир, где, s, Burrow.лучшийДля(who, s)) <= 60.0) {
            что.add(где);
         }
      }

      return (List<class_2338>)(что.isEmpty() ? new ArrayList<>(this.поставлено) : что);
   }
}

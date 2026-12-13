package net.donila.friend.entity;

import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriend;
import net.donila.friend.okno.ОкноБори;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1277;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2378;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3917;
import net.minecraft.class_747;
import net.minecraft.class_7701;
import net.minecraft.class_7923;

public final class BoryaBag extends class_1703 {
   public static final class_3917<BoryaBag> ТИП = class_2378.method_10230(
      class_7923.field_41187, McFriend.id("borya_bag"), new class_3917<BoryaBag>(BoryaBag::new, class_7701.field_40182)
   );
   static final int МЕШОК = 27;
   public static final int РУКА = 27;
   public static final int БРОНЯ = 28;
   public static final int ЯЧЕЙКИ = 32;
   public static final int БОРИНЫХ = 51 + МешокБори.ЗАПАСНЫЕ.length;
   private final net.minecraft.class_3915 расширен = net.minecraft.class_3915.method_17403();
   public static final int РУКА_X = -30;
   public static final int РУКА_Y = 18;
   public static final int БРОНЯ_Y = 48;
   public static final int РЯДОВ = 6;
   private final class_1263 мешок;
   private final BoryaEntity чей;
   private static final class_2960[] СИЛУЭТ_БРОНИ = new class_2960[]{
      class_1723.field_21669, class_1723.field_21670, class_1723.field_21671, class_1723.field_21672
   };

   public static void register() {
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(игрок, мир, рука, кто, попал) -> {
         if (кто instanceof BoryaEntity боря && можно(игрок)) {
            if (!мир.method_8608()) {
               открыть(игрок, боря);
            }

            return class_1269.field_5812;
         } else {
            return class_1269.field_5811;
         }
      });
   }

   public static boolean можно(class_1657 игрок) {
      return игрок.method_5715() && игрок.method_31549().field_7477 && !игрок.method_7325();
   }

   public static void открыть(class_1657 игрок, BoryaEntity боря) {
      if (!боря.allowsCompanionUse(игрок)) return;
      игрок.method_17355(new class_747((id, твой, кто) -> new BoryaBag(id, твой, боря), class_2561.method_43470("Мешок Бори")));
   }

   public BoryaBag(int id, class_1661 твой) {
      this(id, твой, new МешокБори(), new class_1277(1), new ОкноБори.Броня(null), null);
   }

   public BoryaBag(int id, class_1661 твой, BoryaEntity боря) {
      this(id, твой, боря.bag(), new BoryaBag.Рука(боря), new ОкноБори.Броня(боря), боря);
   }

   private BoryaBag(int id, class_1661 твой, class_1263 мешок, class_1263 рука, class_1263 броня, BoryaEntity боря) {
      super(ТИП, id);
      this.мешок = мешок;
      this.чей = боря;
      мешок.method_5435(твой.field_7546);

      for (int ряд = 0; ряд < 3; ряд++) {
         for (int i = 0; i < 9; i++) {
            this.method_7621(new class_1735(мешок, i + ряд * 9, 8 + i * 18, 18 + ряд * 18));
         }
      }

      this.method_7621(new class_1735(рука, 0, -30, 18));

      for (int i = 0; i < 4; i++) {
         this.method_7621(new BoryaBag.Своё(броня, i, -30, 48 + i * 18, СИЛУЭТ_БРОНИ[i]));
      }

      for (int i = 0; i < МешокБори.В_ОКНЕ.length; i++) {
         this.method_7621(new BoryaBag.Своё(мешок, МешокБори.В_ОКНЕ[i], 8 + i * 18, 72, МешокБори.контур(МешокБори.В_ОКНЕ[i])));
      }

      this.method_7621(new BoryaBag.Своё(мешок, 35, 8, 90, МешокБори.контур(35)));
      this.method_7621(new BoryaBag.Своё(мешок, 36, 26, 90, МешокБори.контур(36)));

      for (int i = 0; i < МешокБори.ЗАПАСНЫЕ.length; i++) {
         this.method_7621(new BoryaBag.Своё(мешок, МешокБори.ЗАПАСНЫЕ[i], 8 + (2 + i) * 18, 90, МешокБори.контур(МешокБори.ЗАПАСНЫЕ[i])));
      }

      if (боря != null && net.donila.friend.skills.OpenSkills.открыт("borya", "мешок")) {
         this.расширен.method_17404(1);
      }
      this.method_17362(this.расширен);
      for (int i = 0; i < 9; i++) {
         this.method_7621(new ДопЯчейка(мешок, МешокБори.ДОПОЛНИТЕЛЬНЫЕ + i, 8 + i * 18, расширен));
      }

      int вниз = 36;

      for (int ряд = 0; ряд < 3; ряд++) {
         for (int i = 0; i < 9; i++) {
            this.method_7621(new class_1735(твой, i + ряд * 9 + 9, 8 + i * 18, 103 + вниз + ряд * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.method_7621(new class_1735(твой, i, 8 + i * 18, 161 + вниз));
      }
   }

   public class_1799 method_7601(class_1657 player, int index) {
      class_1735 slot = (class_1735)this.field_7761.get(index);
      if (slot != null && slot.method_7681()) {
         class_1799 s = slot.method_7677();
         class_1799 было = s.method_7972();
         if (index < БОРИНЫХ) {
            if (!this.method_7616(s, БОРИНЫХ, this.field_7761.size(), true)) {
               return class_1799.field_8037;
            }
         } else if (!this.method_7616(s, 0, 27, false) && (this.расширен.method_17407() == 0 || !this.method_7616(s, БОРИНЫХ - 9, БОРИНЫХ, false))) {
            return class_1799.field_8037;
         }

         if (s.method_7960()) {
            slot.method_53512(class_1799.field_8037);
         } else {
            slot.method_7668();
         }

         return было;
      } else {
         return class_1799.field_8037;
      }
   }

   public boolean method_7597(class_1657 player) {
      return this.чей == null || this.чей.method_5805() && player.method_73183() == this.чей.method_73183() && player.method_5858(this.чей) <= 64.0 && !player.method_7325() && this.чей.allowsCompanionUse(player);
   }

   public void method_7595(class_1657 player) {
      super.method_7595(player);
      this.мешок.method_5432(player);
   }

   public boolean расширен() {
      return this.расширен.method_17407() != 0;
   }

   private static final class ДопЯчейка extends class_1735 {
      private final net.minecraft.class_3915 расширен;

      ДопЯчейка(class_1263 мешок, int slot, int x, net.minecraft.class_3915 расширен) {
         super(мешок, slot, x, 108);
         this.расширен = расширен;
      }

      public boolean method_7680(class_1799 stack) {
         return this.расширен.method_17407() != 0;
      }

      public boolean method_7682() {
         return this.расширен.method_17407() != 0 || this.method_7681();
      }
   }

   private static final class Рука implements class_1263 {
      private final BoryaEntity боря;

      Рука(BoryaEntity боря) {
         this.боря = боря;
      }

      public int method_5439() {
         return 1;
      }

      public boolean method_5442() {
         return this.боря.method_6047().method_7960();
      }

      public class_1799 method_5438(int i) {
         return this.боря.method_6047();
      }

      public class_1799 method_5434(int i, int сколько) {
         class_1799 вРуке = this.боря.method_6047();
         if (!вРуке.method_7960() && сколько > 0) {
            class_1799 взял = вРуке.method_7971(сколько);
            if (вРуке.method_7960()) {
               this.боря.method_6122(class_1268.field_5808, class_1799.field_8037);
            }

            return взял;
         } else {
            return class_1799.field_8037;
         }
      }

      public class_1799 method_5441(int i) {
         class_1799 вРуке = this.боря.method_6047();
         this.боря.method_6122(class_1268.field_5808, class_1799.field_8037);
         return вРуке;
      }

      public void method_5447(int i, class_1799 s) {
         this.боря.method_6122(class_1268.field_5808, s);
         this.боря.method_5946(class_1304.field_6173, 2.0F);
      }

      public void method_5431() {
      }

      public boolean method_5443(class_1657 player) {
         return true;
      }

      public void method_5448() {
         this.боря.method_6122(class_1268.field_5808, class_1799.field_8037);
      }
   }

   private static final class Своё extends class_1735 {
      private final class_2960 контур;

      Своё(class_1263 ящик, int место, int x, int y, class_2960 контур) {
         super(ящик, место, x, y);
         this.контур = контур;
      }

      public boolean method_7680(class_1799 s) {
         return this.field_7871.method_5437(this.method_34266(), s);
      }

      public class_2960 method_7679() {
         return this.контур;
      }
   }
}

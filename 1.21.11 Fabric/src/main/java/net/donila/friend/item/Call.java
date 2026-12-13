package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_1792.class_1793;

public class Call extends class_1792 {
   private static final double SEARCH = 1024.0;
   private static final double ASIDE = 1.0;

   public Call(class_1793 properties) {
      super(properties);
   }

   public net.minecraft.class_1269 method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (level.method_8608()) {
         return net.minecraft.class_1269.field_5812.method_61393(held);
      } else {
         List<WalkerEntity> walkers = level.method_18467(WalkerEntity.class, player.method_5829().method_1014(1024.0));
         if (walkers.isEmpty()) {
            say(player, "Ходока поблизости нет — может, кусок мира не загружен");
            return net.minecraft.class_1269.field_5814;
         } else {
            walkers.sort(Comparator.comparingDouble(player::method_5858));
            WalkerEntity walker = walkers.get(0);
            int away = (int)Math.round(Math.sqrt(player.method_5858(walker)));
            if (player.method_5715()) {
               this.bring(level, player, walker, away);
            } else {
               this.go(level, player, walker, away);
            }

            return net.minecraft.class_1269.field_5812.method_61393(held);
         }
      }
   }

   private void go(class_1937 level, class_1657 player, WalkerEntity walker, int away) {
      if (player instanceof class_3222 server && level instanceof class_3218 world) {
         double x = walker.method_23317() + 1.0;
         double z = walker.method_23321();
         server.method_48105(world, x, walker.method_23318(), z, java.util.Set.of(), server.method_36454(), server.method_36455(), false);
         this.puff(level, walker.method_24515());
         this.puff(level, class_2338.method_49637(x, walker.method_23318(), z));
         say(player, "Ты у Ходока (было " + away + " бл)");
      }
   }

   private void bring(class_1937 level, class_1657 player, WalkerEntity walker, int away) {
      class_2338 where = player.method_24515();
      walker.stop();
      walker.method_5859(where.method_10263() + 0.5, where.method_10264(), where.method_10260() + 0.5);
      this.puff(level, where);
      say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
   }

   private void puff(class_1937 level, class_2338 where) {
      level.method_8396(null, where, class_3417.field_14879, class_3419.field_15248, 0.6F, 1.4F);
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[зов] " + text), true);
   }
}

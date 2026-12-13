package net.donila.friend.entity;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.class_1352;
import net.minecraft.class_1542;
import net.minecraft.class_238;
import net.minecraft.class_1352.class_4134;

public class PickUpGoal extends class_1352 {
   private static final double SEARCH_RANGE = 10.0;
   private static final double GRAB_RANGE = 3.2;
   private static final int GIVE_UP_TICKS = 100;
   private static final int CANDIDATES = 3;
   private final FriendEntity friend;
   private class_1542 target;
   private int walkedTicks;
   private int failedMoves;

   public PickUpGoal(FriendEntity friend) {
      this.friend = friend;
      this.method_6265(EnumSet.of(class_4134.field_18405, class_4134.field_18406));
   }

   public boolean method_6264() {
      this.target = this.nearest();
      return this.target != null;
   }

   public boolean method_6266() {
      return this.target != null && this.target.method_5805() && !this.target.method_31481() && this.walkedTicks < 100;
   }

   public void method_6269() {
      this.walkedTicks = 0;
      this.failedMoves = 0;
   }

   public void method_6270() {
      this.target = null;
      this.friend.method_5942().method_6340();
   }

   public boolean method_38846() {
      return true;
   }

   public void method_6268() {
      if (this.target != null) {
         this.friend.method_5988().method_6226(this.target, 30.0F, 30.0F);
         if (this.friend.method_5858(this.target) <= 10.240000000000002) {
            this.friend.collect(this.target);
            this.target = null;
         } else {
            this.walkedTicks++;
            if (this.friend.method_5942().method_31267()) {
               this.target = null;
            } else if (this.friend.method_5942().method_6357()) {
               if (!this.friend.method_5942().method_6335(this.target, 1.1) && ++this.failedMoves > 3) {
                  this.target = null;
               }
            }
         }
      }
   }

   private class_1542 nearest() {
      class_238 around = this.friend.method_5829().method_1009(10.0, 4.0, 10.0);
      List<class_1542> items = this.friend
         .method_73183()
         .method_8390(
            class_1542.class,
            around,
            itemx -> itemx.method_5805() && !itemx.method_6977() && !itemx.method_6983().method_7960() && this.friend.method_20820(itemx.method_6983())
         );
      items.sort(Comparator.comparingDouble(this.friend::method_5858));
      int checked = 0;

      for (class_1542 item : items) {
         if (checked++ >= 3) {
            break;
         }

         if (this.friend.canWalkTo(item.method_24515())) {
            return item;
         }
      }

      return null;
   }
}

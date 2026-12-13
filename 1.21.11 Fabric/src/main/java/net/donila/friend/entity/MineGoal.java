package net.donila.friend.entity;

import java.util.EnumSet;
import net.donila.friend.perception.Eyes;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1352;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_1352.class_4134;

public class MineGoal extends class_1352 {
   static final double REACH = 3.2;
   private static final int SWING_TICKS = 6;
   private static final int GIVE_UP_TICKS = 100;
   private final FriendEntity friend;
   private class_2338 target;
   private double progress;
   private int walkedTicks;
   private int sinceSwing;

   public MineGoal(FriendEntity friend) {
      this.friend = friend;
      this.method_6265(EnumSet.of(class_4134.field_18405, class_4134.field_18406));
   }

   public boolean method_6264() {
      if (!this.friend.hasPickaxe()) {
         return false;
      } else {
         class_2338 wanted = this.friend.getMiningTarget();
         if (wanted == null) {
            return false;
         } else if (!this.friend.canWalkTo(wanted)) {
            this.friend.forgetMiningTarget(wanted);
            return false;
         } else {
            return true;
         }
      }
   }

   public boolean method_6266() {
      if (this.target != null && this.friend.hasPickaxe()) {
         return !Eyes.isOre(this.friend.method_73183().method_8320(this.target)) ? false : this.walkedTicks < 100;
      } else {
         return false;
      }
   }

   public void method_6269() {
      this.target = this.friend.getMiningTarget();
      this.progress = 0.0;
      this.walkedTicks = 0;
      this.sinceSwing = 0;
   }

   public void method_6270() {
      this.clearCracks();
      if (this.target != null && this.walkedTicks >= 100) {
         this.friend.forgetMiningTarget(this.target);
      }

      this.target = null;
      this.friend.method_5942().method_6340();
   }

   public boolean method_38846() {
      return true;
   }

   public void method_6268() {
      if (this.target != null) {
         class_243 centre = class_243.method_24953(this.target);
         this.friend.method_5988().method_20248(centre.field_1352, centre.field_1351, centre.field_1350);
         double distance = this.friend.method_33571().method_1022(centre);
         if (distance > 3.2) {
            class_2338 current = this.friend.getMiningTarget();
            if (current != null && !current.equals(this.target)) {
               double toCurrent = this.friend.method_33571().method_1022(class_243.method_24953(current));
               if (toCurrent < distance) {
                  this.clearCracks();
                  this.target = current;
                  this.progress = 0.0;
                  this.walkedTicks = 0;
                  this.friend.method_5942().method_6340();
                  return;
               }
            }

            this.walkedTicks++;
            this.progress = 0.0;
            this.clearCracks();
            if (this.friend.method_5942().method_31267()) {
               this.friend.forgetMiningTarget(this.target);
               this.target = null;
            } else {
               if (this.friend.method_5942().method_6357()) {
                  this.friend.method_5942().method_6337(centre.field_1352, centre.field_1351, centre.field_1350, 1.0);
               }
            }
         } else {
            this.friend.method_5942().method_6340();
            class_2680 state = this.friend.method_73183().method_8320(this.target);
            if (++this.sinceSwing >= 6) {
               this.sinceSwing = 0;
               this.friend.method_6104(class_1268.field_5808);
               class_2498 sound = state.method_26231();
               this.friend
                  .method_73183()
                  .method_8396(
                     null, this.target, sound.method_10596(), class_3419.field_15245, (sound.method_10597() + 1.0F) / 8.0F, sound.method_10599() * 0.5F
                  );
               this.spitChips(state);
            }

            this.progress = this.progress + this.stepFor(state);
            this.friend.method_73183().method_8517(this.friend.method_5628(), this.target, Math.min(9, (int)(this.progress * 10.0)));
            if (this.progress >= 1.0) {
               this.friend.method_73183().method_8651(this.target, true, this.friend);
               this.friend.onMined(this.target);
               this.clearCracks();
               this.target = null;
            }
         }
      }
   }

   private double stepFor(class_2680 state) {
      float hardness = state.method_26214(this.friend.method_73183(), this.target);
      if (hardness < 0.0F) {
         return 0.0;
      } else if (hardness == 0.0F) {
         return 1.0;
      } else {
         class_1799 tool = this.friend.method_6118(class_1304.field_6173);
         float speed = tool.method_7924(state);
         boolean right = tool.method_7951(state);
         return speed / hardness / (right ? 30.0 : 100.0);
      }
   }

   private void spitChips(class_2680 state) {
      if (this.friend.method_73183() instanceof class_3218 level) {
         class_243 var7 = class_243.method_24953(this.target);
         class_243 toFriend = this.friend.method_33571().method_1020(var7);
         class_2350 face = class_2350.method_10142(toFriend.field_1352, toFriend.field_1351, toFriend.field_1350);
         class_243 spot = var7.method_1031(face.method_10148() * 0.55, face.method_10164() * 0.55, face.method_10165() * 0.55);
         level.method_14199(new class_2388(class_2398.field_11217, state), false, false, spot.field_1352, spot.field_1351, spot.field_1350, 6, 0.12, 0.12, 0.12, 0.02);
      }
   }

   private void clearCracks() {
      if (this.target != null) {
         this.friend.method_73183().method_8517(this.friend.method_5628(), this.target, -1);
      }
   }

   public static boolean isPickaxe(class_1799 stack) {
      return stack.method_31573(class_3489.field_42614);
   }
}

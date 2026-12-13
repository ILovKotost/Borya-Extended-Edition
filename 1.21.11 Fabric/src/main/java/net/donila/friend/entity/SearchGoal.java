package net.donila.friend.entity;

import java.util.EnumSet;
import net.minecraft.class_1352;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_5534;
import net.minecraft.class_1352.class_4134;

public class SearchGoal extends class_1352 {
   private static final int RANGE_H = 12;
   private static final int RANGE_V = 5;
   private static final int WALK_BEFORE_PAUSE = 160;
   private static final int TURN_STEPS = 5;
   private static final float TURN_SPEED = 7.0F;
   private static final float HEAD_SIDE = 60.0F;
   private final FriendEntity friend;
   private class_243 destination;
   private int walkTicks;
   private boolean pausing;
   private int turnStep;
   private float wantedBodyYaw;
   private int holdTicks;
   private float headOffset;
   private float headPitch;
   private int aimTicks;
   private boolean looked;

   public SearchGoal(FriendEntity friend) {
      this.friend = friend;
      this.method_6265(EnumSet.of(class_4134.field_18405, class_4134.field_18406));
   }

   public boolean method_6264() {
      return this.friend.isWorking() && this.friend.getMiningTarget() == null;
   }

   public boolean method_6266() {
      return this.method_6264();
   }

   public boolean method_38846() {
      return true;
   }

   public void method_6269() {
      this.pausing = false;
      this.walkTicks = 0;
      this.aimTicks = 0;
      this.headOffset = 0.0F;
      this.headPitch = 10.0F;
      this.pickDestination();
   }

   public void method_6270() {
      this.friend.method_5942().method_6340();
      this.destination = null;
   }

   public void method_6268() {
      if (this.pausing) {
         this.lookAround();
      } else {
         this.walk();
      }

      this.holdGaze();
   }

   private void walk() {
      this.walkTicks++;
      if ((this.destination == null || this.friend.method_5942().method_6357()) && !this.pickDestination()) {
         this.beginLookAround();
      } else if (this.walkTicks > 160) {
         this.beginLookAround();
      } else {
         if (--this.aimTicks <= 0) {
            this.headOffset = (this.friend.method_59922().method_43057() - 0.5F) * 2.0F * 60.0F;
            this.headPitch = tilt(this.friend);
            this.aimTicks = 12 + this.friend.method_59922().method_43048(10);
            this.looked = false;
         }
      }
   }

   private boolean pickDestination() {
      class_243 pos = class_5534.method_31527(this.friend, 12, 5);
      if (pos == null) {
         pos = class_5534.method_31527(this.friend, 4, 2);
      }

      if (pos == null) {
         this.destination = null;
         return false;
      } else {
         this.destination = pos;
         this.friend.method_5942().method_6337(pos.field_1352, pos.field_1351, pos.field_1350, 1.0);
         return true;
      }
   }

   private void beginLookAround() {
      this.pausing = true;
      this.turnStep = 0;
      this.holdTicks = 0;
      this.headOffset = 0.0F;
      this.friend.method_5942().method_6340();
      this.nextTurn();
   }

   private void lookAround() {
      float current = this.friend.method_36454();
      float diff = class_3532.method_15381(current, this.wantedBodyYaw);
      if (Math.abs(diff) > 2.0F) {
         float next = current + class_3532.method_15363(diff, -7.0F, 7.0F);
         this.friend.method_36456(next);
         this.friend.method_5636(next);
         this.looked = false;
      } else if (--this.holdTicks <= 0) {
         this.turnStep++;
         if (this.turnStep >= 5) {
            this.walkTicks = 0;
            this.aimTicks = 0;
            if (this.pickDestination()) {
               this.pausing = false;
            } else {
               this.turnStep = 0;
            }
         } else {
            this.nextTurn();
         }
      }
   }

   private void nextTurn() {
      float jitter = (this.friend.method_59922().method_43057() - 0.5F) * 24.0F;
      this.wantedBodyYaw = this.friend.method_36454() + 72.0F + jitter;
      this.headPitch = tilt(this.friend);
      this.holdTicks = 8 + this.friend.method_59922().method_43048(8);
      this.looked = false;
   }

   private static float tilt(FriendEntity friend) {
      return switch (friend.method_59922().method_43048(4)) {
         case 0 -> -8.0F;
         case 1 -> 30.0F;
         default -> 14.0F;
      };
   }

   private void holdGaze() {
      float yaw = this.friend.method_36454() + this.headOffset;
      double radYaw = Math.toRadians(yaw);
      double radPitch = Math.toRadians(this.headPitch);
      double horizontal = Math.cos(radPitch);
      class_243 eye = this.friend.method_33571();
      this.friend
         .method_5988()
         .method_20248(
            eye.field_1352 - Math.sin(radYaw) * horizontal * 8.0,
            eye.field_1351 - Math.sin(radPitch) * 8.0,
            eye.field_1350 + Math.cos(radYaw) * horizontal * 8.0
         );
      if (!this.looked) {
         float actual = class_3532.method_15381(this.friend.method_5791(), yaw);
         if (Math.abs(actual) < 12.0F) {
            this.looked = true;
            this.friend.requestLook();
         }
      }
   }
}

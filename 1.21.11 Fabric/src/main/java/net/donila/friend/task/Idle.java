package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3532;

final class Idle {
   private final boolean голова;
   private static final double LOOK_DISTANCE = 8.0;
   private static final float TURN_MOST = 135.0F;
   private static final float PITCH_MOST = 35.0F;
   private static final float PITCH_STEP = 4.0F;
   private static final double STEP_SPEED = 0.8;
   private static final double STEP_DONE = 0.25;
   private static final double STEP_SLOW_FROM = 0.8;
   private static final double STEP_SLOWEST = 0.4;
   private static final int STEP_LIMIT = 40;
   private static final int AFTER_STEP_MIN = 8;
   private static final int AFTER_STEP_MAX = 20;
   private int nextTurn;
   private boolean looking;
   private float yaw;
   private float pitch;
   private float shownPitch;
   private class_2338 step;
   private int stepTicks;
   private Spots.Columns columns;

   Idle() {
      this(true);
   }

   Idle(boolean голова) {
      this.голова = голова;
   }

   void reset(BoryaEntity who, Spots.Columns columns) {
      this.columns = columns;
      this.looking = false;
      this.step = null;
      this.nextTurn = this.interval(who);
   }

   boolean stepping() {
      return this.step != null;
   }

   void halt() {
      this.step = null;
      this.looking = false;
   }

   void tick(BoryaEntity who, boolean mayStep) {
      if (who.eyes().оглядывается()) {
         this.step = null;
         this.looking = false;
      } else if (this.step != null) {
         this.shuffle(who);
      } else {
         if (--this.nextTurn <= 0) {
            this.nextTurn = this.interval(who);
            if (mayStep && who.method_59922().method_43058() < Settings.get().idleStepAsideChance()) {
               class_2338 spot = Spots.aside(who.method_73183(), this.columns, who);
               if (spot != null && who.погода().вСухомУДождя() && !(who.method_73183() instanceof class_3218 мир && Shelter.сухо(мир, spot))) {
                  spot = null;
               }

               if (spot != null) {
                  this.step = spot;
                  this.stepTicks = 0;
                  this.shuffle(who);
                  return;
               }
            }

            this.turn(who);
         }

         if (this.looking && this.голова) {
            this.shownPitch = this.shownPitch + class_3532.method_15363(this.pitch - this.shownPitch, -4.0F, 4.0F);
            class_243 eye = who.method_33571();
            Gaze.at(who, eye.method_1019(class_243.method_1030(this.shownPitch, this.yaw).method_1021(8.0)));
         }
      }
   }

   private void turn(BoryaEntity who) {
      this.yaw = who.field_6283 + (who.method_59922().method_43057() * 2.0F - 1.0F) * 135.0F;
      this.pitch = (who.method_59922().method_43057() - who.method_59922().method_43057()) * 35.0F;
      if (!this.looking) {
         this.shownPitch = who.method_36455();
         this.looking = true;
      }
   }

   private void shuffle(BoryaEntity who) {
      class_243 centre = class_243.method_24955(this.step);
      double dx = centre.field_1352 - who.method_23317();
      double dz = centre.field_1350 - who.method_23321();
      double gap = Math.sqrt(dx * dx + dz * dz);
      if (!(gap <= 0.25) && ++this.stepTicks <= 40) {
         double speed = 0.8 * class_3532.method_15350(gap / 0.8, 0.4, 1.0);
         who.method_5962().method_6239(centre.field_1352, centre.field_1351, centre.field_1350, speed);
         if (this.голова) {
            who.method_5988().method_20248(centre.field_1352, who.method_23320(), centre.field_1350);
         }
      } else {
         this.step = null;
         this.looking = false;
         this.nextTurn = 8 + who.method_59922().method_43048(13);
      }
   }

   private int interval(BoryaEntity who) {
      Settings settings = Settings.get();
      int least = settings.idleLookAroundMinTicks();
      int most = settings.idleLookAroundMaxTicks();
      return least + who.method_59922().method_43048(most - least + 1);
   }
}

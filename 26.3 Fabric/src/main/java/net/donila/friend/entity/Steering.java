package net.donila.friend.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class Steering extends net.minecraft.world.entity.ai.control.MoveControl {
   private boolean свойХод;
   private float скоростьХода;

   Steering(net.minecraft.world.entity.Mob mob) {
      super(mob);
   }

   void ходом(float вперёд, float вбок, double скорость) {
      this.strafeForwards = вперёд;
      this.strafeRight = вбок;
      this.speedModifier = скорость;
      this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.STRAFE;
      this.свойХод = true;
   }

   public void setWantedPosition(double x, double y, double z, double speed) {
      super.setWantedPosition(x, y, z, speed);
      if (this.afloat()) {
         this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO;
      }
   }

   public void tick() {
      if (this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.JUMPING && this.afloat()) {
         this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.WAIT;
      }

      Hop hop = this.mob.getJumpControl() instanceof Hop own ? own : null;
      boolean ours = hop != null && hop.pressed();
      boolean moving = this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO;
      boolean вбок = this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.STRAFE;
      if (вбок && this.свойХод) {
         this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)));
         this.mob.setZza(this.strafeForwards);
         this.mob.setXxa(this.strafeRight);
         this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.WAIT;
      } else {
         super.tick();
      }

      if (this.mob instanceof BoryaEntity && this.mob.onGround() && !this.afloat()
          && this.operation != net.minecraft.world.entity.ai.control.MoveControl.Operation.JUMPING && !ours) {
         float цель = moving || вбок ? this.mob.getSpeed() : 0.0F;
         скоростьХода += Math.max(-0.075F, Math.min(0.055F, цель - скоростьХода));
         this.mob.setSpeed(скоростьХода);
      } else {
         скоростьХода = this.mob.getSpeed();
      }
      this.свойХод = false;
      if (!вбок) {
         this.mob.setXxa(0.0F);
      }

      if (hop != null && moving && !ours && this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.JUMPING && Hop.needless(this.mob, this.wantedY)) {
         hop.release();
         this.operation = net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO;
      }
   }

   private boolean afloat() {
      return this.mob.isInWater() || this.mob.isInLava() || this.mob.onClimbable();
   }
}

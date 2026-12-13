package net.donila.friend.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Pose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

@Environment(EnvType.CLIENT)
final class BoryaModel extends net.minecraft.client.model.player.PlayerModel {
   private static final float РУКА_ВПЕРЁД = -0.8F;

   BoryaModel(net.minecraft.client.model.geom.ModelPart корень) {
      super(корень, true);
   }

   @Override
   public void setupAnim(net.minecraft.client.renderer.entity.state.AvatarRenderState renderState) {
      super.setupAnim(renderState);
      if (!(renderState instanceof WalkerRenderState state)) return;
      float время = state.ageInTicks;
      if (!state.boating && state.falling) {
         float осталось = 1f - state.fallProgress;
         this.rightArm.xRot = -0.55F * осталось;
         this.leftArm.xRot = -0.7F * осталось;
         this.rightArm.zRot = 0.3F * осталось;
         this.leftArm.zRot = -0.3F * осталось;
         this.rightSleeve.loadPose(this.rightArm.storePose());
         this.leftSleeve.loadPose(this.leftArm.storePose());
      } else if (state.boating) {
         float гребок = state.paddling ? (float)Math.sin(время * 0.49f) * 0.33f : 0f;
         this.rightLeg.xRot = -1.4137167F;
         this.leftLeg.xRot = -1.4137167F;
         this.rightLeg.yRot = 0.31415927F;
         this.leftLeg.yRot = -0.31415927F;
         this.rightLeg.zRot = 0.07853982F;
         this.leftLeg.zRot = -0.07853982F;
         this.rightPants.loadPose(this.rightLeg.storePose());
         this.leftPants.loadPose(this.leftLeg.storePose());
         this.rightArm.xRot = -0.72f + гребок;
         this.leftArm.xRot = -0.72f - гребок;
         this.rightSleeve.loadPose(this.rightArm.storePose());
         this.leftSleeve.loadPose(this.leftArm.storePose());
      } else if (state.dance != null) {
         var style = state.dance;
         var pose = style.pose(время);
         this.body.zRot = style.bodyRoll(время);
         this.jacket.loadPose(this.body.storePose());
         this.rightArm.xRot = pose.rightArm();
         this.leftArm.xRot = pose.leftArm();
         this.rightArm.zRot = pose.rightRoll();
         this.leftArm.zRot = pose.leftRoll();
         this.rightLeg.xRot = pose.rightLeg();
         this.leftLeg.xRot = pose.leftLeg();
         this.head.xRot += pose.head();
         this.hat.loadPose(this.head.storePose());
         this.rightSleeve.loadPose(this.rightArm.storePose());
         this.leftSleeve.loadPose(this.leftArm.storePose());
         this.rightPants.loadPose(this.rightLeg.storePose());
         this.leftPants.loadPose(this.leftLeg.storePose());
      } else if (state.offhandShield) {
         this.leftArm.xRot += -0.58f;
         this.leftSleeve.loadPose(this.leftArm.storePose());
      } else if (state.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
         for (net.minecraft.client.model.geom.ModelPart часть : List.of(this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
            часть.xRot = 0.0F;
            часть.yRot = 0.0F;
            часть.zRot = 0.0F;
         }

         this.rightSleeve.loadPose(this.rightArm.storePose());
         this.leftSleeve.loadPose(this.leftArm.storePose());
         this.rightPants.loadPose(this.rightLeg.storePose());
         this.leftPants.loadPose(this.leftLeg.storePose());
      } else {
         if (state.raiseOffhand) {
            this.leftArm.xRot = -0.8F;
            this.leftArm.yRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.leftSleeve.loadPose(this.leftArm.storePose());
         }
      }
   }
}

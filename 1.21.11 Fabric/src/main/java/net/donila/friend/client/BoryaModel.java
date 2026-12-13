package net.donila.friend.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4050;
import net.minecraft.class_591;
import net.minecraft.class_630;

@Environment(EnvType.CLIENT)
final class BoryaModel extends class_591 {
   private static final float РУКА_ВПЕРЁД = -0.8F;

   BoryaModel(class_630 корень) {
      super(корень, true);
   }

   @Override
   public void method_62110(net.minecraft.class_10055 renderState) {
      super.method_62110(renderState);
      if (!(renderState instanceof WalkerRenderState state)) return;
      float время = state.field_53328;
      if (!state.boating && state.falling) {
         float осталось = 1f - state.fallProgress;
         this.field_3401.field_3654 = -0.55F * осталось;
         this.field_27433.field_3654 = -0.7F * осталось;
         this.field_3401.field_3674 = 0.3F * осталось;
         this.field_27433.field_3674 = -0.3F * осталось;
         this.field_3486.method_32085(this.field_3401.method_32084());
         this.field_3484.method_32085(this.field_27433.method_32084());
      } else if (state.boating) {
         float гребок = state.paddling ? (float)Math.sin(время * 0.49f) * 0.33f : 0f;
         this.field_3392.field_3654 = -1.4137167F;
         this.field_3397.field_3654 = -1.4137167F;
         this.field_3392.field_3675 = 0.31415927F;
         this.field_3397.field_3675 = -0.31415927F;
         this.field_3392.field_3674 = 0.07853982F;
         this.field_3397.field_3674 = -0.07853982F;
         this.field_3479.method_32085(this.field_3392.method_32084());
         this.field_3482.method_32085(this.field_3397.method_32084());
         this.field_3401.field_3654 = -0.72f + гребок;
         this.field_27433.field_3654 = -0.72f - гребок;
         this.field_3486.method_32085(this.field_3401.method_32084());
         this.field_3484.method_32085(this.field_27433.method_32084());
      } else if (state.dance != null) {
         var style = state.dance;
         var pose = style.pose(время);
         this.field_3391.field_3674 = style.bodyRoll(время);
         this.field_3483.method_32085(this.field_3391.method_32084());
         this.field_3401.field_3654 = pose.rightArm();
         this.field_27433.field_3654 = pose.leftArm();
         this.field_3401.field_3674 = pose.rightRoll();
         this.field_27433.field_3674 = pose.leftRoll();
         this.field_3392.field_3654 = pose.rightLeg();
         this.field_3397.field_3654 = pose.leftLeg();
         this.field_3398.field_3654 += pose.head();
         this.field_3394.method_32085(this.field_3398.method_32084());
         this.field_3486.method_32085(this.field_3401.method_32084());
         this.field_3484.method_32085(this.field_27433.method_32084());
         this.field_3479.method_32085(this.field_3392.method_32084());
         this.field_3482.method_32085(this.field_3397.method_32084());
      } else if (state.offhandShield) {
         this.field_27433.field_3654 += -0.58f;
         this.field_3484.method_32085(this.field_27433.method_32084());
      } else if (state.method_62613(class_4050.field_18078)) {
         for (class_630 часть : List.of(this.field_3401, this.field_27433, this.field_3392, this.field_3397)) {
            часть.field_3654 = 0.0F;
            часть.field_3675 = 0.0F;
            часть.field_3674 = 0.0F;
         }

         this.field_3486.method_32085(this.field_3401.method_32084());
         this.field_3484.method_32085(this.field_27433.method_32084());
         this.field_3479.method_32085(this.field_3392.method_32084());
         this.field_3482.method_32085(this.field_3397.method_32084());
      } else {
         if (state.raiseOffhand) {
            this.field_27433.field_3654 = -0.8F;
            this.field_27433.field_3675 = 0.0F;
            this.field_27433.field_3674 = 0.0F;
            this.field_3484.method_32085(this.field_27433.method_32084());
         }
      }
   }
}

package net.donila.friend.client;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_3489;
import net.minecraft.class_4050;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_572.class_573;

@Environment(EnvType.CLIENT)
final class BoryaModel extends class_591<WalkerEntity> {
   private static final float РУКА_ВПЕРЁД = -0.8F;

   BoryaModel(class_630 корень) {
      super(корень, true);
   }

   public void method_17086(WalkerEntity who, float шаг, float размах, float доля) {
      this.field_3395 = who.method_6115() && who.method_6030().method_31574(class_1802.field_8102) ? class_573.field_3403 : class_573.field_3409;
      this.field_3399 = who.method_6115() && who.method_6058() == class_1268.field_5810 && who.method_6030().method_31574(class_1802.field_8255)
         ? class_573.field_3406
         : class_573.field_3409;
      super.method_17086(who, шаг, размах, доля);
   }

   public void method_17087(WalkerEntity who, float шаг, float размах, float время, float голова, float наклон) {
      this.field_3391.field_3674 = 0f;
      super.method_17087(who, шаг, размах, время, голова, наклон);
      if (!(who.method_5854() instanceof net.minecraft.class_1690) && BoryaOptions.motion() && who instanceof BoryaEntity боря && боря.анимацияПадения()) {
         float осталось = 1f - боря.доляПадения(время - who.field_6012);
         this.field_3401.field_3654 = -0.55F * осталось;
         this.field_27433.field_3654 = -0.7F * осталось;
         this.field_3401.field_3674 = 0.3F * осталось;
         this.field_27433.field_3674 = -0.3F * осталось;
         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
      } else if (who.method_5854() instanceof net.minecraft.class_1690 лодка) {
         float гребок = лодка.method_5642() == who && BoryaOptions.motion() && (лодка.method_7556(0) || лодка.method_7556(1))
            ? (float)Math.sin(время * 0.49f) * 0.33f : 0f;
         this.field_3392.field_3654 = -1.4137167F;
         this.field_3397.field_3654 = -1.4137167F;
         this.field_3392.field_3675 = 0.31415927F;
         this.field_3397.field_3675 = -0.31415927F;
         this.field_3392.field_3674 = 0.07853982F;
         this.field_3397.field_3674 = -0.07853982F;
         this.field_3479.method_17138(this.field_3392);
         this.field_3482.method_17138(this.field_3397);
         this.field_3401.field_3654 = -0.72f + гребок;
         this.field_27433.field_3654 = -0.72f - гребок;
         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
      } else if (BoryaOptions.motion() && who instanceof BoryaEntity cat && cat.dancing()) {
         var style = net.donila.friend.task.DanceStyle.fromWire(cat.danceStyle());
         var pose = style.pose(время);
         this.field_3391.field_3674 = style.bodyRoll(время);
         this.field_3483.method_17138(this.field_3391);
         this.field_3401.field_3654 = pose.rightArm();
         this.field_27433.field_3654 = pose.leftArm();
         this.field_3401.field_3674 = pose.rightRoll();
         this.field_27433.field_3674 = pose.leftRoll();
         this.field_3392.field_3654 = pose.rightLeg();
         this.field_3397.field_3654 = pose.leftLeg();
         this.field_3398.field_3654 += pose.head();
         this.field_3394.method_17138(this.field_3398);
         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
         this.field_3479.method_17138(this.field_3392);
         this.field_3482.method_17138(this.field_3397);
      } else if (who.method_6079().method_31574(class_1802.field_8378)) {
         this.field_27433.field_3654 += -0.58f;
         this.field_3484.method_17138(this.field_27433);
      } else if (who.method_41328(class_4050.field_18078)) {
         for (class_630 часть : List.of(this.field_3401, this.field_27433, this.field_3392, this.field_3397)) {
            часть.field_3654 = 0.0F;
            часть.field_3675 = 0.0F;
            часть.field_3674 = 0.0F;
         }

         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
         this.field_3479.method_17138(this.field_3392);
         this.field_3482.method_17138(this.field_3397);
      } else {
         boolean показывает = who instanceof BoryaEntity боря && боря.показывает();
         if (показывает
            || who.method_6079().method_31573(class_3489.field_20344)
            || who.method_6079().method_31573(class_3489.field_15527)
            || who.method_6079().method_31573(class_3489.field_42611)
            || who.method_6079().method_31573(class_3489.field_42612)) {
            this.field_27433.field_3654 = -0.8F;
            this.field_27433.field_3675 = 0.0F;
            this.field_27433.field_3674 = 0.0F;
            this.field_3484.method_17138(this.field_27433);
         }
      }
   }
}

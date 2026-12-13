package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_5602;
import net.minecraft.class_572;
import net.minecraft.class_970;
import net.minecraft.class_5617.class_5618;

@Environment(EnvType.CLIENT)
public class BoryaRenderer extends WalkerRenderer {
   private final FaceLayer face = new FaceLayer(this);

   private static final class_2960 SKIN = McFriend.id("textures/entity/borya2.png");

   private static final class_2960 COSTUME_SKIN = McFriend.id("textures/entity/borya_costume.png");

   @Override
   public class_2960 getTextureLocation(WalkerEntity entity) {
      if (entity instanceof net.donila.friend.entity.BoryaEntity borya) {
         if (borya.costume()) return COSTUME_SKIN;
         if (borya.serverAppearance().method_10547("pixels").orElse(new byte[0]).length == 16384) {
            return ServerSkinTextures.get(borya);
         }
      }
      return ru.tixyyy.boryaskineditor.BoryaSkinEditor.hasCustomSkin()
         ? ru.tixyyy.boryaskineditor.BoryaSkinEditor.CUSTOM_TEXTURE : SKIN;
   }

   public BoryaRenderer(class_5618 context) {
      super(context, SKIN, new BoryaModel(context.method_32167(class_5602.field_27581)));
      this.method_4046(this.face);
      var armor = net.minecraft.class_11677.method_72961(
         class_5602.field_61701, context.method_32170(), class_572<net.minecraft.class_10055>::new);
      this.method_4046(new class_970<>(this, armor, context.method_64072()));
      this.method_4046(new CosmeticLayer(this));
   }

   @Override
   public void method_62366(WalkerEntity entity, net.minecraft.class_10055 renderState, float tickDelta) {
      super.method_62366(entity, renderState, tickDelta);
      this.face.capture(entity, (FaceLayer.State) renderState, tickDelta);
   }

   @Override
   public class_243 method_23169(net.minecraft.class_10055 renderState) {
      WalkerRenderState state = (WalkerRenderState) renderState;
      return state.field_53410 ? new class_243(0.0, -0.125, 0.0) : super.method_23169(renderState);
   }

   @Override
   public void method_4054(net.minecraft.class_10055 renderState, class_4587 pose,
                           net.minecraft.class_11659 queue, net.minecraft.class_12075 camera) {
      WalkerRenderState state = (WalkerRenderState) renderState;
      pose.method_22903();
      try {
         if (state.tiltFromFall) {
            pose.method_46416(0, -0.36f * state.fallProgress, 0);
            pose.method_22907(net.minecraft.class_7833.field_40714.rotationDegrees(83f * state.fallProgress));
         }
         super.method_4054(renderState, pose, queue, camera);
      } finally {
         pose.method_22909();
      }
      if (state.bubble != null) Bubbles.draw(state.bubble, pose, queue, camera);
   }
}

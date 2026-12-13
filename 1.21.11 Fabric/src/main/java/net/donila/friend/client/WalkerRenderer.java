package net.donila.friend.client;

import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_7833;
import net.minecraft.class_909;
import net.minecraft.class_5617.class_5618;

@Environment(EnvType.CLIENT)
public class WalkerRenderer extends class_909<WalkerEntity, net.minecraft.class_10055, class_591> {
   private static final class_2960 TEXTURE = class_2960.method_60656("textures/entity/player/slim/alex.png");
   private final class_2960 skin;

   public WalkerRenderer(class_5618 context) {
      this(context, TEXTURE);
   }

   protected WalkerRenderer(class_5618 context, class_2960 skin) {
      this(context, skin, new class_591(context.method_32167(class_5602.field_27581), true));
   }

   protected WalkerRenderer(class_5618 context, class_2960 skin, class_591 модель) {
      super(context, модель, 0.5F);
      this.skin = skin;
   }

   @Override
   public net.minecraft.class_10055 method_55269() {
      return new WalkerRenderState();
   }

   @Override
   public void method_62366(WalkerEntity entity, net.minecraft.class_10055 renderState, float tickDelta) {
      super.method_62366(entity, renderState, tickDelta);
      WalkerRenderState state = (WalkerRenderState) renderState;
      state.capture(entity, tickDelta);
      state.texture = getTextureLocation(entity);
   }

   @Override
   public class_2960 method_3885(net.minecraft.class_10055 state) {
      return ((WalkerRenderState) state).texture;
   }

   public class_2960 getTextureLocation(WalkerEntity entity) {
      return this.skin;
   }

   @Override
   protected void method_4058(net.minecraft.class_10055 renderState, class_4587 stack, float bodyRot, float scale) {
      super.method_4058(renderState, stack, bodyRot, scale);
      WalkerRenderState state = (WalkerRenderState) renderState;
      float swim = state.field_53403;
      if (swim > 0.0F) {
         float lie = state.field_53458 ? -90.0F - state.field_53448 : -90.0F;
         stack.method_22907(class_7833.field_40714.rotationDegrees(class_3532.method_16439(swim, 0.0F, lie)));
         if (state.field_53412) stack.method_46416(0.0F, -1.0F, 0.3F);
      }
   }
}

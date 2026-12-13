package net.donila.friend.client;

import net.donila.friend.entity.FriendEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_909;
import net.minecraft.class_5617.class_5618;

@Environment(EnvType.CLIENT)
public class FriendRenderer extends class_909<FriendEntity, net.minecraft.class_10055, class_591> {
   private static final class_2960 TEXTURE = class_2960.method_60656("textures/entity/player/wide/steve.png");

   public FriendRenderer(class_5618 context) {
      super(context, new class_591(context.method_32167(class_5602.field_27577), false), 0.5F);
   }

   @Override
   public net.minecraft.class_10055 method_55269() {
      return new net.minecraft.class_10055();
   }

   @Override
   public void method_62366(FriendEntity entity, net.minecraft.class_10055 state, float tickDelta) {
      super.method_62366(entity, state, tickDelta);
      WalkerRenderState.showOuterLayers(state);
   }

   @Override
   public class_2960 method_3885(net.minecraft.class_10055 state) {
      return TEXTURE;
   }

   public class_2960 getTextureLocation(FriendEntity entity) {
      return TEXTURE;
   }
}

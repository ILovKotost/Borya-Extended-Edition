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
public class FriendRenderer extends class_909<FriendEntity, class_591<FriendEntity>> {
   private static final class_2960 TEXTURE = class_2960.method_60656("textures/entity/player/wide/steve.png");

   public FriendRenderer(class_5618 context) {
      super(context, new class_591(context.method_32167(class_5602.field_27577), false), 0.5F);
   }

   @Override
   public class_2960 method_3931(FriendEntity entity) {
      return getTextureLocation(entity);
   }

   public class_2960 getTextureLocation(FriendEntity entity) {
      return TEXTURE;
   }
}

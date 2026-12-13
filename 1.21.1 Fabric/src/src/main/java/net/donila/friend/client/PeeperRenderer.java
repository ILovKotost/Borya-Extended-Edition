package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.face.Peeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_5602;
import net.minecraft.class_591;
import net.minecraft.class_909;
import net.minecraft.class_5617.class_5618;

@Environment(EnvType.CLIENT)
public class PeeperRenderer extends class_909<Peeper, class_591<Peeper>> {
   private static final class_2960 SKIN = McFriend.id("textures/entity/borya2.png");

   public PeeperRenderer(class_5618 context) {
      super(context, new class_591(context.method_32167(class_5602.field_27581), true), 0.5F);
      this.method_4046(new FaceLayer(this));
   }

   @Override
   public class_2960 method_3931(Peeper entity) {
      return getTextureLocation(entity);
   }

   public class_2960 getTextureLocation(Peeper peeper) {
      return SKIN;
   }
}

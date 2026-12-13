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
public class PeeperRenderer extends class_909<Peeper, net.minecraft.class_10055, class_591> {
   private final FaceLayer face = new FaceLayer(this);

   private static final class_2960 SKIN = McFriend.id("textures/entity/borya2.png");

   public PeeperRenderer(class_5618 context) {
      super(context, new class_591(context.method_32167(class_5602.field_27581), true), 0.5F);
      this.method_4046(this.face);
   }

   @Override
   public net.minecraft.class_10055 method_55269() {
      return new FaceLayer.State();
   }

   @Override
   public void method_62366(Peeper entity, net.minecraft.class_10055 state, float tickDelta) {
      super.method_62366(entity, state, tickDelta);
      WalkerRenderState.showOuterLayers(state);
      this.face.capture(entity, (FaceLayer.State) state, tickDelta);
   }

   @Override
   public class_2960 method_3885(net.minecraft.class_10055 state) {
      return SKIN;
   }

   public class_2960 getTextureLocation(Peeper peeper) {
      return SKIN;
   }
}

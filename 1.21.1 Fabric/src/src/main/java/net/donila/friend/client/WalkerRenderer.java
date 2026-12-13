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
public class WalkerRenderer extends class_909<WalkerEntity, class_591<WalkerEntity>> {
   private static final class_2960 TEXTURE = class_2960.method_60656("textures/entity/player/slim/alex.png");
   private final class_2960 skin;

   public WalkerRenderer(class_5618 context) {
      this(context, TEXTURE);
   }

   protected WalkerRenderer(class_5618 context, class_2960 skin) {
      this(context, skin, new class_591(context.method_32167(class_5602.field_27581), true));
   }

   protected WalkerRenderer(class_5618 context, class_2960 skin, class_591<WalkerEntity> модель) {
      super(context, модель, 0.5F);
      this.skin = skin;
   }

   @Override
   public class_2960 method_3931(WalkerEntity entity) {
      return getTextureLocation(entity);
   }

   public class_2960 getTextureLocation(WalkerEntity entity) {
      return this.skin;
   }

   protected void setupRotations(WalkerEntity walker, class_4587 stack, float bob, float bodyRot, float partial, float scale) {
      float swim = walker.method_6024(partial);
      if (swim <= 0.0F) {
         super.method_4058(walker, stack, bob, bodyRot, partial, scale);
      } else {
         super.method_4058(walker, stack, bob, bodyRot, partial, scale);
         float lie = walker.method_5799() ? -90.0F - walker.method_5695(partial) : -90.0F;
         stack.method_22907(class_7833.field_40714.rotationDegrees(class_3532.method_16439(swim, 0.0F, lie)));
         if (walker.method_20232()) {
            stack.method_46416(0.0F, -1.0F, 0.3F);
         }
      }
   }
}

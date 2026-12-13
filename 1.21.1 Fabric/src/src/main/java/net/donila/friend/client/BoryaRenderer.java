package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5602;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_970;
import net.minecraft.class_5617.class_5618;

@Environment(EnvType.CLIENT)
public class BoryaRenderer extends WalkerRenderer {
   private static final class_2960 SKIN = McFriend.id("textures/entity/borya2.png");

   private static final class_2960 COSTUME_SKIN = McFriend.id("textures/entity/borya_costume.png");

   @Override
   public class_2960 getTextureLocation(WalkerEntity entity) {
      if (entity instanceof net.donila.friend.entity.BoryaEntity borya) {
         if (borya.costume()) return COSTUME_SKIN;
         if (borya.serverAppearance().method_10547("pixels").length == 16384) {
            return ServerSkinTextures.get(borya);
         }
      }
      return ru.tixyyy.boryaskineditor.BoryaSkinEditor.hasCustomSkin()
         ? ru.tixyyy.boryaskineditor.BoryaSkinEditor.CUSTOM_TEXTURE : SKIN;
   }

   public BoryaRenderer(class_5618 context) {
      super(context, SKIN, new BoryaModel(context.method_32167(class_5602.field_27581)));
      // Replace only this renderer's vanilla held-item layer, without mutating inventory
      // or affecting other mobs. The item returns automatically when dancing ends.
      this.field_4738.removeIf(layer -> layer.getClass() == net.minecraft.class_989.class);
      this.method_4046(new net.minecraft.class_989<WalkerEntity, class_591<WalkerEntity>>(this, context.method_43338()) {
         @Override public void method_17162(class_4587 pose, class_4597 buffers, int light, WalkerEntity who,
            float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
            if (BoryaOptions.motion() && who instanceof net.donila.friend.entity.BoryaEntity b && b.dancing()) return;
            super.method_17162(pose,buffers,light,who,limbSwing,limbSwingAmount,partialTick,age,yaw,pitch);
         }
      });
      this.method_4046(new FaceLayer(this));
      this.method_4046(
         new class_970(
            this,
            new class_572(context.method_32167(class_5602.field_27582)),
            new class_572(context.method_32167(class_5602.field_27583)),
            context.method_48481()
         )
      );
      this.method_4046(new CosmeticLayer(this));
   }

   public class_243 method_23169(WalkerEntity who, float доляКадра) {
      return who.method_18276() && !(who.method_5854() instanceof net.minecraft.class_1690) ? new class_243(0.0, -0.125, 0.0) : super.method_23169(who, доляКадра);
   }

   public void method_4054(WalkerEntity who, float поворот, float доляКадра, class_4587 поза, class_4597 буферы, int свет) {
      boolean вЛодке = who.method_5854() instanceof net.minecraft.class_1690;
      ((class_591)this.method_4038()).field_3400 = !вЛодке && who.method_18276();
      поза.method_22903();
      if (!вЛодке && who instanceof net.donila.friend.entity.BoryaEntity b && (b.лежитПослеПадения() || b.анимацияПадения())
          && !who.method_41328(net.minecraft.class_4050.field_18078)) {
         float ход = BoryaOptions.motion() ? b.доляПадения(доляКадра) : 1f;
         поза.method_46416(0, -0.36f * ход, 0);
         поза.method_22907(net.minecraft.class_7833.field_40714.rotationDegrees(83f * ход));
      }
      super.method_4054(who, поворот, доляКадра, поза, буферы, свет);
      поза.method_22909();
      if (BoryaOptions.overhead() || QuestionDisplay.head(who.method_5628())!=null) {
         Bubbles.draw(who, поза, буферы, свет);
      }
   }
}

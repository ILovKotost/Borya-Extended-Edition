package net.donila.friend.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.client.model.HeadedModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class Heads {
   private static final float СТЕРЖЕНЬ = 1.501F;

   private Heads() {
   }

   public static net.minecraft.world.phys.Vec3 где(net.minecraft.world.entity.Entity кто, float доля) {
      if (!(кто instanceof net.minecraft.world.entity.LivingEntity живой && !живой.isBaby())) {
         return null;
      } else if (!(net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(кто) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?, ?> живойРисует)) {
         return null;
      } else {
         net.minecraft.client.model.EntityModel модель = живойРисует.getModel();
         float тело = net.minecraft.util.Mth.rotLerp(доля, живой.yBodyRotO, живой.yBodyRot);
         float голова = net.minecraft.util.Mth.rotLerp(доля, живой.yHeadRotO, живой.yHeadRot);
         float наклон = net.minecraft.util.Mth.lerp(доля, живой.xRotO, живой.getXRot());
         поставить(живойРисует, живой, доля);
         com.mojang.blaze3d.vertex.PoseStack стек = new com.mojang.blaze3d.vertex.PoseStack();
         стек.translate(
            net.minecraft.util.Mth.lerp(доля, живой.xo, живой.getX()),
            net.minecraft.util.Mth.lerp(доля, живой.yo, живой.getY()),
            net.minecraft.util.Mth.lerp(доля, живой.zo, живой.getZ())
         );
         стек.rotate(com.mojang.math.Axis.YP.rotationDegrees(180.0F - тело));
         стек.scale(-1.0F, -1.0F, 1.0F);
         стек.scale(живой.getScale(), живой.getScale(), живой.getScale());
         стек.translate(0.0F, -1.501F, 0.0F);
         Heads.Лучший лучший = new Heads.Лучший();
         if (модель instanceof net.minecraft.client.model.HeadedModel сГоловой) {
            обойти(сГоловой.getHead(), стек, лучший, false);
         } else {
            обойти(модель.root(), стек, лучший, true);
         }

         return лучший.объём < 0.0F ? null : new net.minecraft.world.phys.Vec3(лучший.середина.x(), лучший.середина.y(), лучший.середина.z());
      }
   }

   private static void обойти(net.minecraft.client.model.geom.ModelPart деталь, com.mojang.blaze3d.vertex.PoseStack стек, Heads.Лучший лучший, boolean толькоГолова) {
      деталь.visit(
         стек,
         (поза, путь, номер, кубик) -> {
            if (!толькоГолова || путь.contains("head")) {
               float объём = (кубик.maxX - кубик.minX) * (кубик.maxY - кубик.minY) * (кубик.maxZ - кубик.minZ);
               if (!(объём <= лучший.объём)) {
                  лучший.объём = объём;
                  лучший.середина
                     .set(
                        (кубик.minX + кубик.maxX) / 32.0F,
                        (кубик.minY + кубик.maxY) / 32.0F,
                        (кубик.minZ + кубик.maxZ) / 32.0F
                     );
                  поза.pose().transformPosition(лучший.середина);
               }
            }
         }
      );
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static void поставить(net.minecraft.client.renderer.entity.LivingEntityRenderer renderer, net.minecraft.world.entity.LivingEntity entity, float tickDelta) {
      renderer.getModel().setupAnim(renderer.createRenderState(entity, tickDelta));
   }

   @Environment(EnvType.CLIENT)
   private static final class Лучший {
      float объём = -1.0F;
      final Vector3f середина = new Vector3f();
   }
}

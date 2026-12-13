package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

@Environment(EnvType.CLIENT)
public class BoryaRenderer extends WalkerRenderer {
   private final FaceLayer face = new FaceLayer(this);

   private static final net.minecraft.resources.Identifier SKIN = McFriend.id("textures/entity/borya2.png");

   private static final net.minecraft.resources.Identifier COSTUME_SKIN = McFriend.id("textures/entity/borya_costume.png");

   @Override
   public net.minecraft.resources.Identifier getTextureLocation(WalkerEntity entity) {
      if (entity instanceof net.donila.friend.entity.BoryaEntity borya) {
         if (borya.costume()) return COSTUME_SKIN;
         if (borya.serverAppearance().getByteArray("pixels").orElse(new byte[0]).length == 16384) {
            return ServerSkinTextures.get(borya);
         }
      }
      return ru.tixyyy.boryaskineditor.BoryaSkinEditor.hasCustomSkin()
         ? ru.tixyyy.boryaskineditor.BoryaSkinEditor.CUSTOM_TEXTURE : SKIN;
   }

   public BoryaRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
      super(context, SKIN, new BoryaModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM)));
      this.addLayer(this.face);
      var armor = net.minecraft.client.renderer.entity.ArmorModelSet.bake(
         net.minecraft.client.model.geom.ModelLayers.PLAYER_ARMOR, context.getModelSet(), net.minecraft.client.model.HumanoidModel<net.minecraft.client.renderer.entity.state.AvatarRenderState>::new);
      this.addLayer(new net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer<>(this, armor, context.getEquipmentRenderer()));
      this.addLayer(new CosmeticLayer(this));
   }

   @Override
   public void extractRenderState(WalkerEntity entity, net.minecraft.client.renderer.entity.state.AvatarRenderState renderState, float tickDelta) {
      super.extractRenderState(entity, renderState, tickDelta);
      this.face.capture(entity, (FaceLayer.State) renderState, tickDelta);
   }

   @Override
   public net.minecraft.world.phys.Vec3 getRenderOffset(net.minecraft.client.renderer.entity.state.AvatarRenderState renderState) {
      WalkerRenderState state = (WalkerRenderState) renderState;
      return state.isCrouching ? new net.minecraft.world.phys.Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(renderState);
   }

   @Override
   public void submit(net.minecraft.client.renderer.entity.state.AvatarRenderState renderState, com.mojang.blaze3d.vertex.PoseStack pose,
                           net.minecraft.client.renderer.SubmitNodeCollector queue, net.minecraft.client.renderer.state.level.CameraRenderState camera) {
      WalkerRenderState state = (WalkerRenderState) renderState;
      pose.pushPose();
      try {
         if (state.tiltFromFall) {
            pose.translate(0, -0.36f * state.fallProgress, 0);
            pose.rotate(com.mojang.math.Axis.XP.rotationDegrees(83f * state.fallProgress));
         }
         super.submit(renderState, pose, queue, camera);
      } finally {
         pose.popPose();
      }
      if (state.bubble != null) Bubbles.draw(state.bubble, pose, queue, camera);
   }
}

package net.donila.friend.client;

import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

@Environment(EnvType.CLIENT)
public class WalkerRenderer extends net.minecraft.client.renderer.entity.HumanoidMobRenderer<WalkerEntity, net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> {
   private static final net.minecraft.resources.Identifier TEXTURE = net.minecraft.resources.Identifier.withDefaultNamespace("textures/entity/player/slim/alex.png");
   private final net.minecraft.resources.Identifier skin;

   public WalkerRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
      this(context, TEXTURE);
   }

   protected WalkerRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context, net.minecraft.resources.Identifier skin) {
      this(context, skin, new net.minecraft.client.model.player.PlayerModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM), true));
   }

   protected WalkerRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context, net.minecraft.resources.Identifier skin, net.minecraft.client.model.player.PlayerModel модель) {
      super(context, модель, 0.5F);
      this.skin = skin;
   }

   @Override
   public net.minecraft.client.renderer.entity.state.AvatarRenderState createRenderState() {
      return new WalkerRenderState();
   }

   @Override
   public void extractRenderState(WalkerEntity entity, net.minecraft.client.renderer.entity.state.AvatarRenderState renderState, float tickDelta) {
      super.extractRenderState(entity, renderState, tickDelta);
      WalkerRenderState state = (WalkerRenderState) renderState;
      state.capture(entity, tickDelta);
      state.texture = getTextureLocation(entity);
   }

   @Override
   public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
      return ((WalkerRenderState) state).texture;
   }

   public net.minecraft.resources.Identifier getTextureLocation(WalkerEntity entity) {
      return this.skin;
   }

   @Override
   protected void setupRotations(net.minecraft.client.renderer.entity.state.AvatarRenderState renderState, com.mojang.blaze3d.vertex.PoseStack stack, float bodyRot, float scale) {
      super.setupRotations(renderState, stack, bodyRot, scale);
      WalkerRenderState state = (WalkerRenderState) renderState;
      float swim = state.swimAmount;
      if (swim > 0.0F) {
         float lie = state.isInWater ? -90.0F - state.xRot : -90.0F;
         stack.rotate(com.mojang.math.Axis.XP.rotationDegrees(net.minecraft.util.Mth.lerp(swim, 0.0F, lie)));
         if (state.isVisuallySwimming) stack.translate(0.0F, -1.0F, 0.3F);
      }
   }
}

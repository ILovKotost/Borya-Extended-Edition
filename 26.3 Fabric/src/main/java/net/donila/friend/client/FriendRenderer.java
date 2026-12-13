package net.donila.friend.client;

import net.donila.friend.entity.FriendEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

@Environment(EnvType.CLIENT)
public class FriendRenderer extends net.minecraft.client.renderer.entity.HumanoidMobRenderer<FriendEntity, net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> {
   private static final net.minecraft.resources.Identifier TEXTURE = net.minecraft.resources.Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");

   public FriendRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
      super(context, new net.minecraft.client.model.player.PlayerModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER), false), 0.5F);
   }

   @Override
   public net.minecraft.client.renderer.entity.state.AvatarRenderState createRenderState() {
      return new net.minecraft.client.renderer.entity.state.AvatarRenderState();
   }

   @Override
   public void extractRenderState(FriendEntity entity, net.minecraft.client.renderer.entity.state.AvatarRenderState state, float tickDelta) {
      super.extractRenderState(entity, state, tickDelta);
      WalkerRenderState.showOuterLayers(state);
   }

   @Override
   public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
      return TEXTURE;
   }

   public net.minecraft.resources.Identifier getTextureLocation(FriendEntity entity) {
      return TEXTURE;
   }
}

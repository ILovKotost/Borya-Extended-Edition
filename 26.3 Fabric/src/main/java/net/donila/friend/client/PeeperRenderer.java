package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.face.Peeper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

@Environment(EnvType.CLIENT)
public class PeeperRenderer extends net.minecraft.client.renderer.entity.HumanoidMobRenderer<Peeper, net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> {
   private final FaceLayer face = new FaceLayer(this);

   private static final net.minecraft.resources.Identifier SKIN = McFriend.id("textures/entity/borya2.png");

   public PeeperRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
      super(context, new net.minecraft.client.model.player.PlayerModel(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER_SLIM), true), 0.5F);
      this.addLayer(this.face);
   }

   @Override
   public net.minecraft.client.renderer.entity.state.AvatarRenderState createRenderState() {
      return new FaceLayer.State();
   }

   @Override
   public void extractRenderState(Peeper entity, net.minecraft.client.renderer.entity.state.AvatarRenderState state, float tickDelta) {
      super.extractRenderState(entity, state, tickDelta);
      WalkerRenderState.showOuterLayers(state);
      this.face.capture(entity, (FaceLayer.State) state, tickDelta);
   }

   @Override
   public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
      return SKIN;
   }

   public net.minecraft.resources.Identifier getTextureLocation(Peeper peeper) {
      return SKIN;
   }
}

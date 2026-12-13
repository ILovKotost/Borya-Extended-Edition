package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import ru.tixyyy.boryaskineditor.CosmeticManager;
import ru.tixyyy.boryaskineditor.CosmeticModelLoader;

/** Renders the accessory selected in the fitting room on the live Borya model. */
@Environment(EnvType.CLIENT)
public final class CosmeticLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> {
    public CosmeticLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(com.mojang.blaze3d.vertex.PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector queue, int light,
                            net.minecraft.client.renderer.entity.state.AvatarRenderState state, float netHeadYaw, float headPitch) {
        if (!(state instanceof WalkerRenderState) || !CosmeticManager.isEnabled()) return;
        String selected = CosmeticManager.getSelectedModel();
        if (selected == null || selected.isBlank()) return;

        CosmeticModelLoader.ParsedModel parsed = CosmeticModelLoader.getModel(selected);
        if (parsed == null) return;

        net.minecraft.client.model.player.PlayerModel base = this.getParentModel();
        if (!(base instanceof BoryaModel model)) return;
        model.setupAnim(state);
        net.minecraft.client.model.geom.ModelPart anchor = switch (CosmeticManager.getAnchorPart()) {
            case HEAD -> model.head;
            case BODY -> model.body;
            case RIGHT_ARM -> model.rightArm;
            case LEFT_ARM -> model.leftArm;
            case RIGHT_LEG -> model.rightLeg;
            case LEFT_LEG -> model.leftLeg;
        };

        matrices.pushPose();
        anchor.translateAndRotate(matrices);
        matrices.translate(CosmeticManager.getX(), CosmeticManager.getY(), CosmeticManager.getZ());
        matrices.rotate(com.mojang.math.Axis.ZP.rotationDegrees(CosmeticManager.getRotZ()));
        matrices.rotate(com.mojang.math.Axis.YP.rotationDegrees(CosmeticManager.getRotY()));
        matrices.rotate(com.mojang.math.Axis.XP.rotationDegrees(CosmeticManager.getRotX()));
        float scale = CosmeticManager.getScale();
        matrices.scale(scale, scale, scale);
        var geometry = new QueuedGeometry();
        CosmeticModelLoader.renderModel(parsed, new com.mojang.blaze3d.vertex.PoseStack(), geometry, light, CosmeticManager.getColor());
        geometry.submit(matrices, queue);
        matrices.popPose();
    }
}

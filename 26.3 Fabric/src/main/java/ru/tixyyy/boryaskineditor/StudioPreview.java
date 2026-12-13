package ru.tixyyy.boryaskineditor;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.gui.navigation.ScreenRectangle;

final class StudioPreview extends net.minecraft.client.gui.render.pip.PictureInPictureRenderer<StudioPreview.State> {
    @FunctionalInterface
    interface Draw {
        void model(com.mojang.blaze3d.vertex.PoseStack pose, net.donila.friend.client.GeometryBuffers consumers);
    }

    record State(int x0, int y0, int x1, int y1,
                 float scale, float offsetX, float offsetY, net.minecraft.client.gui.navigation.ScreenRectangle scissorArea,
                 net.minecraft.client.gui.navigation.ScreenRectangle bounds, Draw draw) implements net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState {}

    private final net.minecraft.client.Minecraft client;

    private StudioPreview(PictureInPictureRendererRegistry.Context context) {
        client = context.minecraft();
    }

    static void register() {
        PictureInPictureRendererRegistry.register(StudioPreview::new);
    }

    static void submit(net.minecraft.client.gui.GuiGraphicsExtractor gui, int left, int top, int right, int bottom,
                       float centerX, float centerY, float scale, Draw draw) {
        if (right <= left || bottom <= top || scale <= 0) return;
        var bounds = new net.minecraft.client.gui.navigation.ScreenRectangle(left, top, right - left, bottom - top);
        var state = new State(left, top, right, bottom, scale, (centerX - (left + right) * .5F) / scale,
            (centerY - (top + bottom) * .5F) / scale, bounds, bounds, draw);
        ((GuiTextureInvoker)gui).boryaGuiState().addPicturesInPictureState(state);
    }

    @Override public Class<State> getRenderStateClass() { return State.class; }
    @Override protected String getTextureLabel() { return "Borya studio preview"; }
    @Override protected float getTranslateY(int height, int guiScale) { return height * .5F; }

    @Override protected void renderToTexture(State state, PoseStack pose, net.minecraft.client.renderer.SubmitNodeCollector queue) {
        client.gameRenderer.lighting().setupFor(com.mojang.blaze3d.platform.Lighting.Entry.PLAYER_SKIN);
        pose.translate(state.offsetX(), state.offsetY(), 0);
        var geometry = new net.donila.friend.client.QueuedGeometry();
        state.draw().model(pose, geometry);
        geometry.submit(new PoseStack(), queue);
    }
}

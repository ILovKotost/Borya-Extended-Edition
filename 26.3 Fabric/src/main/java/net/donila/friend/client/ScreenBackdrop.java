package net.donila.friend.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.util.ARGB;

public final class ScreenBackdrop {
    private ScreenBackdrop() {}

    public static com.mojang.blaze3d.pipeline.TextureTarget capture(com.mojang.blaze3d.pipeline.RenderTarget source, com.mojang.blaze3d.pipeline.TextureTarget snapshot) {
        int width = source.width;
        int height = source.height;
        if (snapshot == null || snapshot.width != width || snapshot.height != height) {
            release(snapshot);
            snapshot = new com.mojang.blaze3d.pipeline.TextureTarget("Borya menu transition", width, height, com.mojang.renderpearl.api.GpuFormat.RGBA8_UNORM, null);
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
            source.getColorTexture(), snapshot.getColorTexture(), 0, 0, 0, 0, 0, width, height);
        return snapshot;
    }

    public static void draw(net.minecraft.client.gui.GuiGraphicsExtractor g, com.mojang.blaze3d.pipeline.TextureTarget snapshot, int width, int height, float alpha) {
        if (snapshot == null || alpha <= 0) return;
        g.nextStratum();
        var sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        ((GuiTextureInvoker)g).submitTextureView(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, snapshot.getColorTextureView(), sampler,
            0, 0, width, height, 0, 1, 1, 0, net.minecraft.util.ARGB.colorFromFloat(alpha, 1, 1, 1));
        g.nextStratum();
    }

    public static com.mojang.blaze3d.pipeline.TextureTarget release(com.mojang.blaze3d.pipeline.TextureTarget snapshot) {
        if (snapshot != null) snapshot.destroyBuffers();
        return null;
    }
}

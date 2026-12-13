package net.donila.friend.client.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.client.gui.GuiGraphicsExtractor.class)
public interface GuiTextureInvoker {
    @Accessor(value = "guiRenderState", remap = false)
    net.minecraft.client.renderer.state.gui.GuiRenderState boryaGuiState();

    @Invoker(value = "innerBlit", remap = false)
    void submitTexture(RenderPipeline pipeline, net.minecraft.resources.Identifier texture, int x0, int x1, int y0, int y1,
                      float u0, float u1, float v0, float v1, int color);

    @Invoker(value = "innerBlit", remap = false)
    void submitTextureView(RenderPipeline pipeline, GpuTextureView texture, com.mojang.renderpearl.api.textures.GpuSampler sampler,
                          int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color);
}

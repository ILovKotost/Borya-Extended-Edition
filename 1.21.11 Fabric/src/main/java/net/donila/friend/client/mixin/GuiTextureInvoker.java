package net.donila.friend.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.class_12137;
import net.minecraft.class_11246;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(class_332.class)
public interface GuiTextureInvoker {
    @Accessor(value = "field_59826", remap = false)
    class_11246 boryaGuiState();

    @Invoker(value = "method_25295", remap = false)
    void submitTexture(RenderPipeline pipeline, class_2960 texture, int x0, int x1, int y0, int y1,
                      float u0, float u1, float v0, float v1, int color);

    @Invoker(value = "method_70847", remap = false)
    void submitTextureView(RenderPipeline pipeline, GpuTextureView texture, class_12137 sampler,
                          int x0, int y0, int x1, int y1, float u0, float u1, float v0, float v1, int color);
}

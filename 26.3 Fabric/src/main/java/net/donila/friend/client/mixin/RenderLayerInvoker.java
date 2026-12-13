package net.donila.friend.client.mixin;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(net.minecraft.client.renderer.rendertype.RenderType.class)
public interface RenderLayerInvoker {
    @Invoker(value = "create", remap = false)
    static net.minecraft.client.renderer.rendertype.RenderType create(String name, net.minecraft.client.renderer.rendertype.RenderSetup setup) {
        throw new AssertionError("RenderLayer invoker was not applied");
    }
}

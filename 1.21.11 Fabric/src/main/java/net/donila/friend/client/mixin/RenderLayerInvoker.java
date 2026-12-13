package net.donila.friend.client.mixin;

import net.minecraft.class_12247;
import net.minecraft.class_1921;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(class_1921.class)
public interface RenderLayerInvoker {
    @Invoker(value = "method_75940", remap = false)
    static class_1921 create(String name, class_12247 setup) {
        throw new AssertionError("RenderLayer invoker was not applied");
    }
}

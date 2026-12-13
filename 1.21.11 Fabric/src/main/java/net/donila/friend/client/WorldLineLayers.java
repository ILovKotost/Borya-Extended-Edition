package net.donila.friend.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.donila.friend.McFriend;
import net.donila.friend.client.mixin.RenderLayerInvoker;
import net.minecraft.class_10799;
import net.minecraft.class_12247;
import net.minecraft.class_1921;

/** Line passes for overlays that must not write to the world's depth buffer. */
final class WorldLineLayers {
    static final class_1921 THROUGH = create("overlay_lines_through", DepthTestFunction.NO_DEPTH_TEST);
    static final class_1921 VISIBLE = create("overlay_lines_visible", DepthTestFunction.LEQUAL_DEPTH_TEST);

    private WorldLineLayers() {}

    private static class_1921 create(String name, DepthTestFunction depth) {
        var pipeline = class_10799.method_67887(RenderPipeline.builder(class_10799.field_56859)
            .withLocation(McFriend.id("pipeline/" + name))
            .withDepthTestFunction(depth)
            .withDepthWrite(false)
            .withCull(false)
            .build());
        return RenderLayerInvoker.create("mcfriend_" + name,
            class_12247.method_75927(pipeline).method_75937().method_75938());
    }
}

package net.donila.friend.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

@FunctionalInterface
public interface GeometryBuffers {
    VertexConsumer getBuffer(RenderType layer);
}

package net.donila.friend.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.class_10799;
import net.minecraft.class_276;
import net.minecraft.class_332;
import net.minecraft.class_6367;
import net.minecraft.class_9848;

public final class ScreenBackdrop {
    private ScreenBackdrop() {}

    public static class_6367 capture(class_276 source, class_6367 snapshot) {
        int width = source.field_1482;
        int height = source.field_1481;
        if (snapshot == null || snapshot.field_1482 != width || snapshot.field_1481 != height) {
            release(snapshot);
            snapshot = new class_6367("Borya menu transition", width, height, false);
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
            source.method_30277(), snapshot.method_30277(), 0, 0, 0, 0, 0, width, height);
        return snapshot;
    }

    public static void draw(class_332 g, class_6367 snapshot, int width, int height, float alpha) {
        if (snapshot == null || alpha <= 0) return;
        g.method_71048();
        var sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        ((GuiTextureInvoker)g).submitTextureView(class_10799.field_56883, snapshot.method_71639(), sampler,
            0, 0, width, height, 0, 1, 1, 0, class_9848.method_61318(alpha, 1, 1, 1));
        g.method_71048();
    }

    public static class_6367 release(class_6367 snapshot) {
        if (snapshot != null) snapshot.method_1238();
        return null;
    }
}

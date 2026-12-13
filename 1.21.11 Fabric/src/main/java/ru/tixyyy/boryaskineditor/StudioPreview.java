package ru.tixyyy.boryaskineditor;

import net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry;
import net.donila.friend.client.mixin.GuiTextureInvoker;
import net.minecraft.class_11239;
import net.minecraft.class_11256;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_8030;

final class StudioPreview extends class_11239<StudioPreview.State> {
    @FunctionalInterface
    interface Draw {
        void model(class_4587 pose, class_4597 consumers);
    }

    record State(int comp_4122, int comp_4123, int comp_4124, int comp_4125,
                 float comp_4133, float offsetX, float offsetY, class_8030 comp_4128,
                 class_8030 comp_4274, Draw draw) implements class_11256 {}

    private final class_310 client;

    private StudioPreview(SpecialGuiElementRegistry.Context context) {
        super(context.vertexConsumers());
        client = context.client();
    }

    static void register() {
        SpecialGuiElementRegistry.register(StudioPreview::new);
    }

    static void submit(class_332 gui, int left, int top, int right, int bottom,
                       float centerX, float centerY, float scale, Draw draw) {
        if (right <= left || bottom <= top || scale <= 0) return;
        var bounds = new class_8030(left, top, right - left, bottom - top);
        var state = new State(left, top, right, bottom, scale, (centerX - (left + right) * .5F) / scale,
            (centerY - (top + bottom) * .5F) / scale, bounds, bounds, draw);
        ((GuiTextureInvoker)gui).boryaGuiState().method_70922(state);
    }

    @Override public Class<State> method_70903() { return State.class; }
    @Override protected String method_70906() { return "Borya studio preview"; }
    @Override protected float method_70907(int height, int guiScale) { return height * .5F; }

    @Override protected void method_70905(State state, class_4587 pose) {
        client.field_1773.method_71114().method_71034(class_308.class_11274.field_60029);
        pose.method_46416(state.offsetX(), state.offsetY(), 0);
        state.draw().model(pose, field_59933);
    }
}

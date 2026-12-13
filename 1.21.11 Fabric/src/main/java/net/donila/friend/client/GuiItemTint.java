package net.donila.friend.client;

import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_9848;

public interface GuiItemTint {
    int boryaItemTint();

    ThreadLocal<Integer> COLOR = ThreadLocal.withInitial(() -> -1);

    static void draw(class_332 gui, class_1799 stack, float red, float green, float blue, float alpha) {
        int previous = COLOR.get();
        COLOR.set(class_9848.method_61318(alpha, red * alpha, green * alpha, blue * alpha));
        try {
            gui.method_51427(stack, 0, 0);
        } finally {
            if (previous == -1) COLOR.remove();
            else COLOR.set(previous);
        }
    }
}

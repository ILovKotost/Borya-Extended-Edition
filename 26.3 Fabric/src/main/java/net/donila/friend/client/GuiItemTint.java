package net.donila.friend.client;

import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

public interface GuiItemTint {
    int boryaItemTint();

    ThreadLocal<Integer> COLOR = ThreadLocal.withInitial(() -> -1);

    static void draw(net.minecraft.client.gui.GuiGraphicsExtractor gui, net.minecraft.world.item.ItemStack stack, float red, float green, float blue, float alpha) {
        int previous = COLOR.get();
        COLOR.set(net.minecraft.util.ARGB.colorFromFloat(alpha, red * alpha, green * alpha, blue * alpha));
        try {
            gui.item(stack, 0, 0);
        } finally {
            if (previous == -1) COLOR.remove();
            else COLOR.set(previous);
        }
    }
}

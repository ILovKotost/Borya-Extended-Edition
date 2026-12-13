package net.donila.friend.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;

/** Keeps the existing screen handlers' left/right/middle button ordering. */
public final class BoryaMouseButtons {
    private BoryaMouseButtons() {}

    public static int screenButton(MouseButtonEvent event) {
        return switch (event.button()) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 0;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 1;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> event.button();
        };
    }

    public static boolean down(int button) {
        return button > 0 && button <= Integer.SIZE
            && (org.lwjgl.sdl.SDLMouse.nSDL_GetMouseState(0L, 0L) & (1 << (button - 1))) != 0;
    }
}

package net.donila.friend.port;

import net.minecraft.class_1657;
import net.minecraft.class_2767;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_6880;

/** Sends the task feedback sound to the requesting player. */
public final class PlayerSounds {
    private PlayerSounds() {}

    public static void play(class_1657 player, class_3414 sound, class_3419 channel, float volume, float pitch) {
        if (!(player instanceof class_3222 serverPlayer)) return;
        serverPlayer.field_13987.method_14364(new class_2767(class_6880.method_40223(sound), channel,
            player.method_23317(), player.method_23318(), player.method_23321(), volume, pitch,
            player.method_73183().field_9229.method_43055()));
    }
}

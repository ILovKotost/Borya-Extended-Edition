package net.donila.friend.port;

import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Holder;

/** Sends the task feedback sound to the requesting player. */
public final class PlayerSounds {
    private PlayerSounds() {}

    public static void play(net.minecraft.world.entity.player.Player player, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource channel, float volume, float pitch) {
        if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) return;
        serverPlayer.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(sound), channel,
            player.getX(), player.getY(), player.getZ(), volume, pitch,
            player.level().getRandom().nextLong()));
    }
}

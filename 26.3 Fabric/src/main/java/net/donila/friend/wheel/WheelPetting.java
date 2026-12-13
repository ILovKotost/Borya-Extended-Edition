package net.donila.friend.wheel;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerPlayer;

public interface WheelPetting {
   boolean pet(net.minecraft.server.level.ServerPlayer player, BoryaEntity borya);
}

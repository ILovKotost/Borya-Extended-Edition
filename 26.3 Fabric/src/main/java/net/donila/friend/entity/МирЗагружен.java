package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record МирЗагружен() implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<МирЗагружен> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("world_loaded"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, МирЗагружен> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(МирЗагружен::write, МирЗагружен::read);

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
   }

   private static МирЗагружен read(net.minecraft.network.FriendlyByteBuf buf) {
      return new МирЗагружен();
   }
}

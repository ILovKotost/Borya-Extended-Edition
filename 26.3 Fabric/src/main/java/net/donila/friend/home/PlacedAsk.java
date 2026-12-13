package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record PlacedAsk(int radius) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PlacedAsk> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("placed_ask"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, PlacedAsk> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(PlacedAsk::write, PlacedAsk::read);

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeVarInt(this.radius);
   }

   private static PlacedAsk read(net.minecraft.network.FriendlyByteBuf buf) {
      return new PlacedAsk(buf.readVarInt());
   }
}

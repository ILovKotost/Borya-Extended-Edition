package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ОкноБориОткрыть() implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<ОкноБориОткрыть> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("borya_window_open"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ОкноБориОткрыть> CODEC = net.minecraft.network.codec.StreamCodec.unit(new ОкноБориОткрыть());

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }
}

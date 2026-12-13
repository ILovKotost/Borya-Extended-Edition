package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record WheelPick(String id, long кровать) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<WheelPick> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("wheel_pick"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, WheelPick> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(WheelPick::write, WheelPick::read);

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeUtf(this.id);
      buf.writeLong(this.кровать);
   }

   private static WheelPick read(net.minecraft.network.FriendlyByteBuf buf) {
      return new WheelPick(buf.readUtf(), buf.readLong());
   }
}

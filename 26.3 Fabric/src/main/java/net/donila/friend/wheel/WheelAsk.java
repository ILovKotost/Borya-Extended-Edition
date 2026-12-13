package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record WheelAsk(long смотрю, boolean recall) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final long НИКУДА = Long.MIN_VALUE;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<WheelAsk> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("wheel_ask"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, WheelAsk> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(WheelAsk::write, WheelAsk::read);

   public WheelAsk(long смотрю) { this(смотрю, true); }

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeLong(this.смотрю);
      buf.writeBoolean(recall);
   }

   private static WheelAsk read(net.minecraft.network.FriendlyByteBuf buf) {
      long target = buf.readLong();
      return new WheelAsk(target, !buf.isReadable() || buf.readBoolean());
   }
}

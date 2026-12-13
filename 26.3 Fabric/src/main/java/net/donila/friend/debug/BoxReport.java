package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record BoxReport(boolean hasA, net.minecraft.core.BlockPos a, boolean hasB, net.minecraft.core.BlockPos b) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<BoxReport> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("box"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, BoxReport> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(BoxReport::write, BoxReport::read);

   public static BoxReport none() {
      return new BoxReport(false, net.minecraft.core.BlockPos.ZERO, false, net.minecraft.core.BlockPos.ZERO);
   }

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeBoolean(this.hasA);
      buf.writeBlockPos(this.a);
      buf.writeBoolean(this.hasB);
      buf.writeBlockPos(this.b);
   }

   private static BoxReport read(net.minecraft.network.FriendlyByteBuf buf) {
      return new BoxReport(buf.readBoolean(), buf.readBlockPos(), buf.readBoolean(), buf.readBlockPos());
   }
}

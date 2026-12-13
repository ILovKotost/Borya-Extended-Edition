package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ВерстакПоказ(boolean on, boolean печка) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<ВерстакПоказ> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("table_show"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, ВерстакПоказ> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(ВерстакПоказ::write, ВерстакПоказ::read);

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeBoolean(this.on);
      buf.writeBoolean(this.печка);
   }

   private static ВерстакПоказ read(net.minecraft.network.FriendlyByteBuf buf) {
      return new ВерстакПоказ(buf.readBoolean(), buf.readBoolean());
   }
}

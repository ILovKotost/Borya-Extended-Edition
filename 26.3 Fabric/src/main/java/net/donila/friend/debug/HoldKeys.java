package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record HoldKeys(boolean forward, boolean sprint, boolean jump) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<HoldKeys> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("hold_keys"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, HoldKeys> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(HoldKeys::write, HoldKeys::read);

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeBoolean(this.forward);
      buf.writeBoolean(this.sprint);
      buf.writeBoolean(this.jump);
   }

   private static HoldKeys read(net.minecraft.network.FriendlyByteBuf buf) {
      return new HoldKeys(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
   }
}

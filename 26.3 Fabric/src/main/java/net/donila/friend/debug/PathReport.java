package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record PathReport(
   int entityId, List<net.minecraft.core.BlockPos> route, int nextNode, List<net.minecraft.core.BlockPos> attempt, net.minecraft.core.BlockPos target, List<net.minecraft.core.BlockPos> rejected, List<net.minecraft.core.BlockPos> queued
) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<PathReport> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type(McFriend.id("paths"));
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, PathReport> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(PathReport::write, PathReport::read);

   public static List<net.minecraft.core.BlockPos> pointsOf(net.minecraft.world.level.pathfinder.Path path) {
      if (path == null) {
         return List.of();
      } else {
         List<net.minecraft.core.BlockPos> points = new ArrayList<>(path.getNodeCount());

         for (int i = 0; i < path.getNodeCount(); i++) {
            points.add(path.getNodePos(i));
         }

         return points;
      }
   }

   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
      return TYPE;
   }

   private void write(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeVarInt(this.entityId);
      writePositions(buf, this.route);
      buf.writeVarInt(this.nextNode);
      writePositions(buf, this.attempt);
      buf.writeBoolean(this.target != null);
      if (this.target != null) {
         buf.writeBlockPos(this.target);
      }

      writePositions(buf, this.rejected);
      writePositions(buf, this.queued);
   }

   private static PathReport read(net.minecraft.network.FriendlyByteBuf buf) {
      int id = buf.readVarInt();
      List<net.minecraft.core.BlockPos> route = readPositions(buf);
      int nextNode = buf.readVarInt();
      List<net.minecraft.core.BlockPos> attempt = readPositions(buf);
      net.minecraft.core.BlockPos target = buf.readBoolean() ? buf.readBlockPos() : null;
      return new PathReport(id, route, nextNode, attempt, target, readPositions(buf), readPositions(buf));
   }

   private static void writePositions(net.minecraft.network.FriendlyByteBuf buf, List<net.minecraft.core.BlockPos> positions) {
      buf.writeVarInt(positions.size());

      for (net.minecraft.core.BlockPos pos : positions) {
         buf.writeBlockPos(pos);
      }
   }

   private static List<net.minecraft.core.BlockPos> readPositions(net.minecraft.network.FriendlyByteBuf buf) {
      int count = buf.readVarInt();
      List<net.minecraft.core.BlockPos> positions = new ArrayList<>(count);

      for (int i = 0; i < count; i++) {
         positions.add(buf.readBlockPos());
      }

      return positions;
   }
}

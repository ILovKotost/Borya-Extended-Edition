package net.donila.friend.blueprint;

import java.util.*;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public final class Blueprint {
   public static final int LIMIT = 10_000;
   public static final int DEFAULT_LIMIT = 512;
   public static final int RADIUS = 48;
   public static final net.minecraft.world.item.Item ITEM = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM,
      McFriend.id("blueprint"), new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("blueprint"))).stacksTo(1)));
   public record Cell(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}

   public record Request(String name, long[] positions, int[] states) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
      public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Request> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("blueprint_export"));
      static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, Request> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(Request::write, Request::read);

      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Request> type() { return TYPE; }

      private void write(net.minecraft.network.FriendlyByteBuf buffer) {
         buffer.writeUtf(name, 64);
         buffer.writeVarInt(positions.length);
         for (int i = 0; i < positions.length; i++) {
            buffer.writeLong(positions[i]);
            buffer.writeVarInt(states[i]);
         }
      }

      private static Request read(net.minecraft.network.FriendlyByteBuf buffer) {
         String name = buffer.readUtf(64);
         int size = buffer.readVarInt();
         if (size < 1 || size > LIMIT) throw new io.netty.handler.codec.DecoderException("Invalid blueprint size");
         long[] positions = new long[size];
         int[] states = new int[size];
         for (int i = 0; i < size; i++) {
            positions[i] = buffer.readLong();
            states[i] = buffer.readVarInt();
         }
         return new Request(name, positions, states);
      }
   }

   public static void register() {
      PayloadTypeRegistry.serverboundPlay().register(Request.TYPE, Request.CODEC);
      // Keep the payload codec for compatibility with existing clients.
      // Export is disabled while the Litematica integration is being reworked.
   }

   public static boolean supported(net.minecraft.world.level.block.state.BlockState state) {
      var block = state.getBlock();
      return !state.isAir() && (!state.hasBlockEntity() || block instanceof net.minecraft.world.level.block.BedBlock || block instanceof net.minecraft.world.level.block.ChestBlock) && state.getFluidState().isEmpty()
         && block.asItem() instanceof net.minecraft.world.item.BlockItem item && item.getBlock() == block
         && !(block instanceof net.minecraft.world.level.block.CropBlock) && !(block instanceof net.minecraft.world.level.block.DoublePlantBlock)
         && !(block instanceof net.minecraft.world.level.block.SnowLayerBlock)
         && !(block instanceof net.minecraft.world.level.block.SlabBlock && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SLAB_TYPE) == net.minecraft.world.level.block.state.properties.SlabType.DOUBLE);
   }

   public static boolean primary(Cell cell) {
      var state = cell.state();
      return (!(state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) || state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
          && (!(state.getBlock() instanceof net.minecraft.world.level.block.BedBlock) || state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BED_PART) != net.minecraft.world.level.block.state.properties.BedPart.HEAD);
   }

   static net.minecraft.core.BlockPos partner(Cell cell) {
      var state = cell.state();
      if (state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) return cell.pos().above();
      if (state.getBlock() instanceof net.minecraft.world.level.block.BedBlock) return cell.pos().relative(state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
      return null;
   }

   public static boolean completePairs(List<Cell> cells) {
      var byPos = new HashMap<net.minecraft.core.BlockPos, Cell>();
      for (var cell : cells) if (byPos.put(cell.pos(), cell) != null) return false;
      int paired = 0;
      for (var cell : cells) {
         if (!primary(cell)) continue;
         var pos = partner(cell);
         if (pos == null) continue;
         var other = byPos.get(pos);
         if (other == null || primary(other) || cell.state().getBlock() != other.state().getBlock()
             || !cell.state().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).equals(other.state().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING))) return false;
         paired++;
      }
      return paired == cells.stream().filter(cell -> !primary(cell)).count();
   }

   static boolean allowed(net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos pos) {
      var world = player.level();
      return pos.distSqr(player.blockPosition()) <= RADIUS * RADIUS
         && world.isInWorldBounds(pos) && world.isLoaded(pos) && world.mayInteract(player, pos);
   }

   private static void export(Request request, net.minecraft.server.level.ServerPlayer player) {
      if (player.isSpectator() || player.getInventory().contains(stack -> stack.is(ITEM))) return;
      var world = player.level();
      if (request.positions.length < 1 || request.positions.length > LIMIT || request.positions.length != request.states.length) return;
      var palette = new net.minecraft.nbt.ListTag();
      var indices = new HashMap<net.minecraft.world.level.block.state.BlockState, Integer>();
      var stateIds = new int[request.positions.length];
      var plan = new ArrayList<Cell>(request.positions.length);
      var seen = new HashSet<net.minecraft.core.BlockPos>();
      for (int i = 0; i < request.positions.length; i++) {
         var pos = net.minecraft.core.BlockPos.of(request.positions[i]);
         var state = clean(net.minecraft.world.level.block.Block.stateById(request.states[i]));
         if (!allowed(player, pos) || !seen.add(pos) || !supported(state)) {
            tell(player, "Чертёж содержит неподдерживаемые блоки или выходит за доступную область.");
            return;
         }
         stateIds[i] = indices.computeIfAbsent(state, key -> {
            int index = palette.size();
            palette.add(net.minecraft.nbt.NbtUtils.writeBlockState(key));
            return index;
         });
         plan.add(new Cell(pos, state));
      }
      if (!completePairs(plan)) {
         tell(player, "В схеме есть дверь или кровать без второй половины.");
         return;
      }
      net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(ITEM);
      net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, tag -> {
         tag.putString("name", request.name.strip());
         tag.putString("world", world.dimension().identifier().toString());
         tag.putLongArray("positions", request.positions.clone());
         tag.putIntArray("indices", stateIds);
         tag.put("palette", palette);
      });
      if (player.getInventory().add(stack)) {
         tell(player, "Чертёж в инвентаре. ПКМ — материалы. Брось лист Боре и нажми R.");
      } else {
         tell(player, "Освободи одну ячейку для чертежа.");
      }
   }

   private static net.minecraft.world.level.block.state.BlockState clean(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.BedBlock ? state.setValue(net.minecraft.world.level.block.BedBlock.OCCUPIED, false) : state;
   }

   public static net.minecraft.nbt.CompoundTag data(net.minecraft.world.item.ItemStack stack) {
      var component = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      return component == null ? new net.minecraft.nbt.CompoundTag() : component.copyTag();
   }

   public static List<Cell> cells(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      if (tag.contains("positions")) return packedCells(tag, registries);
      var entries = tag.getListOrEmpty("cells");
      if (entries.size() > LIMIT) return List.of();
      var registry = registries.lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK);
      List<Cell> result = new ArrayList<>();
      for (int i = 0; i < entries.size(); i++) {
         var entry = entries.getCompoundOrEmpty(i);
         var state = net.minecraft.nbt.NbtUtils.readBlockState(registry, entry.getCompoundOrEmpty("state"));
         if (!supported(state)) return List.of();
         result.add(new Cell(net.minecraft.core.BlockPos.of(entry.getLong("pos").orElse(0L)), state));
      }
      result.sort(Comparator.comparingInt(cell -> cell.pos().getY()));
      return result;
   }

   private static List<Cell> packedCells(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      var positions = tag.getLongArray("positions").orElse(new long[0]);
      var ids = tag.getIntArray("indices").orElse(new int[0]);
      var palette = tag.getListOrEmpty("palette");
      if (positions.length > LIMIT || positions.length != ids.length || palette.size() > positions.length) return List.of();
      var registry = registries.lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK);
      var states = new net.minecraft.world.level.block.state.BlockState[palette.size()];
      for (int i = 0; i < states.length; i++) {
         states[i] = net.minecraft.nbt.NbtUtils.readBlockState(registry, palette.getCompoundOrEmpty(i));
         if (!supported(states[i])) return List.of();
      }
      List<Cell> result = new ArrayList<>(positions.length);
      for (int i = 0; i < positions.length; i++) {
         if (ids[i] < 0 || ids[i] >= states.length) return List.of();
         result.add(new Cell(net.minecraft.core.BlockPos.of(positions[i]), states[ids[i]]));
      }
      result.sort(Comparator.comparingInt(cell -> cell.pos().getY()));
      return result;
   }

   static void tell(net.minecraft.server.level.ServerPlayer player, String message) {
      player.sendSystemMessage(net.minecraft.network.chat.Component.literal(message));
   }
}

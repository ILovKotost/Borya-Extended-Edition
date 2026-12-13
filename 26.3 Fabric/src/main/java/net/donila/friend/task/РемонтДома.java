package net.donila.friend.task;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
public final class РемонтДома implements Task {
   private static final int MAX_DAMAGE = 1024;

   private static final class Damage extends net.donila.friend.port.LegacyState {
      private static final net.donila.friend.port.LegacyState.Factory<Damage> TYPE = new net.donila.friend.port.LegacyState.Factory<>(Damage::new, Damage::load, null);
      private final Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> blocks = new LinkedHashMap<>();

      static Damage of(net.minecraft.server.level.ServerLevel world) {
         return world.getDataStorage().computeIfAbsent(TYPE.type("mcfriend_creeper_damage"));
      }

      static Damage load(net.minecraft.nbt.CompoundTag tag) {
         var damage = new Damage();
         var blocks = tag.getListOrEmpty("blocks");
         var registry = net.minecraft.core.registries.BuiltInRegistries.acquireBootstrapRegistrationLookup(net.minecraft.core.registries.BuiltInRegistries.BLOCK);
         for (int i = 0; i < Math.min(blocks.size(), MAX_DAMAGE); i++) {
            var entry = blocks.getCompoundOrEmpty(i);
            var state = net.minecraft.nbt.NbtUtils.readBlockState(registry, entry.getCompoundOrEmpty("state"));
            if (supported(state)) damage.blocks.put(net.minecraft.core.BlockPos.of(entry.getLong("pos").orElse(0L)), state);
         }
         return damage;
      }

      public net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag) {
         var entries = new net.minecraft.nbt.ListTag();
         blocks.forEach((pos, state) -> {
            var entry = new net.minecraft.nbt.CompoundTag();
            entry.putLong("pos", pos.asLong());
            entry.put("state", net.minecraft.nbt.NbtUtils.writeBlockState(state));
            entries.add(entry);
         });
         tag.put("blocks", entries);
         return tag;
      }
   }
   private net.minecraft.core.BlockPos target;
   private net.minecraft.core.BlockPos chest;
   private net.minecraft.world.entity.item.ItemEntity dropped;
   private net.minecraft.world.level.block.state.BlockState state;
   private long retryAt;
   private int trip = -1;
   private boolean finished;

   public static boolean supported(net.minecraft.world.level.block.state.BlockState state) {
      var block = state.getBlock();
      return !state.isAir() && !state.hasBlockEntity()
         && !(block instanceof net.minecraft.world.level.block.DoorBlock) && !(block instanceof net.minecraft.world.level.block.BedBlock)
         && block.asItem() != net.minecraft.world.item.Items.AIR;
   }

   public static void record(net.minecraft.server.level.ServerLevel world, Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState> before) {
      if (before.isEmpty()) return;
      var damage = Damage.of(world);
      var queue = damage.blocks;
      if (queue.keySet().removeIf(pos -> world.isLoaded(pos) && !world.getBlockState(pos).isAir())) damage.setDirty();
      before.forEach((pos, state) -> {
         if (queue.size() < MAX_DAMAGE && world.getBlockState(pos).isAir()
            && queue.putIfAbsent(pos, state) == null) damage.setDirty();
      });
   }

   public String name() { return "чинит дом"; }
   public int rank() { return 2; }

   public boolean claims(BoryaEntity borya) {
      if (!(borya.level() instanceof net.minecraft.server.level.ServerLevel world) || world.getGameTime() < retryAt
         || borya.isSleeping() || borya.вОбмороке() || borya.switched("ходить за мной")
         || borya.свояШахта().вПоходе() || borya.дом().дом() == null) return false;
      retryAt = world.getGameTime() + 100;
      var queue = Damage.of(world).blocks;
      if (queue.isEmpty()) return false;
      var candidates = queue.entrySet().stream()
         .filter(e -> e.getKey().distSqr(borya.blockPosition()) <= 576)
         .filter(e -> BoryaBed.вДоме(borya.дом().дом(), e.getKey()))
         .filter(e -> world.isLoaded(e.getKey()) && world.getBlockState(e.getKey()).isAir())
         .filter(e -> e.getValue().canSurvive(world, e.getKey()))
         .sorted(Comparator.comparingDouble(e -> e.getKey().distSqr(borya.blockPosition())))
         .toList();
      var missing = new HashSet<net.minecraft.world.item.Item>();
      var home = borya.дом().дом();
      var drops = world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, borya.getBoundingBox().inflate(16),
         item -> item.isAlive() && !item.hasPickUpDelay() && !(item.getOwner() instanceof net.minecraft.world.entity.player.Player)
            && BoryaBed.вДоме(home, item.blockPosition()));
      for (var entry : candidates) {
         state = entry.getValue();
         var item = state.getBlock().asItem();
         if (missing.contains(item)) continue;
         chest = slot(borya) >= 0 ? null : ДеревянныеВещи.сундукС(borya, world, stack -> stack.is(item));
         dropped = chest != null || slot(borya) >= 0 ? null : drops.stream()
            .filter(drop -> drop.getItem().is(item))
            .min(Comparator.comparingDouble(drop -> drop.blockPosition().distSqr(borya.blockPosition())))
            .orElse(null);
         if (chest != null || dropped != null || slot(borya) >= 0) {
            target = entry.getKey();
            return true;
         }
         missing.add(item);
      }
      state = null;
      return false;
   }

   private int slot(BoryaEntity borya) {
      for (int i = 0; i < borya.bag().getContainerSize(); i++) {
         if (borya.bag().getItem(i).is(state.getBlock().asItem())) return i;
      }
      return -1;
   }

   public void begin(BoryaEntity borya) {
      finished = false;
      trip = -1;
      retryAt = borya.level().getGameTime() + 240;
   }

   public void tick(BoryaEntity borya) {
      if (!(borya.level() instanceof net.minecraft.server.level.ServerLevel world) || !world.isLoaded(target)
         || !world.getBlockState(target).isAir() || borya.дом().дом() == null
         || !BoryaBed.вДоме(borya.дом().дом(), target)) {
         finished = true;
         return;
      }
      if (dropped != null && (!dropped.isAlive() || dropped.hasPickUpDelay()
         || !BoryaBed.вДоме(borya.дом().дом(), dropped.blockPosition()))) {
         finished = true;
         return;
      }
      var destination = dropped != null ? dropped.blockPosition() : chest == null ? target : chest;
      if (destination.distSqr(borya.blockPosition()) <= 9
         && ((chest == null && dropped == null) || Box.visible(world, borya.getEyePosition(), destination))) {
         if (dropped != null) {
            var stack = dropped.getItem();
            if (!stack.is(state.getBlock().asItem())
               || !borya.stow(stack.copyWithCount(1)).isEmpty()) {
               finished = true;
               return;
            }
            stack.shrink(1);
            if (stack.isEmpty()) dropped.discard();
            dropped = null;
            if (trip >= 0 && borya.trip() == trip) borya.stop();
            trip = -1;
         } else if (chest != null) {
            var inventory = Box.at(world, chest);
            chest = null;
            if (inventory == null || Box.move(inventory, borya.bag(),
               item -> item.is(state.getBlock().asItem()), 1) == 0) finished = true;
            if (trip >= 0 && borya.trip() == trip) borya.stop();
            trip = -1;
         } else {
            int material = slot(borya);
            if (material >= 0 && world.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(target), entity -> entity instanceof net.minecraft.world.entity.LivingEntity || entity instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat).isEmpty()
               && state.canSurvive(world, target) && place(world)) {
               borya.bag().removeItem(material, 1);
               borya.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
               var damage = Damage.of(world);
               if (damage.blocks.remove(target) != null) damage.setDirty();
            }
            finished = true;
         }
         return;
      }
      if (trip >= 0) return;
      for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         var near = destination.relative(side);
         if (world.isLoaded(near) && Terrain.standable(world, near, borya.getBbHeight()) && borya.sendTo(near)) {
            trip = borya.trip();
            return;
         }
      }
      finished = true;
   }

   private boolean place(net.minecraft.server.level.ServerLevel world) {
      Placed.ставитНачал();
      try {
         return world.setBlock(target, state, 3);
      } finally {
         Placed.ставитКончил();
      }
   }

   public boolean done(BoryaEntity borya) {
      return finished || borya.level().getGameTime() >= retryAt;
   }

   public void end(BoryaEntity borya) {
      if (trip >= 0 && borya.trip() == trip) borya.stop();
      target = null;
      chest = null;
      dropped = null;
      state = null;
      trip = -1;
   }
}

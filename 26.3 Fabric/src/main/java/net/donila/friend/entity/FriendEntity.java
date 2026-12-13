package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PathReport;
import net.donila.friend.mind.Mind;
import net.donila.friend.mind.Prompt;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Descriptions;
import net.donila.friend.perception.Eyes;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;

public class FriendEntity extends net.minecraft.world.entity.PathfinderMob {
   private static final int LOOK_INTERVAL = 5;
   private final Set<net.minecraft.world.level.block.Block> known = new HashSet<>();
   private final Mind mind = new Mind();
   private int sinceLastLook = 0;
   private boolean staying = false;
   private final net.minecraft.world.SimpleContainer bag = new net.minecraft.world.SimpleContainer(27);
   private boolean lookRequested = false;
   private net.minecraft.core.BlockPos miningTarget;
   private final Set<net.minecraft.core.BlockPos> spotted = new HashSet<>();
   private static final double FORGET_DISTANCE = 24.0;
   private final Set<net.minecraft.core.BlockPos> shelved = new HashSet<>();
   private static final int RECHECK_PER_LOOK = 3;
   private static final int SWING_DURATION = 6;
   private net.minecraft.world.phys.Vec3 lastSpot;
   private int stillTicks;
   private int stuckReports;
   private static final int REPORT_INTERVAL = 10;
   private static final double REPORT_RANGE = 64.0;
   private int sinceReport;
   private static final String SEP = System.lineSeparator() + "  ";
   private int sinceExplain;
   private String lastExplained = "";

   public FriendEntity(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.PathfinderMob> type, net.minecraft.world.level.Level level) {
      super(type, level);
      this.setCanPickUpLoot(true);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
      this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.PanicGoal(this, 1.5));
      this.goalSelector.addGoal(2, new PickUpGoal(this));
      this.goalSelector.addGoal(3, new MineGoal(this));
      this.goalSelector.addGoal(4, new SearchGoal(this) {
         @Override
         public boolean canUse() {
            return !FriendEntity.this.staying && super.canUse();
         }
      });
      this.goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 1.0) {
         public boolean canUse() {
            return !FriendEntity.this.staying && !FriendEntity.this.isWorking() && super.canUse();
         }
      });
      this.goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 8.0F));
      this.goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
   }

   protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      if (!this.level().isClientSide()) {
         net.minecraft.world.item.ItemStack offered = player.getItemInHand(hand);
         if (MineGoal.isPickaxe(offered)) {
            net.minecraft.world.item.ItemStack had = this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, offered.copyWithCount(1));
            offered.shrink(1);
            if (!had.isEmpty()) {
               if (this.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) this.spawnAtLocation(dropWorld, had);
            }

            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("<Друг> Дай сюда. Я попробую этой штукой."));
            return net.minecraft.world.InteractionResult.SUCCESS;
         }

         this.staying = !this.staying;
         this.getNavigation().stop();
         player.sendSystemMessage(net.minecraft.network.chat.Component.literal(this.staying ? "<Друг> Хорошо, стою здесь." : "<Друг> Ладно, пойду побродить."));
      }

      return (this.level().isClientSide() ? net.minecraft.world.InteractionResult.SUCCESS : net.minecraft.world.InteractionResult.CONSUME);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public void tick() {
      super.tick();
   }

   private void watchForFreeze() {
      net.minecraft.world.phys.Vec3 here = this.position();
      if (this.lastSpot != null && here.distanceToSqr(this.lastSpot) < 0.01) {
         this.stillTicks++;
      } else {
         this.stillTicks = 0;
      }

      this.lastSpot = here;
      if (this.stillTicks >= 60 && this.stillTicks % 60 == 0 && this.stuckReports <= 12) {
         this.stuckReports++;
         StringBuilder running = new StringBuilder();

         for (net.minecraft.world.entity.ai.goal.WrappedGoal w : this.goalSelector.getAvailableGoals()) {
            if (w.isRunning()) {
               running.append(w.getGoal().getClass().getSimpleName()).append('(').append(w.getPriority()).append(") ");
            }
         }

         String mine = this.miningTarget == null
            ? "нет"
            : this.miningTarget.toShortString()
               + " дист="
               + String.format("%.1f", this.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(this.miningTarget)))
               + " путь="
               + this.canWalkTo(this.miningTarget);
         McFriend.LOGGER
            .info(
               "ЗАЛИП {}с | цели: {}| руда: {} | навигация: done={} stuck={} цель={} | отложено={}",
               new Object[]{
                  this.stillTicks / 20,
                  running,
                  mine,
                  this.getNavigation().isDone(),
                  this.getNavigation().isStuck(),
                  this.getNavigation().getTargetPos(),
                  this.shelved.size()
               }
            );
      }
   }

   private void reportPaths() {
      if (Settings.get().showPaths && ++this.sinceReport >= 10) {
         this.sinceReport = 0;
         if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
            net.minecraft.core.BlockPos var12 = null;
            double best = Double.MAX_VALUE;

            for (net.minecraft.core.BlockPos pos : this.shelved) {
               double d = this.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos));
               if (d < best) {
                  best = d;
                  var12 = pos;
               }
            }

            net.minecraft.world.level.pathfinder.Path deadEnd = var12 == null ? null : this.getNavigation().createPath(var12, 0);
            net.minecraft.world.level.pathfinder.Path walking = this.getNavigation().getPath();
            List<net.minecraft.core.BlockPos> rejected = new ArrayList<>(this.shelved);
            List<net.minecraft.core.BlockPos> queued = new ArrayList<>();

            for (net.minecraft.core.BlockPos posx : this.spotted) {
               if (!this.shelved.contains(posx) && !posx.equals(this.miningTarget)) {
                  queued.add(posx);
               }
            }

            PathReport report = new PathReport(
               this.getId(),
               PathReport.pointsOf(walking),
               walking == null ? 0 : walking.getNextNodeIndex(),
               PathReport.pointsOf(deadEnd),
               this.miningTarget,
               rejected,
               queued
            );

            for (net.minecraft.server.level.ServerPlayer player : server.players()) {
               if (player.distanceToSqr(this) < 4096.0) {
                  ServerPlayNetworking.send(player, report);
               }
            }
         }
      }
   }

   protected void customServerAiStep(net.minecraft.server.level.ServerLevel tickingWorld) {
      super.customServerAiStep(tickingWorld);
      this.watchForFreeze();
      this.reportPaths();
      net.minecraft.world.entity.player.Player nearby = this.level().getNearestPlayer(this, Settings.get().hearingRange);
      String answer = this.mind.take();
      if (answer != null && nearby != null) {
         this.speak(nearby, answer);
      }

      if (++this.sinceLastLook >= 5 || this.lookRequested) {
         this.sinceLastLook = 0;
         this.lookRequested = false;
         Eyes.Sighting fresh = null;
         List<Eyes.Sighting> seen = Eyes.look(this);

         for (Eyes.Sighting sighting : seen) {
            this.spotted.add(sighting.pos());
            if (!this.known.contains(sighting.block()) && (fresh == null || sighting.distance() < fresh.distance())) {
               fresh = sighting;
            }
         }

         this.miningTarget = this.pickMiningTarget();
         this.explain(seen, this.miningTarget);
         if (fresh != null && nearby != null && !this.mind.isThinking()) {
            if (Settings.get().enabled) {
               this.known.add(fresh.block());
               boolean bright = this.level().getMaxLocalRawBrightness(this.blockPosition()) >= 8;
               String situation = Prompt.noticed(fresh, bright);
               if (!this.mind.ask(nearby.getName().getString(), null, situation)) {
                  this.speak(nearby, "Слушай, тут " + Descriptions.of(fresh.block()) + ". Что это?");
               }
            }
         }
      }
   }

   public boolean wantsToPickUp(net.minecraft.world.item.ItemStack stack) {
      return this.bag.canAddItem(stack);
   }

   public void collect(net.minecraft.world.entity.item.ItemEntity item) {
      this.pickUpItem(item);
   }

   protected void pickUpItem(net.minecraft.world.entity.item.ItemEntity item) {
      net.minecraft.world.item.ItemStack stack = item.getItem();
      net.minecraft.world.item.ItemStack left = this.bag.addItem(stack.copy());
      if (left.getCount() != stack.getCount()) {
         this.onItemPickup(item);
         this.take(item, stack.getCount() - left.getCount());
         this.playSound(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 0.2F, 1.6F);
         if (left.isEmpty()) {
            item.discard();
         } else {
            item.setItem(left);
         }
      }
   }

   public net.minecraft.world.SimpleContainer getBag() {
      return this.bag;
   }

   public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput view) {
      super.addAdditionalSaveData(view);
      net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
      try {
      
      tag.put("Bag", net.donila.friend.port.LegacyStacks.pack(this.bag, this.registryAccess()));
      } finally {
         net.donila.friend.port.LegacyEntityData.write(view, tag);
      }
   }

   public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput view) {
      super.readAdditionalSaveData(view);
      net.minecraft.nbt.CompoundTag tag = net.donila.friend.port.LegacyEntityData.read(view);
      
      net.donila.friend.port.LegacyStacks.unpack(this.bag, tag.getListOrEmpty("Bag"), this.registryAccess());
   }

   public void requestLook() {
      this.lookRequested = true;
   }

   public boolean isWorking() {
      return this.hasPickaxe();
   }

   public boolean hasPickaxe() {
      return MineGoal.isPickaxe(this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
   }

   public net.minecraft.core.BlockPos getMiningTarget() {
      return this.miningTarget;
   }

   private net.minecraft.core.BlockPos pickMiningTarget() {
      this.spotted.removeIf(posx -> !Eyes.isOre(this.level().getBlockState(posx)) || this.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(posx)) > 576.0);
      this.shelved.retainAll(this.spotted);
      List<net.minecraft.core.BlockPos> candidates = new ArrayList<>(this.spotted);
      candidates.sort(Comparator.comparingDouble(p -> this.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(p))));
      int rechecked = 0;
      Iterator var3 = candidates.iterator();

      net.minecraft.core.BlockPos pos;
      while (true) {
         if (!var3.hasNext()) {
            return null;
         }

         pos = (net.minecraft.core.BlockPos)var3.next();
         if (!this.shelved.contains(pos)) {
            break;
         }

         if (rechecked < 3) {
            rechecked++;
            if (this.canWalkTo(pos)) {
               this.shelved.remove(pos);
               break;
            }
         }
      }

      return pos;
   }

   public Set<net.minecraft.core.BlockPos> getSpotted() {
      return this.spotted;
   }

   public boolean isShelved(net.minecraft.core.BlockPos pos) {
      return this.shelved.contains(pos);
   }

   public void forgetMiningTarget(net.minecraft.core.BlockPos pos) {
      if (pos != null) {
         this.shelved.add(pos.immutable());
      }

      this.miningTarget = null;
   }

   public void onMined(net.minecraft.core.BlockPos pos) {
      this.shelved.remove(pos);
      this.spotted.remove(pos);
      this.miningTarget = null;
   }

   public boolean canWalkTo(net.minecraft.core.BlockPos pos) {
      if (this.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 3.2) {
         return true;
      } else {
         net.minecraft.world.level.pathfinder.Path path = this.getNavigation().createPath(pos, 1);
         return path != null && path.canReach();
      }
   }

   private void explain(List<Eyes.Sighting> seen, net.minecraft.core.BlockPos chosen) {
      if (Settings.get().explain && ++this.sinceExplain >= 20) {
         this.sinceExplain = 0;
         if (seen.isEmpty()) {
            this.lastExplained = "";
         } else {
            StringBuilder sb = new StringBuilder();
            if (!this.hasPickaxe()) {
               sb.append("нет кирки — не копает вообще. ");
            }

            for (Eyes.Sighting s : seen) {
               String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.block()).getPath();
               sb.append(SEP)
                  .append(name)
                  .append(' ')
                  .append(s.pos().toShortString())
                  .append(" в ")
                  .append(String.format("%.1f", s.distance()))
                  .append(" бл — ");
               if (this.shelved.contains(s.pos())) {
                  sb.append("ОТЛОЖЕНА: дороги не было, жду появления");
               } else if (!this.canWalkTo(s.pos())) {
                  sb.append("НЕ ДОЙТИ: путь не строится");
               } else if (s.pos().equals(chosen)) {
                  sb.append("ЦЕЛЬ — иду копать");
               } else {
                  sb.append("годна, но есть ближе");
               }
            }

            String text = sb.toString();
            if (!text.equals(this.lastExplained)) {
               this.lastExplained = text;
               McFriend.LOGGER.info("ВИЖУ РУДУ: {}", text);
            }
         }
      }
   }

   private void speak(net.minecraft.world.entity.player.Player listener, String line) {
      listener.sendSystemMessage(net.minecraft.network.chat.Component.literal("<Друг> " + line));
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 20.0).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.25);
   }
}

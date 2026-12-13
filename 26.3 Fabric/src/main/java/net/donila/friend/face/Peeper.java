package net.donila.friend.face;

import java.util.List;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.network.syncher.SynchedEntityData.Builder;

public class Peeper extends net.minecraft.world.entity.PathfinderMob implements Faced {
   private static final net.minecraft.network.syncher.EntityDataAccessor<net.minecraft.nbt.CompoundTag> FACE = net.minecraft.network.syncher.SynchedEntityData.defineId(Peeper.class, net.donila.friend.port.CompoundTracker.TYPE);
   private final Eyes eyes = new Eyes(this, FACE);

   public Peeper(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.PathfinderMob> type, net.minecraft.world.level.Level level) {
      super(type, level);
      this.setCustomName(net.minecraft.network.chat.Component.literal("Лупоглазыч"));
      this.setCustomNameVisible(true);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return net.minecraft.world.entity.PathfinderMob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 20.0).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.0);
   }

   @Override
   public Eyes eyes() {
      return this.eyes;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FACE, Eyes.начало());
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
   }

   public void tick() {
      super.tick();
      this.eyes.tick();
   }

   public boolean hurtServer(net.minecraft.server.level.ServerLevel damageWorld, net.minecraft.world.damagesource.DamageSource откуда, float сколько) {
      boolean больно = super.hurtServer(damageWorld, откуда, сколько);
      if (больно && !this.level().isClientSide()) {
         this.eyes.ударили(откуда);
      }

      return больно;
   }

   public int getHeadRotSpeed() {
      return this.eyes.getHeadRotSpeed();
   }

   public int getMaxHeadYRot() {
      return this.eyes.getMaxHeadYRot();
   }

   public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> ключ) {
      super.onSyncedDataUpdated(ключ);
      if (this.eyes != null) {
         this.eyes.число(ключ);
      }
   }

   public void onSyncedDataUpdated(List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> список) {
      super.onSyncedDataUpdated(список);
      if (this.eyes != null) {
         this.eyes.числа(список);
      }
   }

   public boolean isPushable() {
      return false;
   }
}

package net.donila.friend.entity;
/** One short-lived, tracked entity per companion cast. Never serialized to a world. */
public final class BoryaBobber extends net.minecraft.world.entity.Entity {
 private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> OWNER=net.minecraft.network.syncher.SynchedEntityData.defineId(BoryaBobber.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
 private long refresh;
 @Override public boolean hurtServer(net.minecraft.server.level.ServerLevel world, net.minecraft.world.damagesource.DamageSource source, float amount) { return false; }
 public BoryaBobber(net.minecraft.world.entity.EntityType<? extends BoryaBobber> type,net.minecraft.world.level.Level world){super(type,world);setNoGravity(true);}
 @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder){builder.define(OWNER,-1);}
 @Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput view) {}
 @Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput view) {}
 public BoryaEntity owner(){return level().getEntity(entityData.get(OWNER)) instanceof BoryaEntity b?b:null;}
 public void attach(BoryaEntity b,net.minecraft.world.phys.Vec3 pos){entityData.set(OWNER,b.getId());updateFloat(pos);}
 public void updateFloat(net.minecraft.world.phys.Vec3 pos){refresh=level().getGameTime();setPos(pos.x,pos.y,pos.z);setDeltaMovement(0,0,0);}
 @Override public void tick(){super.tick();if(!level().isClientSide()){var b=owner();if(b==null||!b.isAlive()||b.isRemoved()||level().getGameTime()-refresh>4||!b.getOffhandItem().is(net.minecraft.world.item.Items.FISHING_ROD))discard();}}
}

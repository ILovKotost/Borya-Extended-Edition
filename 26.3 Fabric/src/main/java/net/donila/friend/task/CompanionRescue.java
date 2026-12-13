package net.donila.friend.task;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
public final class CompanionRescue {
 private CompanionRescue(){}
 public static void register(){ServerLivingEntityEvents.ALLOW_DEATH.register(CompanionRescue::allowDeath);}
 static boolean allowDeath(net.minecraft.world.entity.LivingEntity living,net.minecraft.world.damagesource.DamageSource damage,float amount){
  if(!(living instanceof net.minecraft.server.level.ServerPlayer player)||player.isSpectator()||player.getAbilities().instabuild||damage.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)||damage.getEntity() instanceof net.minecraft.world.entity.player.Player||damage.getEntity() instanceof BoryaEntity)return true;
  var world=player.level();if(player.getY()<world.getMinY()||player.isInLava())return true;
  var cats=world.getEntitiesOfClass(BoryaEntity.class,player.getBoundingBox().inflate(3),cat->cat.isAlive()&&!cat.погиб()&&!cat.вОбмороке()&&!cat.isSleeping()&&cat.relationship()>=8&&cat.distanceToSqr(player)<=9&&cat.hasLineOfSight(player)&&(cat.isCompanionOwner(player)||(cat.companionOwner()==null&&world.getServer().isSingleplayerOwner(new net.minecraft.server.players.NameAndId(player.getGameProfile())))));
  for(var cat:cats){if(!cat.rescueReady(world.getGameTime()))continue;
   for(int i=0;i<cat.bag().getContainerSize();i++){var stack=cat.bag().getItem(i);if(!stack.is(net.minecraft.world.item.Items.GOLDEN_APPLE)||stack.isEmpty())continue;
    stack.shrink(1);cat.bag().setChanged();cat.markRescue(world.getGameTime());player.setHealth(Math.min(player.getMaxHealth(),6));player.clearFire();player.setAirSupply(player.getMaxAirSupply());cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);cat.bubble().сказать("Держись! Я тебя не брошу.");player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Боря спас тебя золотым яблоком."));return false;
   }
  }return true;
 }
}

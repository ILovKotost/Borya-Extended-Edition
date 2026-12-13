package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Foe;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal.class})
public abstract class MobTargetsBorya extends net.minecraft.world.entity.ai.goal.target.TargetGoal implements Enemies.Цель {
   @Shadow
   @Final
   protected Class<?> targetType;
   @Shadow
   protected net.minecraft.world.entity.LivingEntity target;
   @Shadow
   protected net.minecraft.world.entity.ai.targeting.TargetingConditions targetConditions;

   private MobTargetsBorya(net.minecraft.world.entity.Mob mob, boolean mustSee) {
      super(mob, mustSee);
   }

   @Shadow
   protected abstract net.minecraft.world.phys.AABB getTargetSearchArea(double var1);

   @Inject(
      method = {"findTarget"},
      at = {@At("TAIL")}
   )
   private void mcfriend$иБорю(CallbackInfo info) {
      if (this.mcfriend$наИгрока() && this.mob.level() instanceof net.minecraft.server.level.ServerLevel world) {
         List<BoryaEntity> бори = this.mob
            .level()
            .getEntitiesOfClass(BoryaEntity.class, this.getTargetSearchArea(this.getFollowDistance()), боряx -> Foe.прячетсяЗа(боряx) == null);
         if (!бори.isEmpty()) {
            double x = this.mob.getX();
            double y = this.mob.getEyeY();
            double z = this.mob.getZ();
            BoryaEntity боря = (BoryaEntity)world.getNearestEntity(бори, this.targetConditions, this.mob, x, y, z);
            if (боря != null && (this.target == null || боря.distanceToSqr(x, y, z) < this.target.distanceToSqr(x, y, z))) {
               this.target = боря;
            }
         }
      }
   }

   @Override
   public boolean mcfriend$наИгрока() {
      return this.targetType == net.minecraft.world.entity.player.Player.class || this.targetType == net.minecraft.server.level.ServerPlayer.class;
   }

   @Override
   public net.minecraft.world.entity.ai.targeting.TargetingConditions mcfriend$условия() {
      return this.targetConditions;
   }
}

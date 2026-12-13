package net.donila.friend.mixin;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.HearBorya;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({net.minecraft.world.entity.Mob.class})
public abstract class MobHearsBorya implements Hears {
   @Shadow
   @Final
   protected net.minecraft.world.entity.ai.goal.GoalSelector goalSelector;
   @Unique
   private BoryaEntity mcfriend$боря;
   @Unique
   private long mcfriend$до;

   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void mcfriend$замечатьБорю(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, net.minecraft.world.level.Level level, CallbackInfo info) {
      net.minecraft.world.entity.Mob сам = (net.minecraft.world.entity.Mob) (Object) this;
      if (level != null && !level.isClientSide() && Lines.знаем(сам)) {
         List<net.minecraft.world.entity.ai.goal.WrappedGoal> наИгрока = new ArrayList<>();

         for (net.minecraft.world.entity.ai.goal.WrappedGoal дело : this.goalSelector.getAvailableGoals()) {
            if (дело.getGoal().getClass() == net.minecraft.world.entity.ai.goal.LookAtPlayerGoal.class && ((LookAtPlayerGoalAccess)дело.getGoal()).mcfriend$наКого() == net.minecraft.world.entity.player.Player.class) {
               наИгрока.add(дело);
            }
         }

         for (net.minecraft.world.entity.ai.goal.WrappedGoal делоx : наИгрока) {
            LookAtPlayerGoalAccess числа = (LookAtPlayerGoalAccess)делоx.getGoal();
            this.goalSelector
               .addGoal(
                  делоx.getPriority(), new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(сам, BoryaEntity.class, числа.mcfriend$докуда(), числа.mcfriend$часто(), числа.mcfriend$толькоВбок())
               );
         }

         this.goalSelector.addGoal(1, new HearBorya(сам));
      }
   }

   @Override
   public void mcfriend$слушать(BoryaEntity боря, long до) {
      this.mcfriend$боря = боря;
      this.mcfriend$до = до;
      net.minecraft.world.entity.ai.Brain<?> мозг = ((net.minecraft.world.entity.Mob) (Object) this).getBrain();
      if (мозг.checkMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.LOOK_TARGET, net.minecraft.world.entity.ai.memory.MemoryStatus.REGISTERED) && !Threat.занят((net.minecraft.world.entity.Mob) (Object) this)) {
         мозг.setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.LOOK_TARGET, new net.minecraft.world.entity.ai.behavior.EntityTracker(боря, true));
      }
   }

   @Override
   public BoryaEntity mcfriend$кого() {
      net.minecraft.world.entity.Mob сам = (net.minecraft.world.entity.Mob) (Object) this;
      BoryaEntity боря = this.mcfriend$боря;
      if (боря != null && боря.isAlive() && боря.level() == сам.level() && сам.level().getGameTime() <= this.mcfriend$до) {
         return боря;
      } else {
         this.mcfriend$боря = null;
         return null;
      }
   }
}

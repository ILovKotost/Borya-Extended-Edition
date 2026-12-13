package net.donila.friend.talk;

import java.util.EnumSet;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Threat;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public final class HearBorya extends net.minecraft.world.entity.ai.goal.Goal {
   private final net.minecraft.world.entity.Mob зверь;
   private BoryaEntity боря;

   public HearBorya(net.minecraft.world.entity.Mob зверь) {
      this.зверь = зверь;
      this.setFlags(EnumSet.of(net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK));
   }

   public boolean canUse() {
      if (Threat.занят(this.зверь)) {
         this.боря = null;
         return false;
      } else {
         this.боря = ((Hears)this.зверь).mcfriend$кого();
         return this.боря != null;
      }
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public void start() {
      this.зверь.getNavigation().stop();
   }

   public void stop() {
      this.боря = null;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.боря != null) {
         this.зверь.getLookControl().setLookAt(this.боря.getX(), this.боря.getEyeY(), this.боря.getZ());
      }
   }
}

package net.donila.friend.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({net.minecraft.world.entity.ai.goal.LookAtPlayerGoal.class})
public interface LookAtPlayerGoalAccess {
   @Accessor("lookAtType")
   Class<? extends net.minecraft.world.entity.LivingEntity> mcfriend$наКого();

   @Accessor("lookDistance")
   float mcfriend$докуда();

   @Accessor("probability")
   float mcfriend$часто();

   @Accessor("onlyHorizontal")
   boolean mcfriend$толькоВбок();
}

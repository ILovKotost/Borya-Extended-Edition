package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.world.entity.monster.Creeper.class)
abstract class CreeperAvoidsBorya extends net.minecraft.world.entity.monster.Monster {
   protected CreeperAvoidsBorya(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> type, net.minecraft.world.level.Level world) {
      super(type, world);
   }

   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void avoidBorya(CallbackInfo ci) {
      goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(this, BoryaEntity.class, 6F, 1, 1.2));
   }
}

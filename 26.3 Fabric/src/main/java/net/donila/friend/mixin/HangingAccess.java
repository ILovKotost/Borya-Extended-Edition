package net.donila.friend.mixin;

import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({net.minecraft.world.entity.decoration.HangingEntity.class})
public interface HangingAccess {
   @Invoker("setDirection")
   void mcfriend$сторона(net.minecraft.core.Direction var1);
}

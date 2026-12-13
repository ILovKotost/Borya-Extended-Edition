package net.donila.friend.mixin;

import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({net.minecraft.world.entity.item.FallingBlockEntity.class})
public interface FallingBlockAccess {
   @Accessor("blockState")
   @Mutable
   void mcfriend$блок(net.minecraft.world.level.block.state.BlockState var1);
}

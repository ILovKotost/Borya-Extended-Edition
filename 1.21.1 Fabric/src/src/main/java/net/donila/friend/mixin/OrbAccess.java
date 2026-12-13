package net.donila.friend.mixin;

import net.minecraft.class_1303;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1303.class})
public interface OrbAccess {
   @Accessor("field_6159")
   @Mutable
   void mcfriend$опыт(int var1);
}

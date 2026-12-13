package net.donila.friend.mixin;

import net.minecraft.class_1540;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1540.class})
public interface FallingBlockAccess {
   @Accessor("field_7188")
   @Mutable
   void mcfriend$блок(class_2680 var1);
}

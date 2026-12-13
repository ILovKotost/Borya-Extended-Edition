package net.donila.friend.mixin;

import net.minecraft.class_1542;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1542.class})
public interface ItemAgeAccess {
   @Accessor("field_7204")
   void mcfriend$возраст(int var1);
}

package net.donila.friend.mixin;

import net.minecraft.class_1530;
import net.minecraft.class_2350;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1530.class})
public interface HangingAccess {
   @Invoker("method_6892")
   void mcfriend$сторона(class_2350 var1);
}

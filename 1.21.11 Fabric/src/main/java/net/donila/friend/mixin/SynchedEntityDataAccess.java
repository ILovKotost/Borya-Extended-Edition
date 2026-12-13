package net.donila.friend.mixin;

import net.minecraft.class_2945;
import net.minecraft.class_2945.class_2946;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_2945.class})
public interface SynchedEntityDataAccess {
   @Accessor("field_13331")
   class_2946<?>[] mcfriend$все();
}

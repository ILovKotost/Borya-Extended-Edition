package net.donila.friend.mixin;

import net.minecraft.class_1309;
import net.minecraft.class_1361;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1361.class})
public interface LookAtPlayerGoalAccess {
   @Accessor("field_6485")
   Class<? extends class_1309> mcfriend$наКого();

   @Accessor("field_6482")
   float mcfriend$докуда();

   @Accessor("field_6481")
   float mcfriend$часто();

   @Accessor("field_33761")
   boolean mcfriend$толькоВбок();
}

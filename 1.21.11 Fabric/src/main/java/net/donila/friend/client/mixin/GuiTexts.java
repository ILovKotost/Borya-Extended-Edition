package net.donila.friend.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_329.class})
public interface GuiTexts {
   @Accessor("field_2040")
   int mcfriend$таймерИмени();

   @Accessor("field_2031")
   class_1799 mcfriend$предметИмени();

   @Accessor("field_2041")
   int mcfriend$таймерСтроки();
}

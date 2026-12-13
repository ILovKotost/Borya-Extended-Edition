package net.donila.friend.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({net.minecraft.client.gui.Hud.class})
public interface GuiTexts {
   @Accessor("toolHighlightTimer")
   int mcfriend$таймерИмени();

   @Accessor("lastToolHighlight")
   net.minecraft.world.item.ItemStack mcfriend$предметИмени();

   @Accessor("overlayMessageTime")
   int mcfriend$таймерСтроки();
}

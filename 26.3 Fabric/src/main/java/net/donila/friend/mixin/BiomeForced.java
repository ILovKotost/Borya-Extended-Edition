package net.donila.friend.mixin;

import net.donila.friend.perception.Weather;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({net.minecraft.world.level.biome.Biome.class})
public abstract class BiomeForced {
   @Inject(
      method = {"hasPrecipitation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void mcfriend$естьОсадки(CallbackInfoReturnable<Boolean> cir) {
      if (Weather.навязано != null) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"getPrecipitationAt"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void mcfriend$какиеОсадки(net.minecraft.core.BlockPos pos, int seaLevel, CallbackInfoReturnable<net.minecraft.world.level.biome.Biome.Precipitation> cir) {
      net.minecraft.world.level.biome.Biome.Precipitation навязано = Weather.навязано;
      if (навязано != null) {
         cir.setReturnValue(навязано);
      }
   }
}

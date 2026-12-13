package net.donila.friend.diary;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome.Precipitation;

public final class When {
   private When() {
   }

   public static String словами(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      String пора = пора(мир.getOverworldClockTime());
      String погода = погода(мир, где);
      return погода.isEmpty() ? пора : пора + ", " + погода;
   }

   public static String пора(long часы) {
      long т = Math.floorMod(часы, 24000L);
      if (т < 500L || т >= 23000L) {
         return "рассвет";
      } else if (т < 4000L) {
         return "утро";
      } else if (т < 5500L) {
         return "почти день";
      } else if (т < 7500L) {
         return "день";
      } else if (т < 10500L) {
         return "вторая половина дня";
      } else if (т < 13000L) {
         return "вечер";
      } else {
         return т < 22000L ? "ночь" : "перед рассветом";
      }
   }

   static String погода(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      if (!мир.isRaining()) {
         return "";
      } else {
         net.minecraft.world.level.biome.Biome.Precipitation осадки = ((net.minecraft.world.level.biome.Biome)мир.getBiome(где).value()).getPrecipitationAt(где, мир.getSeaLevel());
         if (осадки == net.minecraft.world.level.biome.Biome.Precipitation.NONE) {
            return "";
         } else if (осадки == net.minecraft.world.level.biome.Biome.Precipitation.SNOW) {
            return "снег";
         } else {
            return мир.isThundering() ? "гроза" : "дождь";
         }
      }
   }
}

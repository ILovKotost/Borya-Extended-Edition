package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class Weather {
   public static volatile net.minecraft.world.level.biome.Biome.Precipitation навязано;
   public static final int ДАЛЬ = 32;
   static final int ОСМОТР = 20;
   private Weather.Сводка сейчас = Weather.Сводка.ЯСНО;
   private Weather.Столб вокруг;
   private int доОсмотра;

   public void tick(BoryaEntity who) {
      net.minecraft.world.level.Level мир = who.level();
      net.minecraft.core.BlockPos ноги = who.blockPosition();
      if (--this.доОсмотра <= 0) {
         this.доОсмотра = 20;
         this.вокруг = ближний(мир, ноги);
      }

      this.сейчас = оценить(мир, ноги, голова(who), this.вокруг);
   }

   public Weather.Сводка сейчас() {
      return this.сейчас;
   }

   public boolean снаружиДождь() {
      Weather.Осадки что = this.сейчас.что();
      Weather.Где где = this.сейчас.где();
      return (что == Weather.Осадки.ДОЖДЬ || что == Weather.Осадки.ГРОЗА) && (где == Weather.Где.НА_НЁМ || где == Weather.Где.УКРЫТ);
   }

   public boolean вУкрытии() {
      return this.снаружиДождь() && this.сейчас.где() == Weather.Где.УКРЫТ;
   }

   public boolean вСухомУДождя() {
      Weather.Осадки что = this.сейчас.что();
      return this.вУкрытии() || (что == Weather.Осадки.ДОЖДЬ || что == Weather.Осадки.ГРОЗА) && this.сейчас.где() == Weather.Где.РЯДОМ;
   }

   public static net.minecraft.core.BlockPos голова(BoryaEntity who) {
      net.minecraft.core.BlockPos ноги = who.blockPosition();
      return net.minecraft.core.BlockPos.containing(ноги.getX(), who.getBoundingBox().maxY, ноги.getZ());
   }

   public static Weather.Сводка оценить(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги, net.minecraft.core.BlockPos голова) {
      return оценить(мир, ноги, голова, ближний(мир, ноги));
   }

   private static Weather.Сводка оценить(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги, net.minecraft.core.BlockPos голова, Weather.Столб вокруг) {
      if (бываетПогода(мир) && мир.isRaining()) {
         net.minecraft.world.level.biome.Biome.Precipitation наНогах = падает(мир, ноги);
         net.minecraft.world.level.biome.Biome.Precipitation наГолове = падает(мир, голова);
         net.minecraft.world.level.biome.Biome.Precipitation наНём = наНогах != net.minecraft.world.level.biome.Biome.Precipitation.RAIN && наГолове != net.minecraft.world.level.biome.Biome.Precipitation.RAIN
            ? (наНогах != net.minecraft.world.level.biome.Biome.Precipitation.NONE ? наНогах : наГолове)
            : net.minecraft.world.level.biome.Biome.Precipitation.RAIN;
         if (наНём != net.minecraft.world.level.biome.Biome.Precipitation.NONE) {
            return new Weather.Сводка(осадки(мир, наНём), Weather.Где.НА_НЁМ, Weather.Крыша.НЕТ, 0.0);
         } else {
            net.minecraft.core.BlockPos верх = мир.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, ноги);
            net.minecraft.world.level.biome.Biome.Precipitation тут = верх.getY() > ноги.getY()
               ? ((net.minecraft.world.level.biome.Biome)мир.getBiome(верх).value()).getPrecipitationAt(верх, мир.getSeaLevel())
               : net.minecraft.world.level.biome.Biome.Precipitation.NONE;
            double доВерха = верх.getY() - ноги.getY();
            if (тут == net.minecraft.world.level.biome.Biome.Precipitation.NONE || !(доВерха <= 32.0) && вокруг == null) {
               return тут == net.minecraft.world.level.biome.Biome.Precipitation.NONE && вокруг != null
                  ? new Weather.Сводка(осадки(мир, вокруг.осадки()), Weather.Где.РЯДОМ, Weather.Крыша.НЕТ, вокруг.даль())
                  : Weather.Сводка.ЯСНО;
            } else {
               return new Weather.Сводка(осадки(мир, тут), Weather.Где.УКРЫТ, крыша(мир, ноги, голова, верх), доВерха);
            }
         }
      } else {
         return Weather.Сводка.ЯСНО;
      }
   }

   private static boolean бываетПогода(net.minecraft.world.level.Level мир) {
      return мир.dimensionType().hasSkyLight() && !мир.dimensionType().hasCeiling();
   }

   public static net.minecraft.world.level.biome.Biome.Precipitation падает(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      return мир.isRaining() && мир.canSeeSky(где) && мир.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, где).getY() <= где.getY()
         ? ((net.minecraft.world.level.biome.Biome)мир.getBiome(где).value()).getPrecipitationAt(где, мир.getSeaLevel())
         : net.minecraft.world.level.biome.Biome.Precipitation.NONE;
   }

   private static Weather.Осадки осадки(net.minecraft.world.level.Level мир, net.minecraft.world.level.biome.Biome.Precipitation что) {
      if (что == net.minecraft.world.level.biome.Biome.Precipitation.SNOW) {
         return Weather.Осадки.СНЕГ;
      } else {
         return мир.isThundering() ? Weather.Осадки.ГРОЗА : Weather.Осадки.ДОЖДЬ;
      }
   }

   private static Weather.Крыша крыша(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги, net.minecraft.core.BlockPos голова, net.minecraft.core.BlockPos верх) {
      net.minecraft.core.BlockPos.MutableBlockPos где = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int y = Math.max(ноги.getY() + 1, голова.getY()); y < верх.getY(); y++) {
         net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(где.set(ноги.getX(), y, ноги.getZ()));
         if (блок.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) {
            return Weather.Крыша.ЛИСТВА;
         }

         if (!блок.getFluidState().isEmpty()) {
            return Weather.Крыша.ВОДА;
         }

         if (блок.isSolid()) {
            return Weather.Крыша.КРЫША;
         }
      }

      return Weather.Крыша.КРЫША;
   }

   static Weather.Столб ближний(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos ноги) {
      if (бываетПогода(мир) && мир.isRaining()) {
         Weather.Столб лучший = null;
         net.minecraft.core.BlockPos.MutableBlockPos где = new net.minecraft.core.BlockPos.MutableBlockPos();
         Map<Long, net.minecraft.world.level.biome.Biome.Precipitation> кусочки = new HashMap<>();

         for (int dx = -32; dx <= 32; dx++) {
            for (int dz = -32; dz <= 32; dz++) {
               if (dx * dx + dz * dz <= 1024) {
                  int x = ноги.getX() + dx;
                  int z = ноги.getZ() + dz;
                  if (мир.hasChunk(x >> 4, z >> 4)) {
                     int y = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
                     int dy = y - ноги.getY();
                     double даль = Math.sqrt(dx * dx + dz * dz + dy * dy);
                     if (!(даль > 32.0) && (лучший == null || !(даль >= лучший.даль()))) {
                        где.set(x, y, z);
                        net.minecraft.world.level.biome.Biome.Precipitation что = кусочки.computeIfAbsent(
                           net.minecraft.core.BlockPos.asLong(x >> 2, y >> 2, z >> 2),
                           к -> ((net.minecraft.world.level.biome.Biome)мир.getNoiseBiome(x >> 2, y >> 2, z >> 2).value()).getPrecipitationAt(где, мир.getSeaLevel())
                        );
                        if (что != net.minecraft.world.level.biome.Biome.Precipitation.NONE) {
                           лучший = new Weather.Столб(где.immutable(), что, даль);
                        }
                     }
                  }
               }
            }
         }

         return лучший;
      } else {
         return null;
      }
   }

   public static enum Где {
      НЕТ(""),
      НА_НЁМ("льёт на меня"),
      УКРЫТ("в укрытии"),
      РЯДОМ("рядом");

      public final String слово;

      private Где(String слово) {
         this.слово = слово;
      }
   }

   public static enum Крыша {
      НЕТ(""),
      КРЫША("крышей"),
      ЛИСТВА("листвой"),
      ВОДА("водой");

      public final String слово;

      private Крыша(String слово) {
         this.слово = слово;
      }
   }

   public static enum Осадки {
      ЯСНО("ясно"),
      ДОЖДЬ("дождь"),
      ГРОЗА("гроза"),
      СНЕГ("снег");

      public final String слово;

      private Осадки(String слово) {
         this.слово = слово;
      }
   }

   public record Сводка(Weather.Осадки что, Weather.Где где, Weather.Крыша чем, double даль) {
      public static final Weather.Сводка ЯСНО = new Weather.Сводка(Weather.Осадки.ЯСНО, Weather.Где.НЕТ, Weather.Крыша.НЕТ, -1.0);

      public String словами() {
         return switch (this.где) {
            case НЕТ -> this.что.слово;
            case НА_НЁМ -> this.что.слово + ", " + this.где.слово;
            case УКРЫТ -> this.что.слово + ", " + this.где.слово + " " + this.чем.слово;
            case РЯДОМ -> String.format(Locale.ROOT, "%s рядом, %.0f бл", this.что.слово, this.даль);
         };
      }

      public boolean тоЖе(Weather.Сводка другая) {
         return this.что == другая.что && this.где == другая.где && this.чем == другая.чем;
      }
   }

   record Столб(net.minecraft.core.BlockPos верх, net.minecraft.world.level.biome.Biome.Precipitation осадки, double даль) {
   }
}

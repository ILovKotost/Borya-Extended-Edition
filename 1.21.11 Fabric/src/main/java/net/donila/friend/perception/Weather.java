package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2397;
import net.minecraft.class_2680;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2902.class_2903;

public final class Weather {
   public static volatile class_1963 навязано;
   public static final int ДАЛЬ = 32;
   static final int ОСМОТР = 20;
   private Weather.Сводка сейчас = Weather.Сводка.ЯСНО;
   private Weather.Столб вокруг;
   private int доОсмотра;

   public void tick(BoryaEntity who) {
      class_1937 мир = who.method_73183();
      class_2338 ноги = who.method_24515();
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

   public static class_2338 голова(BoryaEntity who) {
      class_2338 ноги = who.method_24515();
      return class_2338.method_49637(ноги.method_10263(), who.method_5829().field_1325, ноги.method_10260());
   }

   public static Weather.Сводка оценить(class_1937 мир, class_2338 ноги, class_2338 голова) {
      return оценить(мир, ноги, голова, ближний(мир, ноги));
   }

   private static Weather.Сводка оценить(class_1937 мир, class_2338 ноги, class_2338 голова, Weather.Столб вокруг) {
      if (бываетПогода(мир) && мир.method_8419()) {
         class_1963 наНогах = падает(мир, ноги);
         class_1963 наГолове = падает(мир, голова);
         class_1963 наНём = наНогах != class_1963.field_9382 && наГолове != class_1963.field_9382
            ? (наНогах != class_1963.field_9384 ? наНогах : наГолове)
            : class_1963.field_9382;
         if (наНём != class_1963.field_9384) {
            return new Weather.Сводка(осадки(мир, наНём), Weather.Где.НА_НЁМ, Weather.Крыша.НЕТ, 0.0);
         } else {
            class_2338 верх = мир.method_8598(class_2903.field_13197, ноги);
            class_1963 тут = верх.method_10264() > ноги.method_10264()
               ? ((class_1959)мир.method_23753(верх).comp_349()).method_48162(верх, мир.method_8615())
               : class_1963.field_9384;
            double доВерха = верх.method_10264() - ноги.method_10264();
            if (тут == class_1963.field_9384 || !(доВерха <= 32.0) && вокруг == null) {
               return тут == class_1963.field_9384 && вокруг != null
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

   private static boolean бываетПогода(class_1937 мир) {
      return мир.method_8597().comp_642() && !мир.method_8597().comp_643();
   }

   public static class_1963 падает(class_1937 мир, class_2338 где) {
      return мир.method_8419() && мир.method_8311(где) && мир.method_8598(class_2903.field_13197, где).method_10264() <= где.method_10264()
         ? ((class_1959)мир.method_23753(где).comp_349()).method_48162(где, мир.method_8615())
         : class_1963.field_9384;
   }

   private static Weather.Осадки осадки(class_1937 мир, class_1963 что) {
      if (что == class_1963.field_9383) {
         return Weather.Осадки.СНЕГ;
      } else {
         return мир.method_8546() ? Weather.Осадки.ГРОЗА : Weather.Осадки.ДОЖДЬ;
      }
   }

   private static Weather.Крыша крыша(class_1937 мир, class_2338 ноги, class_2338 голова, class_2338 верх) {
      class_2339 где = new class_2339();

      for (int y = Math.max(ноги.method_10264() + 1, голова.method_10264()); y < верх.method_10264(); y++) {
         class_2680 блок = мир.method_8320(где.method_10103(ноги.method_10263(), y, ноги.method_10260()));
         if (блок.method_26204() instanceof class_2397) {
            return Weather.Крыша.ЛИСТВА;
         }

         if (!блок.method_26227().method_15769()) {
            return Weather.Крыша.ВОДА;
         }

         if (блок.method_51366()) {
            return Weather.Крыша.КРЫША;
         }
      }

      return Weather.Крыша.КРЫША;
   }

   static Weather.Столб ближний(class_1937 мир, class_2338 ноги) {
      if (бываетПогода(мир) && мир.method_8419()) {
         Weather.Столб лучший = null;
         class_2339 где = new class_2339();
         Map<Long, class_1963> кусочки = new HashMap<>();

         for (int dx = -32; dx <= 32; dx++) {
            for (int dz = -32; dz <= 32; dz++) {
               if (dx * dx + dz * dz <= 1024) {
                  int x = ноги.method_10263() + dx;
                  int z = ноги.method_10260() + dz;
                  if (мир.method_8393(x >> 4, z >> 4)) {
                     int y = мир.method_8624(class_2903.field_13197, x, z);
                     int dy = y - ноги.method_10264();
                     double даль = Math.sqrt(dx * dx + dz * dz + dy * dy);
                     if (!(даль > 32.0) && (лучший == null || !(даль >= лучший.даль()))) {
                        где.method_10103(x, y, z);
                        class_1963 что = кусочки.computeIfAbsent(
                           class_2338.method_10064(x >> 2, y >> 2, z >> 2),
                           к -> ((class_1959)мир.method_16359(x >> 2, y >> 2, z >> 2).comp_349()).method_48162(где, мир.method_8615())
                        );
                        if (что != class_1963.field_9384) {
                           лучший = new Weather.Столб(где.method_10062(), что, даль);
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

   record Столб(class_2338 верх, class_1963 осадки, double даль) {
   }
}

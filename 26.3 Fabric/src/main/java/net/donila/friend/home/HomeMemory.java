package net.donila.friend.home;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class HomeMemory {
   public static final int КАЖДЫЕ = 200;
   private static final int РАДИУС = 48;
   private static final int ВИДНО = 44;
   private static final double ИГРОК_ДАЛЬШЕ = 128.0;
   private static final double ТОТ_ЖЕ = 3.0;
   public static final String НАШЁЛ = "дом нашёл";
   public static final String ПЕРЕЕЗД = "дом переезд";
   public static final String СТУПЕНЬ = "дом ступень";
   private HomeMemory.Дом дом;
   private HomeMemory.Дом ждёт;
   private int тиков;
   private List<HomeGuess.Оценка> последние = List.of();
   private net.minecraft.server.level.ServerPlayer игрок;
   static final double ДРУГИЕ_ЗА = 0.5;
   static final int НОЧЕЙ_ПОДРЯД = 2;
   static final long НЕ_БЫЛ = 72000L;
   static final double БЫЛ_У = 16.0;
   private int ночей;
   private double другойX;
   private double другойZ;
   private long день = -1L;

   public HomeMemory.Дом дом() {
      return this.дом;
   }

   public void поставить(HomeMemory.Дом дом) {
      this.дом = дом;
      this.ждёт = null;
   }

   public void забыть() {
      this.дом = null;
      this.ждёт = null;
      this.ночей = 0;
   }

   public List<HomeGuess.Оценка> последние() {
      return this.последние;
   }

   public net.minecraft.server.level.ServerPlayer игрок() {
      return this.игрок;
   }

   public boolean tick(BoryaEntity who) {
      if (++this.тиков >= 200 && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         this.тиков = 0;
         var selected = who.companionOwner() == null
            ? мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 128.0, net.minecraft.world.entity.EntitySelector.NO_SPECTATORS)
            : мир.getPlayerByUUID(who.companionOwner());
         if (who.care().holdsHome(мир)) {
            this.игрок = selected instanceof net.minecraft.server.level.ServerPlayer owner ? owner : null;
            return false;
         }
         if (selected instanceof net.minecraft.server.level.ServerPlayer игрок && игрок.isAlive() && who.distanceToSqr(игрок) <= 16384) {
            this.проверить(who, игрок);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void проверить(BoryaEntity who, net.minecraft.server.level.ServerPlayer игрок) {
      net.minecraft.server.level.ServerLevel мир = игрок.level();
      long сейчас = мир.getGameTime();
      List<HomeGuess.Оценка> рядом = HomeGuess.оценить(мир, игрок.blockPosition(), 48, игрок);
      this.последние = рядом;
      this.игрок = игрок;
      this.ночи(игрок, рядом);
      HomeMemory.Дом предложено = this.предложить(игрок, рядом, сейчас);
      if (одно(предложено, this.дом)) {
         this.дом = предложено;
         this.ждёт = null;
      } else if (this.ждёт != null && одно(предложено, this.ждёт)) {
         this.записать(who, this.дом, предложено, сейчас);
         if (this.дом != null && предложено != null && !this.дом.тамЖе(предложено)) {
            this.ночей = 0;
         }

         this.дом = предложено;
         this.ждёт = null;
      } else {
         this.ждёт = предложено;
      }
   }

   private HomeMemory.Дом предложить(net.minecraft.server.level.ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
      if (this.дом != null && this.ночей >= 2 && this.неБыл(игрок, сейчас)) {
         HomeGuess.Оценка новый = рядом.isEmpty() ? null : рядом.get(0);
         if (новый != null && новый.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, новый)) {
            return this.какДом(новый, игрок, сейчас);
         }
      }

      {
         for (HomeGuess.Оценка о : рядом) {
            if (о.есть(HomeGuess.Улика.НОЧУЕТ)) {
               return this.какДом(о, игрок, сейчас);
            }
         }
      }

      boolean видно = this.дом != null && this.видно(this.дом, игрок);
      net.minecraft.core.BlockPos кровать = (игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().dimension()) == игрок.level().dimension() ? (игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().pos()) : null;
      if (this.дом != null
         && !видно
         && кровать != null
         && Math.hypot(кровать.getX() + 0.5 - this.дом.x(), кровать.getZ() + 0.5 - this.дом.z()) <= 9.0) {
         return this.дом;
      } else {
         HomeMemory.Дом нынешний = this.дом;
         if (видно) {
            HomeGuess.Оценка найден = null;

            for (HomeGuess.Оценка оx : рядом) {
               if (this.тот(this.дом, оx)) {
                  найден = оx;
                  break;
               }
            }

            нынешний = найден != null
               ? this.какДом(найден, игрок, сейчас)
               : new HomeMemory.Дом(
                  this.дом.x(),
                  this.дом.z(),
                  this.дом.низ(),
                  this.дом.верх(),
                  this.дом.углыX(),
                  this.дом.углыZ(),
                  HomeGuess.Ступень.ПОСТРОЙКА,
                  0.0,
                  false,
                  this.дом.с(),
                  this.дом.чей()
               );
         }

         HomeGuess.Оценка лучший = рядом.isEmpty() ? null : рядом.get(0);
         return лучший == null
               || лучший.ступень().ordinal() < HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal()
               || нынешний != null && (this.тот(нынешний, лучший) || !(лучший.вероятность() * 0.5 > нынешний.вероятность() + 0.05))
            ? нынешний
            : this.какДом(лучший, игрок, сейчас);
      }
   }

   private void ночи(net.minecraft.server.level.ServerPlayer игрок, List<HomeGuess.Оценка> рядом) {
      long день = игрок.level().getOverworldClockTime() / 24000L;
      if (this.день < 0L || день < this.день) {
         this.день = день;
      } else if (день != this.день) {
         HomeGuess.Оценка там = null;
         if (this.дом != null && день - this.день == 1L) {
            for (HomeGuess.Оценка о : рядом) {
               if (о.есть(HomeGuess.Улика.НОЧУЕТ) && о.ступень().ordinal() >= HomeGuess.Ступень.ПОЧТИ_ДОМ.ordinal() && !this.тот(this.дом, о)) {
                  там = о;
                  break;
               }
            }
         }

         if (там == null) {
            this.ночей = 0;
         } else {
            double cx = 0.0;
            double cz = 0.0;
            int n = там.зона().x().length;

            for (int i = 0; i < n; i++) {
               cx += там.зона().x()[i] / n;
               cz += там.зона().z()[i] / n;
            }

            this.ночей = this.ночей > 0 && Math.hypot(cx - this.другойX, cz - this.другойZ) <= 9.0 ? this.ночей + 1 : 1;
            this.другойX = cx;
            this.другойZ = cz;
         }

         this.день = день;
      }
   }

   private boolean неБыл(net.minecraft.server.level.ServerPlayer игрок, long сейчас) {
      long был = Presence.of(игрок.level()).последний(игрок.getUUID(), this.дом.x(), this.дом.z(), this.дом.низ(), this.дом.верх(), 16.0);
      return был == Long.MIN_VALUE || сейчас - был >= 72000L;
   }

   private HomeMemory.Дом какДом(HomeGuess.Оценка о, net.minecraft.server.level.ServerPlayer игрок, long сейчас) {
      Zones.Зона з = о.зона();
      double cx = 0.0;
      double cz = 0.0;
      float[] ux = new float[з.x().length];
      float[] uz = new float[з.z().length];

      for (int i = 0; i < ux.length; i++) {
         cx += з.x()[i] / ux.length;
         cz += з.z()[i] / uz.length;
         ux[i] = (float)з.x()[i];
         uz[i] = (float)з.z()[i];
      }

      boolean тотЖе = this.дом != null && this.тот(this.дом, о);
      HomeGuess.Ступень ступень = тотЖе ? HomeGuess.ступень(о.вероятность(), this.дом.ступень()) : о.ступень();
      return new HomeMemory.Дом(
         тотЖе ? this.дом.x() : cx,
         тотЖе ? this.дом.z() : cz,
         з.низ(),
         з.верх(),
         ux,
         uz,
         ступень,
         о.вероятность(),
         о.есть(HomeGuess.Улика.НОЧУЕТ),
         тотЖе ? this.дом.с() : сейчас,
         игрок.getUUID()
      );
   }

   private boolean тот(HomeMemory.Дом дом, HomeGuess.Оценка о) {
      if (дом == null) {
         return false;
      } else if (HomeGuess.внутри(о.зона(), дом.x(), дом.z())) {
         return true;
      } else {
         double cx = 0.0;
         double cz = 0.0;
         int n = о.зона().x().length;

         for (int i = 0; i < n; i++) {
            cx += о.зона().x()[i] / n;
            cz += о.зона().z()[i] / n;
         }

         return Math.hypot(cx - дом.x(), cz - дом.z()) <= 3.0;
      }
   }

   private boolean видно(HomeMemory.Дом дом, net.minecraft.server.level.ServerPlayer игрок) {
      return Math.abs(дом.x() - игрок.getX()) <= 44.0
         && Math.abs(дом.z() - игрок.getZ()) <= 44.0
         && Math.abs(дом.низ() - игрок.getY()) <= 44.0
         && игрок.level().getChunkSource().getChunkNow((int)Math.floor(дом.x()) >> 4, (int)Math.floor(дом.z()) >> 4) != null;
   }

   private static boolean одно(HomeMemory.Дом а, HomeMemory.Дом б) {
      return а != null && б != null ? а.тамЖе(б) && а.ступень() == б.ступень() : а == б;
   }

   private void записать(BoryaEntity who, HomeMemory.Дом было, HomeMemory.Дом стало, long сейчас) {
      if (стало != null) {
         String где = String.format(Locale.ROOT, "%.0f %.0f", стало.x(), стало.z());
         if (было == null) {
            who.diary()
               .write(
                  сейчас,
                  "дом нашёл",
                  стало.ступень().слово,
                  "",
                  1,
                  "",
                  String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * 100.0, стало.ночует() ? ", ты тут ночуешь" : "", где)
               );
         } else if (!было.тамЖе(стало)) {
            who.diary()
               .write(
                  сейчас,
                  "дом переезд",
                  стало.ступень().слово,
                  "",
                  1,
                  "",
                  String.format(Locale.ROOT, "%.0f%%%s, у %s", стало.вероятность() * 100.0, стало.ночует() ? ", ты тут ночуешь" : "", где)
               );
         } else {
            who.diary()
               .write(
                  сейчас,
                  "дом ступень",
                  было.ступень().слово + " → " + стало.ступень().слово,
                  "",
                  1,
                  "",
                  String.format(Locale.ROOT, "%.0f%%, у %s", стало.вероятность() * 100.0, где)
               );
         }
      }
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      tag.putInt("ДомНочей", this.ночей);
      tag.putDouble("ДомДругойX", this.другойX);
      tag.putDouble("ДомДругойZ", this.другойZ);
      tag.putLong("ДомДень", this.день);
      if (this.дом != null) {
         net.minecraft.nbt.CompoundTag д = new net.minecraft.nbt.CompoundTag();
         д.putDouble("x", this.дом.x());
         д.putDouble("z", this.дом.z());
         д.putInt("низ", this.дом.низ());
         д.putInt("верх", this.дом.верх());
         д.put("углыX", new net.minecraft.nbt.IntArrayTag(биты(this.дом.углыX())));
         д.put("углыZ", new net.minecraft.nbt.IntArrayTag(биты(this.дом.углыZ())));
         д.putString("ступень", this.дом.ступень().name());
         д.putDouble("вероятность", this.дом.вероятность());
         д.putBoolean("ночует", this.дом.ночует());
         д.putLong("с", this.дом.с());
         if (this.дом.чей() != null) {
            д.store("чей", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, this.дом.чей());
         }

         tag.put("Дом", д);
      }
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      this.дом = null;
      this.ждёт = null;
      this.ночей = tag.getInt("ДомНочей").orElse(0);
      this.другойX = tag.getDouble("ДомДругойX").orElse(0D);
      this.другойZ = tag.getDouble("ДомДругойZ").orElse(0D);
      this.день = tag.contains("ДомДень") ? tag.getLong("ДомДень").orElse(0L) : -1L;
      if (tag.contains("Дом")) {
         net.minecraft.nbt.CompoundTag д = tag.getCompoundOrEmpty("Дом");

         HomeGuess.Ступень ступень;
         try {
            ступень = HomeGuess.Ступень.valueOf(д.getString("ступень").orElse(""));
         } catch (IllegalArgumentException var5) {
            ступень = HomeGuess.Ступень.ПОСТРОЙКА;
         }

         this.дом = new HomeMemory.Дом(
            д.getDouble("x").orElse(0D),
            д.getDouble("z").orElse(0D),
            д.getInt("низ").orElse(0),
            д.getInt("верх").orElse(0),
            числа(д.getIntArray("углыX").orElse(new int[0])),
            числа(д.getIntArray("углыZ").orElse(new int[0])),
            ступень,
            д.getDouble("вероятность").orElse(0D),
            д.getBoolean("ночует").orElse(false),
            д.getLong("с").orElse(0L),
            д.read("чей", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? д.read("чей", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null
         );
      }
   }

   private static int[] биты(float[] a) {
      int[] b = new int[a.length];

      for (int i = 0; i < a.length; i++) {
         b[i] = Float.floatToIntBits(a[i]);
      }

      return b;
   }

   private static float[] числа(int[] b) {
      float[] a = new float[b.length];

      for (int i = 0; i < b.length; i++) {
         a[i] = Float.intBitsToFloat(b[i]);
      }

      return a;
   }

   static {
      Diary.класс("дом нашёл", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом переезд", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом ступень", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   public record Дом(
      double x, double z, int низ, int верх, float[] углыX, float[] углыZ, HomeGuess.Ступень ступень, double вероятность, boolean ночует, long с, UUID чей
   ) {
      boolean тамЖе(HomeMemory.Дом другой) {
         return другой != null && Math.hypot(this.x - другой.x, this.z - другой.z) <= 3.0;
      }
   }
}

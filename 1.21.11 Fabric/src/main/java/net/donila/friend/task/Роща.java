package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Trees;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2397;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_5712;
import net.minecraft.class_5819;
import net.minecraft.class_7923;
import net.minecraft.class_5712.class_7397;

public final class Роща {
   static final int КЛЕТОК = 5;
   static final int КЛЕТКА = 4;
   static final int СТОРОНА = 20;
   static final double ОТ_ДОМА = 32.0;
   static final double ДО_ДОМА = 64.0;
   public static final double У_ДОМА = 64.0;
   static final int ИДТИ_С = 10;
   static final long СОБРАТЬ_ПОСЛЕ = 1200L;
   static final long ПРОПАДУТ = 6000L;
   static final double ЗА_САЖЕНЦАМИ_ДО = 64.0;
   static final int СРУБЛЕННЫХ = 12;
   static final long ИСКАТЬ_СНОВА = 1200L;
   static final int ПЛОХИХ = 24;
   static final int КАНДИДАТОВ = 400;
   static final int СТАК = 64;
   static final double ТЕБЕ_СЛЫШНО = 16.0;
   static final int СУНДУКИ_ДО = 24;
   static final long ВТОРОЙ_НЕ_ПОЗЖЕ = 4800L;
   static final long ДЕРЖИТ = 60L;
   public static boolean наСтенде = Boolean.getBoolean("mcfriend.grove.stand");
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private class_2338 угол;
   private int[] верх;
   private boolean сажал;
   private boolean досадить;
   private final List<Роща.Срубленное> срубленные = new ArrayList<>();
   private long держитДо = -4611686018427387904L;
   private long искалВ = -4611686018427387904L;
   private Object ответилНа;

   public static boolean выключена() {
      return СТЕНД && !наСтенде;
   }

   public boolean есть() {
      return this.угол != null && this.сажал;
   }

   boolean досадить() {
      return this.досадить;
   }

   void досадить(boolean да) {
      this.досадить = да;
   }

   public Set<String> метки() {
      return Set.of(this.есть() ? "роща есть" : "рощи нет");
   }

   public boolean вРоще(class_2338 p) {
      return this.угол != null
         && p.method_10263() >= this.угол.method_10263()
         && p.method_10263() < this.угол.method_10263() + 20
         && p.method_10260() >= this.угол.method_10260()
         && p.method_10260() < this.угол.method_10260() + 20;
   }

   public boolean своё(Trees.Дерево д) {
      return д != null && !выключена() && this.вРоще(д.низ());
   }

   public boolean гигант(Trees.Дерево д) {
      return д != null && д.гигант() && !this.своё(д);
   }

   public static boolean уДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 64.0;
   }

   public void срубил(class_3218 мир, Trees.Дерево д) {
      if (д != null && !выключена()) {
         long сейчас = мир.method_75260();
         this.срубленные.removeIf(с -> с.низ().equals(д.низ()) || сейчас - с.когда() >= 6000L || с.когда() > сейчас);
         this.срубленные.add(new Роща.Срубленное(д.низ().method_10062(), д.рамка(), сейчас, this.вРоще(д.низ()), 0));

         while (this.срубленные.size() > 12) {
            this.срубленные.remove(0);
         }

         McFriend.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", д.низ().method_23854(), this.вРоще(д.низ()) ? " (в роще)" : "");
      }
   }

   List<Роща.Срубленное> заход(class_3218 мир, BoryaEntity who) {
      long сейчас = мир.method_75260();
      this.срубленные.removeIf(сx -> сейчас - сx.когда() >= 6000L || сx.когда() > сейчас);
      long последняя = Long.MIN_VALUE;
      long раннийВторой = Long.MAX_VALUE;

      for (Роща.Срубленное с : this.срубленные) {
         последняя = Math.max(последняя, с.когда());
         if (с.заходов() > 0) {
            раннийВторой = Math.min(раннийВторой, с.когда());
         }
      }

      boolean первый = последняя != Long.MIN_VALUE && сейчас - последняя >= 1200L;
      boolean второй = раннийВторой != Long.MAX_VALUE && (сейчас - раннийВторой >= 4800L || !this.листваВисит(мир));
      if (второй) {
         this.срубленные.removeIf(сx -> сx.заходов() > 0 && мир.method_8477(сx.низ()) && !саженцыЛежат(мир, сx));
      }

      List<Роща.Срубленное> куда = new ArrayList<>();

      for (Роща.Срубленное сx : this.срубленные) {
         if ((сx.заходов() == 0 ? первый : второй) && мир.method_8477(сx.низ()) && !(Math.sqrt(who.method_5707(class_243.method_24955(сx.низ()))) > 64.0)) {
            куда.add(сx);
         }
      }

      if (куда.stream().noneMatch(сxx -> саженцыЛежат(мир, сxx))) {
         return List.of();
      } else {
         куда.sort(Comparator.comparingDouble(сxx -> who.method_5707(class_243.method_24955(сxx.низ()))));
         return куда;
      }
   }

   private boolean листваВисит(class_3218 мир) {
      for (Роща.Срубленное с : this.срубленные) {
         if (с.заходов() != 0 && мир.method_8477(с.низ())) {
            class_238 р = с.рамка();

            for (class_2338 p : class_2338.method_10094(
               class_3532.method_15357(р.field_1323),
               class_3532.method_15357(р.field_1322),
               class_3532.method_15357(р.field_1321),
               class_3532.method_15384(р.field_1320) - 1,
               class_3532.method_15384(р.field_1325) - 1,
               class_3532.method_15384(р.field_1324) - 1
            )) {
               class_2680 s = мир.method_8320(p);
               if (s.method_26204() instanceof class_2397
                  && !(Boolean)s.method_11654(class_2397.field_11200)
                  && (Integer)s.method_11654(class_2397.field_11199) >= 7) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   static List<class_1542> лежит(class_3218 мир, Роща.Срубленное с) {
      return мир.method_8390(
         class_1542.class,
         с.рамка(),
         e -> e.method_5805() && Wood.упавшееСДерева(e.method_6983()) && !(e.method_24921() instanceof class_1657) && наЗемле(мир, e, с)
      );
   }

   private static boolean наЗемле(class_3218 мир, class_1542 e, Роща.Срубленное с) {
      if (e.method_23318() > с.низ().method_10264() + 1.5) {
         return false;
      } else {
         class_2338 под = class_2338.method_49637(e.method_23317(), e.method_23318() - 0.2, e.method_23321());
         return !мир.method_8320(под).method_26164(class_3481.field_15503);
      }
   }

   static boolean саженцыЛежат(class_3218 мир, Роща.Срубленное с) {
      return лежит(мир, с).stream().anyMatch(e -> e.method_6983().method_31573(class_3489.field_15528));
   }

   void собрал(List<Роща.Срубленное> какие) {
      for (Роща.Срубленное с : какие) {
         int i = this.срубленные.indexOf(с);
         if (i >= 0) {
            if (с.заходов() == 0) {
               this.срубленные.set(i, new Роща.Срубленное(с.низ(), с.рамка(), с.когда(), с.вРоще(), 1));
            } else {
               this.срубленные.remove(i);
            }
         }
      }
   }

   public boolean держит(long сейчас) {
      return сейчас < this.держитДо;
   }

   void держать(long сейчас) {
      this.держитДо = сейчас + 60L;
   }

   void отпустить() {
      this.держитДо = -4611686018427387904L;
   }

   boolean пораСажать(class_3218 мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && можноИдти(мир, who)) {
         int есть = вСундуках(мир, дом) + вМешке(who);
         return есть >= 10 || this.досадить && есть > 0 ? this.место(мир, who) && !льёт(мир, this.середина()) && this.надо(мир) > 0 : false;
      } else {
         return false;
      }
   }

   boolean досадитьЕщё(class_3218 мир) {
      return this.досадить && this.угол != null && this.надо(мир) > 0;
   }

   boolean рядом(BoryaEntity who) {
      if (who.запасБлоков().уСвоегоДома(who)) {
         return true;
      } else {
         class_2338 ц = this.угол == null ? null : this.середина();
         return ц != null && Math.hypot(who.method_23317() - (ц.method_10263() + 0.5), who.method_23321() - (ц.method_10260() + 0.5)) <= 20.0;
      }
   }

   static int клетокВМешке(BoryaEntity who) {
      int тёмных = Box.count(who.bag(), s -> s.method_31574(class_1802.field_17540));
      return вМешке(who) - тёмных + тёмных / 4;
   }

   static List<class_2338> сундуки(class_3218 мир, HomeMemory.Дом дом) {
      List<class_2338> все = new ArrayList<>();
      int cx = class_3532.method_15357(дом.x());
      int cz = class_3532.method_15357(дом.z());

      for (class_2338 p : class_2338.method_10094(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
         if (мир.method_8477(p)) {
            class_2680 s = мир.method_8320(p);
            if (s.method_26204() instanceof class_2281
               && !Box.trapped(мир, p)
               && BoryaBed.вДоме(дом, p)
               && (!s.method_28498(class_2281.field_10770) || s.method_11654(class_2281.field_10770) != class_2745.field_12574)
               && Box.at(мир, p) != null) {
               все.add(p.method_10062());
            }
         }
      }

      return все;
   }

   static boolean саженец(class_1799 s) {
      return !s.method_7960() && s.method_31573(class_3489.field_15528) && s.method_7909() instanceof class_1747;
   }

   static int вСундуках(class_3218 мир, HomeMemory.Дом дом) {
      int n = 0;

      for (class_2338 p : сундуки(мир, дом)) {
         n += Box.count(Box.at(мир, p), Роща::саженец);
      }

      return n;
   }

   static int вМешке(BoryaEntity who) {
      return Box.count(who.bag(), Роща::саженец);
   }

   static boolean местоЕсть(class_1263 ящик) {
      if (ящик == null) {
         return false;
      } else {
         for (int i = 0; i < ящик.method_5439(); i++) {
            class_1799 s = ящик.method_5438(i);
            if (s.method_7960() || саженец(s) && s.method_7947() < s.method_7914()) {
               return true;
            }
         }

         return false;
      }
   }

   static class_2338 сундукСМестом(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
      class_2338 ближе = null;
      double даль = Double.MAX_VALUE;

      for (class_2338 p : сундуки(мир, дом)) {
         double d = who.method_5707(class_243.method_24953(p));
         if (d < даль && местоЕсть(Box.at(мир, p))) {
            ближе = p;
            даль = d;
         }
      }

      return ближе;
   }

   static class_2338 сундукССаженцами(class_3218 мир, HomeMemory.Дом дом) {
      class_2338 лучше = null;
      int больше = 0;

      for (class_2338 p : сундуки(мир, дом)) {
         int n = Box.count(Box.at(мир, p), Роща::саженец);
         if (n > больше) {
            лучше = p;
            больше = n;
         }
      }

      return лучше;
   }

   static int взять(BoryaEntity who, class_1263 ящик, int клеток) {
      int взял = 0;
      int осталось = клеток;

      for (int i = 0; i < ящик.method_5439() && осталось > 0; i++) {
         class_1799 s = ящик.method_5438(i);
         if (саженец(s)) {
            class_1792 что = s.method_7909();
            int надо = что == class_1802.field_17540 ? Math.min(s.method_7947() / 4, осталось) * 4 : Math.min(s.method_7947(), осталось);
            if (надо > 0) {
               int n = Box.move(ящик, who.bag(), x -> x.method_31574(что), надо);
               взял += n;
               осталось -= что == class_1802.field_17540 ? n / 4 : n;
            }
         }
      }

      ящик.method_5431();
      who.bag().method_5431();
      return взял;
   }

   boolean место(class_3218 мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         if (this.угол != null) {
            double от = ЗапасБлоков.отКраяДома(дом, this.угол.method_10263() + 10.0, this.угол.method_10260() + 10.0);
            if (от > 32.0 && от <= 104.0) {
               return true;
            }

            McFriend.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", Math.round(от));
            this.угол = null;
            this.верх = null;
            this.сажал = false;
            this.досадить = false;
         }

         long сейчас = мир.method_75260();
         if (сейчас - this.искалВ < 1200L) {
            return false;
         } else {
            this.искалВ = сейчас;
            return this.найти(мир, who, дом);
         }
      }
   }

   private boolean найти(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
      double minX = дом.x();
      double maxX = дом.x();
      double minZ = дом.z();
      double maxZ = дом.z();

      for (float x : дом.углыX()) {
         minX = Math.min(minX, (double)x);
         maxX = Math.max(maxX, (double)x);
      }

      for (float z : дом.углыZ()) {
         minZ = Math.min(minZ, (double)z);
         maxZ = Math.max(maxZ, (double)z);
      }

      List<double[]> кандидаты = new ArrayList<>();

      for (int x = class_3532.method_15357(minX - 64.0 - 20.0); x <= class_3532.method_15384(maxX + 64.0); x += 4) {
         for (int z = class_3532.method_15357(minZ - 64.0 - 20.0); z <= class_3532.method_15384(maxZ + 64.0); z += 4) {
            double ц = ЗапасБлоков.отКраяДома(дом, x + 10.0, z + 10.0);
            if (!(ц > 64.0)
               && !(ЗапасБлоков.отКраяДома(дом, x, z) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x + 20, z) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x, z + 20) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x + 20, z + 20) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x + 10.0, z) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x + 10.0, z + 20) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x, z + 10.0) < 32.0)
               && !(ЗапасБлоков.отКраяДома(дом, x + 20, z + 10.0) < 32.0)) {
               кандидаты.add(new double[]{x, z, ц});
            }
         }
      }

      кандидаты.sort((a, b) -> Double.compare(a[2], b[2]));
      ЗапасБлоков.Яма яма = who.запасБлоков().место();
      int проверено = 0;

      for (double[] к : кандидаты) {
         if (проверено++ >= 400) {
            break;
         }

         int x = (int)к[0];
         int zx = (int)к[1];
         if (яма == null
            || яма.центр.method_10263() <= x - 12
            || яма.центр.method_10263() >= x + 20 + 12
            || яма.центр.method_10260() <= zx - 12
            || яма.центр.method_10260() >= zx + 20 + 12) {
            int[] высоты = снять(мир, x, zx);
            if (высоты != null) {
               this.угол = new class_2338(x, высоты[0], zx);
               this.верх = высоты;
               this.сажал = false;
               McFriend.LOGGER
                  .info(
                     "Боря: роща — место {} … {}, середина в {} блоках от края дома",
                     new Object[]{
                        this.угол.method_23854(), new class_2338(x + 20 - 1, высоты[высоты.length - 1], zx + 20 - 1).method_23854(), Math.round(к[2])
                     }
                  );
               return true;
            }
         }
      }

      McFriend.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", кандидаты.size(), Math.min(проверено, кандидаты.size()));
      return false;
   }

   private static int[] снять(class_3218 мир, int x0, int z0) {
      for (int i = 0; i < 5; i++) {
         for (int j = 0; j < 5; j++) {
            if (!столбГоден(мир, x0 + i * 4 + 1, z0 + j * 4 + 1)) {
               return null;
            }
         }
      }

      int[] верх = new int[400];
      int плохих = 0;
      int низ = Integer.MAX_VALUE;
      int выс = Integer.MIN_VALUE;

      for (int dx = 0; dx < 20; dx++) {
         for (int dz = 0; dz < 20; dz++) {
            int x = x0 + dx;
            int z = z0 + dz;
            if (!мир.method_8477(new class_2338(x, 0, z))) {
               return null;
            }

            int y = ЗапасБлоков.Яма.верхСтолба(мир, x, z);
            верх[dx * 20 + dz] = y;
            if (!столбГоден(мир, x, z)) {
               if (++плохих > 24) {
                  return null;
               }
            } else {
               низ = Math.min(низ, y);
               выс = Math.max(выс, y);
            }
         }
      }

      class_2338 ц = new class_2338(x0 + 10, (низ + выс) / 2, z0 + 10);
      if (Placed.of(мир).естьРядом(ц, 16)) {
         return null;
      } else {
         for (class_2338 p : class_2338.method_10094(x0 - 4, низ - 1, z0 - 4, x0 + 20 + 3, выс + 1, z0 + 20 + 3)) {
            if (мир.method_8320(p).method_27852(class_2246.field_10362)) {
               return null;
            }
         }

         return верх;
      }
   }

   private static boolean столбГоден(class_3218 мир, int x, int z) {
      if (!мир.method_8477(new class_2338(x, 0, z))) {
         return false;
      } else {
         class_2338 земля = new class_2338(x, ЗапасБлоков.Яма.верхСтолба(мир, x, z), z);
         if (!ЗапасБлоков.Яма.земля(мир.method_8320(земля))) {
            return false;
         } else {
            class_2338 над = земля.method_10084();
            return ЗапасБлоков.Яма.сверхуМожно(мир.method_8320(над)) && мир.method_8316(над).method_15769() && мир.method_8311(над.method_10084());
         }
      }
   }

   private int верх(int x, int z) {
      return this.верх[(x - this.угол.method_10263()) * 20 + z - this.угол.method_10260()];
   }

   class_2338 середина() {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.method_10263() + 10;
         int z = this.угол.method_10260() + 10;
         return new class_2338(x, this.верх(x, z) + 1, z);
      }
   }

   Роща.Клетка клетка(class_3218 мир, int i, int j) {
      for (int dx = 0; dx < 4; dx++) {
         for (int dz = 0; dz < 4; dz++) {
            int x = this.угол.method_10263() + i * 4 + dx;
            int z = this.угол.method_10260() + j * 4 + dz;
            class_2338 над = new class_2338(x, this.верх(x, z) + 1, z);
            if (!мир.method_8477(над)) {
               return Роща.Клетка.НЕЛЬЗЯ;
            }

            class_2680 s = мир.method_8320(над);
            if (s.method_26164(class_3481.field_15462) || s.method_27852(class_2246.field_37544) || s.method_26164(class_3481.field_15475)) {
               return Роща.Клетка.ЗАНЯТО;
            }
         }
      }

      return Роща.Клетка.ПУСТО;
   }

   int надо(class_3218 мир) {
      if (this.угол == null) {
         return 25;
      } else {
         int n = 0;

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
               if (this.клетка(мир, i, j) == Роща.Клетка.ПУСТО) {
                  n++;
               }
            }
         }

         return n;
      }
   }

   List<Роща.Лунка> план(class_3218 мир, BoryaEntity who, class_5819 случай) {
      List<Роща.Лунка> план = new ArrayList<>();
      if (this.угол == null) {
         return план;
      } else {
         List<int[]> свободные = new ArrayList<>();

         for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
               if (this.клетка(мир, i, j) == Роща.Клетка.ПУСТО) {
                  свободные.add(new int[]{i, j});
               }
            }
         }

         перемешать(свободные, случай);
         List<class_1792> одиночки = new ArrayList<>();
         int тёмных = 0;
         class_1263 мешок = who.bag();

         for (int k = 0; k < мешок.method_5439(); k++) {
            class_1799 s = мешок.method_5438(k);
            if (саженец(s)) {
               if (s.method_31574(class_1802.field_17540)) {
                  тёмных += s.method_7947();
               } else {
                  for (int c = 0; c < s.method_7947(); c++) {
                     одиночки.add(s.method_7909());
                  }
               }
            }
         }

         перемешать(одиночки, случай);
         int квадратов = тёмных / 4;
         List<int[]> тёмныеКлетки = new ArrayList<>();

         for (int[] к : свободные) {
            if (квадратов == 0 && одиночки.isEmpty()) {
               break;
            }

            if (квадратов > 0
               && (одиночки.isEmpty() || случай.method_43048(квадратов + одиночки.size()) < квадратов)
               && !this.тёмныйРядом(мир, к[0], к[1], тёмныеКлетки)) {
               class_2338 p = this.лунка(мир, к[0], к[1], true, class_2246.field_10160.method_9564(), случай);
               if (p != null) {
                  план.add(new Роща.Лунка(List.of(p, p.method_10078(), p.method_10072(), p.method_10072().method_10078()), class_1802.field_17540));
                  тёмныеКлетки.add(к);
                  квадратов--;
                  continue;
               }
            }

            if (!одиночки.isEmpty()) {
               class_1792 что = одиночки.get(одиночки.size() - 1);
               class_2338 p = this.лунка(мир, к[0], к[1], false, ((class_1747)что).method_7711().method_9564(), случай);
               if (p != null) {
                  план.add(new Роща.Лунка(List.of(p), что));
                  одиночки.remove(одиночки.size() - 1);
               }
            }
         }

         return план;
      }
   }

   private boolean тёмныйРядом(class_3218 мир, int i, int j, List<int[]> вПлане) {
      for (int[] к : вПлане) {
         if (Math.abs(к[0] - i) <= 1 && Math.abs(к[1] - j) <= 1) {
            return true;
         }
      }

      for (int di = -1; di <= 1; di++) {
         for (int dj = -1; dj <= 1; dj++) {
            int ci = i + di;
            int cj = j + dj;
            if ((di != 0 || dj != 0) && ci >= 0 && cj >= 0 && ci < 5 && cj < 5) {
               for (int dx = 0; dx < 4; dx++) {
                  for (int dz = 0; dz < 4; dz++) {
                     int x = this.угол.method_10263() + ci * 4 + dx;
                     int z = this.угол.method_10260() + cj * 4 + dz;
                     class_2680 s = мир.method_8320(new class_2338(x, this.верх(x, z) + 1, z));
                     if (s.method_27852(class_2246.field_10160) || s.method_27852(class_2246.field_10010)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private class_2338 лунка(class_3218 мир, int i, int j, boolean квадрат, class_2680 саженец, class_5819 случай) {
      List<int[]> сдвиги = new ArrayList<>(квадрат ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
      перемешать(сдвиги, случай);
      Iterator var8 = сдвиги.iterator();

      class_2338 p;
      while (true) {
         if (!var8.hasNext()) {
            return null;
         }

         int[] с = (int[])var8.next();
         int x = this.угол.method_10263() + i * 4 + с[0];
         int z = this.угол.method_10260() + j * 4 + с[1];
         p = new class_2338(x, this.верх(x, z) + 1, z);
         if (годно(мир, p, саженец)) {
            if (!квадрат) {
               break;
            }

            boolean все = true;

            for (class_2338 q : List.of(p.method_10078(), p.method_10072(), p.method_10072().method_10078())) {
               if (this.верх(q.method_10263(), q.method_10260()) + 1 != p.method_10264() || !годно(мир, q, саженец)) {
                  все = false;
                  break;
               }
            }

            if (все) {
               break;
            }
         }
      }

      return p;
   }

   static boolean годно(class_3218 мир, class_2338 p, class_2680 саженец) {
      return мир.method_8477(p)
         && ЗапасБлоков.Яма.сверхуМожно(мир.method_8320(p))
         && мир.method_8316(p).method_15769()
         && саженец.method_26184(мир, p)
         && мир.method_8320(p.method_10084()).method_26220(мир, p.method_10084()).method_1110();
   }

   boolean посадить(class_3218 мир, BoryaEntity who, Роща.Лунка л) {
      class_2680 s = ((class_1747)л.что()).method_7711().method_9564();

      for (class_2338 p : л.где()) {
         if (!годно(мир, p, s)) {
            return false;
         }
      }

      if (Box.count(who.bag(), x -> x.method_31574(л.что())) < л.где().size()) {
         return false;
      } else {
         Toss.take(who.bag(), new class_1799(л.что()), л.где().size());
         who.bag().method_5431();

         for (class_2338 px : л.где()) {
            мир.method_8652(px, s, 3);
            мир.method_43276(class_5712.field_28164, px, class_7397.method_43286(who, s));
         }

         мир.method_8396(null, л.где().get(0), s.method_26231().method_10598(), class_3419.field_15245, 1.0F, 0.8F);
         who.method_6104(class_1268.field_5808);
         Gaze.глазами(who, class_243.method_24953((class_2382)л.где().get(0)));
         this.сажал = true;
         McFriend.LOGGER.info("Боря: роща — посадил {} в {}", class_7923.field_41178.method_10221(л.что()).method_12832(), л.где().get(0).method_23854());
         return true;
      }
   }

   private static <T> void перемешать(List<T> что, class_5819 случай) {
      for (int i = что.size() - 1; i > 0; i--) {
         int j = случай.method_43048(i + 1);
         T t = что.get(i);
         что.set(i, что.get(j));
         что.set(j, t);
      }
   }

   public void тик(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир && who.field_6012 % 5 == 0 && !выключена()) {
         BoryaEntity.Подобрал п = who.подобрал();
         if (п != null && п != this.ответилНа) {
            this.ответилНа = п;
            if (п.от() != null && саженец(п.что())) {
               HomeMemory.Дом дом = who.дом().дом();
               if (дом != null) {
                  int было = вМешке(who) - п.что().method_7947() + вСундуках(мир, дом);
                  int надо = this.надо(мир);
                  if (было < надо) {
                     who.ответить(Lines.САЖЕНЦЫ_СПАСИБО, п.от(), this.метки());
                  } else if (было >= надо + 64) {
                     who.ответить(Lines.САЖЕНЦЫ_МНОГО, п.от(), this.метки());
                  }
               }
            }
         }
      }
   }

   static boolean свободен(BoryaEntity who) {
      if (!выключена() && !who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке()) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle;
      } else {
         return false;
      }
   }

   static boolean можноИдти(class_3218 мир, BoryaEntity who) {
      return ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= 5.0;
   }

   static boolean пораБросить(class_3218 мир, BoryaEntity who) {
      return ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0;
   }

   static boolean льёт(class_3218 мир, class_2338 где) {
      return где != null && мир.method_8419() && мир.method_8520(где.method_10086(2));
   }

   static boolean тыРядом(BoryaEntity who) {
      class_1657 ты = who.method_73183().method_18460(who, 16.0);
      return ты != null && !ты.method_7325();
   }

   public void сохранить(class_2487 tag) {
      if (this.угол != null && this.верх != null) {
         tag.method_10544("РощаУгол", this.угол.method_10063());
         tag.method_10539("РощаВерх", this.верх);
      }

      tag.method_10556("РощаСажал", this.сажал);
      tag.method_10556("РощаДосадить", this.досадить);
      class_2499 список = new class_2499();

      for (Роща.Срубленное с : this.срубленные) {
         class_2487 t = new class_2487();
         t.method_10544("Низ", с.низ().method_10063());
         t.method_10544("Когда", с.когда());
         t.method_10556("ВРоще", с.вРоще());
         t.method_10569("Заходов", с.заходов());
         class_238 р = с.рамка();
         t.method_10549("X0", р.field_1323);
         t.method_10549("Y0", р.field_1322);
         t.method_10549("Z0", р.field_1321);
         t.method_10549("X1", р.field_1320);
         t.method_10549("Y1", р.field_1325);
         t.method_10549("Z1", р.field_1324);
         список.add(t);
      }

      tag.method_10566("РощаСрубленные", список);
   }

   public void прочитать(class_2487 tag, long сейчас) {
      this.угол = null;
      this.верх = null;
      if (tag.method_10545("РощаУгол") && tag.method_10545("РощаВерх")) {
         int[] в = tag.method_10561("РощаВерх").orElse(new int[0]);
         if (в.length == 400) {
            this.угол = class_2338.method_10092(tag.method_10537("РощаУгол").orElse(0L));
            this.верх = в;
         }
      }

      this.сажал = tag.method_10577("РощаСажал").orElse(false);
      this.досадить = tag.method_10577("РощаДосадить").orElse(false);
      this.срубленные.clear();
      class_2499 список = tag.method_68569("РощаСрубленные");

      for (int i = 0; i < список.size(); i++) {
         class_2487 t = список.method_68582(i);
         class_238 р = new class_238(
            t.method_10574("X0").orElse(0D), t.method_10574("Y0").orElse(0D), t.method_10574("Z0").orElse(0D), t.method_10574("X1").orElse(0D), t.method_10574("Y1").orElse(0D), t.method_10574("Z1").orElse(0D)
         );
         this.срубленные
            .add(
               new Роща.Срубленное(
                  class_2338.method_10092(t.method_10537("Низ").orElse(0L)),
                  р,
                  Math.min(t.method_10537("Когда").orElse(0L), сейчас),
                  t.method_10577("ВРоще").orElse(false),
                  t.method_10550("Заходов").orElse(0)
               )
            );
      }
   }

   public void поставитьДляПроверки(class_3218 мир, class_2338 угол, boolean сажал) {
      int[] в = new int[400];

      for (int dx = 0; dx < 20; dx++) {
         for (int dz = 0; dz < 20; dz++) {
            в[dx * 20 + dz] = ЗапасБлоков.Яма.верхСтолба(мир, угол.method_10263() + dx, угол.method_10260() + dz);
         }
      }

      this.угол = new class_2338(угол.method_10263(), в[0], угол.method_10260());
      this.верх = в;
      this.сажал = сажал;
   }

   public void срубленоДляПроверки(class_3218 мир, class_2338 низ) {
      class_238 рамка = new class_238(низ).method_1012(0.0, 6.0, 0.0).method_1009(4.0, 3.0, 4.0);
      this.срубленные.add(new Роща.Срубленное(низ.method_10062(), рамка, мир.method_75260() - 1200L, this.вРоще(низ), 0));
   }

   public class_2338 клеткаДляПроверки(int i, int j) {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.method_10263() + i * 4;
         int z = this.угол.method_10260() + j * 4;
         return new class_2338(x, this.верх(x, z) + 1, z);
      }
   }

   public class_2338 угол() {
      return this.угол;
   }

   public boolean найтиДляПроверки(class_3218 мир, BoryaEntity who) {
      this.искалВ = -4611686018427387904L;
      return this.место(мир, who);
   }

   public static int сторона() {
      return 20;
   }

   public String дляОтметки(class_3218 мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      long искал = мир.method_75260() - this.искалВ;
      String поиск = this.угол != null
         ? ""
         : (this.искалВ <= -2305843009213693952L ? ", место ещё не искал" : ", места нет (искал " + искал / 20L + " с назад)");
      return this.кратко()
         + поиск
         + "; саженцев в сундуках дома "
         + (дом == null ? "— (дома нет)" : вСундуках(мир, дом))
         + ", с собой "
         + вМешке(who)
         + (выключена() ? "; роща выключена (стенд)" : "");
   }

   public String кратко() {
      return this.угол == null
         ? "рощи нет"
         : "роща " + this.угол.method_23854() + (this.сажал ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.срубленные.size();
   }

   static enum Клетка {
      ПУСТО,
      ЗАНЯТО,
      НЕЛЬЗЯ;
   }

   record Лунка(List<class_2338> где, class_1792 что) {
   }

   record Срубленное(class_2338 низ, class_238 рамка, long когда, boolean вРоще, int заходов) {
   }
}

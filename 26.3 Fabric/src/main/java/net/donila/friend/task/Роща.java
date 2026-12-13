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
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.gameevent.GameEvent.Context;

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
   private net.minecraft.core.BlockPos угол;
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

   public boolean вРоще(net.minecraft.core.BlockPos p) {
      return this.угол != null
         && p.getX() >= this.угол.getX()
         && p.getX() < this.угол.getX() + 20
         && p.getZ() >= this.угол.getZ()
         && p.getZ() < this.угол.getZ() + 20;
   }

   public boolean своё(Trees.Дерево д) {
      return д != null && !выключена() && this.вРоще(д.низ());
   }

   public boolean гигант(Trees.Дерево д) {
      return д != null && д.гигант() && !this.своё(д);
   }

   public static boolean уДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && ЗапасБлоков.отКраяДома(дом, who.getX(), who.getZ()) <= 64.0;
   }

   public void срубил(net.minecraft.server.level.ServerLevel мир, Trees.Дерево д) {
      if (д != null && !выключена()) {
         long сейчас = мир.getGameTime();
         this.срубленные.removeIf(с -> с.низ().equals(д.низ()) || сейчас - с.когда() >= 6000L || с.когда() > сейчас);
         this.срубленные.add(new Роща.Срубленное(д.низ().immutable(), д.рамка(), сейчас, this.вРоще(д.низ()), 0));

         while (this.срубленные.size() > 12) {
            this.срубленные.remove(0);
         }

         McFriend.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", д.низ().toShortString(), this.вРоще(д.низ()) ? " (в роще)" : "");
      }
   }

   List<Роща.Срубленное> заход(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      long сейчас = мир.getGameTime();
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
         this.срубленные.removeIf(сx -> сx.заходов() > 0 && мир.isLoaded(сx.низ()) && !саженцыЛежат(мир, сx));
      }

      List<Роща.Срубленное> куда = new ArrayList<>();

      for (Роща.Срубленное сx : this.срубленные) {
         if ((сx.заходов() == 0 ? первый : второй) && мир.isLoaded(сx.низ()) && !(Math.sqrt(who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(сx.низ()))) > 64.0)) {
            куда.add(сx);
         }
      }

      if (куда.stream().noneMatch(сxx -> саженцыЛежат(мир, сxx))) {
         return List.of();
      } else {
         куда.sort(Comparator.comparingDouble(сxx -> who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(сxx.низ()))));
         return куда;
      }
   }

   private boolean листваВисит(net.minecraft.server.level.ServerLevel мир) {
      for (Роща.Срубленное с : this.срубленные) {
         if (с.заходов() != 0 && мир.isLoaded(с.низ())) {
            net.minecraft.world.phys.AABB р = с.рамка();

            for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(
               net.minecraft.util.Mth.floor(р.minX),
               net.minecraft.util.Mth.floor(р.minY),
               net.minecraft.util.Mth.floor(р.minZ),
               net.minecraft.util.Mth.ceil(р.maxX) - 1,
               net.minecraft.util.Mth.ceil(р.maxY) - 1,
               net.minecraft.util.Mth.ceil(р.maxZ) - 1
            )) {
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
               if (s.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock
                  && !(Boolean)s.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT)
                  && (Integer)s.getValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE) >= 7) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   static List<net.minecraft.world.entity.item.ItemEntity> лежит(net.minecraft.server.level.ServerLevel мир, Роща.Срубленное с) {
      return мир.getEntitiesOfClass(
         net.minecraft.world.entity.item.ItemEntity.class,
         с.рамка(),
         e -> e.isAlive() && Wood.упавшееСДерева(e.getItem()) && !(e.getOwner() instanceof net.minecraft.world.entity.player.Player) && наЗемле(мир, e, с)
      );
   }

   private static boolean наЗемле(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.item.ItemEntity e, Роща.Срубленное с) {
      if (e.getY() > с.низ().getY() + 1.5) {
         return false;
      } else {
         net.minecraft.core.BlockPos под = net.minecraft.core.BlockPos.containing(e.getX(), e.getY() - 0.2, e.getZ());
         return !мир.getBlockState(под).is(net.minecraft.tags.BlockTags.LEAVES);
      }
   }

   static boolean саженцыЛежат(net.minecraft.server.level.ServerLevel мир, Роща.Срубленное с) {
      return лежит(мир, с).stream().anyMatch(e -> e.getItem().is(net.minecraft.tags.ItemTags.SAPLINGS));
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

   boolean пораСажать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && можноИдти(мир, who)) {
         int есть = вСундуках(мир, дом) + вМешке(who);
         return есть >= 10 || this.досадить && есть > 0 ? this.место(мир, who) && !льёт(мир, this.середина()) && this.надо(мир) > 0 : false;
      } else {
         return false;
      }
   }

   boolean досадитьЕщё(net.minecraft.server.level.ServerLevel мир) {
      return this.досадить && this.угол != null && this.надо(мир) > 0;
   }

   boolean рядом(BoryaEntity who) {
      if (who.запасБлоков().уСвоегоДома(who)) {
         return true;
      } else {
         net.minecraft.core.BlockPos ц = this.угол == null ? null : this.середина();
         return ц != null && Math.hypot(who.getX() - (ц.getX() + 0.5), who.getZ() - (ц.getZ() + 0.5)) <= 20.0;
      }
   }

   static int клетокВМешке(BoryaEntity who) {
      int тёмных = Box.count(who.bag(), s -> s.is(net.minecraft.world.item.Items.DARK_OAK_SAPLING));
      return вМешке(who) - тёмных + тёмных / 4;
   }

   static List<net.minecraft.core.BlockPos> сундуки(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом) {
      List<net.minecraft.core.BlockPos> все = new ArrayList<>();
      int cx = net.minecraft.util.Mth.floor(дом.x());
      int cz = net.minecraft.util.Mth.floor(дом.z());

      for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(cx - 24, дом.низ() - 1, cz - 24, cx + 24, дом.верх() + 1, cz + 24)) {
         if (мир.isLoaded(p)) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
            if (s.getBlock() instanceof net.minecraft.world.level.block.ChestBlock
               && !Box.trapped(мир, p)
               && BoryaBed.вДоме(дом, p)
               && (!s.hasProperty(net.minecraft.world.level.block.ChestBlock.TYPE) || s.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.LEFT)
               && Box.at(мир, p) != null) {
               все.add(p.immutable());
            }
         }
      }

      return все;
   }

   static boolean саженец(net.minecraft.world.item.ItemStack s) {
      return !s.isEmpty() && s.is(net.minecraft.tags.ItemTags.SAPLINGS) && s.getItem() instanceof net.minecraft.world.item.BlockItem;
   }

   static int вСундуках(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом) {
      int n = 0;

      for (net.minecraft.core.BlockPos p : сундуки(мир, дом)) {
         n += Box.count(Box.at(мир, p), Роща::саженец);
      }

      return n;
   }

   static int вМешке(BoryaEntity who) {
      return Box.count(who.bag(), Роща::саженец);
   }

   static boolean местоЕсть(net.minecraft.world.Container ящик) {
      if (ящик == null) {
         return false;
      } else {
         for (int i = 0; i < ящик.getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack s = ящик.getItem(i);
            if (s.isEmpty() || саженец(s) && s.getCount() < s.getMaxStackSize()) {
               return true;
            }
         }

         return false;
      }
   }

   static net.minecraft.core.BlockPos сундукСМестом(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом) {
      net.minecraft.core.BlockPos ближе = null;
      double даль = Double.MAX_VALUE;

      for (net.minecraft.core.BlockPos p : сундуки(мир, дом)) {
         double d = who.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(p));
         if (d < даль && местоЕсть(Box.at(мир, p))) {
            ближе = p;
            даль = d;
         }
      }

      return ближе;
   }

   static net.minecraft.core.BlockPos сундукССаженцами(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом) {
      net.minecraft.core.BlockPos лучше = null;
      int больше = 0;

      for (net.minecraft.core.BlockPos p : сундуки(мир, дом)) {
         int n = Box.count(Box.at(мир, p), Роща::саженец);
         if (n > больше) {
            лучше = p;
            больше = n;
         }
      }

      return лучше;
   }

   static int взять(BoryaEntity who, net.minecraft.world.Container ящик, int клеток) {
      int взял = 0;
      int осталось = клеток;

      for (int i = 0; i < ящик.getContainerSize() && осталось > 0; i++) {
         net.minecraft.world.item.ItemStack s = ящик.getItem(i);
         if (саженец(s)) {
            net.minecraft.world.item.Item что = s.getItem();
            int надо = что == net.minecraft.world.item.Items.DARK_OAK_SAPLING ? Math.min(s.getCount() / 4, осталось) * 4 : Math.min(s.getCount(), осталось);
            if (надо > 0) {
               int n = Box.move(ящик, who.bag(), x -> x.is(что), надо);
               взял += n;
               осталось -= что == net.minecraft.world.item.Items.DARK_OAK_SAPLING ? n / 4 : n;
            }
         }
      }

      ящик.setChanged();
      who.bag().setChanged();
      return взял;
   }

   boolean место(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         if (this.угол != null) {
            double от = ЗапасБлоков.отКраяДома(дом, this.угол.getX() + 10.0, this.угол.getZ() + 10.0);
            if (от > 32.0 && от <= 104.0) {
               return true;
            }

            McFriend.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", Math.round(от));
            this.угол = null;
            this.верх = null;
            this.сажал = false;
            this.досадить = false;
         }

         long сейчас = мир.getGameTime();
         if (сейчас - this.искалВ < 1200L) {
            return false;
         } else {
            this.искалВ = сейчас;
            return this.найти(мир, who, дом);
         }
      }
   }

   private boolean найти(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом) {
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

      for (int x = net.minecraft.util.Mth.floor(minX - 64.0 - 20.0); x <= net.minecraft.util.Mth.ceil(maxX + 64.0); x += 4) {
         for (int z = net.minecraft.util.Mth.floor(minZ - 64.0 - 20.0); z <= net.minecraft.util.Mth.ceil(maxZ + 64.0); z += 4) {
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
            || яма.центр.getX() <= x - 12
            || яма.центр.getX() >= x + 20 + 12
            || яма.центр.getZ() <= zx - 12
            || яма.центр.getZ() >= zx + 20 + 12) {
            int[] высоты = снять(мир, x, zx);
            if (высоты != null) {
               this.угол = new net.minecraft.core.BlockPos(x, высоты[0], zx);
               this.верх = высоты;
               this.сажал = false;
               McFriend.LOGGER
                  .info(
                     "Боря: роща — место {} … {}, середина в {} блоках от края дома",
                     new Object[]{
                        this.угол.toShortString(), new net.minecraft.core.BlockPos(x + 20 - 1, высоты[высоты.length - 1], zx + 20 - 1).toShortString(), Math.round(к[2])
                     }
                  );
               return true;
            }
         }
      }

      McFriend.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", кандидаты.size(), Math.min(проверено, кандидаты.size()));
      return false;
   }

   private static int[] снять(net.minecraft.server.level.ServerLevel мир, int x0, int z0) {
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
            if (!мир.isLoaded(new net.minecraft.core.BlockPos(x, 0, z))) {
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

      net.minecraft.core.BlockPos ц = new net.minecraft.core.BlockPos(x0 + 10, (низ + выс) / 2, z0 + 10);
      if (Placed.of(мир).естьРядом(ц, 16)) {
         return null;
      } else {
         for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(x0 - 4, низ - 1, z0 - 4, x0 + 20 + 3, выс + 1, z0 + 20 + 3)) {
            if (мир.getBlockState(p).is(net.minecraft.world.level.block.Blocks.FARMLAND)) {
               return null;
            }
         }

         return верх;
      }
   }

   private static boolean столбГоден(net.minecraft.server.level.ServerLevel мир, int x, int z) {
      if (!мир.isLoaded(new net.minecraft.core.BlockPos(x, 0, z))) {
         return false;
      } else {
         net.minecraft.core.BlockPos земля = new net.minecraft.core.BlockPos(x, ЗапасБлоков.Яма.верхСтолба(мир, x, z), z);
         if (!ЗапасБлоков.Яма.земля(мир.getBlockState(земля))) {
            return false;
         } else {
            net.minecraft.core.BlockPos над = земля.above();
            return ЗапасБлоков.Яма.сверхуМожно(мир.getBlockState(над)) && мир.getFluidState(над).isEmpty() && мир.canSeeSky(над.above());
         }
      }
   }

   private int верх(int x, int z) {
      return this.верх[(x - this.угол.getX()) * 20 + z - this.угол.getZ()];
   }

   net.minecraft.core.BlockPos середина() {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.getX() + 10;
         int z = this.угол.getZ() + 10;
         return new net.minecraft.core.BlockPos(x, this.верх(x, z) + 1, z);
      }
   }

   Роща.Клетка клетка(net.minecraft.server.level.ServerLevel мир, int i, int j) {
      for (int dx = 0; dx < 4; dx++) {
         for (int dz = 0; dz < 4; dz++) {
            int x = this.угол.getX() + i * 4 + dx;
            int z = this.угол.getZ() + j * 4 + dz;
            net.minecraft.core.BlockPos над = new net.minecraft.core.BlockPos(x, this.верх(x, z) + 1, z);
            if (!мир.isLoaded(над)) {
               return Роща.Клетка.НЕЛЬЗЯ;
            }

            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(над);
            if (s.is(net.minecraft.tags.BlockTags.SAPLINGS) || s.is(net.minecraft.world.level.block.Blocks.MANGROVE_PROPAGULE) || s.is(net.minecraft.tags.BlockTags.LOGS)) {
               return Роща.Клетка.ЗАНЯТО;
            }
         }
      }

      return Роща.Клетка.ПУСТО;
   }

   int надо(net.minecraft.server.level.ServerLevel мир) {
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

   List<Роща.Лунка> план(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.util.RandomSource случай) {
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
         List<net.minecraft.world.item.Item> одиночки = new ArrayList<>();
         int тёмных = 0;
         net.minecraft.world.Container мешок = who.bag();

         for (int k = 0; k < мешок.getContainerSize(); k++) {
            net.minecraft.world.item.ItemStack s = мешок.getItem(k);
            if (саженец(s)) {
               if (s.is(net.minecraft.world.item.Items.DARK_OAK_SAPLING)) {
                  тёмных += s.getCount();
               } else {
                  for (int c = 0; c < s.getCount(); c++) {
                     одиночки.add(s.getItem());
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
               && (одиночки.isEmpty() || случай.nextInt(квадратов + одиночки.size()) < квадратов)
               && !this.тёмныйРядом(мир, к[0], к[1], тёмныеКлетки)) {
               net.minecraft.core.BlockPos p = this.лунка(мир, к[0], к[1], true, net.minecraft.world.level.block.Blocks.DARK_OAK_SAPLING.defaultBlockState(), случай);
               if (p != null) {
                  план.add(new Роща.Лунка(List.of(p, p.east(), p.south(), p.south().east()), net.minecraft.world.item.Items.DARK_OAK_SAPLING));
                  тёмныеКлетки.add(к);
                  квадратов--;
                  continue;
               }
            }

            if (!одиночки.isEmpty()) {
               net.minecraft.world.item.Item что = одиночки.get(одиночки.size() - 1);
               net.minecraft.core.BlockPos p = this.лунка(мир, к[0], к[1], false, ((net.minecraft.world.item.BlockItem)что).getBlock().defaultBlockState(), случай);
               if (p != null) {
                  план.add(new Роща.Лунка(List.of(p), что));
                  одиночки.remove(одиночки.size() - 1);
               }
            }
         }

         return план;
      }
   }

   private boolean тёмныйРядом(net.minecraft.server.level.ServerLevel мир, int i, int j, List<int[]> вПлане) {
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
                     int x = this.угол.getX() + ci * 4 + dx;
                     int z = this.угол.getZ() + cj * 4 + dz;
                     net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(new net.minecraft.core.BlockPos(x, this.верх(x, z) + 1, z));
                     if (s.is(net.minecraft.world.level.block.Blocks.DARK_OAK_SAPLING) || s.is(net.minecraft.world.level.block.Blocks.DARK_OAK_LOG)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private net.minecraft.core.BlockPos лунка(net.minecraft.server.level.ServerLevel мир, int i, int j, boolean квадрат, net.minecraft.world.level.block.state.BlockState саженец, net.minecraft.util.RandomSource случай) {
      List<int[]> сдвиги = new ArrayList<>(квадрат ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
      перемешать(сдвиги, случай);
      Iterator var8 = сдвиги.iterator();

      net.minecraft.core.BlockPos p;
      while (true) {
         if (!var8.hasNext()) {
            return null;
         }

         int[] с = (int[])var8.next();
         int x = this.угол.getX() + i * 4 + с[0];
         int z = this.угол.getZ() + j * 4 + с[1];
         p = new net.minecraft.core.BlockPos(x, this.верх(x, z) + 1, z);
         if (годно(мир, p, саженец)) {
            if (!квадрат) {
               break;
            }

            boolean все = true;

            for (net.minecraft.core.BlockPos q : List.of(p.east(), p.south(), p.south().east())) {
               if (this.верх(q.getX(), q.getZ()) + 1 != p.getY() || !годно(мир, q, саженец)) {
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

   static boolean годно(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState саженец) {
      return мир.isLoaded(p)
         && ЗапасБлоков.Яма.сверхуМожно(мир.getBlockState(p))
         && мир.getFluidState(p).isEmpty()
         && саженец.canSurvive(мир, p)
         && мир.getBlockState(p.above()).getCollisionShape(мир, p.above()).isEmpty();
   }

   boolean посадить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, Роща.Лунка л) {
      net.minecraft.world.level.block.state.BlockState s = ((net.minecraft.world.item.BlockItem)л.что()).getBlock().defaultBlockState();

      for (net.minecraft.core.BlockPos p : л.где()) {
         if (!годно(мир, p, s)) {
            return false;
         }
      }

      if (Box.count(who.bag(), x -> x.is(л.что())) < л.где().size()) {
         return false;
      } else {
         Toss.take(who.bag(), new net.minecraft.world.item.ItemStack(л.что()), л.где().size());
         who.bag().setChanged();

         for (net.minecraft.core.BlockPos px : л.где()) {
            мир.setBlock(px, s, 3);
            мир.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE, px, net.minecraft.world.level.gameevent.GameEvent.Context.of(who, s));
         }

         мир.playSound(null, л.где().get(0), s.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         Gaze.глазами(who, net.minecraft.world.phys.Vec3.atCenterOf((net.minecraft.core.Vec3i)л.где().get(0)));
         this.сажал = true;
         McFriend.LOGGER.info("Боря: роща — посадил {} в {}", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(л.что()).getPath(), л.где().get(0).toShortString());
         return true;
      }
   }

   private static <T> void перемешать(List<T> что, net.minecraft.util.RandomSource случай) {
      for (int i = что.size() - 1; i > 0; i--) {
         int j = случай.nextInt(i + 1);
         T t = что.get(i);
         что.set(i, что.get(j));
         что.set(j, t);
      }
   }

   public void тик(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && who.tickCount % 5 == 0 && !выключена()) {
         BoryaEntity.Подобрал п = who.подобрал();
         if (п != null && п != this.ответилНа) {
            this.ответилНа = п;
            if (п.от() != null && саженец(п.что())) {
               HomeMemory.Дом дом = who.дом().дом();
               if (дом != null) {
                  int было = вМешке(who) - п.что().getCount() + вСундуках(мир, дом);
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
      if (!выключена() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке()) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle;
      } else {
         return false;
      }
   }

   static boolean можноИдти(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= 5.0;
   }

   static boolean пораБросить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0;
   }

   static boolean льёт(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return где != null && мир.isRaining() && мир.isRainingAt(где.above(2));
   }

   static boolean тыРядом(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = who.level().getNearestPlayer(who, 16.0);
      return ты != null && !ты.isSpectator();
   }

   public void сохранить(net.minecraft.nbt.CompoundTag tag) {
      if (this.угол != null && this.верх != null) {
         tag.putLong("РощаУгол", this.угол.asLong());
         tag.putIntArray("РощаВерх", this.верх);
      }

      tag.putBoolean("РощаСажал", this.сажал);
      tag.putBoolean("РощаДосадить", this.досадить);
      net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

      for (Роща.Срубленное с : this.срубленные) {
         net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
         t.putLong("Низ", с.низ().asLong());
         t.putLong("Когда", с.когда());
         t.putBoolean("ВРоще", с.вРоще());
         t.putInt("Заходов", с.заходов());
         net.minecraft.world.phys.AABB р = с.рамка();
         t.putDouble("X0", р.minX);
         t.putDouble("Y0", р.minY);
         t.putDouble("Z0", р.minZ);
         t.putDouble("X1", р.maxX);
         t.putDouble("Y1", р.maxY);
         t.putDouble("Z1", р.maxZ);
         список.add(t);
      }

      tag.put("РощаСрубленные", список);
   }

   public void прочитать(net.minecraft.nbt.CompoundTag tag, long сейчас) {
      this.угол = null;
      this.верх = null;
      if (tag.contains("РощаУгол") && tag.contains("РощаВерх")) {
         int[] в = tag.getIntArray("РощаВерх").orElse(new int[0]);
         if (в.length == 400) {
            this.угол = net.minecraft.core.BlockPos.of(tag.getLong("РощаУгол").orElse(0L));
            this.верх = в;
         }
      }

      this.сажал = tag.getBoolean("РощаСажал").orElse(false);
      this.досадить = tag.getBoolean("РощаДосадить").orElse(false);
      this.срубленные.clear();
      net.minecraft.nbt.ListTag список = tag.getListOrEmpty("РощаСрубленные");

      for (int i = 0; i < список.size(); i++) {
         net.minecraft.nbt.CompoundTag t = список.getCompoundOrEmpty(i);
         net.minecraft.world.phys.AABB р = new net.minecraft.world.phys.AABB(
            t.getDouble("X0").orElse(0D), t.getDouble("Y0").orElse(0D), t.getDouble("Z0").orElse(0D), t.getDouble("X1").orElse(0D), t.getDouble("Y1").orElse(0D), t.getDouble("Z1").orElse(0D)
         );
         this.срубленные
            .add(
               new Роща.Срубленное(
                  net.minecraft.core.BlockPos.of(t.getLong("Низ").orElse(0L)),
                  р,
                  Math.min(t.getLong("Когда").orElse(0L), сейчас),
                  t.getBoolean("ВРоще").orElse(false),
                  t.getInt("Заходов").orElse(0)
               )
            );
      }
   }

   public void поставитьДляПроверки(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos угол, boolean сажал) {
      int[] в = new int[400];

      for (int dx = 0; dx < 20; dx++) {
         for (int dz = 0; dz < 20; dz++) {
            в[dx * 20 + dz] = ЗапасБлоков.Яма.верхСтолба(мир, угол.getX() + dx, угол.getZ() + dz);
         }
      }

      this.угол = new net.minecraft.core.BlockPos(угол.getX(), в[0], угол.getZ());
      this.верх = в;
      this.сажал = сажал;
   }

   public void срубленоДляПроверки(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos низ) {
      net.minecraft.world.phys.AABB рамка = new net.minecraft.world.phys.AABB(низ).expandTowards(0.0, 6.0, 0.0).inflate(4.0, 3.0, 4.0);
      this.срубленные.add(new Роща.Срубленное(низ.immutable(), рамка, мир.getGameTime() - 1200L, this.вРоще(низ), 0));
   }

   public net.minecraft.core.BlockPos клеткаДляПроверки(int i, int j) {
      if (this.угол == null) {
         return null;
      } else {
         int x = this.угол.getX() + i * 4;
         int z = this.угол.getZ() + j * 4;
         return new net.minecraft.core.BlockPos(x, this.верх(x, z) + 1, z);
      }
   }

   public net.minecraft.core.BlockPos угол() {
      return this.угол;
   }

   public boolean найтиДляПроверки(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      this.искалВ = -4611686018427387904L;
      return this.место(мир, who);
   }

   public static int сторона() {
      return 20;
   }

   public String дляОтметки(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      long искал = мир.getGameTime() - this.искалВ;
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
         : "роща " + this.угол.toShortString() + (this.сажал ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.срубленные.size();
   }

   static enum Клетка {
      ПУСТО,
      ЗАНЯТО,
      НЕЛЬЗЯ;
   }

   record Лунка(List<net.minecraft.core.BlockPos> где, net.minecraft.world.item.Item что) {
   }

   record Срубленное(net.minecraft.core.BlockPos низ, net.minecraft.world.phys.AABB рамка, long когда, boolean вРоще, int заходов) {
   }
}

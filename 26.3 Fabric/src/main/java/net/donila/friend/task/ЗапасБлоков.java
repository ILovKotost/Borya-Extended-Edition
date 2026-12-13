package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class ЗапасБлоков {
   public static final int ПОЛНО = 128;
   public static final int МАЛО = 16;
   public static final int СТАК = 64;
   public static boolean наСтенде = Boolean.getBoolean("mcfriend.blocks.stand");
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   static final double ДОМ = 32.0;
   static final double ИСКАТЬ_ДО = 64.0;
   static final int ПРЕДЕЛ_ДОМА = 8;
   static final int РАДИУС_С = 2;
   static final int ПРЕДЕЛ_РЯДОМ = 5;
   static final int ТЫ_СТОИШЬ = 60;
   static final double ТЫ_РЯДОМ = 6.0;
   static final double ТЫ_СДВИНУЛСЯ = 1.0;
   static final long ДНЁМ_ДО = 11000L;
   static final long ЗАКАТ = 11500L;
   static final int ИСКАТЬ_СНОВА = 1200;
   static final int ГОДНЫХ_У_МЕСТА = 15;
   static final int ГОДНЫХ_РЯДОМ = 4;
   static final int РЯДОМ_СКАЗАТЬ_СНОВА = 600;
   private boolean нужда;
   private ЗапасБлоков.Яма место;
   private boolean переехало;
   private boolean сказалУход;
   private boolean негде;
   private boolean неясно;
   private long искалВ = -1200L;
   private final List<net.minecraft.core.BlockPos> плохие = new ArrayList<>();
   private boolean просил;
   private BoryaEntity.Подобрал виделПодарок;
   private net.minecraft.world.entity.player.Player тыБлизко;
   private net.minecraft.world.phys.Vec3 тыГде;
   private long тыСтоишьС;
   private boolean рядом;
   private boolean уВхода;
   private boolean тут;
   private net.minecraft.world.phys.Vec3 тутПустоГде;
   private long тутВ = -1L;
   private net.minecraft.core.BlockPos тутГде;
   private long тутИскалВ;
   private net.minecraft.world.phys.Vec3 рядомПустоГде;
   private long рядомСказалВ = -600L;
   private long отпустилВ;
   private boolean отпущен;
   private ЗапасБлоков.Яма ямаУВхода;
   private net.minecraft.core.BlockPos входЯмы;
   private long искалУВходаВ = -1200L;
   static final long ТУТ_МЕЖДУ = 400L;
   private static final int[][] СОСЕДИ_ТУТ = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {4, -4}, {-4, 4}, {-4, -4}};
   static final int ОБХОД = 60000;

   static boolean выключен() {
      return СТЕНД && !наСтенде;
   }

   public static int всего(BoryaEntity who) {
      if (who.bag() instanceof МешокБори мешок) {
         net.minecraft.world.item.ItemStack var3 = who.getMainHandItem();
         return мешок.блоковВЯчейке() + мешок.блоковВМешке() + (МешокБори.блок(var3) ? var3.getCount() : 0);
      } else {
         return 0;
      }
   }

   public boolean нужда() {
      return this.нужда;
   }

   public float доляВОкне(BoryaEntity who) {
      return this.нужда ? Math.min(1.0F, всего(who) / 128.0F) : -1.0F;
   }

   boolean можноРядом() {
      return this.рядом;
   }

   boolean можноУВхода() {
      return this.уВхода;
   }

   boolean отпущен() {
      return this.отпущен;
   }

   boolean можноТут() {
      return this.тут;
   }

   boolean держитТут(long сейчас) {
      return this.отпущен && this.нужда && this.тутВ >= 0L && сейчас - this.тутВ <= 400L;
   }

   void тутПусто(BoryaEntity who) {
      this.тутПустоГде = who.position();
      this.тут = false;
   }

   public void отпустил() {
      this.отпущен = true;
      this.отпустилВ = 0L;
      this.тутВ = -1L;
      McFriend.LOGGER.info("Боря: блоки — ты отпустил: не в походе, рядом с тобой не копаю");
   }

   net.minecraft.world.entity.player.Player тыБлизко() {
      return this.тыБлизко;
   }

   ЗапасБлоков.Яма место() {
      return this.место;
   }

   boolean переехало() {
      return this.переехало;
   }

   boolean сказалУход() {
      return this.сказалУход;
   }

   void сказалУход(boolean было) {
      this.сказалУход = было;
      this.переехало = false;
   }

   void рядомПусто() {
      this.рядомПустоГде = this.тыГде;
      this.рядом = false;
   }

   boolean рядомСказать(long сейчас) {
      if (сейчас - this.рядомСказалВ < 600L) {
         return false;
      } else {
         this.рядомСказалВ = сейчас;
         return true;
      }
   }

   void плохоеМесто() {
      if (this.место != null) {
         this.плохие.add(this.место.центр);
         McFriend.LOGGER.info("Боря: блоки — до места {} не дойти, ищу другое", this.место.центр.toShortString());
         this.место = null;
         this.искалВ = -1200L;
      }
   }

   void плохоеУВхода() {
      if (this.ямаУВхода != null) {
         this.плохие.add(this.ямаУВхода.центр);
         McFriend.LOGGER.info("Боря: блоки — у входа место {} не выходит, ищу другое", this.ямаУВхода.центр.toShortString());
         this.ямаУВхода = null;
         this.искалУВходаВ = -1200L;
      }
   }

   public void тик(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         if (выключен()) {
            if (who.tickCount % 10 == 0 && who.bag() instanceof МешокБори мешок) {
               мешок.добратьБлоки();
            }

            this.нужда = false;
            this.рядом = false;
            this.уВхода = false;
            this.тут = false;
         } else {
            BoryaEntity.Подобрал п = who.подобрал();
            if (п != null && п != this.виделПодарок) {
               this.виделПодарок = п;
               this.подарок(who, п);
            }

            if (who.tickCount % 10 == 0) {
               if (who.bag() instanceof МешокБори мешок) {
                  мешок.добратьБлоки();
               }

               int всего = всего(who);
               if (всего < 16 && !this.нужда) {
                  this.нужда = true;
                  McFriend.LOGGER.info("Боря: блоки — осталось {}, нужны", всего);
               }

               if (всего >= 128 && this.нужда) {
                  this.нужда = false;
                  this.сказалУход = false;
                  McFriend.LOGGER.info("Боря: блоки — полно, {}", всего);
               }

               if (всего >= 16) {
                  this.просил = false;
               }

               if (this.отпущен && this.отпустилВ == 0L) {
                  this.отпустилВ = мир.getGameTime();
               }

               if (this.отпущен && (who.switched("ходить за мной") || who.tasks().current() instanceof Follow) && мир.getGameTime() - this.отпустилВ > 40L) {
                  this.отпущен = false;
                  McFriend.LOGGER.info("Боря: блоки — снова за тобой: поход");
               }

               if (!who.шахта().ждётУВхода(who)) {
                  this.ямаУВхода = null;
                  this.входЯмы = null;
               }

               long сейчас = мир.getGameTime();
               this.тыСтоишь(мир, who, сейчас);
               this.рядом = this.считатьРядом(мир, who, сейчас);
               this.уВхода = this.считатьУВхода(мир, who);
               this.тут = this.считатьТут(мир, who);
               if (this.тут || Блоки.копаетТут(who)) {
                  this.тутВ = сейчас;
               }

               this.попросить(мир, who);
            }
         }
      }
   }

   private boolean считатьТут(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (this.нужда && this.отпущен && !this.уСвоегоДома(who) && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.вОбмороке()) {
         if (днём(мир)
            && !Sleep.тыЛёг(мир, who)
            && !(who.meters().value("энергия") < 5.0)
            && (!мир.isRaining() || !мир.isRainingAt(who.blockPosition().above()))) {
            Task дело = who.tasks().current();
            if (дело != null && !(дело instanceof NothingToDo) && !(дело instanceof Блоки)) {
               return false;
            } else {
               net.minecraft.core.BlockPos ноги = who.blockPosition();
               if (this.можноТутГде(мир, who, ноги)) {
                  this.тутГде = ноги;
                  return true;
               } else {
                  long сейчас = мир.getGameTime();
                  if (сейчас - this.тутИскалВ < 20L) {
                     return false;
                  } else {
                     this.тутИскалВ = сейчас;

                     for (int[] с : СОСЕДИ_ТУТ) {
                        int x = ноги.getX() + с[0];
                        int z = ноги.getZ() + с[1];
                        net.minecraft.core.BlockPos где = new net.minecraft.core.BlockPos(x, мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                        if (Math.abs(где.getY() - ноги.getY()) <= 3 && this.можноТутГде(мир, who, где)) {
                           this.тутГде = где;
                           return true;
                        }
                     }

                     return false;
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean можноТутГде(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos где) {
      return this.тутПустоГде != null && net.minecraft.world.phys.Vec3.atBottomCenterOf(где).distanceTo(this.тутПустоГде) < 3.0
         ? false
         : ЗапасБлоков.Яма.рядом(мир, где).годных(мир, who.дом().дом(), null, 4) >= 4;
   }

   net.minecraft.core.BlockPos тутГде() {
      return this.тутГде;
   }

   private void тыСтоишь(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, long сейчас) {
      net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(who, 8.0);
      if (ты != null && !ты.isSpectator()) {
         if (ты != this.тыБлизко || this.тыГде == null || ты.position().distanceTo(this.тыГде) > 1.0) {
            this.тыБлизко = ты;
            this.тыГде = ты.position();
            this.тыСтоишьС = сейчас;
         }
      } else {
         this.тыБлизко = null;
         this.тыГде = null;
      }
   }

   private boolean считатьРядом(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, long сейчас) {
      if (!this.нужда || this.отпущен || this.тыБлизко == null || сейчас - this.тыСтоишьС < 60L || this.тыГде == this.рядомПустоГде) {
         return false;
      } else if (who.ordered() || who.isSleeping() || who.isInWater() || who.вОбмороке() || this.уСвоегоДома(who) || who.distanceTo(this.тыБлизко) > 6.0) {
         return false;
      } else if (днём(мир)
         && !Sleep.тыЛёг(мир, who)
         && !(who.meters().value("энергия") < 5.0)
         && (!мир.isRaining() || !мир.isRainingAt(this.тыБлизко.blockPosition().above()))) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof Блоки || дело instanceof Follow за && за.стоитРядом(who)
            ? ЗапасБлоков.Яма.рядом(мир, this.тыБлизко.blockPosition()).годных(мир, who.дом().дом(), this.тыБлизко, 4) >= 4
            : false;
      } else {
         return false;
      }
   }

   private boolean считатьУВхода(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      Task дело = who.tasks().current();
      if (!this.нужда || !(дело instanceof УВхода) && !(дело instanceof Блоки) || !who.шахта().ждётУВхода(who) || who.isInWater()) {
         return false;
      } else {
         return днём(мир) && !(who.meters().value("энергия") < 5.0) && (!мир.isRaining() || !мир.isRainingAt(who.blockPosition().above()))
            ? this.ямаУВхода(мир, who) != null
            : false;
      }
   }

   ЗапасБлоков.Яма ямаУВхода(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos вход = who.шахта().вход();
      if (вход == null) {
         return null;
      } else if (this.ямаУВхода != null && вход.equals(this.входЯмы) && !this.ямаУВхода.кончилось) {
         return this.ямаУВхода;
      } else {
         long сейчас = мир.getGameTime();
         if (сейчас - this.искалУВходаВ < 1200L) {
            return null;
         } else {
            this.искалУВходаВ = сейчас;
            this.ямаУВхода = null;
            net.minecraft.core.BlockPos ц = this.найтиМесто(мир, who, who.дом().дом(), вход);
            if (ц == null) {
               ЗапасБлоков.Яма тут = ЗапасБлоков.Яма.уНог(мир, who.blockPosition(), 8, 2, 2);
               if (тут.годных(мир, who.дом().дом(), null, 4) >= 4) {
                  this.ямаУВхода = тут;
                  this.входЯмы = вход.immutable();
                  McFriend.LOGGER.info("Боря: блоки — у входа {} места нет, копаю ямой вокруг себя", вход.toShortString());
                  return this.ямаУВхода;
               }
            }

            if (ц == null) {
               if (this.неясно) {
                  this.искалУВходаВ = сейчас - 1200L + 200L;
                  McFriend.LOGGER.info("Боря: блоки — у входа {} не понял, куда дойду, жду", вход.toShortString());
               } else {
                  McFriend.LOGGER.info("Боря: блоки — у входа {} земли до {} блоков нет", вход.toShortString(), 64);
               }

               return null;
            } else {
               this.ямаУВхода = ЗапасБлоков.Яма.снять(мир, ц, 8, 2, 2);
               this.входЯмы = вход.immutable();
               McFriend.LOGGER
                  .info(
                     "Боря: блоки — место у входа в шахту {}, от входа {} бл",
                     ц.toShortString(),
                     String.format("%.0f", Math.hypot(ц.getX() - вход.getX(), ц.getZ() - вход.getZ()))
                  );
               return this.ямаУВхода;
            }
         }
      }
   }

   private void попросить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (!this.просил && this.негде && всего(who) < 16 && !who.злится() && who.tickCount % 40 == 0) {
         Task дело = who.tasks().current();
         if (дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle || дело instanceof Follow) {
            net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(who, 8.0);
            if (ты instanceof net.minecraft.server.level.ServerPlayer && !ты.isSpectator() && who.hasLineOfSight(ты)) {
               if (who.ответить(Lines.БЛОКИ_ДАЙ, ты)) {
                  this.просил = true;
                  McFriend.LOGGER.info("Боря: блоки — земли рядом нет, попросил у тебя");
               }
            }
         }
      }
   }

   private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
      if (п.от() != null && МешокБори.блок(п.что())) {
         int до = всего(who) - п.что().getCount();
         if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
            McFriend.LOGGER
               .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за камень на вещи", new Object[]{п.что().getCount(), п.что().getItem(), до});
         } else if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && who.запасЖелеза().каменьНаПечку(who, мир, п)) {
            McFriend.LOGGER
               .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за булыжник на печку", new Object[]{п.что().getCount(), п.что().getItem(), до});
         } else {
            if (до < 128) {
               who.ответить(Lines.БЛОКИ_СПАСИБО, п.от());
            } else if (до >= 192) {
               who.ответить(Lines.БЛОКИ_МНОГО, п.от());
            }

            McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}", new Object[]{п.что().getCount(), п.что().getItem(), до});
         }
      }
   }

   static boolean днём(net.minecraft.server.level.ServerLevel мир) {
      long t = мир.getOverworldClockTime() % 24000L;
      return t < 11000L || t >= 23460L;
   }

   static boolean закат(net.minecraft.server.level.ServerLevel мир) {
      long t = мир.getOverworldClockTime() % 24000L;
      return t >= 11500L && t < 23460L;
   }

   boolean уСвоегоДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         return отКраяДома(дом, who.getX(), who.getZ()) <= 32.0
            ? true
            : this.место != null
               && Math.hypot(who.getX() - (this.место.центр.getX() + 0.5), who.getZ() - (this.место.центр.getZ() + 0.5))
                  <= this.место.радиус + 8;
      }
   }

   public static double отКраяДома(HomeMemory.Дом дом, double x, double z) {
      float[] xs = дом.углыX();
      float[] zs = дом.углыZ();
      int n = xs.length;
      if (n < 3) {
         return Math.hypot(x - дом.x(), z - дом.z());
      } else {
         boolean внутри = true;

         for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            if ((xs[j] - xs[i]) * (z - zs[i]) - (zs[j] - zs[i]) * (x - xs[i]) < -1.0E-9) {
               внутри = false;
               break;
            }
         }

         if (внутри) {
            return 0.0;
         } else {
            double ближе = Double.MAX_VALUE;

            for (int ix = 0; ix < n; ix++) {
               int j = (ix + 1) % n;
               double ax = xs[ix];
               double az = zs[ix];
               double bx = xs[j];
               double bz = zs[j];
               double dx = bx - ax;
               double dz = bz - az;
               double длина = dx * dx + dz * dz;
               double t = длина <= 1.0E-9 ? 0.0 : net.minecraft.util.Mth.clamp(((x - ax) * dx + (z - az) * dz) / длина, 0.0, 1.0);
               ближе = Math.min(ближе, Math.hypot(x - (ax + t * dx), z - (az + t * dz)));
            }

            return ближе;
         }
      }
   }

   ЗапасБлоков.Яма место(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом) {
      if (this.место != null) {
         if (отКраяДома(дом, this.место.центр.getX() + 0.5, this.место.центр.getZ() + 0.5) <= 32.0) {
            McFriend.LOGGER.info("Боря: блоки — дом подрос, моё место {} теперь у дома, ищу новое", this.место.центр.toShortString());
            this.место = null;
            this.переехало = true;
            this.искалВ = -1200L;
         } else {
            if (!this.место.кончилось) {
               return this.место;
            }

            McFriend.LOGGER.info("Боря: блоки — место {} выкопано, ищу новое", this.место.центр.toShortString());
            this.место = null;
            this.искалВ = -1200L;
         }
      }

      long сейчас = мир.getGameTime();
      if (сейчас - this.искалВ < 1200L) {
         return null;
      } else {
         this.искалВ = сейчас;
         net.minecraft.core.BlockPos ц = this.найтиМесто(мир, who, дом, null);
         if (ц == null && this.неясно) {
            this.искалВ = сейчас - 1200L + 200L;
            return null;
         } else if (ц == null) {
            if (!this.негде) {
               McFriend.LOGGER.info("Боря: блоки — земли до {} блоков от дома нет", 64);
            }

            this.негде = true;
            return null;
         } else {
            this.негде = false;
            this.место = ЗапасБлоков.Яма.снять(мир, ц, 8, 2, 2);
            McFriend.LOGGER
               .info(
                  "Боря: блоки — место копать {}, от дома {} бл",
                  ц.toShortString(),
                  String.format("%.0f", отКраяДома(дом, ц.getX() + 0.5, ц.getZ() + 0.5))
               );
            return this.место;
         }
      }
   }

   private net.minecraft.core.BlockPos найтиМесто(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом, net.minecraft.core.BlockPos откуда) {
      this.неясно = false;
      net.minecraft.core.BlockPos старт = null;
      if (дом != null && (BoryaBed.вДоме(дом, who.blockPosition()) || отКраяДома(дом, who.getX(), who.getZ()) <= 0.0)) {
         старт = заДверью(мир, who, дом);
         if (старт == null) {
            this.неясно = true;
            return null;
         }
      }

      double x0;
      double x1;
      double z0;
      double z1;
      if (откуда != null) {
         x0 = x1 = откуда.getX();
         z0 = z1 = откуда.getZ();
      } else {
         float[] xs = дом.углыX();
         float[] zs = дом.углыZ();
         x0 = дом.x() - 8.0;
         x1 = дом.x() + 8.0;
         z0 = дом.z() - 8.0;
         z1 = дом.z() + 8.0;

         for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, (double)xs[i]);
            x1 = Math.max(x1, (double)xs[i]);
            z0 = Math.min(z0, (double)zs[i]);
            z1 = Math.max(z1, (double)zs[i]);
         }
      }

      int ox0 = net.minecraft.util.Mth.floor(x0 - 64.0 - 8.0);
      int ox1 = net.minecraft.util.Mth.ceil(x1 + 64.0 + 8.0);
      int oz0 = net.minecraft.util.Mth.floor(z0 - 64.0 - 8.0);
      int oz1 = net.minecraft.util.Mth.ceil(z1 + 64.0 + 8.0);
      LongOpenHashSet дойдёт = откуда != null ? null : обход(мир, who, дом, ox0, ox1, oz0, oz1, старт);
      if (дойдёт != null && дойдёт.size() < 100) {
         this.неясно = true;
         return null;
      } else {
         List<double[]> кандидаты = new ArrayList<>();

         for (int x = net.minecraft.util.Mth.floor(x0 - 64.0); x <= net.minecraft.util.Mth.ceil(x1 + 64.0); x += 4) {
            for (int z = net.minecraft.util.Mth.floor(z0 - 64.0); z <= net.minecraft.util.Mth.ceil(z1 + 64.0); z += 4) {
               double д = откуда != null ? Math.hypot(x - откуда.getX(), z - откуда.getZ()) : отКраяДома(дом, x + 0.5, z + 0.5);
               boolean уДома = дом != null && (откуда == null ? д : отКраяДома(дом, x + 0.5, z + 0.5)) <= 35.0;
               if (!уДома && !(д > 64.0) && (дойдёт == null || дойдёт.contains(столб(x, z)))) {
                  boolean плохое = false;

                  for (net.minecraft.core.BlockPos п : this.плохие) {
                     if (Math.abs(п.getX() - x) <= 8 && Math.abs(п.getZ() - z) <= 8) {
                        плохое = true;
                        break;
                     }
                  }

                  if (!плохое) {
                     кандидаты.add(new double[]{x, z, д});
                  }
               }
            }
         }

         кандидаты.sort((а, б) -> Double.compare(а[2], б[2]));
         Placed поставил = Placed.of(мир);
         net.minecraft.core.BlockPos лучшее = null;
         double первоеД = 0.0;
         int лучшийСклон = -1;
         int проверено = 0;

         for (double[] к : кандидаты) {
            if (лучшее != null && к[2] > первоеД + 8.0 || ++проверено > 120) {
               break;
            }

            int x = (int)к[0];
            int zx = (int)к[1];
            net.minecraft.core.BlockPos верх = new net.minecraft.core.BlockPos(x, ЗапасБлоков.Яма.верхСтолба(мир, x, zx), zx);
            if (ЗапасБлоков.Яма.земля(мир.getBlockState(верх))) {
               int годных = 0;
               int низ = Integer.MAX_VALUE;
               int выс = Integer.MIN_VALUE;

               for (int dx = -2; dx <= 2; dx++) {
                  for (int dz = -2; dz <= 2; dz++) {
                     net.minecraft.core.BlockPos клетка = new net.minecraft.core.BlockPos(x + dx, ЗапасБлоков.Яма.верхСтолба(мир, x + dx, zx + dz), zx + dz);
                     if (ЗапасБлоков.Яма.можноКопать(мир, клетка, дом, null)) {
                        годных++;
                        низ = Math.min(низ, клетка.getY());
                        выс = Math.max(выс, клетка.getY());
                     }
                  }
               }

               if (годных >= 15 && !поставил.естьРядом(верх, 8)) {
                  int склон = выс - низ;
                  if (лучшее == null) {
                     первоеД = к[2];
                  }

                  if (лучшее == null || склон > лучшийСклон) {
                     лучшее = верх;
                     лучшийСклон = склон;
                  }
               }
            }
         }

         return лучшее;
      }
   }

   static net.minecraft.core.BlockPos заДверью(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом) {
      float[] xs = дом.углыX();
      float[] zs = дом.углыZ();
      if (xs.length < 3) {
         return null;
      } else {
         int x0 = Integer.MAX_VALUE;
         int x1 = Integer.MIN_VALUE;
         int z0 = Integer.MAX_VALUE;
         int z1 = Integer.MIN_VALUE;

         for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, net.minecraft.util.Mth.floor(xs[i]));
            x1 = Math.max(x1, net.minecraft.util.Mth.ceil(xs[i]));
            z0 = Math.min(z0, net.minecraft.util.Mth.floor(zs[i]));
            z1 = Math.max(z1, net.minecraft.util.Mth.ceil(zs[i]));
         }

         net.minecraft.core.BlockPos дверь = null;
         net.minecraft.core.BlockPos проём = null;
         double дверьБлиже = Double.MAX_VALUE;
         double проёмБлиже = Double.MAX_VALUE;

         for (int y = дом.низ() - 1; y <= дом.низ() + 2; y++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
               for (int z = z0 - 1; z <= z1 + 1; z++) {
                  net.minecraft.core.BlockPos п = new net.minecraft.core.BlockPos(x, y, z);
                  net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(п);
                  if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && s.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
                     net.minecraft.core.Direction к = (net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.DoorBlock.FACING);

                     for (net.minecraft.core.BlockPos у : new net.minecraft.core.BlockPos[]{п.relative(к), п.relative(к.getOpposite())}) {
                        net.minecraft.core.BlockPos ноги = снаружиВстать(мир, дом, у);
                        double д = ноги == null ? Double.MAX_VALUE : who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(ноги));
                        if (д < дверьБлиже) {
                           дверьБлиже = д;
                           дверь = ноги;
                        }
                     }
                  } else if (дверь == null && BoryaBed.вДоме(дом, п) && встать(мир, п)) {
                     for (net.minecraft.core.Direction к : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        net.minecraft.core.BlockPos ноги = снаружиВстать(мир, дом, п.relative(к));
                        double д = ноги == null ? Double.MAX_VALUE : who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(ноги));
                        if (д < проёмБлиже) {
                           проёмБлиже = д;
                           проём = ноги;
                        }
                     }
                  }
               }
            }
         }

         net.minecraft.core.BlockPos где = дверь != null ? дверь : проём;
         if (где != null) {
            McFriend.LOGGER.info("Боря: блоки — я в доме, место ищу от {} {}", дверь != null ? "двери" : "проёма", где.toShortString());
         }

         return где;
      }
   }

   private static net.minecraft.core.BlockPos снаружиВстать(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом, net.minecraft.core.BlockPos у) {
      if (!BoryaBed.вДоме(дом, у) && !(отКраяДома(дом, у.getX() + 0.5, у.getZ() + 0.5) <= 0.0)) {
         for (int вниз = 0; вниз <= 2; вниз++) {
            net.minecraft.core.BlockPos ноги = у.below(вниз);
            if (встать(мир, ноги)) {
               return ноги;
            }

            if (!мир.getBlockState(ноги).getCollisionShape(мир, ноги).isEmpty()) {
               return null;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean встать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      return мир.getBlockState(ноги).getCollisionShape(мир, ноги).isEmpty()
         && мир.getFluidState(ноги).isEmpty()
         && мир.getBlockState(ноги.above()).getCollisionShape(мир, ноги.above()).isEmpty()
         && !мир.getBlockState(ноги.below()).getCollisionShape(мир, ноги.below()).isEmpty();
   }

   private static long столб(int x, int z) {
      return (long)x << 32 | z & 4294967295L;
   }

   private static LongOpenHashSet обход(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом, int x0, int x1, int z0, int z1, net.minecraft.core.BlockPos старт) {
      LongOpenHashSet был = new LongOpenHashSet();
      ArrayDeque<int[]> очередь = new ArrayDeque<>();
      int sx = старт != null ? старт.getX() : who.getBlockX();
      int sz = старт != null ? старт.getZ() : who.getBlockZ();
      int sy = старт != null ? старт.getY() - 1 : net.minecraft.util.Mth.floor(who.getY() + 0.01) - 1;
      был.add(столб(sx, sz));
      очередь.add(new int[]{sx, sz, sy});
      if (мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz) - 1 > sy + 1) {
         for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
               int x = sx + dx;
               int z = sz + dz;
               if (x >= x0 && x <= x1 && z >= z0 && z <= z1 && мир.hasChunkAt(new net.minecraft.core.BlockPos(x, 0, z))) {
                  int y = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                  if (Math.abs(y - sy) <= 1 && был.add(столб(x, z))) {
                     очередь.add(new int[]{x, z, y});
                  }
               }
            }
         }
      }

      int[][] стороны = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      Placed поставил = Placed.of(мир);

      while (!очередь.isEmpty() && был.size() < 60000) {
         int[] к = очередь.poll();

         for (int[] с : стороны) {
            int nx = к[0] + с[0];
            int nz = к[1] + с[1];
            if (nx >= x0 && nx <= x1 && nz >= z0 && nz <= z1 && !был.contains(столб(nx, nz)) && мир.hasChunkAt(new net.minecraft.core.BlockPos(nx, 0, nz))) {
               int ny = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1;
               net.minecraft.core.BlockPos верх = new net.minecraft.core.BlockPos(nx, ny, nz);
               if (!мир.getFluidState(верх).is(net.minecraft.tags.FluidTags.LAVA)
                  && (дом == null || !BoryaBed.вДоме(дом, new net.minecraft.core.BlockPos(nx, дом.низ(), nz)))
                  && (ny - к[2] <= 1 && к[2] - ny <= 3 || Terrain.natural(мир.getBlockState(верх)) && !поставил.есть(верх))) {
                  был.add(столб(nx, nz));
                  очередь.add(new int[]{nx, nz, ny});
               }
            }
         }
      }

      return был;
   }

   public void сохранить(net.minecraft.nbt.CompoundTag tag) {
      tag.putBoolean("БлокиНужда", this.нужда);
      tag.putBoolean("БлокиСказалУход", this.сказалУход);
      tag.putBoolean("БлокиПереехало", this.переехало);
      tag.putBoolean("БлокиОтпущен", this.отпущен);
      if (this.место != null) {
         tag.putLong("БлокиМесто", this.место.центр.asLong());
         tag.putIntArray("БлокиВерх", this.место.верх);
         tag.putInt("БлокиРадиус", this.место.радиус);
      }
   }

   public void прочитать(net.minecraft.nbt.CompoundTag tag) {
      this.нужда = tag.getBoolean("БлокиНужда").orElse(false);
      this.сказалУход = tag.getBoolean("БлокиСказалУход").orElse(false);
      this.переехало = tag.getBoolean("БлокиПереехало").orElse(false);
      this.отпущен = tag.getBoolean("БлокиОтпущен").orElse(false);
      this.отпустилВ = 0L;
      this.место = null;
      if (tag.contains("БлокиМесто") && tag.contains("БлокиВерх")) {
         int[] верх = tag.getIntArray("БлокиВерх").orElse(new int[0]);
         int n = 17;
         if (верх.length == n * n) {
            this.место = new ЗапасБлоков.Яма(net.minecraft.core.BlockPos.of(tag.getLong("БлокиМесто").orElse(0L)), 8, 2, верх, Math.max(2, tag.getInt("БлокиРадиус").orElse(0)));
         }
      }
   }

   static final class Яма {
      final net.minecraft.core.BlockPos центр;
      final int предел;
      final int слоёв;
      final int[] верх;
      int радиус;
      boolean кончилось;
      final Set<Long> пропущено = new HashSet<>();
      static final int РЯДОМ_ПО_ВЫСОТЕ = 2;

      Яма(net.minecraft.core.BlockPos центр, int предел, int слоёв, int[] верх, int радиус) {
         this.центр = центр.immutable();
         this.предел = предел;
         this.слоёв = слоёв;
         this.верх = верх;
         this.радиус = Math.min(радиус, предел);
      }

      static ЗапасБлоков.Яма снять(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos центр, int предел, int слоёв, int радиус) {
         int n = 2 * предел + 1;
         int[] верх = new int[n * n];

         for (int dx = -предел; dx <= предел; dx++) {
            for (int dz = -предел; dz <= предел; dz++) {
               int x = центр.getX() + dx;
               int z = центр.getZ() + dz;
               верх[(dx + предел) * n + dz + предел] = мир.hasChunkAt(new net.minecraft.core.BlockPos(x, 0, z)) ? верхСтолба(мир, x, z) : Integer.MIN_VALUE;
            }
         }

         return new ЗапасБлоков.Яма(центр, предел, слоёв, верх, радиус);
      }

      static ЗапасБлоков.Яма рядом(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
         return уНог(мир, где, 5, 1, 5);
      }

      static ЗапасБлоков.Яма уНог(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, int предел, int слоёв, int радиус) {
         ЗапасБлоков.Яма я = снять(мир, где, предел, слоёв, радиус);

         for (int i = 0; i < я.верх.length; i++) {
            if (я.верх[i] != Integer.MIN_VALUE && Math.abs(я.верх[i] - (где.getY() - 1)) > 2) {
               я.верх[i] = Integer.MIN_VALUE;
            }
         }

         return я;
      }

      static int верхСтолба(net.minecraft.server.level.ServerLevel мир, int x, int z) {
         int y = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
         if (мир.getBlockState(new net.minecraft.core.BlockPos(x, y, z)).is(net.minecraft.world.level.block.Blocks.SNOW)) {
            y--;
         }

         return y;
      }

      static boolean земля(net.minecraft.world.level.block.state.BlockState s) {
         return s.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
            || s.is(net.minecraft.world.level.block.Blocks.DIRT)
            || s.is(net.minecraft.world.level.block.Blocks.PODZOL)
            || s.is(net.minecraft.world.level.block.Blocks.MYCELIUM);
      }

      static boolean сверхуМожно(net.minecraft.world.level.block.state.BlockState s) {
         return s.isAir()
            || s.is(net.minecraft.world.level.block.Blocks.SNOW)
            || s.is(net.minecraft.world.level.block.Blocks.SHORT_GRASS)
            || s.is(net.minecraft.world.level.block.Blocks.TALL_GRASS)
            || s.is(net.minecraft.world.level.block.Blocks.FERN)
            || s.is(net.minecraft.world.level.block.Blocks.LARGE_FERN)
            || s.is(net.minecraft.world.level.block.Blocks.DEAD_BUSH);
      }

      static boolean можноКопать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos к, HomeMemory.Дом дом, net.minecraft.world.entity.player.Player ты) {
         if (мир.isLoaded(к) && земля(мир.getBlockState(к)) && сверхуМожно(мир.getBlockState(к.above()))) {
            int небо = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, к.getX(), к.getZ());

            for (int y = к.getY() + 2; y < небо && y < к.getY() + 24; y++) {
               if (!сверхуМожно(мир.getBlockState(new net.minecraft.core.BlockPos(к.getX(), y, к.getZ())))) {
                  return false;
               }
            }

            net.minecraft.core.BlockPos под = к.below();
            if (мир.getBlockState(под).getCollisionShape(мир, под).isEmpty()) {
               return false;
            } else {
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dy = -1; dy <= 1; dy++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        if (!мир.getFluidState(к.offset(dx, dy, dz)).isEmpty()) {
                           return false;
                        }
                     }
                  }
               }

               Placed поставил = Placed.of(мир);
               if (поставил.естьРядом(к, 1)) {
                  return false;
               } else {
                  return дом == null || !BoryaBed.вДоме(дом, к) && !(ЗапасБлоков.отКраяДома(дом, к.getX() + 0.5, к.getZ() + 0.5) <= 32.0)
                     ? ты == null
                        || Math.abs(к.getX() + 0.5 - ты.getX()) >= 1.3
                        || Math.abs(к.getZ() + 0.5 - ты.getZ()) >= 1.3
                        || к.getY() >= ты.getY()
                        || к.getY() < ты.getY() - 3.0
                     : false;
               }
            }
         } else {
            return false;
         }
      }

      private int верх(int dx, int dz) {
         int n = 2 * this.предел + 1;
         return this.верх[(dx + this.предел) * n + dz + this.предел];
      }

      net.minecraft.core.BlockPos следующая(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, HomeMemory.Дом дом, net.minecraft.world.entity.player.Player ты) {
         while (true) {
            net.minecraft.core.BlockPos лучшая = null;
            double ближе = Double.MAX_VALUE;

            for (int слой = 0; слой < this.слоёв; слой++) {
               int r = this.радиус - слой;

               for (int dx = -r; dx <= r; dx++) {
                  for (int dz = -r; dz <= r; dz++) {
                     int в = this.верх(dx, dz);
                     if (в != Integer.MIN_VALUE) {
                        net.minecraft.core.BlockPos к = new net.minecraft.core.BlockPos(this.центр.getX() + dx, в - слой, this.центр.getZ() + dz);
                        if (!this.пропущено.contains(к.asLong()) && можноКопать(мир, к, дом, ты)) {
                           double д = who.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(к));
                           if (д < ближе) {
                              ближе = д;
                              лучшая = к;
                           }
                        }
                     }
                  }
               }
            }

            if (лучшая != null) {
               return лучшая;
            }

            if (this.радиус >= this.предел) {
               this.кончилось = true;
               return null;
            }

            this.радиус++;
         }
      }

      int годных(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом, net.minecraft.world.entity.player.Player ты, int хватит) {
         int годных = 0;

         for (int слой = 0; слой < this.слоёв; слой++) {
            int r = this.радиус - слой;

            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  int в = this.верх(dx, dz);
                  if (в != Integer.MIN_VALUE
                     && можноКопать(мир, new net.minecraft.core.BlockPos(this.центр.getX() + dx, в - слой, this.центр.getZ() + dz), дом, ты)) {
                     if (++годных >= хватит) {
                        return годных;
                     }
                  }
               }
            }
         }

         return годных;
      }
   }
}

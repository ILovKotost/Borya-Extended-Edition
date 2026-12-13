package net.donila.friend.home;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public final class BoryaBed {
   public static final String МОЯ = "моя кровать";
   public static final String ЗАНЯЛ = "ты лёг в мою кровать";
   public static final String СЛОМАЛИ = "сломали мою кровать";
   private static final Object ГДЕ_БЫЛА = new Object();
   private static final Object НОВАЯ = new Object();
   public static final String ПЕРЕНЁС = "перенёс кровать";
   public static final String МОКНУ = "сплю под дождём";
   public static final int ПЕРЕНОСОВ = 2;
   private static final int РЯДОМ = 4;
   private static final int ИСКАТЬ = 48;
   private net.minecraft.core.BlockPos где;
   private boolean назначена;
   private net.minecraft.core.BlockPos недоступна;
   private long ночьНедоступна = -1L;
   private net.minecraft.world.level.block.Block несу;
   private net.minecraft.core.BlockPos взялОтсюда;
   private net.minecraft.core.BlockPos несуВ;
   private net.minecraft.core.Direction несуСмотрит;
   private double мимоСнял = -1.0;
   private double мимоПоставил = -1.0;
   private net.minecraft.core.BlockPos уступил;
   private long уступилДо = -1L;
   private double мимоВорча = -1.0;
   private int трещины = -1;
   private int переносов;
   private long ночьПереносов = -1L;
   static final double ВИДИТ_МЕСТО = 16.0;
   private long целаВидел = -1L;
   static final int НА_ГЛАЗАХ = 40;
   static final double ВПЛОТНУЮ = 2.5;
   private boolean новуюСказать;
   private long новуюС;
   private static final long НОВУЮ_ПОМНИТ = 6000L;
   private static final double НОВУЮ_БЛИЖЕ = 6.0;
   private static final double НОВУЮ_ТЫ_БЛИЖЕ = 16.0;
   private net.minecraft.core.BlockPos замена;
   private long ночьЗамены = -1L;
   private long ночьВорчал = -1L;

   public net.minecraft.core.BlockPos где() {
      return this.где;
   }

   public void уступил(net.minecraft.core.BlockPos где, long до) {
      this.уступил = где == null ? null : где.immutable();
      this.уступилДо = до;
   }

   public boolean уступлена(net.minecraft.core.BlockPos где, long сейчас) {
      return this.уступил != null && this.уступил.equals(где) && сейчас < this.уступилДо;
   }

   public double мимоСнял() {
      return this.мимоСнял;
   }

   public double мимоПоставил() {
      return this.мимоПоставил;
   }

   public void мимоСнял(double градусов) {
      this.мимоСнял = градусов;
   }

   public void мимоПоставил(double градусов) {
      this.мимоПоставил = градусов;
   }

   public double мимоВорча() {
      return this.мимоВорча;
   }

   public void мимоВорча(double градусов) {
      this.мимоВорча = градусов;
   }

   public int трещины() {
      return this.трещины;
   }

   public void трещины(int стадия) {
      this.трещины = стадия;
   }

   public void недоступна(net.minecraft.core.BlockPos кровать, net.minecraft.server.level.ServerLevel мир) {
      this.недоступна = кровать.immutable();
      this.ночьНедоступна = мир.getOverworldClockTime() / 24000L;
   }

   public boolean доступна(net.minecraft.core.BlockPos кровать, net.minecraft.server.level.ServerLevel мир) {
      return !кровать.equals(this.недоступна) || мир.getOverworldClockTime() / 24000L != this.ночьНедоступна;
   }

   public boolean назначена() {
      return this.назначена;
   }

   public void назначить(BoryaEntity who, net.minecraft.core.BlockPos изголовье) {
      this.где = изголовье.immutable();
      this.назначена = true;
      this.новуюСказать = false;
      McFriend.LOGGER.info("Боря: моя кровать — {} (назначили)", this.где.toShortString());
      записать(who, "моя кровать", "назначили");
   }

   public void проверить(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && this.несу == null) {
         Set<net.minecraft.core.BlockPos> игроков = кроватиИгроков(мир);
         HomeMemory.Дом дом = who.дом().дом();
         if (this.где != null) {
            if (!мир.isLoaded(this.где)) return; // Do not forget beds in unloaded chunks.
            if (!изголовье(мир, this.где)) {
               if (мир.isLoaded(this.где)) {
                  this.потерял(who, "сломали мою кровать", "сломали");
               }
            } else if (this.назначена || дом != null && вДоме(дом, this.где)) {
               if (!this.назначена && игроков.contains(this.где)) {
                  this.потерял(who, null, "кровать занята игроком");
               }
            } else {
               this.потерял(who, null, "она не в главном доме");
            }
         }

         if (this.где == null && дом != null) {
            net.minecraft.core.BlockPos новая = выбрать(мир, дом, игроков);
            if (новая != null) {
               this.где = новая;
               this.назначена = false;
               this.новуюСказать = true;
               this.новуюС = мир.getGameTime();
               McFriend.LOGGER.info("Боря: моя кровать — {} (свободная в доме)", новая.toShortString());
               записать(who, "моя кровать", "свободная в доме");
            }
         }
      }
   }

   public static boolean заметилПропажу(BoryaEntity who, net.minecraft.core.BlockPos где, long целаВидел) {
      double даль = who.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(где));
      return даль <= 2.5 ? true : целаВидел >= 0L && who.level().getGameTime() - целаВидел <= 40L && видитМесто(who, где);
   }

   public void глядеть(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && this.где != null && this.несу == null && мир.isLoaded(this.где)) {
         if (изголовье(мир, this.где)) {
            if (видитМесто(who, this.где)) {
               this.целаВидел = мир.getGameTime();
            }
         } else {
            if (мир.isLoaded(this.где)) {
               this.потерял(who, "сломали мою кровать", "сломали");
            }
         }
      }
   }

   public static boolean видитМесто(BoryaEntity who, net.minecraft.core.BlockPos где) {
      net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atCenterOf(где);
      double даль = who.getEyePosition().distanceTo(середина);
      return даль <= 2.5 ? true : даль <= 16.0 && Sights.передГлазами(who, середина) && Sights.видноВКлетке(who, где);
   }

   public void нетНаМесте(BoryaEntity who) {
      if (this.где != null && who.level() instanceof net.minecraft.server.level.ServerLevel мир && !изголовье(мир, this.где)) {
         this.потерял(who, "сломали мою кровать", "сломали — пришёл, а её нет");
      }
   }

   private void потерял(BoryaEntity who, String событие, String почему) {
      McFriend.LOGGER.info("Боря: кровать {} больше не моя — {}", this.где.toShortString(), почему);
      if (событие != null) {
         записать(who, событие, почему);
      }

      if ("сломали мою кровать".equals(событие) && !who.isSleeping() && Remark.сказать(who, Lines.КРОВАТЬ_СЛОМАЛИ, ГДЕ_БЫЛА)) {
         who.смотретьПокаГоворит(new net.minecraft.world.phys.Vec3(this.где.getX() + 0.5, this.где.getY() + 0.3, this.где.getZ() + 0.5), ГДЕ_БЫЛА);
      }

      this.где = null;
      this.назначена = false;
      this.новуюСказать = false;
   }

   public void сказатьПроНовую(BoryaEntity who) {
      if (this.новуюСказать && this.где != null) {
         if (this.где.equals(who.getSleepingPos().orElse(null)) || who.level().getGameTime() - this.новуюС > 6000L) {
            this.новуюСказать = false;
         } else if (!who.isSleeping() && !who.вОбмороке() && !who.bubble().говорит()) {
            Task дело = who.tasks().current();
            if (!who.злится()
               && !who.fleeing()
               && (дело == null || дело instanceof NothingToDo || дело instanceof Sleep || "ходить за мной".equals(дело.name()))) {
               if (!(this.где.distToCenterSqr(who.position()) > 36.0) && who.level().getNearestPlayer(who, 16.0) != null) {
                  if (Remark.сказать(who, Lines.НОВАЯ_КРОВАТЬ, НОВАЯ, Set.of("сам"))) {
                     this.новуюСказать = false;
                     who.смотретьПокаГоворит(new net.minecraft.world.phys.Vec3(this.где.getX() + 0.5, this.где.getY() + 0.3, this.где.getZ() + 0.5), НОВАЯ);
                  }
               }
            }
         }
      }
   }

   private static void записать(BoryaEntity who, String событие, String как) {
      who.diary().write(who.level().getGameTime(), событие, как, "кровать", 1, "кровать");
   }

   static int кроватейВДоме(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом) {
      Placed поставил = Placed.of(мир);
      return (int)мир.getPoiManager()
         .findAllClosestFirstWithType(
            тип -> тип.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
            где -> поставил.есть(где) && изголовье(мир, где) && вДоме(дом, где),
            net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z()),
            48,
            net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY
         )
         .count();
   }

   public static Set<net.minecraft.core.BlockPos> кроватиТвои(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      Set<net.minecraft.core.BlockPos> твои = new HashSet<>(кроватиИгроков(мир));
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return твои;
      } else {
         net.minecraft.core.BlockPos своя = who.кровать().где();
         Placed поставил = Placed.of(мир);
         мир.getPoiManager()
            .findAllClosestFirstWithType(
               тип -> тип.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
               где -> поставил.есть(где) && изголовье(мир, где) && вДоме(дом, где) && !где.equals(своя),
               net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z()),
               48,
               net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY
            )
            .forEach(пара -> твои.add((net.minecraft.core.BlockPos)пара.getSecond()));
         return твои;
      }
   }

   static net.minecraft.core.BlockPos выбрать(net.minecraft.server.level.ServerLevel мир, HomeMemory.Дом дом, Set<net.minecraft.core.BlockPos> игроков) {
      {
         net.minecraft.core.BlockPos от = null;

         for (net.minecraft.core.BlockPos к : игроков) {
            if (вДоме(дом, к)) {
               от = к;
               break;
            }
         }

         if (от == null) {
            от = net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z());
         }

         return мир.getPoiManager()
            .findAllClosestFirstWithType(
               тип -> тип.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
               где -> !игроков.contains(где) && изголовье(мир, где) && вДоме(дом, где),
               от,
               48,
               net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY
            )
            .map(пара -> (net.minecraft.core.BlockPos)пара.getSecond())
            .findFirst()
            .orElse(null);
      }
   }

   public net.minecraft.core.BlockPos замена(net.minecraft.server.level.ServerLevel мир) {
      return мир.getOverworldClockTime() / 24000L == this.ночьЗамены ? this.замена : null;
   }

   public void замена(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      this.замена = где.immutable();
      this.ночьЗамены = мир.getOverworldClockTime() / 24000L;
   }

   public void ворчит(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, String кто) {
      long ночь = мир.getOverworldClockTime() / 24000L;
      if (ночь != this.ночьВорчал) {
         this.ночьВорчал = ночь;
         McFriend.LOGGER.info("Боря: в моей кровати {} — ворчу, лягу в другую", кто);
         записать(who, "ты лёг в мою кровать", кто);
      }
   }

   public static String ктоВней(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      for (net.minecraft.server.level.ServerPlayer игрок : мир.players()) {
         if (игрок.isSleeping() && где.equals(игрок.getSleepingPos().orElse(null))) {
            return "ты";
         }
      }

      return мир.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(где).inflate(1.0), е -> е.isSleeping() && где.equals(е.getSleepingPos().orElse(null)))
         .stream()
         .map(е -> е.getName().getString())
         .findFirst()
         .orElse(null);
   }

   public static Set<net.minecraft.core.BlockPos> кроватиИгроков(net.minecraft.server.level.ServerLevel мир) {
      Set<net.minecraft.core.BlockPos> все = new HashSet<>();

      for (net.minecraft.server.level.ServerPlayer игрок : мир.getServer().getPlayerList().getPlayers()) {
         if ((игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().pos()) != null && (игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().dimension()) == мир.dimension()) {
            все.add((игрок.getRespawnConfig() == null ? null : игрок.getRespawnConfig().respawnData().pos()));
         }
      }

      return все;
   }

   public static boolean изголовье(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
      return s.getBlock() instanceof net.minecraft.world.level.block.BedBlock && s.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD;
   }

   public static boolean вДоме(HomeMemory.Дом дом, net.minecraft.core.BlockPos p) {
      if (p.getY() >= дом.низ() - 1 && p.getY() <= дом.верх()) {
         float[] x = дом.углыX();
         float[] z = дом.углыZ();
         int n = x.length;
         double px = p.getX() + 0.5;
         double pz = p.getZ() + 0.5;
         if (n < 3) {
            return false;
         } else {
            for (int i = 0; i < n; i++) {
               int j = (i + 1) % n;
               if ((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean подДождём(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos голова) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(голова);
      if (!(s.getBlock() instanceof net.minecraft.world.level.block.BedBlock)) {
         return false;
      } else {
         net.minecraft.core.BlockPos ноги = голова.relative(((net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.BedBlock.FACING)).getOpposite());
         return Weather.падает(мир, голова.above()) == net.minecraft.world.level.biome.Biome.Precipitation.RAIN || Weather.падает(мир, ноги.above()) == net.minecraft.world.level.biome.Biome.Precipitation.RAIN;
      }
   }

   public boolean несёт() {
      return this.несу != null;
   }

   public net.minecraft.world.level.block.Block несу() {
      return this.несу;
   }

   public net.minecraft.core.BlockPos взялОтсюда() {
      return this.взялОтсюда;
   }

   public net.minecraft.core.BlockPos несуВ() {
      return this.несуВ;
   }

   public net.minecraft.core.Direction несуСмотрит() {
      return this.несуСмотрит;
   }

   public void несуВ(net.minecraft.core.BlockPos голова, net.minecraft.core.Direction смотрит) {
      this.несуВ = голова.immutable();
      this.несуСмотрит = смотрит;
   }

   public boolean можноПеренести(net.minecraft.server.level.ServerLevel мир) {
      return мир.getOverworldClockTime() / 24000L != this.ночьПереносов || this.переносов < 2;
   }

   public void взял(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos куда, net.minecraft.core.Direction смотрит) {
      if (this.где != null && изголовье(мир, this.где)) {
         net.minecraft.core.BlockPos голова = this.где;
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(голова);
         net.minecraft.core.BlockPos ноги = голова.relative(((net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.BedBlock.FACING)).getOpposite());
         net.minecraft.world.level.block.state.BlockState н = мир.getBlockState(ноги);
         long ночь = мир.getOverworldClockTime() / 24000L;
         if (ночь != this.ночьПереносов) {
            this.ночьПереносов = ночь;
            this.переносов = 0;
         }

         this.переносов++;
         this.несу = s.getBlock();
         this.взялОтсюда = голова.immutable();
         this.несуВ(куда, смотрит);
         this.где = null;
         this.назначена = false;
         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(this.несу));
         who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 2.0F);
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         мир.destroyBlock(голова, false, who);
         if (н.getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
            мир.levelEvent(2001, ноги, net.minecraft.world.level.block.Block.getId(н));
            if (мир.getBlockState(ноги).getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
               мир.removeBlock(ноги, false);
            }
         }

         McFriend.LOGGER.info("Боря: снял кровать {} — несу под навес в {}", голова.toShortString(), куда.toShortString());
      }
   }

   public void поставил(BoryaEntity who, net.minecraft.core.BlockPos голова, String как) {
      this.где = голова.immutable();
      this.назначена = true;
      this.несу = null;
      this.взялОтсюда = null;
      this.несуВ = null;
      this.несуСмотрит = null;
      изРук(who);
      McFriend.LOGGER.info("Боря: поставил кровать {} — {}", голова.toShortString(), как);
      записать(who, "перенёс кровать", как);
   }

   public void мокну(BoryaEntity who, String почему) {
      McFriend.LOGGER.info("Боря: сплю под дождём — {}", почему);
      записать(who, "сплю под дождём", почему);
   }

   public static void поставить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.level.block.Block кровать, net.minecraft.core.BlockPos голова, net.minecraft.core.Direction смотрит) {
      net.minecraft.world.level.block.state.BlockState s = (net.minecraft.world.level.block.state.BlockState)кровать.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, смотрит);
      net.minecraft.core.BlockPos ноги = голова.relative(смотрит.getOpposite());
      мир.setBlock(ноги, (net.minecraft.world.level.block.state.BlockState)s.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 3);
      мир.setBlock(голова, (net.minecraft.world.level.block.state.BlockState)s.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3);
      net.minecraft.world.level.block.SoundType звук = s.getSoundType();
      мир.playSound(null, голова, звук.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, (звук.getVolume() + 1.0F) / 2.0F, звук.getPitch() * 0.8F);
      мир.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE, голова, net.minecraft.world.level.gameevent.GameEvent.Context.of(who, s));
   }

   public static net.minecraft.world.phys.Vec3 середина(net.minecraft.core.BlockPos голова, net.minecraft.core.Direction смотрит) {
      return net.minecraft.world.phys.Vec3.atLowerCornerOf(голова).add(0.5 - смотрит.getStepX() * 0.5, 0.5625, 0.5 - смотрит.getStepZ() * 0.5);
   }

   public static boolean никого(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos голова, net.minecraft.core.BlockPos ноги) {
      net.minecraft.world.phys.AABB где = new net.minecraft.world.phys.AABB(голова).minmax(new net.minecraft.world.phys.AABB(ноги));
      return мир.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, где, е -> е != who).isEmpty();
   }

   public void положитьРядом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, String почему) {
      if (this.несу != null) {
         BoryaBed.Место место = местоРядом(who, мир);
         if (место != null) {
            who.swing(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            поставить(мир, who, this.несу, место.голова(), место.смотрит());
            this.поставил(who, место.голова(), "рядом с собой — " + почему);
         } else {
            изРук(who);
            net.minecraft.world.item.ItemStack осталось = who.stow(new net.minecraft.world.item.ItemStack(this.несу));
            if (осталось.isEmpty()) {
               McFriend.LOGGER.info("Боря: кровать поставить негде — убрал в мешок, поставлю, как найду место ({})", почему);
            } else {
               if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, осталось);
               McFriend.LOGGER.info("Боря: кровать поставить негде, мешок полон — бросил под ноги ({})", почему);
            }

            this.несу = null;
            this.взялОтсюда = null;
            this.несуВ = null;
            this.несуСмотрит = null;
         }
      }
   }

   public boolean изМешка(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.где == null && this.несу == null && !мир.isBrightOutside()) {
         int слот = -1;

         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i).is(net.minecraft.tags.ItemTags.BEDS)) {
               слот = i;
               break;
            }
         }

         if (слот < 0) {
            return false;
         } else {
            BoryaBed.Место место = местоРядом(who, мир);
            if (место == null) {
               return false;
            } else {
               net.minecraft.world.item.ItemStack кровать = who.bag().getItem(слот);
               net.minecraft.world.level.block.Block какая = ((net.minecraft.world.item.BlockItem)кровать.getItem()).getBlock();
               who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
               поставить(мир, who, какая, место.голова(), место.смотрит());
               кровать.shrink(1);
               who.bag().setItem(слот, кровать.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : кровать);
               this.поставил(who, место.голова(), "из мешка");
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static BoryaBed.Место местоРядом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.core.BlockPos у = who.blockPosition();
      net.minecraft.core.BlockPos лучшая = null;
      net.minecraft.core.Direction лучшаяСмотрит = null;
      double лучше = Double.MAX_VALUE;

      for (int dy = -1; dy <= 1; dy++) {
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               net.minecraft.core.BlockPos голова = у.offset(dx, dy, dz);

               for (net.minecraft.core.Direction смотрит : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                  net.minecraft.core.BlockPos ноги = голова.relative(смотрит.getOpposite());
                  if (влезет(мир, голова) && влезет(мир, ноги) && никого(мир, who, голова, ноги)) {
                     boolean сухо = !подДождёмКлетка(мир, голова) && !подДождёмКлетка(мир, ноги);
                     double даль = голова.distSqr(у) - (сухо ? 10000.0 : 0.0);
                     if (даль < лучше) {
                        лучше = даль;
                        лучшая = голова;
                        лучшаяСмотрит = смотрит;
                     }
                  }
               }
            }
         }
      }

      return лучшая == null ? null : new BoryaBed.Место(лучшая.immutable(), лучшаяСмотрит);
   }

   private static void изРук(BoryaEntity who) {
      if (who.getOffhandItem().is(net.minecraft.tags.ItemTags.BEDS)) {
         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
      }
   }

   private static boolean влезет(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos к) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
      net.minecraft.core.BlockPos под = к.below();
      return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced()) && мир.getBlockState(под).isFaceSturdy(мир, под, net.minecraft.core.Direction.UP);
   }

   private static boolean подДождёмКлетка(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos к) {
      return Weather.падает(мир, к) == net.minecraft.world.level.biome.Biome.Precipitation.RAIN;
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      if (this.где != null || this.несу != null) {
         net.minecraft.nbt.CompoundTag к = new net.minecraft.nbt.CompoundTag();
         if (this.где != null) {
            к.putLong("где", this.где.asLong());
            к.putBoolean("назначена", this.назначена);
         }

         if (this.несу != null) {
            к.putString("несу", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.несу).toString());
            if (this.взялОтсюда != null) {
               к.putLong("откуда", this.взялОтсюда.asLong());
            }

            if (this.несуВ != null && this.несуСмотрит != null) {
               к.putLong("куда", this.несуВ.asLong());
               к.putInt("смотрит", this.несуСмотрит.get2DDataValue());
            }
         }

         tag.put("Кровать", к);
      }
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      if (tag.contains("Кровать")) {
         net.minecraft.nbt.CompoundTag к = tag.getCompoundOrEmpty("Кровать");
         this.где = к.contains("где") ? net.minecraft.core.BlockPos.of(к.getLong("где").orElse(0L)) : null;
         this.назначена = к.getBoolean("назначена").orElse(false);
         if (к.contains("несу")) {
            net.minecraft.world.level.block.Block какая = (net.minecraft.world.level.block.Block)net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(к.getString("несу").orElse("")));
            this.несу = какая instanceof net.minecraft.world.level.block.BedBlock ? какая : net.minecraft.world.level.block.Blocks.BED.red();
            this.взялОтсюда = к.contains("откуда") ? net.minecraft.core.BlockPos.of(к.getLong("откуда").orElse(0L)) : null;
            if (к.contains("куда")) {
               this.несуВ = net.minecraft.core.BlockPos.of(к.getLong("куда").orElse(0L));
               this.несуСмотрит = net.minecraft.core.Direction.from2DDataValue(к.getInt("смотрит").orElse(0));
            }
         }
      }
   }

   static {
      Diary.класс("моя кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("ты лёг в мою кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("сломали мою кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("перенёс кровать", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("сплю под дождём", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   private record Место(net.minecraft.core.BlockPos голова, net.minecraft.core.Direction смотрит) {
   }
}

package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class ПодЗемлёй {
   public static volatile boolean намёкСейчас;
   static final double ДАЛЬ = 16.0;
   static final double ТЫ_ДАЛЬШЕ = 16.0;
   static final long ВИД_РАЗ_В = 2400L;
   static final long УГОЛЬ_РАЗ_В = 3600L;
   static final long МНОГО_РАЗ_В = 2400L;
   static final double ЖИЛА = 3.0;
   static final int ПОЛНО = 3;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int ТЕМНО = 3;
   private final Map<ПодЗемлёй.Руда, Long> назвалВ = new EnumMap<>(ПодЗемлёй.Руда.class);
   private final Set<ПодЗемлёй.Руда> называл = EnumSet.noneOf(ПодЗемлёй.Руда.class);
   private final Set<net.minecraft.core.BlockPos> названные = new HashSet<>();
   private final Set<net.minecraft.core.BlockPos> тыЛомал = new HashSet<>();
   static final int ЖИЛА_ДАЛЬ = 8;
   static final int ЖИЛА_БЛОКОВ = 64;
   static final long ЛАВА_РАЗ_В = 1200L;
   private long лаваВ = -1200L;
   private long многоВ = -2400L;
   private ПодЗемлёй.Показ ждёт;
   public static volatile boolean последняяЛаваПод;
   static final double ОБРОНИЛ = 10.0;
   static final long ПОМНИТ_ВЫКОПАЛ = 6000L;
   static final long НАВЕРХУ = 40L;
   private final List<ПодЗемлёй.Выкопал> выкопал = new ArrayList<>();
   private net.minecraft.world.entity.item.ItemEntity обронил;
   private final Set<UUID> недостал = new HashSet<>();
   private final Map<net.minecraft.world.item.Item, Integer> твоя = new LinkedHashMap<>();
   private long тыНаверхуС = -1L;
   static final double ОТДАТЬ_ИЩЕТ = 64.0;
   private final Map<UUID, Long> слушал = new HashMap<>();
   static final long СЛУШАТЬ_РАЗ_В = 400L;
   private long слушалВ = -400L;
   static final double ЗА_СТЕНОЙ = 8.0;
   static final int МНОГО_ЗЛЫХ = 3;
   private net.minecraft.world.entity.Mob слышен;
   static final double НАЗВАТЬ = 0.6666666666666666;
   static final long ТЕМНОТА_РАЗ_В = 1800L;
   static final double ТЕМНОТА_БЛИЖЕ = 16.0;
   static final long ТЕМНОТА_ПОМНИТ = 6000L;
   private final Map<String, Long> темнотаВид = new HashMap<>();
   private final Map<UUID, Long> темнотаПро = new HashMap<>();
   private net.minecraft.world.phys.Vec3 тыГде;
   private net.minecraft.world.phys.Vec3 тыШёл = net.minecraft.world.phys.Vec3.ZERO;
   static final double ИДЁШЬ = 0.4;
   static final double ЗВЕРЬ_ДАЛЬ = 12.0;
   static final long СПОКОЙНО = 100L;
   private ПодЗемлёй.Встреча встреча;
   private final Map<net.minecraft.resources.Identifier, String> вспомнить = new LinkedHashMap<>();
   private long злойЖдёмВ = -4611686018427387904L;
   static final long ПРИМЕТА_РАЗ_В = 2400L;
   static final long ГРАВИЙ_РАЗ_В = 1200L;
   static final int КАПЛИ_ДАЛЬ = 8;
   static final int ЛАВА_СЛЫШНО = 8;
   private final Map<String, Long> приметаВ = new HashMap<>();
   private final Set<net.minecraft.core.BlockPos> капалоГде = new HashSet<>();
   static final double НАВЕРХУ_С = 3.0;
   static final double ВНИЗУ_ДО = -2.0;
   static final double ПОД_НОГАМИ = 4.0;

   public static ПодЗемлёй.Руда руда(net.minecraft.world.level.block.state.BlockState state) {
      if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("coal_ores")))) {
         return ПодЗемлёй.Руда.УГОЛЬ;
      } else if (state.is(net.minecraft.tags.BlockTags.IRON_ORES)) {
         return ПодЗемлёй.Руда.ЖЕЛЕЗО;
      } else if (state.is(net.minecraft.tags.BlockTags.COPPER_ORES)) {
         return ПодЗемлёй.Руда.МЕДЬ;
      } else if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("redstone_ores")))) {
         return ПодЗемлёй.Руда.КРАСНАЯ;
      } else if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("lapis_ores")))) {
         return ПодЗемлёй.Руда.ЛАЗУРИТ;
      } else if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("gold_ores")))) {
         return ПодЗемлёй.Руда.ЗОЛОТО;
      } else if (state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("emerald_ores")))) {
         return ПодЗемлёй.Руда.ИЗУМРУД;
      } else {
         return state.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("diamond_ores"))) ? ПодЗемлёй.Руда.АЛМАЗ : null;
      }
   }

   public ПодЗемлёй.Показ ждёт() {
      return this.ждёт;
   }

   public ПодЗемлёй.Показ взять() {
      ПодЗемлёй.Показ п = this.ждёт;
      this.ждёт = null;
      return п;
   }

   public boolean показГоден(BoryaEntity who, double отМеста) {
      ПодЗемлёй.Показ п = this.ждёт;
      if (п == null) {
         return false;
      } else {
         boolean много = п.нужно().contains("много");
         if (!много && руда(who.level().getBlockState(п.где())) == null) {
            McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", п.где().toShortString());
            this.ждёт = null;
            return false;
         } else if (п.откуда() != null && who.position().distanceTo(п.откуда()) > отМеста) {
            McFriend.LOGGER.info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", п.где().toShortString(), (int)отМеста);
            this.ждёт = null;
            return false;
         } else {
            return true;
         }
      }
   }

   public ПодЗемлёй.Показ взятьСейчас(BoryaEntity who) {
      ПодЗемлёй.Показ п = this.взять();
      if (п != null && !п.нужно().contains("много")) {
         net.minecraft.world.level.Level мир = who.level();
         net.minecraft.core.BlockPos блок = ближнийВЖиле(мир, who, п.где());
         Map<String, String> слова = new HashMap<>(п.слова());
         if (слова.containsKey("где")) {
            слова.put("где", где(who, блок));
         }

         return new ПодЗемлёй.Показ(блок, net.minecraft.world.phys.Vec3.atCenterOf(блок), п.вид(), п.нужно(), Map.copyOf(слова), п.когда(), п.взгляд(), п.голос(), п.откуда());
      } else {
         return п;
      }
   }

   static net.minecraft.core.BlockPos ближнийВЖиле(net.minecraft.world.level.Level мир, BoryaEntity who, net.minecraft.core.BlockPos где) {
      ПодЗемлёй.Руда какая = руда(мир.getBlockState(где));
      if (какая == null) {
         return где;
      } else {
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
         net.minecraft.core.BlockPos лучшая = где;
         double ближе = net.minecraft.world.phys.Vec3.atCenterOf(где).distanceToSqr(глаза);
         int r = (int)Math.ceil(3.0);
         net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();

         for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
               for (int dz = -r; dz <= r; dz++) {
                  к.set(где.getX() + dx, где.getY() + dy, где.getZ() + dz);
                  if (!(к.distSqr(где) > 9.0) && руда(мир.getBlockState(к)) == какая) {
                     double д = net.minecraft.world.phys.Vec3.atCenterOf(к).distanceToSqr(глаза);
                     if (д < ближе && видит(мир, who, к)) {
                        ближе = д;
                        лучшая = к.immutable();
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   public static void подключить() {
      AttackBlockCallback.EVENT.register((AttackBlockCallback)(ты, мир, рука, где, сторона) -> {
         if (мир instanceof net.minecraft.server.level.ServerLevel сервер && !ты.isSpectator()) {
            if (мир.getBlockState(где.above()).is(net.minecraft.world.level.block.Blocks.GRAVEL)) {
               for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(16.0))) {
                  боря.подЗемлёй().гравийНад(боря, где.above());
               }
            }

            ПодЗемлёй.Руда какая = руда(мир.getBlockState(где));
            if (какая != null) {
               Set<net.minecraft.core.BlockPos> жила = жила(мир, где, какая);

               for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(где).inflate(18.0))) {
                  боря.подЗемлёй().тыЛомаешь(боря, где, жила);
               }
            }
         }

         return net.minecraft.world.InteractionResult.PASS;
      });
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof net.minecraft.server.level.ServerLevel сервер && !ты.isSpectator()) {
            for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(16.0))) {
               боря.подЗемлёй().тыСломал(боря, ты, где);
               боря.подЗемлёй().тыВыкопал(сервер, где, что);
            }
         }
      });
   }

   void тыЛомаешь(BoryaEntity who, net.minecraft.core.BlockPos где, Set<net.minecraft.core.BlockPos> жила) {
      this.тыЛомал.addAll(жила);
      ПодЗемлёй.Показ п = this.ждёт;
      if (п != null && !п.нужно().contains("много") && жила.stream().anyMatch(б -> б.distSqr(п.где()) <= 9.0)) {
         this.ждёт = null;
         McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", где.toShortString());
      }
   }

   boolean лаваПоказ(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos где, Кирка.Решение какая) {
      long сейчас = мир.getGameTime();
      ПодЗемлёй.Руда рл = руда(мир.getBlockState(где));
      if (рл != null
         && this.ждёт == null
         && сейчас - this.лаваВ >= 1200L
         && !this.названные.stream().anyMatch(н -> н.distSqr(где) <= 9.0)
         && ты(who) != null) {
         this.ждёт = new ПодЗемлёй.Показ(
            где.immutable(),
            net.minecraft.world.phys.Vec3.atCenterOf(где),
            какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
            лаваМетки(мир, какая, где),
            Map.of("где", где(who, где), "руда", рл.название),
            сейчас,
            null,
            null,
            who.position()
         );
         this.назвал(сейчас, рл, где);
         this.лаваВ = сейчас;
         McFriend.LOGGER
            .info(
               "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу",
               new Object[]{рл.метка, где.toShortString(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
            );
         return true;
      } else {
         return false;
      }
   }

   static Set<String> лаваМетки(net.minecraft.server.level.ServerLevel мир, Кирка.Решение какая, net.minecraft.core.BlockPos где) {
      boolean под = какая == Кирка.Решение.ЛАВА_У && Кирка.жилаНадЛавой(мир, где);
      последняяЛаваПод = под;
      McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", где.toShortString(), под ? "под ней" : "сбоку");
      return под ? Set.of("под") : Set.of();
   }

   boolean тыЛомалЖилу(net.minecraft.core.BlockPos где) {
      return this.тыЛомал.stream().anyMatch(н -> н.distSqr(где) <= 9.0);
   }

   static Set<net.minecraft.core.BlockPos> жила(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где, ПодЗемлёй.Руда какая) {
      Set<net.minecraft.core.BlockPos> жила = new HashSet<>();
      ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
      жила.add(где.immutable());
      очередь.add(где.immutable());
      int r = (int)Math.ceil(3.0);

      while (!очередь.isEmpty() && жила.size() < 64) {
         net.minecraft.core.BlockPos б = очередь.poll();

         for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
               for (int dz = -r; dz <= r; dz++) {
                  net.minecraft.core.BlockPos к = б.offset(dx, dy, dz);
                  if (!(к.distSqr(б) > 9.0) && !(к.distSqr(где) > 64.0) && !жила.contains(к) && руда(мир.getBlockState(к)) == какая) {
                     жила.add(к);
                     очередь.add(к);
                  }
               }
            }
         }
      }

      return жила;
   }

   void тыСломал(BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.core.BlockPos где) {
      if (свободен(who) && Теснота.подЗемлёй(who.level(), who.blockPosition())) {
         net.minecraft.world.level.Level мир = who.level();
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
         net.minecraft.core.BlockPos лучшая = null;
         ПодЗемлёй.Руда какая = null;

         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            net.minecraft.core.BlockPos к = где.relative(d);
            ПодЗемлёй.Руда р = руда(мир.getBlockState(к));
            if (р != null && (какая == null || какая.цена < р.цена) && !(net.minecraft.world.phys.Vec3.atCenterOf(к).distanceTo(глаза) > 16.0) && видит(мир, who, к)) {
               лучшая = к;
               какая = р;
            }
         }

         if (лучшая != null && !who.кирка().мояЖила(лучшая) && this.можноНазвать(мир.getGameTime(), какая, лучшая)) {
            Set<String> нужно = Set.of(какая.метка);
            Set<String> есть = this.называл.contains(какая) ? Set.of(какая.метка, "снова") : Set.of(какая.метка);
            who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(лучшая), this);
            if (Remark.сказать(who, Lines.ШАХТА_ВСКРЫЛ, this, есть, нужно)) {
               this.назвал(мир.getGameTime(), какая, лучшая);
               who.кирка().показал(who, лучшая, какая);
               McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", какая.метка, лучшая.toShortString());
            }
         }
      }
   }

   public void tick(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         if (who.tickCount % 10 == 0) {
            this.искатьОброненное(мир, who);
            this.следитьНаверху(мир, who);
         }

         if (who.tickCount % 10 == 0) {
            this.следитьЗаТобой(who);
         }

         if (who.tickCount % 20 == 0) {
            this.живое(мир, who);
            this.темнотаБлиже(who);
         }

         if (who.tickCount % 40 == 0) {
            this.приметы(мир, who);
            if (this.ждёт != null && мир.getGameTime() - this.ждёт.когда() > 600L) {
               this.ждёт = null;
            }

            this.названные.removeIf(к -> к.distSqr(who.blockPosition()) > 4096.0);
            this.тыЛомал.removeIf(к -> к.distSqr(who.blockPosition()) > 4096.0);
            if (this.ждёт == null && this.встреча == null && !who.постройки().естьВстреча() && свободен(who) && Теснота.подЗемлёй(мир, who.blockPosition())) {
               net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(
                  who.getX(), who.getY(), who.getZ(), 16.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive()
               );
               if (ты != null) {
                  this.осмотреть(мир, who);
               }
            }
         }
      }
   }

   private void осмотреть(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      net.minecraft.core.BlockPos центр = net.minecraft.core.BlockPos.containing(глаза);
      int r = 16;
      List<net.minecraft.core.BlockPos> видно = new ArrayList<>();
      net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int dx = -r; dx <= r; dx++) {
         for (int dy = -r; dy <= r; dy++) {
            for (int dz = -r; dz <= r; dz++) {
               if (dx * dx + dy * dy + dz * dz <= r * r) {
                  к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                  if (руда(мир.getBlockState(к)) != null && видит(мир, who, к)) {
                     видно.add(к.immutable());
                  }
               }
            }
         }
      }

      if (!видно.isEmpty()) {
         видно.sort(Comparator.comparingDouble(р -> net.minecraft.world.phys.Vec3.atCenterOf(р).distanceToSqr(глаза)));
         List<net.minecraft.core.BlockPos> жилы = new ArrayList<>();

         for (net.minecraft.core.BlockPos р : видно) {
            if (жилы.stream().noneMatch(ж -> ж.distSqr(р) <= 9.0)) {
               жилы.add(р);
            }
         }

         жилы.removeIf(ж -> this.названные.stream().anyMatch(н -> н.distSqr(ж) <= 9.0));
         жилы.removeIf(ж -> this.тыЛомал.stream().anyMatch(н -> н.distSqr(ж) <= 9.0));
         net.minecraft.world.entity.player.Player тыВШахте = Кирка.ты(мир, who, 64.0);
         Map<net.minecraft.core.BlockPos, Кирка.Решение> решено = new HashMap<>();
         жилы.removeIf(ж -> {
            Кирка.Решение рx = Кирка.вместоПоказа(мир, who, тыВШахте, ж);
            if (рx != null) {
               решено.put(ж, рx);
            }

            return рx == Кирка.Решение.ДОБУДЕТ || рx == Кирка.Решение.МОЛЧА;
         });
         if (!жилы.isEmpty()) {
            long сейчас = мир.getGameTime();
            if (сейчас - this.лаваВ >= 1200L) {
               net.minecraft.core.BlockPos уЛавы = null;
               Кирка.Решение какая = null;

               for (net.minecraft.core.BlockPos ж : жилы) {
                  Кирка.Решение рx = решено.get(ж);
                  if ((рx == Кирка.Решение.ЛАВА_У || рx == Кирка.Решение.ЛАВА_ЗА)
                     && (уЛавы == null || net.minecraft.world.phys.Vec3.atCenterOf(ж).distanceToSqr(глаза) < net.minecraft.world.phys.Vec3.atCenterOf(уЛавы).distanceToSqr(глаза))) {
                     уЛавы = ж;
                     какая = рx;
                  }
               }

               ПодЗемлёй.Руда рл = уЛавы == null ? null : руда(мир.getBlockState(уЛавы));
               if (рл != null) {
                  this.ждёт = new ПодЗемлёй.Показ(
                     уЛавы,
                     net.minecraft.world.phys.Vec3.atCenterOf(уЛавы),
                     какая == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
                     лаваМетки(мир, какая, уЛавы),
                     Map.of("где", где(who, уЛавы), "руда", рл.название),
                     сейчас,
                     null,
                     null,
                     who.position()
                  );
                  this.назвал(сейчас, рл, уЛавы);
                  this.лаваВ = сейчас;
                  McFriend.LOGGER
                     .info(
                        "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                        new Object[]{рл.метка, уЛавы.toShortString(), какая == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
                     );
                  return;
               }
            }

            if (жилы.size() >= 3 && сейчас - this.многоВ >= 2400L) {
               net.minecraft.core.BlockPos ближняя = ближняя(жилы, глаза);
               this.ждёт = new ПодЗемлёй.Показ(
                  ближняя, net.minecraft.world.phys.Vec3.atCenterOf(ближняя), Lines.ШАХТА_ЗАМЕТИЛ, Set.of("много"), Map.of(), сейчас, null, null, who.position()
               );
               this.многоВ = сейчас;
               this.названные.addAll(жилы);
            } else {
               net.minecraft.core.BlockPos лучшая = null;
               ПодЗемлёй.Руда какая = null;

               for (net.minecraft.core.BlockPos жx : жилы) {
                  ПодЗемлёй.Руда рx = руда(мир.getBlockState(жx));
                  if (рx != null && (какая == null || какая.цена < рx.цена)) {
                     лучшая = жx;
                     какая = рx;
                  }
               }

               boolean другаяРядом = видно.stream().anyMatch(рx -> руда(мир.getBlockState(рx)) != ПодЗемлёй.Руда.УГОЛЬ);
               if (какая != null
                  && (какая != ПодЗемлёй.Руда.УГОЛЬ || жилы.size() <= 1 && !другаяРядом)
                  && !who.кирка().мояЖила(лучшая)
                  && this.можноНазвать(сейчас, какая, лучшая)) {
                  Кирка.Решение решение = решено.get(лучшая);
                  if (решение != Кирка.Решение.ЛАВА_У && решение != Кирка.Решение.ЛАВА_ЗА) {
                     net.minecraft.world.level.block.state.BlockState какЕсть = мир.getBlockState(лучшая);
                     if (!Кирка.былаБы(who, какЕсть) || !намёкСейчас && who.getRandom().nextInt(5) != 0) {
                        if (темно(мир, лучшая)) {
                           this.ждёт = new ПодЗемлёй.Показ(
                              лучшая,
                              net.minecraft.world.phys.Vec3.atCenterOf(лучшая),
                              Lines.ШАХТА_ЗАМЕТИЛ,
                              Set.of("в темноте"),
                              Map.of("где", где(who, лучшая), "руда", какая.название),
                              сейчас,
                              какая.взгляд,
                              какая.голос,
                              who.position()
                           );
                        } else {
                           this.ждёт = new ПодЗемлёй.Показ(
                              лучшая,
                              net.minecraft.world.phys.Vec3.atCenterOf(лучшая),
                              Lines.ШАХТА_ЗАМЕТИЛ,
                              Set.of(какая.метка),
                              Map.of("где", где(who, лучшая)),
                              сейчас,
                              null,
                              null,
                              who.position()
                           );
                        }

                        this.назвал(сейчас, какая, лучшая);
                        McFriend.LOGGER.info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{какая.метка, лучшая.toShortString(), жилы.size()});
                     } else {
                        намёкСейчас = false;
                        this.ждёт = new ПодЗемлёй.Показ(
                           лучшая,
                           net.minecraft.world.phys.Vec3.atCenterOf(лучшая),
                           Lines.ШАХТА_НЕ_ВЗЯТЬ,
                           Set.of(),
                           Map.of("где", где(who, лучшая), "руда", какая.название, "кирка", Кирка.какаяНужна(какЕсть)),
                           сейчас,
                           null,
                           null,
                           who.position()
                        );
                        this.назвал(сейчас, какая, лучшая);
                        McFriend.LOGGER
                           .info("Боря: под землёй — {} в {}: была бы у меня {}", new Object[]{какая.метка, лучшая.toShortString(), Кирка.какаяНужна(какЕсть)});
                     }
                  } else {
                     this.ждёт = new ПодЗемлёй.Показ(
                        лучшая,
                        net.minecraft.world.phys.Vec3.atCenterOf(лучшая),
                        решение == Кирка.Решение.ЛАВА_У ? Lines.ШАХТА_ЛАВА_У : Lines.ШАХТА_ЛАВА_ЗА,
                        лаваМетки(мир, решение, лучшая),
                        Map.of("где", где(who, лучшая), "руда", какая.название),
                        сейчас,
                        null,
                        null,
                        who.position()
                     );
                     this.назвал(сейчас, какая, лучшая);
                     McFriend.LOGGER
                        .info(
                           "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                           new Object[]{какая.метка, лучшая.toShortString(), решение == Кирка.Решение.ЛАВА_У ? "видна" : "за камнем"}
                        );
                  }
               }
            }
         }
      }
   }

   private boolean можноНазвать(long сейчас, ПодЗемлёй.Руда какая, net.minecraft.core.BlockPos где) {
      if (this.названные.stream().anyMatch(н -> н.distSqr(где) <= 9.0)) {
         return false;
      } else if (какая.всегда()) {
         return true;
      } else {
         Long было = this.назвалВ.get(какая);
         return было == null || сейчас - было >= (какая == ПодЗемлёй.Руда.УГОЛЬ ? 3600L : 2400L);
      }
   }

   private void назвал(long сейчас, ПодЗемлёй.Руда какая, net.minecraft.core.BlockPos где) {
      this.назвалВ.put(какая, сейчас);
      this.называл.add(какая);
      this.названные.add(где);
   }

   void недостал(net.minecraft.world.entity.item.ItemEntity e) {
      if (this.недостал.size() > 64) {
         this.недостал.clear();
      }

      this.недостал.add(e.getUUID());
   }

   static boolean рудное(net.minecraft.world.item.ItemStack s) {
      return !s.is(net.minecraft.world.item.Items.COAL)
            && !s.is(net.minecraft.world.item.Items.RAW_IRON)
            && !s.is(net.minecraft.world.item.Items.RAW_GOLD)
            && !s.is(net.minecraft.world.item.Items.REDSTONE)
            && !s.is(net.minecraft.world.item.Items.LAPIS_LAZULI)
            && !s.is(net.minecraft.world.item.Items.EMERALD)
            && !s.is(net.minecraft.world.item.Items.DIAMOND)
         ? s.getItem() instanceof net.minecraft.world.item.BlockItem блок && руда(блок.getBlock().defaultBlockState()) != null
         : true;
   }

   void тыВыкопал(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState что) {
      if (руда(что) != null) {
         this.выкопал.add(new ПодЗемлёй.Выкопал(где.immutable(), мир.getGameTime()));

         while (this.выкопал.size() > 64) {
            this.выкопал.remove(0);
         }
      }
   }

   public net.minecraft.world.entity.item.ItemEntity обронил() {
      return this.обронил != null && this.обронил.isAlive() ? this.обронил : null;
   }

   private boolean изВыкопанного(net.minecraft.world.entity.item.ItemEntity e) {
      for (ПодЗемлёй.Выкопал в : this.выкопал) {
         double dx = e.getX() - (в.где().getX() + 0.5);
         double dz = e.getZ() - (в.где().getZ() + 0.5);
         double dy = e.getY() - в.где().getY();
         if (dx * dx + dz * dz <= 6.25 && dy >= -3.0 && dy <= 1.5) {
            return true;
         }
      }

      return false;
   }

   private void искатьОброненное(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      long сейчас = мир.getGameTime();
      this.выкопал.removeIf(в -> сейчас - в.когда() > 6000L);
      this.обронил = null;
      if (!this.выкопал.isEmpty() && свободен(who) && Теснота.подЗемлёй(мир, who.blockPosition())) {
         net.minecraft.world.entity.player.Player ты = мир.getNearestPlayer(
            who.getX(), who.getY(), who.getZ(), 16.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive()
         );
         if (ты != null) {
            net.minecraft.world.entity.item.ItemEntity лучшая = null;

            for (net.minecraft.world.entity.item.ItemEntity e : мир.getEntitiesOfClass(
               net.minecraft.world.entity.item.ItemEntity.class, who.getBoundingBox().inflate(16.0), ex -> ex.isAlive() && ex.getOwner() == null && рудное(ex.getItem())
            )) {
               if (!(e.distanceTo(ты) < 10.0)
                  && !this.недостал.contains(e.getUUID())
                  && Pickup.лежит(e)
                  && this.изВыкопанного(e)
                  && видитВещь(мир, who, e)
                  && (лучшая == null || e.distanceToSqr(who) < лучшая.distanceToSqr(who))) {
                  лучшая = e;
               }
            }

            this.обронил = лучшая;
         }
      }
   }

   private static boolean видитВещь(net.minecraft.world.level.Level мир, BoryaEntity who, net.minecraft.world.entity.item.ItemEntity e) {
      net.minecraft.world.phys.Vec3 вещь = e.position().add(0.0, 0.2, 0.0);
      return мир.clip(new net.minecraft.world.level.ClipContext(who.getEyePosition(), вещь, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getType()
         == net.minecraft.world.phys.HitResult.Type.MISS;
   }

   public void подобрал(BoryaEntity who, Drops.Taken взял) {
      if (взял.from() == null && рудное(взял.what()) && who.tasks().current() instanceof ПодбираетРуду) {
         this.твоя.merge(взял.what().getItem(), взял.what().getCount(), Integer::sum);
         McFriend.LOGGER
            .info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", взял.what().getHoverName().getString(), взял.what().getCount());
      }
   }

   public int твоей(net.minecraft.world.item.Item что) {
      return this.твоя.getOrDefault(что, 0);
   }

   public boolean естьТвоя() {
      return !this.твоя.isEmpty();
   }

   static net.minecraft.world.entity.player.Player тыДляРуды(BoryaEntity who) {
      return who.level()
         .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   private void следитьНаверху(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = this.твоя.isEmpty() ? null : тыДляРуды(who);
      if (ты != null && !Теснота.подЗемлёй(мир, ты.blockPosition()) && !Where.вШахте(мир, ты.blockPosition())) {
         if (this.тыНаверхуС < 0L) {
            this.тыНаверхуС = мир.getGameTime();
         }
      } else {
         this.тыНаверхуС = -1L;
      }
   }

   public boolean пораОтдать(BoryaEntity who) {
      return !this.твоя.isEmpty() && this.тыНаверхуС >= 0L && who.level().getGameTime() - this.тыНаверхуС >= 40L && тыДляРуды(who) != null;
   }

   int отдать(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      int бросил = 0;

      for (Entry<net.minecraft.world.item.Item, Integer> е : this.твоя.entrySet()) {
         int осталось = е.getValue();

         while (осталось > 0) {
            net.minecraft.world.item.ItemStack взял = Toss.take(who.bag(), new net.minecraft.world.item.ItemStack((net.minecraft.world.level.ItemLike)е.getKey()), Math.min(осталось, е.getKey().getDefaultMaxStackSize()));
            if (взял.isEmpty()) {
               break;
            }

            осталось -= взял.getCount();
            бросил += взял.getCount();
            Toss.toss(who, взял, ты.position());
         }
      }

      this.твоя.clear();
      this.тыНаверхуС = -1L;
      if (бросил > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОТДАЮ, this);
         McFriend.LOGGER.info("Боря: вышли наверх — отдал тебе руду, что подобрал за тобой: {} шт.", бросил);
      }

      return бросил;
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

      for (Entry<net.minecraft.world.item.Item, Integer> е : this.твоя.entrySet()) {
         net.minecraft.nbt.CompoundTag т = new net.minecraft.nbt.CompoundTag();
         т.putString("id", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(е.getKey()).toString());
         т.putInt("n", е.getValue());
         список.add(т);
      }

      tag.put("ШахтаТвояРуда", список);
      net.minecraft.nbt.CompoundTag вспомнить = new net.minecraft.nbt.CompoundTag();

      for (Entry<net.minecraft.resources.Identifier, String> е : this.вспомнить.entrySet()) {
         вспомнить.putString(е.getKey().toString(), е.getValue());
      }

      tag.put("ШахтаВспомнить", вспомнить);
      net.minecraft.nbt.CompoundTag темнота = new net.minecraft.nbt.CompoundTag();

      for (Entry<String, Long> е : this.темнотаВид.entrySet()) {
         темнота.putLong(е.getKey(), е.getValue());
      }

      tag.put("ШахтаТемнота", темнота);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      this.темнотаВид.clear();
      net.minecraft.nbt.CompoundTag темнота = tag.getCompoundOrEmpty("ШахтаТемнота");

      for (String вид : темнота.keySet()) {
         this.темнотаВид.put(вид, темнота.getLong(вид).orElse(0L));
      }

      this.вспомнить.clear();
      net.minecraft.nbt.CompoundTag вспомнить = tag.getCompoundOrEmpty("ШахтаВспомнить");

      for (String ключ : вспомнить.keySet()) {
         net.minecraft.resources.Identifier вид = net.minecraft.resources.Identifier.tryParse(ключ);
         if (вид != null) {
            this.вспомнить.put(вид, вспомнить.getString(ключ).orElse(""));
         }
      }

      this.твоя.clear();

      for (net.minecraft.nbt.Tag т : tag.getListOrEmpty("ШахтаТвояРуда")) {
         net.minecraft.nbt.CompoundTag к = (net.minecraft.nbt.CompoundTag)т;
         net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(к.getString("id").orElse(""));
         if (id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id) && к.getInt("n").orElse(0) > 0) {
            this.твоя.merge((net.minecraft.world.item.Item)net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id), к.getInt("n").orElse(0), Integer::sum);
         }
      }
   }

   static net.minecraft.world.entity.player.Player ты(BoryaEntity who) {
      return who.level()
         .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   public static boolean слушаетСам(BoryaEntity who) {
      return Теснота.подЗемлёй(who.level(), who.blockPosition()) && ты(who) != null;
   }

   public net.minecraft.world.entity.Mob услышал(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир
         && мир.getGameTime() - this.слушалВ >= 400L
         && свободен(who)
         && слушаетСам(who)
         && !who.bubble().говорит()) {
         long сейчас = мир.getGameTime();
         this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
         this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
         this.слышен = who.враги().слышуНевидного(who, м -> !this.слушал.containsKey(м.getUUID()) && !this.темнотаПро.containsKey(м.getUUID()));
         return this.слышен;
      } else {
         return null;
      }
   }

   net.minecraft.world.entity.Mob взятьУслышанного() {
      net.minecraft.world.entity.Mob м = this.слышен;
      this.слышен = null;
      return м != null && м.isAlive() ? м : null;
   }

   void слушает(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      long сейчас = who.level().getGameTime();
      this.слушал.put(м.getUUID(), сейчас);
      this.слушалВ = сейчас;
   }

   static boolean небоится(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки");
      return дерётся && Уверенность.осилит(who, м);
   }

   static String ктоЭто(net.minecraft.world.entity.Mob м) {
      Set<String> про = Enemies.про(м);
      if (про.contains("утопленник")) {
         return "утопленник";
      } else {
         for (String к : List.of("зомби", "скелет", "паук")) {
            if (про.contains(к)) {
               return к;
            }
         }

         return null;
      }
   }

   static boolean сказатьПроЗлого(BoryaEntity who, net.minecraft.world.entity.Mob м, Object чья, boolean вТемноте, boolean небоится) {
      if (м.getType() == net.minecraft.world.entity.EntityTypes.WARDEN) {
         return false;
      } else {
         Set<String> есть = new HashSet<>();
         Set<String> нужно = new HashSet<>();
         String кто = ктоЭто(м);
         есть.add("кто-то");
         if (вТемноте) {
            есть.add("в темноте");
            нужно.add("в темноте");
            if (who.подЗемлёй().тыИдёшьК(м)) {
               есть.add("туда");
            }
         } else {
            if (who.враги().слышноНевидных() >= 3) {
               есть.add("много");
               нужно.add("много");
            }

            if (м.distanceTo(who) <= 8.0) {
               есть.add("за стеной");
            }
         }

         net.minecraft.resources.Identifier вид = небоится ? Lines.ШАХТА_СЛЫШУ_НЕ_БОЮСЬ : Lines.ШАХТА_СЛЫШУ_БОЮСЬ;
         if (кто != null && who.getRandom().nextDouble() < 0.6666666666666666) {
            Set<String> сНим = new HashSet<>(нужно);
            сНим.add(кто);
            if (Lines.сМетками(вид, сНим)) {
               есть.add(кто);
               нужно = сНим;
            }
         }

         who.смотретьПокаГоворит(м.getEyePosition(), чья);
         return Remark.сказать(who, вид, чья, есть, нужно);
      }
   }

   static boolean вТемноте(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      return м != null && слушаетСам(who) && темноВ(who.level(), net.minecraft.core.BlockPos.containing(м.getEyePosition()));
   }

   static boolean вТемнотеСказал(BoryaEntity who, net.minecraft.world.entity.Mob м, Object чья) {
      return вТемноте(who, м) && who.подЗемлёй().предупредить(who, м, чья);
   }

   public void сказалПро(net.minecraft.world.entity.Mob м) {
      this.темнотаПро.put(м.getUUID(), м.level().getGameTime());
   }

   boolean предупредить(BoryaEntity who, net.minecraft.world.entity.Mob м, Object чья) {
      long сейчас = who.level().getGameTime();
      this.темнотаПро.values().removeIf(когда -> сейчас - когда > 6000L);
      if (this.темнотаПро.containsKey(м.getUUID())) {
         return false;
      } else {
         double даль = доВас(who, м);
         String вид = видЗлого(м);
         if (даль > 16.0) {
            McFriend.LOGGER
               .info(
                  "Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу",
                  new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), 16}
               );
            return false;
         } else {
            Long было = this.темнотаВид.get(вид);
            if (было != null && сейчас - было < 1800L) {
               this.темнотаПро.put(м.getUUID(), сейчас);
               McFriend.LOGGER
                  .info(
                     "Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу",
                     new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), вид, (сейчас - было) / 20L}
                  );
               return false;
            } else {
               boolean небоится = небоится(who, м);
               if (!сказатьПроЗлого(who, м, чья, true, небоится)) {
                  return false;
               } else {
                  this.темнотаПро.put(м.getUUID(), сейчас);
                  this.темнотаВид.put(вид, сейчас);
                  McFriend.LOGGER
                     .info(
                        "Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}",
                        new Object[]{вид, String.format(Locale.ROOT, "%.1f", даль), небоится ? "не боюсь" : "тревожно"}
                     );
                  return true;
               }
            }
         }
      }
   }

   long проВидРано(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      Long было = this.темнотаВид.get(видЗлого(м));
      long сейчас = who.level().getGameTime();
      return было != null && сейчас - было < 1800L ? (сейчас - было) / 20L : -1L;
   }

   void проВидСказал(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      this.темнотаВид.put(видЗлого(м), who.level().getGameTime());
   }

   private static double доВас(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      net.minecraft.world.entity.player.Player ты = ты(who);
      return Math.min((double)м.distanceTo(who), ты == null ? Double.MAX_VALUE : м.distanceTo(ты));
   }

   static String видЗлого(net.minecraft.world.entity.Mob м) {
      String кто = ктоЭто(м);
      if (кто != null) {
         return кто;
      } else {
         String группа = Enemies.группа(м);
         return группа != null ? группа : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(м.getType()).getPath();
      }
   }

   private void темнотаБлиже(BoryaEntity who) {
      if (слушаетСам(who) && !who.bubble().говорит() && !who.isSleeping() && !who.вОбмороке() && !who.погиб()) {
         Enemies враги = who.враги();

         for (net.minecraft.world.entity.Mob м : враги.злые()) {
            if (м.isAlive()
               && враги.замечен(м)
               && враги.видит(м)
               && !this.темнотаПро.containsKey(м.getUUID())
               && доВас(who, м) <= 16.0
               && вТемноте(who, м)
               && this.предупредить(who, м, this)) {
               return;
            }
         }
      }
   }

   private void следитьЗаТобой(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = ты(who);
      if (ты == null) {
         this.тыГде = null;
         this.тыШёл = net.minecraft.world.phys.Vec3.ZERO;
      } else {
         net.minecraft.world.phys.Vec3 где = ты.position();
         this.тыШёл = this.тыГде == null
            ? net.minecraft.world.phys.Vec3.ZERO
            : new net.minecraft.world.phys.Vec3(где.x - this.тыГде.x, 0.0, где.z - this.тыГде.z);
         this.тыГде = где;
      }
   }

   boolean тыИдёшьК(net.minecraft.world.entity.Mob м) {
      if (this.тыГде != null && !(this.тыШёл.length() < 0.4)) {
         net.minecraft.world.phys.Vec3 к = new net.minecraft.world.phys.Vec3(м.getX() - this.тыГде.x, 0.0, м.getZ() - this.тыГде.z);
         return к.length() > 0.01 && this.тыШёл.dot(к) / (this.тыШёл.length() * к.length()) >= 0.5;
      } else {
         return false;
      }
   }

   public static boolean первуюОставить(BoryaEntity who, net.minecraft.world.entity.Entity зверь) {
      return зверь != null && Теснота.подЗемлёй(who.level(), who.blockPosition()) && Lines.знаем(зверь) && who.met().встреч(Lines.имя(зверь)) == 0;
   }

   public ПодЗемлёй.Встреча встреча() {
      return this.встреча;
   }

   ПодЗемлёй.Встреча взятьВстречу() {
      ПодЗемлёй.Встреча в = this.встреча;
      this.встреча = null;
      return в;
   }

   void прервана(net.minecraft.resources.Identifier вид, String метка) {
      this.вспомнить.put(вид, метка);
      McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", вид.getPath());
   }

   void состоялась(net.minecraft.resources.Identifier вид) {
      this.вспомнить.remove(вид);
   }

   static String меткаВспомнить(net.minecraft.resources.Identifier вид) {
      String var1 = вид.getPath();

      return switch (var1) {
         case "bat" -> "летучая мышь";
         case "glow_squid" -> "спрут";
         case "axolotl" -> "аксолотль";
         default -> "общее";
      };
   }

   static net.minecraft.resources.Identifier пещера(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> биом = мир.getBiome(где);
      if (биом.is(net.minecraft.world.level.biome.Biomes.LUSH_CAVES)) {
         return Lines.ШАХТА_ПЫШНАЯ;
      } else {
         return биом.is(net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES) ? Lines.ШАХТА_КАРСТОВАЯ : null;
      }
   }

   static net.minecraft.world.entity.Entity виденЗверь(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.entity.Entity ближний = null;
      net.minecraft.world.entity.Entity ближнийНовый = null;
      double ближе = Double.MAX_VALUE;
      double ближеНовый = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : мир.getEntitiesOfClass(
         net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(12.0), мx -> мx.isAlive() && !(мx instanceof net.minecraft.world.entity.monster.Enemy) && Lines.знаем(мx)
      )) {
         double даль = м.distanceToSqr(who);
         if (!(даль > 144.0) && (!(даль >= ближе) || !(даль >= ближеНовый)) && видноЕго(мир, who, м)) {
            if (who.met().встреч(Lines.имя(м)) == 0 && даль < ближеНовый) {
               ближеНовый = даль;
               ближнийНовый = м;
            }

            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближнийНовый != null ? ближнийНовый : ближний;
   }

   static boolean видноЕго(net.minecraft.world.level.Level мир, BoryaEntity who, net.minecraft.world.entity.Entity кто) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      net.minecraft.world.phys.AABB коробка = кто.getBoundingBox();
      net.minecraft.world.phys.Vec3 середина = коробка.getCenter();

      for (net.minecraft.world.phys.Vec3 точка : List.of(середина, new net.minecraft.world.phys.Vec3(середина.x, коробка.maxY - 0.05, середина.z), кто.getEyePosition())) {
         if (мир.clip(new net.minecraft.world.level.ClipContext(глаза, точка, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
            return true;
         }
      }

      return false;
   }

   private static boolean видноЕщё(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.resources.Identifier вид) {
      if (!Lines.ШАХТА_ПЫШНАЯ.equals(вид) && !Lines.ШАХТА_КАРСТОВАЯ.equals(вид)) {
         for (net.minecraft.world.entity.Mob м : мир.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(16.0), мx -> мx.isAlive() && вид.equals(Lines.имя(мx)))) {
            if (видноЕго(мир, who, м)) {
               return true;
            }
         }

         return false;
      } else {
         return вид.equals(пещера(мир, who.blockPosition()));
      }
   }

   private void живое(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      this.встреча = null;
      if (свободен(who) && Теснота.подЗемлёй(мир, who.blockPosition()) && ты(who) != null) {
         net.minecraft.world.entity.Mob злой = who.враги().злойРядом(who, 16.0);
         if (злой != null) {
            if (мир.getGameTime() - this.злойЖдёмВ >= 100L) {
               this.злойЖдёмВ = мир.getGameTime();
               McFriend.LOGGER
                  .info(
                     "Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)",
                     злой.getType().getDescription().getString(),
                     String.format(Locale.ROOT, "%.1f", злой.distanceTo(who))
                  );
            }
         } else {
            long сейчас = мир.getGameTime();
            net.minecraft.resources.Identifier пещера = пещера(мир, who.blockPosition());
            if (пещера != null && who.met().встреч(пещера) == 0 && !Разглядывает.целиВПещере(who, пещера).isEmpty()) {
               this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, пещера, Lines.ШАХТА_ПЫШНАЯ.equals(пещера) ? "пышная" : "карстовая", null);
            } else {
               ПодЗемлёй.Встреча место = who.постройки().встреча(мир, who);
               if (место != null) {
                  this.встреча = место;
               } else {
                  net.minecraft.world.entity.Entity зверь = виденЗверь(мир, who);
                  if (зверь != null) {
                     net.minecraft.resources.Identifier вид = Lines.имя(зверь);
                     if (who.met().встреч(вид) == 0) {
                        this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, меткаВспомнить(вид), зверь);
                        return;
                     }

                     if (who.said().можно(вид, сейчас) && !who.bubble().говорит()) {
                        if (Follow.наХоду(who)) {
                           this.сказатьНаХоду(who, зверь, вид);
                           return;
                        }

                        if (who.tasks().current() instanceof Follow) {
                           this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, вид, меткаВспомнить(вид), зверь);
                           return;
                        }
                     }
                  }

                  if (!this.вспомнить.isEmpty() && who.враги().тихо() >= 100L && !who.bubble().говорит()) {
                     for (Entry<net.minecraft.resources.Identifier, String> е : this.вспомнить.entrySet()) {
                        if (!видноЕщё(мир, who, е.getKey())) {
                           this.встреча = new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ВСПОМИНАЕТ, е.getKey(), е.getValue(), null);
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void сказатьНаХоду(BoryaEntity who, net.minecraft.world.entity.Entity зверь, net.minecraft.resources.Identifier вид) {
      Lines.Фраза фраза = Lines.про(зверь, who.met(), who.getRandom());
      if (!фраза.пусто()) {
         long сейчас = who.level().getGameTime();
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.eyes().глянуть(зверь.getEyePosition());
         who.bubble().сказатьСЛицом(фраза, who.tasks().current(), вид.getPath());
         McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", вид.getPath(), фраза.текст());
      }
   }

   private void приметы(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (свободен(who) && !who.bubble().говорит() && Теснота.подЗемлёй(мир, who.blockPosition()) && ты(who) != null) {
         long сейчас = мир.getGameTime();
         this.капалоГде.removeIf(к -> к.distSqr(who.blockPosition()) > 4096.0);

         for (boolean лава : new boolean[]{true, false}) {
            String метка = лава ? "лава сверху" : "вода сверху";
            if (сейчас - this.приметаВ.getOrDefault(метка, -2400L) >= 2400L && (!лава || !лаваТебеВидна(мир, who))) {
               net.minecraft.core.BlockPos потолок = this.капли(мир, who, лава);
               if (потолок != null) {
                  this.капалоГде.add(потолок);
                  this.сказатьПримету(who, метка, new net.minecraft.world.phys.Vec3(потолок.getX() + 0.5, потолок.getY() - 0.05, потолок.getZ() + 0.5));
                  return;
               }
            }
         }

         if (сейчас - this.приметаВ.getOrDefault("лава звук", -2400L) >= 2400L && лаваЗаСтеной(мир, who) && !лаваТебеВидна(мир, who)) {
            who.eyes().оглянуться(who.getEyePosition().add(who.getLookAngle().scale(-4.0)), 30);
            this.сказатьПримету(who, "лава звук", null);
         }
      }
   }

   private net.minecraft.core.BlockPos капли(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, boolean лава) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      net.minecraft.core.BlockPos лучший = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            for (int dy = 1; dy <= 8; dy++) {
               net.minecraft.core.BlockPos потолок = я.offset(dx, dy, dz);
               if (!this.капалоГде.contains(потолок)) {
                  net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(потолок);
                  if (!что.isAir() && что.getFluidState().isEmpty() && !что.is(net.minecraft.tags.BlockTags.IMPERMEABLE) && что.isCollisionShapeFullBlock(мир, потолок)) {
                     net.minecraft.world.level.material.FluidState жидкость = мир.getFluidState(потолок.above());
                     if (!жидкость.isEmpty() && (лава ? жидкость.is(net.minecraft.tags.FluidTags.LAVA) : жидкость.is(net.minecraft.tags.FluidTags.WATER))) {
                        net.minecraft.world.level.block.state.BlockState под = мир.getBlockState(потолок.below());
                        if (под.getFluidState().isEmpty() && !под.isCollisionShapeFullBlock(мир, потолок.below())) {
                           net.minecraft.world.phys.Vec3 капля = new net.minecraft.world.phys.Vec3(потолок.getX() + 0.5, потолок.getY() - 0.05, потолок.getZ() + 0.5);
                           double даль = капля.distanceToSqr(глаза);
                           if (!(даль >= ближе)
                              && мир.clip(new net.minecraft.world.level.ClipContext(глаза, капля, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getType()
                                 == net.minecraft.world.phys.HitResult.Type.MISS) {
                              ближе = даль;
                              лучший = потолок;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return лучший;
   }

   private static boolean лаваЗаСтеной(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(я.offset(-8, -8, -8), я.offset(8, 8, 8))) {
         if (мир.getFluidState(к).is(net.minecraft.tags.FluidTags.LAVA)
            && мир.getBlockState(к.above()).isAir()
            && !(net.minecraft.world.phys.Vec3.atCenterOf(к).distanceTo(глаза) > 8.0)) {
            net.minecraft.world.phys.Vec3 над = net.minecraft.world.phys.Vec3.atCenterOf(к.above());
            if (мир.clip(new net.minecraft.world.level.ClipContext(глаза, над, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean лаваТебеВидна(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = ты(who);
      if (ты != null && ты.level() == мир) {
         net.minecraft.core.BlockPos я = who.blockPosition();
         net.minecraft.world.phys.Vec3 егоГлаза = who.getEyePosition();
         net.minecraft.world.phys.Vec3 твоиГлаза = ты.getEyePosition();

         for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(я.offset(-8, -8, -8), я.offset(8, 8, 8))) {
            if (мир.getFluidState(к).is(net.minecraft.tags.FluidTags.LAVA)
               && мир.getBlockState(к.above()).isAir()
               && !(net.minecraft.world.phys.Vec3.atCenterOf(к).distanceTo(егоГлаза) > 8.0)) {
               net.minecraft.world.phys.Vec3 верх = new net.minecraft.world.phys.Vec3(к.getX() + 0.5, к.getY() + 0.95, к.getZ() + 0.5);
               if (мир.clip(new net.minecraft.world.level.ClipContext(твоиГлаза, верх, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, ты)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   void гравийНад(BoryaEntity who, net.minecraft.core.BlockPos гравий) {
      long сейчас = who.level().getGameTime();
      if (сейчас - this.приметаВ.getOrDefault("гравий", -1200L) >= 1200L
         && свободен(who)
         && !who.bubble().говорит()
         && Теснота.подЗемлёй(who.level(), who.blockPosition())
         && ты(who) != null) {
         this.сказатьПримету(who, "гравий", net.minecraft.world.phys.Vec3.atCenterOf(гравий));
      }
   }

   private void сказатьПримету(BoryaEntity who, String метка, net.minecraft.world.phys.Vec3 куда) {
      if (куда != null) {
         who.смотретьПокаГоворит(куда, this);
      }

      if (Remark.сказать(who, Lines.ШАХТА_ПРИМЕТА, this, Set.of(метка), Set.of(метка))) {
         this.приметаВ.put(метка, who.level().getGameTime());
         McFriend.LOGGER.info("Боря: под землёй примета — {}", метка);
      }
   }

   public static boolean камень(net.minecraft.world.item.ItemStack s) {
      return s.is(net.minecraft.world.item.Items.COBBLESTONE)
         || s.is(net.minecraft.world.item.Items.STONE)
         || s.is(net.minecraft.world.item.Items.DIORITE)
         || s.is(net.minecraft.world.item.Items.ANDESITE)
         || s.is(net.minecraft.world.item.Items.GRANITE)
         || s.is(net.minecraft.world.item.Items.TUFF)
         || s.is(net.minecraft.world.item.Items.COBBLED_DEEPSLATE)
         || s.is(net.minecraft.world.item.Items.DEEPSLATE)
         || s.is(net.minecraft.world.item.Items.GRAVEL)
         || s.is(net.minecraft.world.item.Items.DIRT);
   }

   public static boolean судитьКамень(net.minecraft.world.entity.item.ItemEntity e) {
      return камень(e.getItem()) && Теснота.подЗемлёй(e.level(), e.blockPosition());
   }

   public static boolean лишнийКамень(BoryaEntity who, net.minecraft.world.entity.item.ItemEntity e) {
      return судитьКамень(e) && ЗапасБлоков.всего(who) >= 128;
   }

   static boolean свободен(BoryaEntity who) {
      if (!who.isSleeping() && !who.вОбмороке() && !who.ordered() && !who.неДоРазговоров()) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof Блоки;
      } else {
         return false;
      }
   }

   static boolean видит(net.minecraft.world.level.Level мир, BoryaEntity who, net.minecraft.core.BlockPos руда) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

      for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
         net.minecraft.core.BlockPos перед = руда.relative(d);
         net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(перед);
         if (что.isAir() || что.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) {
            net.minecraft.world.phys.Vec3 грань = net.minecraft.world.phys.Vec3.atCenterOf(руда).add(d.getStepX() * 0.5, d.getStepY() * 0.5, d.getStepZ() * 0.5);
            net.minecraft.world.phys.Vec3 кГлазам = глаза.subtract(грань);
            if (!(кГлазам.dot(new net.minecraft.world.phys.Vec3(d.getStepX(), d.getStepY(), d.getStepZ())) <= 0.0) && !(кГлазам.length() > 16.0)) {
               net.minecraft.world.phys.Vec3 чутьДо = грань.add(new net.minecraft.world.phys.Vec3(d.getStepX(), d.getStepY(), d.getStepZ()).scale(0.05));
               net.minecraft.world.phys.BlockHitResult удар = мир.clip(new net.minecraft.world.level.ClipContext(глаза, чутьДо, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who));
               if (удар.getType() == net.minecraft.world.phys.HitResult.Type.MISS && !лаваНаЛуче(мир, глаза, чутьДо)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   static boolean лаваНаЛуче(net.minecraft.world.level.Level мир, net.minecraft.world.phys.Vec3 от, net.minecraft.world.phys.Vec3 до) {
      double длина = от.distanceTo(до);
      int шагов = Math.max(1, (int)Math.ceil(длина / 0.2));
      net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int i = 1; i <= шагов; i++) {
         net.minecraft.world.phys.Vec3 т = от.lerp(до, (double)i / шагов);
         к.set(net.minecraft.util.Mth.floor(т.x), net.minecraft.util.Mth.floor(т.y), net.minecraft.util.Mth.floor(т.z));
         if (мир.getFluidState(к).is(net.minecraft.tags.FluidTags.LAVA)) {
            return true;
         }
      }

      return false;
   }

   static boolean темноВ(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      return Math.max(мир.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, где), мир.getBrightness(net.minecraft.world.level.LightLayer.SKY, где)) <= 3;
   }

   static boolean темно(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos руда) {
      int свет = 0;

      for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
         net.minecraft.core.BlockPos перед = руда.relative(d);
         if (мир.getBlockState(перед).isAir()) {
            свет = Math.max(свет, Math.max(мир.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, перед), мир.getBrightness(net.minecraft.world.level.LightLayer.SKY, перед)));
         }
      }

      return свет <= 3;
   }

   static String где(BoryaEntity who, net.minecraft.core.BlockPos руда) {
      double выше = руда.getY() + 0.5 - who.getY();
      double вбок = Math.hypot(руда.getX() + 0.5 - who.getX(), руда.getZ() + 0.5 - who.getZ());
      if (выше >= 3.0) {
         return "наверху";
      } else if (выше <= -2.0) {
         return "внизу";
      } else if (выше <= -0.5 && верхОткрыт(who.level(), руда)) {
         return вбок <= 4.0 ? "под ногами" : "на полу";
      } else {
         return "на стене";
      }
   }

   static boolean верхОткрыт(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos руда) {
      net.minecraft.core.BlockPos над = руда.above();
      return мир.getBlockState(над).getCollisionShape(мир, над).isEmpty();
   }

   private static net.minecraft.core.BlockPos ближняя(List<net.minecraft.core.BlockPos> что, net.minecraft.world.phys.Vec3 к) {
      net.minecraft.core.BlockPos лучшая = что.get(0);

      for (net.minecraft.core.BlockPos р : что) {
         if (net.minecraft.world.phys.Vec3.atCenterOf(р).distanceToSqr(к) < net.minecraft.world.phys.Vec3.atCenterOf(лучшая).distanceToSqr(к)) {
            лучшая = р;
         }
      }

      return лучшая;
   }

   public record Встреча(ПодЗемлёй.Как как, net.minecraft.resources.Identifier вид, String метка, net.minecraft.world.entity.Entity моб, Set<String> есть, Set<String> нужно) {
      public Встреча(ПодЗемлёй.Как как, net.minecraft.resources.Identifier вид, String метка, net.minecraft.world.entity.Entity моб) {
         this(как, вид, метка, моб, Set.of(), Set.of());
      }
   }

   private record Выкопал(net.minecraft.core.BlockPos где, long когда) {
   }

   public static enum Как {
      ПЕРВАЯ,
      СТОЯ,
      ВСПОМИНАЕТ;
   }

   public record Показ(
      net.minecraft.core.BlockPos где, net.minecraft.world.phys.Vec3 точка, net.minecraft.resources.Identifier вид, Set<String> нужно, Map<String, String> слова, long когда, String взгляд, String голос, net.minecraft.world.phys.Vec3 откуда
   ) {
   }

   public static enum Руда {
      УГОЛЬ("уголь", 1, "уголь", "обычный", "спокойно"),
      ЖЕЛЕЗО("железо", 3, "железо", "радость", "радость"),
      КРАСНАЯ("красная пыль", 4, "красная руда", "обычный", "спокойно"),
      ЛАЗУРИТ("лазурит", 4, "лазурит", "обычный", "спокойно"),
      ЗОЛОТО("золото", 5, "золото", "радость", "радость"),
      ИЗУМРУД("изумруд", 8, "изумруд", "удивление", "радость"),
      АЛМАЗ("алмаз", 9, "алмазы", "удивление", "радость"),
      МЕДЬ("медь", 3, "медная руда", "обычный", "спокойно");

      public final String метка;
      final int цена;
      public final String название;
      public final String взгляд;
      public final String голос;

      private Руда(String метка, int цена, String название, String взгляд, String голос) {
         this.метка = метка;
         this.цена = цена;
         this.название = название;
         this.взгляд = взгляд;
         this.голос = голос;
      }

      boolean всегда() {
         return this == АЛМАЗ || this == ИЗУМРУД;
      }
   }
}

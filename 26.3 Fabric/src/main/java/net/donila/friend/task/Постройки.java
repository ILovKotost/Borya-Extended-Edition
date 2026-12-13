package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class Постройки {
   static final int ДАЛЬ = 10;
   static final double ВНУТРИ = 6.0;
   static final long ПАУТИНА_РАЗ_В = 2400L;
   public static final double ОТ_СПАВНЕРА = 5.0;
   static final int КАНЬОН_ГЛУБЖЕ = 12;
   static final double ОГРОМНАЯ_ВВЕРХ = 10.0;
   static final long ЛАВА_РАЗ_В = 3600L;
   static final double ТЫ_СДВИНУЛСЯ = 0.3;
   static final int ТЫ_СТОИШЬ = 60;
   private final Set<String> сказано = new HashSet<>();
   private final Map<Long, String> спавнеры = new HashMap<>();
   private final Set<Long> темницы = new HashSet<>();
   private boolean жеодуВидел;
   private long паутинаВ = -4611686018427387904L;
   private long лаваВ = -4611686018427387904L;
   private final Map<Long, net.minecraft.core.BlockPos> вошёл = new HashMap<>();
   private final Map<Long, net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState> испытания = new HashMap<>();
   private final Map<Long, net.minecraft.world.level.block.entity.vault.VaultState> хранилища = new HashMap<>();
   private boolean тьма;
   private boolean присев;
   private Постройки.Обзор обзор = Постройки.Обзор.ПУСТО;
   private boolean естьВстреча;
   private net.minecraft.world.phys.Vec3 тыБыл;
   private long тыСтоишьС;
   private List<net.minecraft.world.phys.Vec3> линия;
   private double поЛинии;
   private long варденВ = -4611686018427387904L;
   private static final Set<UUID> ТРОНУТЫ = Collections.synchronizedSet(new HashSet<>());
   static final double ЛАВА_ТЫ_БЛИЖЕ = 8.0;
   static final int ОГРОМНАЯ_ШАР = 12;
   static final double ОГРОМНАЯ_ВОЗДУХА = 0.45;
   static final double У_ЖЕОДЫ = 6.0;
   private static final List<Постройки.Ждём> ЖДЁМ = new ArrayList<>();

   public boolean естьВстреча() {
      return this.естьВстреча;
   }

   static net.minecraft.world.level.levelgen.structure.StructureStart постройка(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> какая) {
      net.minecraft.world.level.levelgen.structure.StructureStart s = мир.structureManager().getStructureWithPieceAt(где, h -> h.is(какая));
      return s.isValid() ? s : null;
   }

   static net.minecraft.world.level.levelgen.structure.StructureStart постройка(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> род) {
      net.minecraft.world.level.levelgen.structure.StructureStart s = мир.structureManager().getStructureWithPieceAt(где, род);
      return s.isValid() ? s : null;
   }

   static net.minecraft.world.level.levelgen.structure.StructurePiece кусок(net.minecraft.world.level.levelgen.structure.StructureStart s, net.minecraft.core.BlockPos где) {
      for (net.minecraft.world.level.levelgen.structure.StructurePiece p : s.getPieces()) {
         if (p.getBoundingBox().isInside(где)) {
            return p;
         }
      }

      return null;
   }

   static long ключ(net.minecraft.world.level.levelgen.structure.StructureStart s) {
      return s.getChunkPos().pack();
   }

   public static boolean вТьме(net.minecraft.world.entity.Entity who) {
      return who.level().getBiome(who.blockPosition()).is(net.minecraft.world.level.biome.Biomes.DEEP_DARK);
   }

   public static float тише(net.minecraft.world.entity.Entity who) {
      return who instanceof BoryaEntity && вТьме(who) ? 0.33333334F : 1.0F;
   }

   public boolean тьма() {
      return this.тьма;
   }

   public boolean присев() {
      return this.присев;
   }

   public void tick(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         long var6 = мир.getGameTime();
         if (who.tickCount % 10 == 0) {
            boolean была = this.тьма;
            this.тьма = вТьме(who);
            if (была != this.тьма) {
               who.applyDefaultSpeed();
               McFriend.LOGGER.info("Боря: {}", this.тьма ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы");
            }

            this.следитьЗаТобой(who, var6);
            this.отметитьВход(мир, who);
         }

         if (this.тьма) {
            who.eyes().бой(16);
            net.minecraft.core.BlockPos цель = who.цельХода();
            this.присев = цель != null && net.minecraft.world.phys.Vec3.atBottomCenterOf(цель).distanceTo(who.position()) <= 6.0;
         } else {
            this.присев = false;
         }

         this.вестиПоРельсам(who);
         if (who.tickCount % 10 == 0) {
            this.паутина(who, var6);
            this.испытанияИХранилища(мир, who);
            this.факел(мир, who);
         }

         if (who.tickCount % 20 == 0) {
            if (Теснота.подЗемлёй(мир, who.blockPosition()) && ПодЗемлёй.ты(who) != null) {
               this.обзор = this.осмотреть(мир, who);
               this.забытьДальнее(who);
               this.естьВстреча = this.встреча(мир, who) != null;
               if (ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
                  this.сказатьЧтоВидит(мир, who, var6);
               }
            } else {
               this.обзор = Постройки.Обзор.ПУСТО;
               this.естьВстреча = false;
            }
         }
      }
   }

   private void следитьЗаТобой(BoryaEntity who, long сейчас) {
      net.minecraft.world.entity.player.Player ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         this.тыБыл = null;
      } else {
         if (this.тыБыл == null || ты.position().distanceTo(this.тыБыл) > 0.3) {
            this.тыБыл = ты.position();
            this.тыСтоишьС = сейчас;
         }
      }
   }

   public boolean тыСтоишь(BoryaEntity who) {
      return this.тыБыл != null && who.level().getGameTime() - this.тыСтоишьС >= 60L;
   }

   private void отметитьВход(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos ноги = who.blockPosition();

      for (net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> какая : List.of(net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD, net.minecraft.world.level.levelgen.structure.BuiltinStructures.ANCIENT_CITY, net.minecraft.world.level.levelgen.structure.BuiltinStructures.TRIAL_CHAMBERS)) {
         net.minecraft.world.level.levelgen.structure.StructureStart s = постройка(мир, ноги, какая);
         if (s != null) {
            this.вошёл.putIfAbsent(ключ(s), ноги);
         }
      }
   }

   private boolean внутри(net.minecraft.world.level.levelgen.structure.StructureStart s, BoryaEntity who) {
      net.minecraft.core.BlockPos вход = this.вошёл.get(ключ(s));
      return вход != null && net.minecraft.world.phys.Vec3.atBottomCenterOf(вход).distanceTo(who.position()) >= 6.0;
   }

   private void забытьДальнее(BoryaEntity who) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      this.вошёл.values().removeIf(где -> где.distSqr(я) > 90000.0);
      this.испытания.keySet().removeIf(к -> net.minecraft.core.BlockPos.of(к).distSqr(я) > 4096.0);
      this.хранилища.keySet().removeIf(к -> net.minecraft.core.BlockPos.of(к).distSqr(я) > 4096.0);
   }

   private Постройки.Обзор осмотреть(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos ц = net.minecraft.core.BlockPos.containing(who.getEyePosition());
      List<net.minecraft.core.BlockPos> спавнеры = new ArrayList<>();
      List<net.minecraft.core.BlockPos> рельсы = new ArrayList<>();
      List<net.minecraft.core.BlockPos> подпорки = new ArrayList<>();
      List<net.minecraft.core.BlockPos> паутина = new ArrayList<>();
      List<net.minecraft.core.BlockPos> полки = new ArrayList<>();
      List<net.minecraft.core.BlockPos> рамки = new ArrayList<>();
      List<net.minecraft.core.BlockPos> крикуны = new ArrayList<>();
      List<net.minecraft.core.BlockPos> испытания = new ArrayList<>();
      List<net.minecraft.core.BlockPos> хранилища = new ArrayList<>();
      List<net.minecraft.core.BlockPos> кристаллы = new ArrayList<>();
      List<net.minecraft.core.BlockPos> аметист = new ArrayList<>();
      List<net.minecraft.core.BlockPos> кости = new ArrayList<>();
      List<net.minecraft.core.BlockPos> обсидиан = new ArrayList<>();
      List<net.minecraft.core.BlockPos> скалк = new ArrayList<>();
      List<net.minecraft.core.BlockPos> мох = new ArrayList<>();
      List<net.minecraft.core.BlockPos> залы = new ArrayList<>();
      net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int dx = -10; dx <= 10; dx++) {
         for (int dy = -10; dy <= 10; dy++) {
            for (int dz = -10; dz <= 10; dz++) {
               if (dx * dx + dy * dy + dz * dz <= 100) {
                  к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                  net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
                  if (!s.isAir()) {
                     List<net.minecraft.core.BlockPos> куда = s.is(net.minecraft.world.level.block.Blocks.SPAWNER)
                        ? спавнеры
                        : (
                           s.is(net.minecraft.tags.BlockTags.RAILS)
                              ? рельсы
                              : (
                                 s.is(net.minecraft.tags.BlockTags.WOODEN_FENCES)
                                    ? подпорки
                                    : (
                                       s.is(net.minecraft.world.level.block.Blocks.COBWEB)
                                          ? паутина
                                          : (
                                             s.is(net.minecraft.world.level.block.Blocks.BOOKSHELF)
                                                ? полки
                                                : (
                                                   s.is(net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME)
                                                      ? рамки
                                                      : (
                                                         s.is(net.minecraft.world.level.block.Blocks.SCULK_SHRIEKER)
                                                            ? крикуны
                                                            : (
                                                               s.is(net.minecraft.world.level.block.Blocks.TRIAL_SPAWNER)
                                                                  ? испытания
                                                                  : (
                                                                     s.is(net.minecraft.world.level.block.Blocks.VAULT)
                                                                        ? хранилища
                                                                        : (
                                                                           кристалл(s)
                                                                              ? кристаллы
                                                                              : (
                                                                                 s.is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
                                                                                       || s.is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST)
                                                                                    ? аметист
                                                                                    : (
                                                                                       s.is(net.minecraft.world.level.block.Blocks.BONE_BLOCK)
                                                                                          ? кости
                                                                                          : (
                                                                                             s.is(net.minecraft.world.level.block.Blocks.OBSIDIAN)
                                                                                                   || s.is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)
                                                                                                ? обсидиан
                                                                                                : (
                                                                                                   s.is(net.minecraft.world.level.block.Blocks.SCULK)
                                                                                                         || s.is(net.minecraft.world.level.block.Blocks.SCULK_SENSOR)
                                                                                                         || s.is(net.minecraft.world.level.block.Blocks.SCULK_CATALYST)
                                                                                                         || s.is(net.minecraft.world.level.block.Blocks.SCULK_VEIN)
                                                                                                      ? скалк
                                                                                                      : (
                                                                                                         s.is(net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE)
                                                                                                            ? мох
                                                                                                            : (
                                                                                                               !s.is(net.minecraft.world.level.block.Blocks.DECORATED_POT)
                                                                                                                     && !s.is(net.minecraft.world.level.block.Blocks.COPPER_BULB.waxed().unaffected())
                                                                                                                     && !s.is(net.minecraft.world.level.block.Blocks.COPPER_BULB.waxed().oxidized())
                                                                                                                     && !s.is(net.minecraft.world.level.block.Blocks.CHISELED_COPPER.waxed().unaffected())
                                                                                                                     && !s.is(net.minecraft.world.level.block.Blocks.CHISELED_TUFF)
                                                                                                                     && !s.is(net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS)
                                                                                                                  ? null
                                                                                                                  : залы
                                                                                                            )
                                                                                                      )
                                                                                                )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        );
                     if (куда != null) {
                        куда.add(к.immutable());
                     }
                  }
               }
            }
         }
      }

      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      Comparator<net.minecraft.core.BlockPos> ближе = Comparator.comparingDouble(р -> net.minecraft.world.phys.Vec3.atCenterOf(р).distanceToSqr(глаза));

      for (List<net.minecraft.core.BlockPos> список : List.of(
         спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы
      )) {
         список.sort(ближе);
      }

      return new Постройки.Обзор(
         спавнеры, рельсы, подпорки, паутина, полки, рамки, крикуны, испытания, хранилища, кристаллы, аметист, кости, обсидиан, скалк, мох, залы
      );
   }

   public static boolean кристалл(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.world.level.block.Blocks.AMETHYST_CLUSTER)
         || s.is(net.minecraft.world.level.block.Blocks.LARGE_AMETHYST_BUD)
         || s.is(net.minecraft.world.level.block.Blocks.MEDIUM_AMETHYST_BUD)
         || s.is(net.minecraft.world.level.block.Blocks.SMALL_AMETHYST_BUD);
   }

   static List<net.minecraft.core.BlockPos> видные(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, List<net.minecraft.core.BlockPos> что, int n) {
      List<net.minecraft.core.BlockPos> видно = new ArrayList<>();
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

      for (net.minecraft.core.BlockPos р : что) {
         if (видно(мир, who, глаза, р)) {
            видно.add(р);
            if (видно.size() >= n) {
               break;
            }
         }
      }

      return видно;
   }

   static boolean видно(net.minecraft.world.level.Level мир, net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 глаза, net.minecraft.core.BlockPos к) {
      net.minecraft.world.phys.BlockHitResult удар = мир.clip(new net.minecraft.world.level.ClipContext(глаза, net.minecraft.world.phys.Vec3.atCenterOf(к), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who));
      return удар.getType() == net.minecraft.world.phys.HitResult.Type.MISS || удар.getBlockPos().equals(к);
   }

   ПодЗемлёй.Встреча встреча(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos ноги = who.blockPosition();
      Met met = who.met();
      net.minecraft.world.level.levelgen.structure.StructureStart город = постройка(мир, ноги, net.minecraft.world.level.levelgen.structure.BuiltinStructures.ANCIENT_CITY);
      if (город != null && met.встреч(Lines.ШАХТА_ГОРОД) == 0 && this.внутри(город, who)) {
         return первая(Lines.ШАХТА_ГОРОД);
      } else if (город == null && this.тьма && met.встреч(Lines.ШАХТА_ТЬМА) == 0) {
         return первая(Lines.ШАХТА_ТЬМА);
      } else {
         net.minecraft.world.level.levelgen.structure.StructureStart крепость = постройка(мир, ноги, net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD);
         if (крепость != null && met.встреч(Lines.ШАХТА_КРЕПОСТЬ) == 0 && this.внутри(крепость, who)) {
            return первая(Lines.ШАХТА_КРЕПОСТЬ);
         } else {
            net.minecraft.world.level.levelgen.structure.StructureStart залы = постройка(мир, ноги, net.minecraft.world.level.levelgen.structure.BuiltinStructures.TRIAL_CHAMBERS);
            if (залы != null && met.встреч(Lines.ШАХТА_ЗАЛЫ) == 0 && this.внутри(залы, who)) {
               return первая(Lines.ШАХТА_ЗАЛЫ);
            } else {
               net.minecraft.world.level.levelgen.structure.StructureStart шахта = постройка(мир, ноги, net.minecraft.tags.StructureTags.MINESHAFT);
               if (шахта != null && met.встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) == 0 && !this.цели(мир, who, Lines.ШАХТА_ЗАБРОШЕННАЯ).isEmpty()) {
                  return первая(Lines.ШАХТА_ЗАБРОШЕННАЯ);
               } else if (met.встреч(Lines.ШАХТА_ТЕМНИЦА) == 0 && this.темницаЧиста(мир, who) != null) {
                  return первая(Lines.ШАХТА_ТЕМНИЦА);
               } else if (!this.жеодуВидел
                  && met.встреч(Lines.ШАХТА_ЖЕОДА) == 0
                  && вЖеоде(мир, who)
                  && видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4).size() >= 4) {
                  return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, Lines.ШАХТА_ЖЕОДА, "общее", null, Set.of("первый взгляд"), Set.of("первый взгляд"));
               } else if (met.встреч(Lines.ШАХТА_КОСТИ) == 0 && видные(мир, who, this.обзор.кости(), 2).size() >= 2) {
                  return первая(Lines.ШАХТА_КОСТИ);
               } else if (met.встреч(Lines.ШАХТА_КАНЬОН) == 0 && каньон(мир, who) != null) {
                  return первая(Lines.ШАХТА_КАНЬОН);
               } else if (met.встреч(Lines.ШАХТА_ОГРОМНАЯ) == 0 && город == null && !this.тьма && крепость == null && залы == null && огромная(мир, who)) {
                  return первая(Lines.ШАХТА_ОГРОМНАЯ);
               } else {
                  net.minecraft.world.entity.Entity тележка = this.тележка(мир, who);
                  if (тележка == null) {
                     return null;
                  } else {
                     net.minecraft.world.level.levelgen.structure.StructureStart её = постройка(мир, тележка.blockPosition(), net.minecraft.tags.StructureTags.MINESHAFT);
                     boolean снова = её != null && this.сказано.contains("m:" + ключ(её));
                     return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.СТОЯ, Lines.ШАХТА_ТЕЛЕЖКА, "общее", тележка, снова ? Set.of("снова") : Set.of(), Set.of());
                  }
               }
            }
         }
      }
   }

   private static ПодЗемлёй.Встреча первая(net.minecraft.resources.Identifier вид) {
      return new ПодЗемлёй.Встреча(ПодЗемлёй.Как.ПЕРВАЯ, вид, "общее", null);
   }

   private static List<net.minecraft.core.BlockPos> вместе(List<net.minecraft.core.BlockPos> а, List<net.minecraft.core.BlockPos> б) {
      List<net.minecraft.core.BlockPos> всё = new ArrayList<>(а);
      всё.addAll(б);
      return всё;
   }

   void начато(BoryaEntity who, ПодЗемлёй.Встреча в) {
      if (Lines.ШАХТА_ТЕЛЕЖКА.equals(в.вид()) && в.моб() != null && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         this.сказано.add("c:" + в.моб().getUUID());
         net.minecraft.world.level.levelgen.structure.StructureStart её = постройка(мир, в.моб().blockPosition(), net.minecraft.tags.StructureTags.MINESHAFT);
         if (её != null) {
            this.сказано.add("m:" + ключ(её));
         }
      }
   }

   boolean засчитать(BoryaEntity who, net.minecraft.resources.Identifier вид) {
      if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         this.жеодуВидел = true;
         return true;
      } else {
         if (Lines.ШАХТА_ГОРОД.equals(вид)) {
            who.met().встретил(Lines.ШАХТА_ТЬМА);
         }

         return false;
      }
   }

   List<net.minecraft.world.phys.Vec3> цели(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.resources.Identifier вид) {
      List<net.minecraft.core.BlockPos> что;
      if (Lines.ШАХТА_ЗАБРОШЕННАЯ.equals(вид)) {
         List<net.minecraft.core.BlockPos> р = видные(мир, who, this.обзор.рельсы(), 2);
         List<net.minecraft.core.BlockPos> п = видные(мир, who, this.обзор.подпорки(), 2);
         List<net.minecraft.core.BlockPos> в = видные(мир, who, this.обзор.паутина(), 2);
         что = new ArrayList<>();

         for (int i = 0; i < 2; i++) {
            for (List<net.minecraft.core.BlockPos> из : List.of(р, п, в)) {
               if (i < из.size()) {
                  что.add(из.get(i));
               }
            }
         }
      } else if (Lines.ШАХТА_ЖЕОДА.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.кристаллы(), this.обзор.аметист()), 4);
      } else if (Lines.ШАХТА_КОСТИ.equals(вид)) {
         что = видные(мир, who, this.обзор.кости(), 4);
      } else if (Lines.ШАХТА_ТЕМНИЦА.equals(вид)) {
         что = видные(мир, who, this.обзор.мох(), 4);
      } else if (Lines.ШАХТА_ЗАЛЫ.equals(вид)) {
         что = видные(мир, who, вместе(this.обзор.залы(), this.обзор.испытания()), 4);
      } else {
         if (!Lines.ШАХТА_ГОРОД.equals(вид) && !Lines.ШАХТА_ТЬМА.equals(вид)) {
            if (Lines.ШАХТА_КАНЬОН.equals(вид)) {
               net.minecraft.core.BlockPos дно = каньон(мир, who);
               return дно == null ? List.of() : List.of(net.minecraft.world.phys.Vec3.atCenterOf(дно));
            }

            return List.of();
         }

         что = видные(мир, who, вместе(this.обзор.скалк(), this.обзор.крикуны()), 4);
      }

      List<net.minecraft.world.phys.Vec3> точки = new ArrayList<>();

      for (net.minecraft.core.BlockPos р : что) {
         точки.add(net.minecraft.world.phys.Vec3.atCenterOf(р));
      }

      return List.copyOf(точки);
   }

   List<net.minecraft.world.phys.Vec3> рельсы(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      List<net.minecraft.world.phys.Vec3> точки = new ArrayList<>();

      for (net.minecraft.core.BlockPos р : видные(мир, who, this.обзор.рельсы(), 3)) {
         точки.add(net.minecraft.world.phys.Vec3.atBottomCenterOf(р).add(0.0, 0.1, 0.0));
      }

      return точки;
   }

   private net.minecraft.world.entity.Entity тележка(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.entity.Entity ближняя = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer т : мир.getEntitiesOfClass(
         net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer.class, who.getBoundingBox().inflate(12.0), тx -> тx.isAlive() && тx.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART
      )) {
         double даль = т.distanceToSqr(who);
         if (!(даль >= ближе)
            && !(даль > 144.0)
            && т.getContainerLootTable() != null
            && !ТРОНУТЫ.contains(т.getUUID())
            && !this.сказано.contains("c:" + т.getUUID())
            && ПодЗемлёй.видноЕго(мир, who, т)) {
            ближе = даль;
            ближняя = т;
         }
      }

      return ближняя;
   }

   private net.minecraft.core.BlockPos темницаЧиста(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      for (long к : this.темницы) {
         net.minecraft.core.BlockPos где = net.minecraft.core.BlockPos.of(к);
         if (!(где.distSqr(who.blockPosition()) > 100.0)
            && !мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.SPAWNER)
            && видно(мир, who, who.getEyePosition(), где)
            && мир.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(где).inflate(10.0), м -> м.isAlive() && м instanceof net.minecraft.world.entity.monster.Enemy).isEmpty()) {
            return где;
         }
      }

      return null;
   }

   static net.minecraft.core.BlockPos каньон(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return who.onGround() ? каньон(мир, who.blockPosition()) : null;
   }

   public static net.minecraft.core.BlockPos каньон(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      net.minecraft.core.BlockPos ближнееДно = обрыв(мир, ноги);
      if (ближнееДно == null) {
         return null;
      } else {
         double sx = 0.0;
         double sz = 0.0;
         double sxx = 0.0;
         double szz = 0.0;
         double sxz = 0.0;
         int n = 0;

         for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
               if (dx * dx + dz * dz <= 144 && дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz) != null) {
                  n++;
                  sx += dx;
                  sz += dz;
                  sxx += dx * dx;
                  szz += dz * dz;
                  sxz += dx * dz;
               }
            }
         }

         if (n < 12) {
            return null;
         } else {
            double mx = sx / n;
            double mz = sz / n;
            double a = sxx / n - mx * mx;
            double c = szz / n - mz * mz;
            double b = sxz / n - mx * mz;
            double след = a + c;
            double корень = Math.sqrt(Math.max(0.0, (a - c) * (a - c) / 4.0 + b * b));
            double l1 = след / 2.0 + корень;
            double l2 = след / 2.0 - корень;
            return !(l2 > 9.0) && !(l1 < 4.0 * Math.max(l2, 0.25)) ? ближнееДно : null;
         }
      }
   }

   public static net.minecraft.core.BlockPos обрыв(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            net.minecraft.core.BlockPos дно = дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
            if (дно != null) {
               return дно;
            }
         }
      }

      return null;
   }

   static net.minecraft.core.BlockPos дно(net.minecraft.server.level.ServerLevel мир, int x, int y, int z) {
      net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos(x, y - 1, z);
      int пусто = 0;

      while (пусто < 64 && к.getY() > мир.getMinY()) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
         if (!s.getCollisionShape(мир, к).isEmpty() || !s.getFluidState().isEmpty()) {
            break;
         }

         пусто++;
         к.move(0, -1, 0);
      }

      return пусто >= 12 ? к.immutable() : null;
   }

   private static net.minecraft.core.BlockPos лаваВнизу(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), who);
   }

   private static net.minecraft.core.BlockPos лаваВнизу(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги, net.minecraft.world.phys.Vec3 глаза, net.minecraft.world.entity.Entity кто) {
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            net.minecraft.core.BlockPos дно = дно(мир, ноги.getX() + dx, ноги.getY(), ноги.getZ() + dz);
            if (дно != null && мир.getFluidState(дно).is(net.minecraft.tags.FluidTags.LAVA)) {
               net.minecraft.world.phys.Vec3 верх = net.minecraft.world.phys.Vec3.atCenterOf(дно).add(0.0, 0.6, 0.0);
               if (мир.clip(new net.minecraft.world.level.ClipContext(глаза, верх, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, кто)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                  return дно;
               }
            }
         }
      }

      return null;
   }

   static boolean огромная(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return огромная(мир, who.getEyePosition(), who);
   }

   public static boolean огромная(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.phys.Vec3 глаза, net.minecraft.world.entity.Entity who) {
      if (луч(мир, who, глаза, new net.minecraft.world.phys.Vec3(0.0, 1.0, 0.0), 40.0) < 10.0) {
         return false;
      } else {
         net.minecraft.core.BlockPos ц = net.minecraft.core.BlockPos.containing(глаза);
         net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();
         int всего = 0;
         int воздуха = 0;
         int r = 12;

         for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -r; dy <= r; dy += 2) {
               for (int dz = -r; dz <= r; dz += 2) {
                  if (dx * dx + dy * dy + dz * dz <= r * r) {
                     всего++;
                     к.set(ц.getX() + dx, ц.getY() + dy, ц.getZ() + dz);
                     if (мир.getBlockState(к).isAir()) {
                        воздуха++;
                     }
                  }
               }
            }
         }

         return воздуха >= всего * 0.45;
      }
   }

   private static double луч(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Entity who, net.minecraft.world.phys.Vec3 от, net.minecraft.world.phys.Vec3 куда, double даль) {
      net.minecraft.world.phys.BlockHitResult удар = мир.clip(
         new net.minecraft.world.level.ClipContext(
            от,
            от.add(куда.scale(даль)),
            net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE,
            who == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(who)
         )
      );
      return удар.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? даль : удар.getLocation().distanceTo(от);
   }

   private void сказатьЧтоВидит(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, long сейчас) {
      for (net.minecraft.core.BlockPos где : видные(мир, who, this.обзор.спавнеры(), 3)) {
         String чей = чейСпавнер(мир, где);
         this.спавнеры.putIfAbsent(где.asLong(), чей == null ? "" : чей);
         if (темничный(чей)
            && постройка(мир, где, net.minecraft.tags.StructureTags.MINESHAFT) == null
            && постройка(мир, где, net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD) == null
            && постройка(мир, где, net.minecraft.world.level.levelgen.structure.BuiltinStructures.TRIAL_CHAMBERS) == null) {
            this.темницы.add(где.asLong());
         }

         if (this.сказано.add("s:" + где.asLong()) && this.проСпавнер(who, где, чей)) {
            return;
         }
      }

      net.minecraft.world.level.levelgen.structure.StructureStart шахта = постройка(мир, who.blockPosition(), net.minecraft.tags.StructureTags.MINESHAFT);
      if (шахта != null && who.met().встреч(Lines.ШАХТА_ЗАБРОШЕННАЯ) > 0 && !this.сказано.contains("r:" + ключ(шахта))) {
         List<net.minecraft.world.phys.Vec3> линия = this.линияРельсов(мир, who);
         if (линия.size() >= 4) {
            this.линия = линия;
            this.поЛинии = 0.0;
            who.смотретьПокаГоворит(линия.get(0), this);
            if (Remark.сказать(who, Lines.ШАХТА_РЕЛЬСЫ, this)) {
               this.сказано.add("r:" + ключ(шахта));
               McFriend.LOGGER
                  .info("Боря: рельсы — гляжу вдоль, {} точек, от {}", линия.size(), net.minecraft.core.BlockPos.containing((net.minecraft.core.Position)линия.get(0)).toShortString());
               return;
            }

            this.линия = null;
         }
      }

      net.minecraft.world.level.levelgen.structure.StructureStart крепость = постройка(мир, who.blockPosition(), net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD);
      if (крепость != null) {
         net.minecraft.world.level.levelgen.structure.StructurePiece кусок = кусок(крепость, who.blockPosition());
         if (кусок != null && кусок.getType() == net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.STRONGHOLD_LIBRARY) {
            String ключ = "l:" + кусок.getBoundingBox().getCenter().asLong();
            List<net.minecraft.core.BlockPos> полки = видные(мир, who, this.обзор.полки(), 5);
            if (полки.size() >= 5 && !this.сказано.contains(ключ)) {
               who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf((net.minecraft.core.Vec3i)полки.get(0)), this);
               if (Remark.сказать(who, Lines.ШАХТА_БИБЛИОТЕКА, this)) {
                  this.сказано.add(ключ);
                  return;
               }
            }
         }
      }

      List<net.minecraft.core.BlockPos> рамки = видные(мир, who, this.обзор.рамки(), 12);
      if (рамки.size() >= 2) {
         net.minecraft.core.BlockPos первая = рамки.get(0);
         net.minecraft.world.level.levelgen.structure.StructureStart её = постройка(мир, первая, net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD);
         String ключ = "f:" + (её != null ? ключ(её) : первая.asLong());
         if (!this.сказано.contains(ключ)) {
            who.смотретьПокаГоворит(середина(рамки), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАМКА, this)) {
               this.сказано.add(ключ);
               return;
            }
         }
      }

      if (who.met().встреч(Lines.ШАХТА_КРИКУН) == 0) {
         List<net.minecraft.core.BlockPos> крикун = видные(мир, who, this.обзор.крикуны(), 1);
         if (!крикун.isEmpty()) {
            who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf((net.minecraft.core.Vec3i)крикун.get(0)), this);
            if (Remark.сказать(who, Lines.ШАХТА_КРИКУН, this)) {
               who.met().встретил(Lines.ШАХТА_КРИКУН);
               return;
            }
         }
      }

      for (net.minecraft.core.BlockPos камень : видные(мир, who, this.обзор.обсидиан(), 3)) {
         net.minecraft.world.level.levelgen.structure.StructureStart портал = постройка(мир, камень, net.minecraft.tags.StructureTags.RUINED_PORTAL);
         if (портал != null && !this.сказано.contains("p:" + ключ(портал))) {
            who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(камень), this);
            if (Remark.сказать(who, Lines.ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ, this)) {
               this.сказано.add("p:" + ключ(портал));
               return;
            }
         }
      }

      net.minecraft.world.entity.player.Player тыЛава = ПодЗемлёй.ты(who);
      if (сейчас - this.лаваВ >= 3600L
         && тыЛава != null
         && тыЛава.distanceTo(who) <= 8.0
         && тыЛава.onGround()
         && обрыв(мир, тыЛава.blockPosition()) != null) {
         net.minecraft.core.BlockPos лава = лаваВнизу(мир, тыЛава.blockPosition(), тыЛава.getEyePosition(), тыЛава);
         if (лава == null) {
            лава = лаваВнизу(мир, who.blockPosition(), who.getEyePosition(), who);
         }

         if (лава != null) {
            who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(лава), this);
            if (Remark.сказать(who, Lines.ШАХТА_КАНЬОН_ЛАВА, this)) {
               this.лаваВ = сейчас;
            }
         }
      }
   }

   private static net.minecraft.world.phys.Vec3 середина(List<net.minecraft.core.BlockPos> что) {
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;

      for (net.minecraft.core.BlockPos р : что) {
         x += р.getX() + 0.5;
         y += р.getY() + 0.5;
         z += р.getZ() + 0.5;
      }

      return new net.minecraft.world.phys.Vec3(x / что.size(), y / что.size(), z / что.size());
   }

   public static String чейСпавнер(net.minecraft.world.level.Level мир, net.minecraft.core.BlockPos где) {
      return мир.getBlockEntity(где) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity с ? чей(с) : null;
   }

   static String чей(net.minecraft.world.level.block.entity.SpawnerBlockEntity с) {
      var world = с.getLevel();
      if (world == null) return null;
      net.minecraft.nbt.CompoundTag т = с.saveWithoutMetadata(world.registryAccess());
      String id = т.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getString("id").orElse("");
      return id.isEmpty() ? null : id;
   }

   static boolean темничный(String чей) {
      return "minecraft:zombie".equals(чей) || "minecraft:skeleton".equals(чей) || "minecraft:spider".equals(чей);
   }

   private boolean проСпавнер(BoryaEntity who, net.minecraft.core.BlockPos где, String чей) {
      String var10000;
      if (чей == null) {
         var10000 = null;
      } else {
         switch (чей) {
            case "minecraft:zombie":
               var10000 = "зомби";
               break;
            case "minecraft:skeleton":
               var10000 = "скелет";
               break;
            case "minecraft:spider":
               var10000 = "паук";
               break;
            default:
               var10000 = null;
         }
      }

      String метка = var10000;
      who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(где), this);
      boolean сказал = "minecraft:cave_spider".equals(чей)
         ? Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_ПАУКОВ, this)
         : метка != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР, this, Set.of(метка), Set.of(метка));
      McFriend.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{где.toShortString(), чей, сказал ? "сказал" : "фраз нет, молчу"});
      return сказал;
   }

   private void факел(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ФАКЕЛ) <= 0 && ПодЗемлёй.ты(who) != null) {
         net.minecraft.core.BlockPos лезут = this.лезут(мир, who);
         if (лезут != null) {
            who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(лезут), this);
            if (Remark.сказать(who, Lines.ШАХТА_ФАКЕЛ, this)) {
               who.met().встретил(Lines.ШАХТА_ФАКЕЛ);
               McFriend.LOGGER.info("Боря: из спавнера {} лезут — про факел", лезут.toShortString());
            }
         }
      }
   }

   private net.minecraft.core.BlockPos лезут(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      for (Entry<Long, String> е : this.спавнеры.entrySet()) {
         net.minecraft.core.BlockPos где = net.minecraft.core.BlockPos.of(е.getKey());
         if (!(где.distSqr(who.blockPosition()) > 256.0)
            && мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.SPAWNER)
            && !мир.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(где).inflate(4.0), м -> м.isAlive() && м instanceof net.minecraft.world.entity.monster.Enemy && м.tickCount < 60)
               .isEmpty()) {
            return где;
         }
      }

      return null;
   }

   private List<net.minecraft.world.phys.Vec3> линияРельсов(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      List<net.minecraft.core.BlockPos> видно = видные(мир, who, this.обзор.рельсы(), 1);
      if (видно.isEmpty()) {
         return List.of();
      } else {
         List<net.minecraft.core.BlockPos> путь = new ArrayList<>();
         Set<net.minecraft.core.BlockPos> было = new HashSet<>();
         net.minecraft.core.BlockPos сейчас = видно.get(0);
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

         while (сейчас != null && путь.size() < 16) {
            путь.add(сейчас);
            было.add(сейчас);
            net.minecraft.core.BlockPos дальше = null;
            double дальшеОт = -1.0;

            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               for (int dy = -1; dy <= 1; dy++) {
                  net.minecraft.core.BlockPos р = сейчас.relative(d).above(dy);
                  if (!было.contains(р) && мир.getBlockState(р).is(net.minecraft.tags.BlockTags.RAILS) && видно(мир, who, глаза, р)) {
                     double от = net.minecraft.world.phys.Vec3.atCenterOf(р).distanceToSqr(глаза);
                     if (от > дальшеОт) {
                        дальшеОт = от;
                        дальше = р;
                     }
                  }
               }
            }

            сейчас = дальше;
         }

         List<net.minecraft.world.phys.Vec3> точки = new ArrayList<>();

         for (net.minecraft.core.BlockPos р : путь) {
            точки.add(net.minecraft.world.phys.Vec3.atBottomCenterOf(р).add(0.0, 0.1, 0.0));
         }

         return точки;
      }
   }

   private void вестиПоРельсам(BoryaEntity who) {
      if (this.линия != null) {
         if (!who.bubble().моя(this) && who.bubble().чья() != this) {
            this.линия = null;
         } else if (who.bubble().чья() == this) {
            this.поЛинии += 0.125;
            int n = this.линия.size();
            double круг = (n - 1) * 2.0;
            double т = this.поЛинии % круг;
            double где = т <= n - 1 ? т : круг - т;
            int i = (int)Math.floor(где);
            net.minecraft.world.phys.Vec3 а = this.линия.get(Math.min(i, n - 1));
            net.minecraft.world.phys.Vec3 б = this.линия.get(Math.min(i + 1, n - 1));
            who.смотретьДальше(а.lerp(б, где - i), this);
         }
      }
   }

   private void паутина(BoryaEntity who, long сейчас) {
      if (сейчас - this.паутинаВ >= 2400L && ПодЗемлёй.ты(who) != null) {
         net.minecraft.core.BlockPos ноги = who.blockPosition();
         if (who.level().getBlockState(ноги).is(net.minecraft.world.level.block.Blocks.COBWEB)
            || who.level().getBlockState(ноги.above()).is(net.minecraft.world.level.block.Blocks.COBWEB)) {
            if (Remark.сказать(who, Lines.ШАХТА_ПАУТИНА, this)) {
               this.паутинаВ = сейчас;
               McFriend.LOGGER.info("Боря: застрял в паутине");
            }
         }
      }
   }

   private void испытанияИХранилища(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (ПодЗемлёй.ты(who) != null) {
         for (net.minecraft.core.BlockPos где : this.обзор.испытания()) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
            if (s.is(net.minecraft.world.level.block.Blocks.TRIAL_SPAWNER)) {
               net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState стало = (net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState)s.getValue(net.minecraft.world.level.block.TrialSpawnerBlock.STATE);
               net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState было = this.испытания.put(где.asLong(), стало);
               if (было != стало && стало == net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState.ACTIVE) {
                  who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(где), this);
                  Remark.сказать(who, Lines.ШАХТА_ИСПЫТАНИЕ, this);
                  McFriend.LOGGER.info("Боря: испытательный спавнер {} ожил", где.toShortString());
                  return;
               }
            }
         }

         for (net.minecraft.core.BlockPos гдеx : this.обзор.хранилища()) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(гдеx);
            if (s.is(net.minecraft.world.level.block.Blocks.VAULT)) {
               net.minecraft.world.level.block.entity.vault.VaultState стало = (net.minecraft.world.level.block.entity.vault.VaultState)s.getValue(net.minecraft.world.level.block.VaultBlock.STATE);
               net.minecraft.world.level.block.entity.vault.VaultState было = this.хранилища.put(гдеx.asLong(), стало);
               if (было != null && было != стало && стало == net.minecraft.world.level.block.entity.vault.VaultState.UNLOCKING) {
                  who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(гдеx), this);
                  Remark.сказать(who, Lines.ШАХТА_ХРАНИЛИЩЕ, this);
                  McFriend.LOGGER.info("Боря: хранилище {} открылось ключом", гдеx.toShortString());
                  return;
               }
            }
         }
      }
   }

   public boolean звенеть(BoryaEntity who) {
      if (this.жеодуВидел && who.met().встреч(Lines.ШАХТА_ЖЕОДА) <= 0 && who.onGround()) {
         net.minecraft.world.level.block.state.BlockState под = who.level().getBlockState(who.blockPosition().below());
         return под.is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK) || под.is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST);
      } else {
         return false;
      }
   }

   public boolean играть(BoryaEntity who) {
      return who.met().встреч(Lines.ШАХТА_ЖЕОДА) > 0
         && this.тыУЖеоды(who)
         && !this.обзор.кристаллы().isEmpty()
         && who.level() instanceof net.minecraft.server.level.ServerLevel мир
         && !видные(мир, who, this.обзор.кристаллы(), 1).isEmpty();
   }

   public boolean тыУЖеоды(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = ПодЗемлёй.ты(who);
      if (ты == null) {
         return false;
      } else {
         for (List<net.minecraft.core.BlockPos> что : List.of(this.обзор.кристаллы(), this.обзор.аметист())) {
            for (net.minecraft.core.BlockPos к : что) {
               if (net.minecraft.world.phys.Vec3.atCenterOf(к).distanceTo(ты.position()) <= 6.0) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   static boolean вЖеоде(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos ноги = who.blockPosition();
      if (!блокЖеоды(мир.getBlockState(ноги.below())) && !блокЖеоды(мир.getBlockState(ноги))) {
         net.minecraft.core.BlockPos голова = ноги.above();
         int стен = 0;

         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            for (int i = 1; i <= 5; i++) {
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(голова.relative(d, i));
               if (!s.isAir()) {
                  if (блокЖеоды(s)) {
                     стен++;
                  }
                  break;
               }
            }
         }

         return стен >= 4;
      } else {
         return true;
      }
   }

   static boolean блокЖеоды(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)
         || s.is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST)
         || s.is(net.minecraft.world.level.block.Blocks.CALCITE)
         || s.is(net.minecraft.world.level.block.Blocks.SMOOTH_BASALT)
         || кристалл(s);
   }

   public List<net.minecraft.core.BlockPos> кристаллы(BoryaEntity who) {
      return who.level() instanceof net.minecraft.server.level.ServerLevel мир ? видные(мир, who, this.обзор.кристаллы(), 6) : List.of();
   }

   public List<net.minecraft.core.BlockPos> аметист() {
      return this.обзор.аметист();
   }

   public static boolean заметил(BoryaEntity who, net.minecraft.world.entity.Mob м, Object чья) {
      net.minecraft.resources.Identifier вид = м instanceof net.minecraft.world.entity.monster.cubemob.Slime && !(м instanceof net.minecraft.world.entity.monster.cubemob.MagmaCube)
         ? Lines.ШАХТА_СЛИЗЕНЬ
         : (м.getType() == net.minecraft.world.entity.EntityTypes.BREEZE ? Lines.ШАХТА_БРИЗ : (м.getType() == net.minecraft.world.entity.EntityTypes.WARDEN ? Lines.ШАХТА_ВАРДЕН : null));
      if (вид == null) {
         return false;
      } else {
         long сейчас = who.level().getGameTime();
         if (Lines.ШАХТА_ВАРДЕН.equals(вид)) {
            if (сейчас - who.постройки().варденВ >= 200L && Remark.сказать(who, вид, чья)) {
               who.постройки().варденВ = сейчас;
               McFriend.LOGGER.info("Боря: Варден — «уходим»");
            }

            who.подЗемлёй().сказалПро(м);
            return true;
         } else if (who.met().встреч(вид) > 0) {
            return false;
         } else if (Remark.сказать(who, вид, null)) {
            who.met().встретил(вид);
            who.подЗемлёй().сказалПро(м);
            McFriend.LOGGER.info("Боря: {} впервые", вид.getPath());
            return true;
         } else {
            return false;
         }
      }
   }

   void спавнерСломан(BoryaEntity who, net.minecraft.core.BlockPos где, String чей) {
      this.спавнеры.remove(где.asLong());
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир
         && темничный(чей)
         && постройка(мир, где, net.minecraft.tags.StructureTags.MINESHAFT) == null
         && постройка(мир, где, net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD) == null) {
         this.темницы.add(где.asLong());
      }

      if (ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_СПАВНЕР_СЛОМАН, this)) {
         McFriend.LOGGER.info("Боря: ты сломал спавнер {} ({}) — рад", где.toShortString(), чей);
      }
   }

   void чешуйница(BoryaEntity who) {
      if (who.met().встреч(Lines.ШАХТА_ЧЕШУЙНИЦА) == 0 && ПодЗемлёй.ты(who) != null && Remark.сказать(who, Lines.ШАХТА_ЧЕШУЙНИЦА, this)) {
         who.met().встретил(Lines.ШАХТА_ЧЕШУЙНИЦА);
         McFriend.LOGGER.info("Боря: чешуйница из камня в крепости");
      }
   }

   void портал(BoryaEntity who, boolean край, net.minecraft.core.BlockPos где) {
      if (ПодЗемлёй.ты(who) != null) {
         who.смотретьПокаГоворит(net.minecraft.world.phys.Vec3.atCenterOf(где), this);
         boolean дом = who.дом().дом() != null;
         boolean сказал = край
            ? Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_КРАЙ, this, дом ? Set.of("дом") : Set.of())
            : Remark.сказать(who, Lines.ШАХТА_ПОРТАЛ_АД, this);
         McFriend.LOGGER
            .info("Боря: портал {} открылся у {} — {}", new Object[]{край ? "в Край" : "в ад", где.toShortString(), сказал ? "сказал" : "не сказал"});
      }
   }

   public static void подключить() {
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof net.minecraft.server.level.ServerLevel сервер && !ты.isSpectator()) {
            if (что.is(net.minecraft.world.level.block.Blocks.SPAWNER)) {
               String чей = блок instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity с ? чей(с) : null;

               for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(где).inflate(24.0))) {
                  боря.постройки().спавнерСломан(боря, где, чей);
               }
            }

            if (что.getBlock() instanceof net.minecraft.world.level.block.InfestedBlock && постройка(сервер, где, net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD) != null) {
               for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(где).inflate(16.0))) {
                  боря.постройки().чешуйница(боря);
               }
            }
         }
      });
      UseBlockCallback.EVENT.register((UseBlockCallback)(ты, мир, рука, удар) -> {
         if (!мир.isClientSide() && мир instanceof net.minecraft.server.level.ServerLevel сервер && !ты.isSpectator()) {
            net.minecraft.world.item.ItemStack вРуке = ты.getItemInHand(рука);
            net.minecraft.core.BlockPos где = удар.getBlockPos();
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
            if (s.is(net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME) && вРуке.is(net.minecraft.world.item.Items.ENDER_EYE) && !(Boolean)s.getValue(net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE)) {
               ЖДЁМ.add(new Постройки.Ждём(сервер, где, true, сервер.getGameTime() + 5L));
            } else if (вРуке.is(net.minecraft.world.item.Items.FLINT_AND_STEEL) || вРуке.is(net.minecraft.world.item.Items.FIRE_CHARGE)) {
               ЖДЁМ.add(new Постройки.Ждём(сервер, где.relative(удар.getDirection()), false, сервер.getGameTime() + 5L));
            }

            return net.minecraft.world.InteractionResult.PASS;
         } else {
            return net.minecraft.world.InteractionResult.PASS;
         }
      });
      UseEntityCallback.EVENT.register((UseEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.isClientSide() && кто.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART) {
            ТРОНУТЫ.add(кто.getUUID());
         }

         return net.minecraft.world.InteractionResult.PASS;
      });
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(ты, мир, рука, кто, удар) -> {
         if (!мир.isClientSide() && кто.getType() == net.minecraft.world.entity.EntityTypes.CHEST_MINECART) {
            ТРОНУТЫ.add(кто.getUUID());
         }

         return net.minecraft.world.InteractionResult.PASS;
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> {
         if (!ЖДЁМ.isEmpty()) {
            for (Постройки.Ждём ж : List.copyOf(ЖДЁМ)) {
               net.minecraft.core.BlockPos портал = найтиПортал(ж.мир(), ж.где(), ж.край());
               if (портал != null) {
                  ЖДЁМ.remove(ж);

                  for (BoryaEntity боря : ж.мир().getEntitiesOfClass(BoryaEntity.class, new net.minecraft.world.phys.AABB(портал).inflate(32.0))) {
                     боря.постройки().портал(боря, ж.край(), портал);
                  }
               } else if (ж.мир().getGameTime() > ж.до()) {
                  ЖДЁМ.remove(ж);
               }
            }
         }
      });
   }

   private static net.minecraft.core.BlockPos найтиПортал(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, boolean край) {
      int r = край ? 3 : 2;

      for (net.minecraft.core.BlockPos р : net.minecraft.core.BlockPos.betweenClosed(где.offset(-r, -r, -r), где.offset(r, r, r))) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(р);
         if (край ? s.is(net.minecraft.world.level.block.Blocks.END_PORTAL) : s.is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)) {
            return р.immutable();
         }
      }

      return null;
   }

   public static boolean уСпавнера(BoryaEntity who, net.minecraft.core.BlockPos место) {
      for (long к : who.постройки().спавнеры.keySet()) {
         net.minecraft.core.BlockPos где = net.minecraft.core.BlockPos.of(к);
         if (net.minecraft.world.phys.Vec3.atCenterOf(где).distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(место)) < 5.0
            && who.level().getBlockState(где).is(net.minecraft.world.level.block.Blocks.SPAWNER)) {
            return true;
         }
      }

      return false;
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.CompoundTag моё = new net.minecraft.nbt.CompoundTag();
      net.minecraft.nbt.ListTag сказано = new net.minecraft.nbt.ListTag();

      for (String с : this.сказано) {
         сказано.add(net.minecraft.nbt.StringTag.valueOf(с));
      }

      моё.put("сказано", сказано);
      net.minecraft.nbt.ListTag спавнеры = new net.minecraft.nbt.ListTag();

      for (Entry<Long, String> е : this.спавнеры.entrySet()) {
         net.minecraft.nbt.CompoundTag с = new net.minecraft.nbt.CompoundTag();
         с.putLong("где", е.getKey());
         с.putString("чей", е.getValue());
         спавнеры.add(с);
      }

      моё.put("спавнеры", спавнеры);
      моё.putLongArray("темницы", this.темницы.stream().mapToLong(Long::longValue).toArray());
      моё.putBoolean("жеодуВидел", this.жеодуВидел);
      tag.put("mcfriend_постройки", моё);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      if (tag.contains("mcfriend_постройки")) {
         net.minecraft.nbt.CompoundTag моё = tag.getCompoundOrEmpty("mcfriend_постройки");
         this.сказано.clear();

         for (net.minecraft.nbt.Tag с : моё.getListOrEmpty("сказано")) {
            this.сказано.add(с.asString().orElse(""));
         }

         this.спавнеры.clear();

         for (net.minecraft.nbt.Tag т : моё.getListOrEmpty("спавнеры")) {
            net.minecraft.nbt.CompoundTag с = (net.minecraft.nbt.CompoundTag)т;
            this.спавнеры.put(с.getLong("где").orElse(0L), с.getString("чей").orElse(""));
         }

         this.темницы.clear();

         for (long к : моё.getLongArray("темницы").orElse(new long[0])) {
            this.темницы.add(к);
         }

         this.жеодуВидел = моё.getBoolean("жеодуВидел").orElse(false);
      }
   }

   public void забыть() {
      this.сказано.clear();
      this.спавнеры.clear();
      this.темницы.clear();
      this.жеодуВидел = false;
      this.вошёл.clear();
      this.паутинаВ = -4611686018427387904L;
      this.лаваВ = -4611686018427387904L;
      this.варденВ = -4611686018427387904L;
   }

   public String обзорСтрокой() {
      Постройки.Обзор о = this.обзор;
      return "спавнеров "
         + о.спавнеры().size()
         + ", рельсов "
         + о.рельсы().size()
         + ", подпорок "
         + о.подпорки().size()
         + ", паутины "
         + о.паутина().size()
         + ", полок "
         + о.полки().size()
         + ", рамок "
         + о.рамки().size()
         + ", крикунов "
         + о.крикуны().size()
         + ", кристаллов "
         + о.кристаллы().size()
         + ", аметиста "
         + о.аметист().size()
         + ", костей "
         + о.кости().size()
         + ", обсидиана "
         + о.обсидиан().size()
         + ", скалка "
         + о.скалк().size()
         + (this.тьма ? ", тьма" : "");
   }

   private record Ждём(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, boolean край, long до) {
   }

   record Обзор(
      List<net.minecraft.core.BlockPos> спавнеры,
      List<net.minecraft.core.BlockPos> рельсы,
      List<net.minecraft.core.BlockPos> подпорки,
      List<net.minecraft.core.BlockPos> паутина,
      List<net.minecraft.core.BlockPos> полки,
      List<net.minecraft.core.BlockPos> рамки,
      List<net.minecraft.core.BlockPos> крикуны,
      List<net.minecraft.core.BlockPos> испытания,
      List<net.minecraft.core.BlockPos> хранилища,
      List<net.minecraft.core.BlockPos> кристаллы,
      List<net.minecraft.core.BlockPos> аметист,
      List<net.minecraft.core.BlockPos> кости,
      List<net.minecraft.core.BlockPos> обсидиан,
      List<net.minecraft.core.BlockPos> скалк,
      List<net.minecraft.core.BlockPos> мох,
      List<net.minecraft.core.BlockPos> залы
   ) {
      static final Постройки.Обзор ПУСТО = new Постройки.Обзор(
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of(),
         List.of()
      );
   }
}

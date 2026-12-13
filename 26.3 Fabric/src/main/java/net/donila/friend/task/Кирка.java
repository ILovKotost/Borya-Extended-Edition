package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.Placed;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class Кирка {
   public static final long ВМЕСТЕ_НАДО = 12000L;
   public static final long ВМЕСТЕ_САМ = 36000L;
   public static final double ВМЕСТЕ_БЛИЖЕ = 20.0;
   public static final int РУД_НАДО = 2;
   static final long ПОМНИТ_ПОКАЗ = 24000L;
   static final int ПОКАЗАННЫХ = 32;
   static final String ЖЕЛЕЗНАЯ = "к3";
   private final List<Кирка.Показанная> показал = new ArrayList<>();
   boolean окноЖдёт;
   private final Map<net.minecraft.world.item.Item, Integer> своя = new LinkedHashMap<>();
   net.minecraft.core.BlockPos самОт;
   static final double ПОВОДОК = 16.0;
   static final int ЖИЛА_ТИКОВ = 600;
   static final double ОТ_ТЕБЯ = 24.0;
   static final long ТЫ_ВСКРЫЛ_ЖДЁТ = 100L;
   static final long БРОСИЛ_НЕ_ТРОГАЕТ = 3600L;
   static final long НЕ_ДОСТАТЬ = 1200L;
   static final int ЛАВА_ВОКРУГ = 2;
   static final int ЛАВА_ПОД = 4;
   long грустьДо = -1L;
   Кирка.Жила жила;
   final Set<net.minecraft.core.BlockPos> полВыбит = new LinkedHashSet<>();
   final Set<net.minecraft.core.BlockPos> местаУЛавы = new HashSet<>();
   boolean трещалаСказал;
   private final Map<net.minecraft.core.BlockPos, Long> неТрогать = new HashMap<>();
   final Set<net.minecraft.core.BlockPos> мои = new HashSet<>();
   final Set<Long> плохиеМеста = new HashSet<>();
   private final List<Кирка.ТыСломал> тыСломал = new ArrayList<>();
   private int искалВ = -1073741824;
   private net.minecraft.core.BlockPos нашёл;
   public static boolean навыкНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   boolean другойКиркой;
   private static final double[] ТОЧКИ_ГРАНИ = new double[]{0.0, -0.35, 0.35};
   static final double БЛИЗКО = 2.5;
   static final double РУКА_СТРОЯ = 3.7;
   private String самЛог;
   private int самЛогВ = -1073741824;
   private final Map<net.minecraft.core.BlockPos, int[]> запретОт = new HashMap<>();
   private final Map<net.minecraft.core.BlockPos, Integer> отложены = new HashMap<>();
   net.minecraft.world.item.Item показано;
   private boolean послеЗагрузки = true;
   long рудуТебеВ = -1L;
   UUID рудуТебеКому;
   static final long ПРОСИТ_ЧЕРЕЗ = 1200L;
   long сломаласьВ = -1L;
   boolean просилЗаСпуск;
   private boolean былаХозяйкина;
   static final int КРОВАТЬ_РЯДОМ = 8;
   static final long КРОВАТЬ_СВЕЖАЯ = 2400L;
   static final double ТЫ_ТУТ = 8.0;
   net.minecraft.core.BlockPos кроватьПослеСна;
   boolean тыБылТут;
   long проснулсяВ = -1L;
   boolean несётКровать;
   public net.minecraft.core.BlockPos поблагодарилЗа;
   private boolean сказалНетВторой;

   static net.minecraft.world.entity.player.Player ты(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, double ближе) {
      return мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), ближе, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   static boolean вместе(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      return ты != null && who.distanceTo(ты) <= 20.0 && Where.вШахте(мир, who.blockPosition()) && Where.вШахте(мир, ты.blockPosition());
   }

   public static boolean умеет() {
      return MineProgress.взят("к1");
   }

   public static boolean пораУчиться() {
      if (!умеет() && OpenSkills.шахта()) {
         long вместе = MineProgress.вместеВШахте();
         return вместе >= 36000L || вместе >= 12000L && MineProgress.рудыУчёбы().size() >= 2;
      } else {
         return false;
      }
   }

   public void tick(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && who.tickCount % 20 == 0) {
         if (OpenSkills.шахта() && !умеет()) {
            net.minecraft.world.entity.player.Player ты = ты(мир, who, 20.0);
            if (вместе(мир, who, ты)) {
               boolean было = пораУчиться();
               long стало = MineProgress.плюсВместе(20L);
               if (стало % 1200L < 20L) {
                  McFriend.LOGGER
                     .info(
                        "Боря: учёба кирке — вместе в шахте {} мин, руд {} {}",
                        new Object[]{стало / 1200L, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()}
                     );
               }

               if (!было && пораУчиться()) {
                  McFriend.LOGGER.info("Боря: учёба кирке — пора: вместе {} мин, руды {}", стало / 1200L, MineProgress.рудыУчёбы());
               }
            }
         }

         this.показал.removeIf(п -> мир.getGameTime() - п.когда() > 24000L);
         if (!this.мои.isEmpty() && !who.шахта().заперта()) {
            this.мои.clear();
         }

         this.проситьКирку(мир, who);
         this.нетВторой(мир, who);
         if (this.послеЗагрузки) {
            this.послеЗагрузки = false;
            if (показная(who.getOffhandItem()) && !(who.tasks().current() instanceof Добывает)) {
               this.показано = who.getOffhandItem().getItem();
               убратьПоказ(who);
            }
         }

         if (this.окноЖдёт && ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
            net.minecraft.world.entity.player.Player ты = ты(мир, who, 64.0);
            if (ты != null) {
               this.окноЖдёт = false;
               УчитсяКопать.послатьОкно(ты);
            }
         }
      }
   }

   public void показал(BoryaEntity who, net.minecraft.core.BlockPos где, ПодЗемлёй.Руда какая) {
      if (где != null && какая != null && !умеет()) {
         this.показал.add(new Кирка.Показанная(где.immutable(), какая, who.level().getGameTime()));

         while (this.показал.size() > 32) {
            this.показал.remove(0);
         }
      }
   }

   public static void подключить() {
      PlayerBlockBreakEvents.AFTER.register((After)(мир, ты, где, что, блок) -> {
         if (мир instanceof net.minecraft.server.level.ServerLevel сервер && !ты.isSpectator()) {
            boolean руда = рудаЛюбая(что);

            for (BoryaEntity боря : сервер.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(24.0))) {
               боря.кирка().тыСломалБлок(сервер, где);
               if (руда) {
                  боря.кирка().тыДобыл(сервер, боря, ты, где, что);
               }
            }
         }
      });
   }

   static boolean рудаЛюбая(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("coal_ores")))
         || s.is(net.minecraft.tags.BlockTags.IRON_ORES)
         || s.is(net.minecraft.tags.BlockTags.COPPER_ORES)
         || s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("gold_ores")))
         || s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("redstone_ores")))
         || s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("lapis_ores")))
         || s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("diamond_ores")))
         || s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.withDefaultNamespace("emerald_ores")));
   }

   void тыДобыл(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState что) {
      if (OpenSkills.шахта() && вместе(мир, who, ты)) {
         if (!MineProgress.взят("к3")) {
            int уровень = MineProgress.добавитьОпыт(1);
            McFriend.LOGGER
               .info(
                  "Боря: шахта — ты добыл руду при мне, +1 опыта ({} из {}{})",
                  new Object[]{MineProgress.опыт(), MineProgress.нужноОпыта(), уровень > 0 ? ", уровень " + уровень : ""}
               );
         }

         ПодЗемлёй.Руда какая = ПодЗемлёй.руда(что);
         if (какая != null && !умеет()) {
            for (Кирка.Показанная п : this.показал) {
               if (п.какая() == какая && близко(п.где(), где)) {
                  if (MineProgress.плюсРуда(какая.метка)) {
                     McFriend.LOGGER
                        .info(
                           "Боря: учёба кирке — ты добыл руду, что я показал: {} (всего {} {})",
                           new Object[]{какая.метка, MineProgress.рудыУчёбы().size(), MineProgress.рудыУчёбы()}
                        );
                  }

                  return;
               }
            }
         }
      }
   }

   private static boolean близко(net.minecraft.core.BlockPos показанный, net.minecraft.core.BlockPos где) {
      return показанный.distSqr(где) <= 64.0;
   }

   public void добыл(net.minecraft.world.item.Item что, int сколько) {
      if (сколько > 0) {
         this.своя.merge(что, сколько, Integer::sum);
      }
   }

   public int своя(BoryaEntity who, net.minecraft.world.item.Item что) {
      Integer n = this.своя.get(что);
      return n == null ? 0 : Math.min(n, сколькоУНего(who, что));
   }

   public Map<net.minecraft.world.item.Item, Integer> своя(BoryaEntity who) {
      Map<net.minecraft.world.item.Item, Integer> есть = new LinkedHashMap<>();

      for (net.minecraft.world.item.Item что : this.своя.keySet()) {
         int n = this.своя(who, что);
         if (n > 0) {
            есть.put(что, n);
         }
      }

      return есть;
   }

   public void отдал(net.minecraft.world.item.Item что, int сколько) {
      Integer n = this.своя.get(что);
      if (n != null) {
         if (n - сколько <= 0) {
            this.своя.remove(что);
         } else {
            this.своя.put(что, n - сколько);
         }
      }
   }

   static int сколькоУНего(BoryaEntity who, net.minecraft.world.item.Item что) {
      int n = 0;
      if (who.getMainHandItem().is(что)) {
         n += who.getMainHandItem().getCount();
      }

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         if (who.bag().getItem(i).is(что)) {
            n += who.bag().getItem(i).getCount();
         }
      }

      return n;
   }

   boolean сам() {
      return this.самОт != null;
   }

   boolean мояЖила(net.minecraft.core.BlockPos где) {
      return this.мои.stream().anyMatch(м -> м.distSqr(где) <= 9.0);
   }

   public static int ступеньКирки() {
      if (!какВИгре()) {
         return 5;
      } else if (MineProgress.взят("к5")) {
         return 5;
      } else if (MineProgress.взят("к4")) {
         return 4;
      } else if (MineProgress.взят("к3")) {
         return 3;
      } else if (MineProgress.взят("к2")) {
         return 2;
      } else {
         return умеет() ? 1 : 0;
      }
   }

   public static boolean какВИгре() {
      return !СТЕНД || навыкНаСтенде;
   }

   public static boolean хозяйкинаВДеле(BoryaEntity who) {
      return какВИгре() && умеет() && естьХозяйкина(who) && !who.кирка().другойКиркой;
   }

   static boolean хозяйкинаНеБерёт(BoryaEntity who, net.minecraft.world.level.block.state.BlockState s) {
      return какВИгре() && умеет() && естьХозяйкина(who) && !КиркаХозяйки.новая().isCorrectToolForDrops(s);
   }

   static net.minecraft.world.item.ItemStack эталон() {
      if (MineProgress.взят("к5")) {
         return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE);
      } else if (MineProgress.взят("к4")) {
         return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
      } else if (MineProgress.взят("к3")) {
         return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
      } else if (MineProgress.взят("к2")) {
         return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE);
      } else {
         return умеет() ? new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_PICKAXE) : net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   static boolean поНавыку(net.minecraft.world.level.block.state.BlockState s) {
      net.minecraft.world.item.ItemStack э = эталон();
      return !э.isEmpty() && ПодЗемлёй.руда(s) != null && э.isCorrectToolForDrops(s);
   }

   static boolean естьЧем(BoryaEntity who, net.minecraft.world.level.block.state.BlockState s) {
      if (годна(who.getMainHandItem(), s)) {
         return true;
      } else {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (годна(who.bag().getItem(i), s)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean годна(net.minecraft.world.item.ItemStack к, net.minecraft.world.level.block.state.BlockState s) {
      return к.is(net.minecraft.tags.ItemTags.PICKAXES) && !КиркаХозяйки.спрятана(к) && МешокБори.поСилам(к) && к.isCorrectToolForDrops(s);
   }

   static String какаяНужна(net.minecraft.world.level.block.state.BlockState s) {
      if (new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_PICKAXE).isCorrectToolForDrops(s)) {
         return "деревянная кирка";
      } else if (new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE).isCorrectToolForDrops(s)) {
         return "каменная кирка";
      } else {
         return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE).isCorrectToolForDrops(s) ? "железная кирка" : "алмазная кирка";
      }
   }

   static String какойУмеет() {
      if (MineProgress.взят("к5")) {
         return "незеритовая кирка";
      } else if (MineProgress.взят("к4")) {
         return "алмазная кирка";
      } else if (MineProgress.взят("к3")) {
         return "железная кирка";
      } else {
         return MineProgress.взят("к2") ? "каменная кирка" : "деревянная кирка";
      }
   }

   static boolean былаБы(BoryaEntity who, net.minecraft.world.level.block.state.BlockState s) {
      return умеет() && поНавыку(s) && !естьЧем(who, s);
   }

   static Кирка.Решение вместоПоказа(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.core.BlockPos б) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(б);
      return поНавыку(s) && естьЧем(who, s) && !Tiredness.устал(who) && ты != null && !(net.minecraft.world.phys.Vec3.atCenterOf(б).distanceTo(ты.position()) > 24.0)
         ? решитьЖилу(мир, who, б)
         : null;
   }

   static Кирка.Решение решитьЖилу(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.getBlockState(б));
      if (какая == null) {
         return Кирка.Решение.МОЛЧА;
      } else {
         Set<net.minecraft.core.BlockPos> жила = ПодЗемлёй.жила(мир, б, какая);
         Boolean лава = null;

         for (net.minecraft.core.BlockPos к : жила) {
            Boolean л = лаваУ(мир, who, к);
            if (л != null) {
               лава = л || лава != null && лава;
               if (лава) {
                  break;
               }
            }
         }

         if (лава != null) {
            return лава ? Кирка.Решение.ЛАВА_У : Кирка.Решение.ЛАВА_ЗА;
         } else {
            for (net.minecraft.core.BlockPos кx : жила) {
               if (водаУ(мир, кx)) {
                  return Кирка.Решение.МОЛЧА;
               }
            }

            return Кирка.Решение.ДОБУДЕТ;
         }
      }
   }

   static Boolean лаваУ(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos руда) {
      Boolean видна = null;
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      int лучей = 0;

      for (net.minecraft.core.BlockPos к : опасныеКлетки(мир, руда)) {
         if (лава(мир, к)) {
            if (видна == null) {
               видна = false;
            }

            if (!видна && лучей++ < 24) {
               double верх = мир.getFluidState(к).getHeight(мир, к);
               видна = виднаТочка(
                     мир, who, глаза, new net.minecraft.world.phys.Vec3(к.getX() + 0.5, к.getY() + Math.max(0.05, верх - 0.05), к.getZ() + 0.5)
                  )
                  || виднаТочка(мир, who, глаза, net.minecraft.world.phys.Vec3.atCenterOf(к));
            }
         }
      }

      return видна;
   }

   static List<net.minecraft.core.BlockPos> опасныеКлетки(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos руда) {
      List<net.minecraft.core.BlockPos> клетки = new ArrayList<>();

      for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
         клетки.add(руда.relative(d));
      }

      клетки.add(руда.below(2));
      return клетки;
   }

   static boolean лава(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos к) {
      return мир.getFluidState(к).is(net.minecraft.tags.FluidTags.LAVA);
   }

   static boolean лаваПод(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos руда) {
      return лава(мир, руда.below()) || лава(мир, руда.below(2));
   }

   static boolean жилаНадЛавой(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos б) {
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(мир.getBlockState(б));
      if (какая == null) {
         return false;
      } else {
         for (net.minecraft.core.BlockPos к : ПодЗемлёй.жила(мир, б, какая)) {
            if (лаваПод(мир, к)) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean виднаТочка(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.phys.Vec3 глаза, net.minecraft.world.phys.Vec3 точка) {
      net.minecraft.world.phys.BlockHitResult луч = мир.clip(new net.minecraft.world.level.ClipContext(глаза, точка, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, who));
      return луч.getType() != net.minecraft.world.phys.HitResult.Type.MISS && мир.getFluidState(луч.getBlockPos()).is(net.minecraft.tags.FluidTags.LAVA);
   }

   static boolean водаУ(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos руда) {
      for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
         if (мир.getFluidState(руда.relative(d)).is(net.minecraft.tags.FluidTags.WATER)) {
            return true;
         }
      }

      return false;
   }

   static boolean сыплетсяСверху(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos руда) {
      return мир.getBlockState(руда.above()).getBlock() instanceof net.minecraft.world.level.block.FallingBlock;
   }

   static boolean рудаЛи(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos б, ПодЗемлёй.Руда какая) {
      return ПодЗемлёй.руда(мир.getBlockState(б)) == какая;
   }

   static boolean открыт(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos б) {
      for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
         net.minecraft.core.BlockPos перед = б.relative(d);
         if (мир.getBlockState(перед).getCollisionShape(мир, перед).isEmpty() && мир.getFluidState(перед).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   static boolean можноПодСобой(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos руда) {
      net.minecraft.core.BlockPos под = руда.below();
      return net.minecraft.world.level.block.Block.isShapeFullBlock(мир.getBlockState(под).getCollisionShape(мир, под)) && мир.getFluidState(под).isEmpty() && !лаваПод(мир, руда);
   }

   static boolean подТобой(net.minecraft.world.entity.player.Player ты, net.minecraft.core.BlockPos б) {
      if (ты == null) {
         return false;
      } else {
         net.minecraft.world.phys.AABB тело = ты.getBoundingBox();
         net.minecraft.world.phys.AABB под = new net.minecraft.world.phys.AABB(тело.minX, тело.minY - 0.6, тело.minZ, тело.maxX, тело.minY, тело.maxZ);
         return под.intersects(new net.minecraft.world.phys.AABB(б));
      }
   }

   static boolean дотянется(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.phys.Vec3 глаза, net.minecraft.core.BlockPos б) {
      return дотянется(мир, who, глаза, б, 4.5);
   }

   static boolean дотянется(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.phys.Vec3 глаза, net.minecraft.core.BlockPos б, double рука) {
      if (new net.minecraft.world.phys.AABB(б).distanceToSqr(глаза) > рука * рука) {
         return false;
      } else {
         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            net.minecraft.core.BlockPos перед = б.relative(d);
            if (мир.getBlockState(перед).getCollisionShape(мир, перед).isEmpty()) {
               net.minecraft.world.phys.Vec3 нормаль = new net.minecraft.world.phys.Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
               net.minecraft.world.phys.Vec3 у = d.getAxis() == net.minecraft.core.Direction.Axis.Y ? new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0) : new net.minecraft.world.phys.Vec3(0.0, 1.0, 0.0);
               net.minecraft.world.phys.Vec3 в = d.getAxis() == net.minecraft.core.Direction.Axis.Z ? new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0) : new net.minecraft.world.phys.Vec3(0.0, 0.0, 1.0);

               for (double а : ТОЧКИ_ГРАНИ) {
                  for (double бб : ТОЧКИ_ГРАНИ) {
                     net.minecraft.world.phys.Vec3 точка = net.minecraft.world.phys.Vec3.atCenterOf(б)
                        .add(нормаль.scale(0.45))
                        .add(у.scale(а))
                        .add(в.scale(бб));
                     if (!(глаза.subtract(точка).dot(нормаль) <= 0.0)) {
                        net.minecraft.world.phys.BlockHitResult луч = мир.clip(new net.minecraft.world.level.ClipContext(глаза, точка, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who));
                        if (луч.getType() == net.minecraft.world.phys.HitResult.Type.MISS || луч.getBlockPos().equals(б)) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   static net.minecraft.core.BlockPos гдеСтоит(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      if (who.onGround() && !Terrain.standable(мир, я, who.getBbHeight())) {
         net.minecraft.world.phys.AABB коробка = who.getBoundingBox();
         net.minecraft.core.BlockPos лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (int x = net.minecraft.util.Mth.floor(коробка.minX + 0.001); x <= net.minecraft.util.Mth.floor(коробка.maxX - 0.001); x++) {
            for (int z = net.minecraft.util.Mth.floor(коробка.minZ + 0.001); z <= net.minecraft.util.Mth.floor(коробка.maxZ - 0.001); z++) {
               net.minecraft.core.BlockPos клетка = new net.minecraft.core.BlockPos(x, я.getY(), z);
               if (Terrain.standable(мир, клетка, who.getBbHeight())) {
                  double даль = who.distanceToSqr(x + 0.5, who.getY(), z + 0.5);
                  if (даль < ближе) {
                     ближе = даль;
                     лучшая = клетка;
                  }
               }
            }
         }

         return лучшая != null ? лучшая : я;
      } else {
         return я;
      }
   }

   static net.minecraft.world.phys.Vec3 глазаВ(BoryaEntity who, net.minecraft.core.BlockPos ноги) {
      return net.minecraft.world.phys.Vec3.atBottomCenterOf(ноги).add(0.0, who.getEyeHeight(), 0.0);
   }

   static net.minecraft.core.BlockPos гдеВстать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      Heat жар = Heat.of(мир);
      boolean[] уЛавы = new boolean[1];
      net.minecraft.core.BlockPos близко = гдеВстать(мир, who, б, 2.5, жар, уЛавы);
      return близко == null && !уЛавы[0] ? гдеВстать(мир, who, б, 4.2, жар, уЛавы) : близко;
   }

   static boolean местоУЛавы(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      Heat жар = Heat.of(мир);
      boolean[] уЛавы = new boolean[1];
      if (гдеВстать(мир, who, б, 2.5, жар, уЛавы) != null) {
         return false;
      } else if (уЛавы[0]) {
         return true;
      } else if (гдеВстать(мир, who, б, 4.2, жар, уЛавы) != null) {
         return false;
      } else if (уЛавы[0]) {
         return true;
      } else {
         boolean[] точкаУЛавы = new boolean[1];
         return гдеСтроить(мир, who, б, who.кирка().плохиеМеста, жар, точкаУЛавы) == null && точкаУЛавы[0];
      }
   }

   void уЛавы(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos б) {
      if (this.местаУЛавы.size() > 256) {
         this.местаУЛавы.clear();
      }

      this.местаУЛавы.add(б.immutable());
      this.недостать(мир, б);
   }

   static boolean близко(BoryaEntity who, net.minecraft.core.BlockPos место, net.minecraft.core.BlockPos б) {
      return new net.minecraft.world.phys.AABB(б).distanceToSqr(глазаВ(who, место)) <= 6.250001;
   }

   private static net.minecraft.core.BlockPos гдеВстать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б, double дальше, Heat жар, boolean[] уЛавы) {
      boolean сыплется = сыплетсяСверху(мир, б);
      Set<Long> плохие = who.кирка().плохиеМеста;
      net.minecraft.core.BlockPos лучшая = null;
      double лучше = Double.MAX_VALUE;
      double рука = дальше * дальше;

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(б.offset(-4, -6, -4), б.offset(4, 1, 4))) {
         if (!к.equals(б)
            && !к.below().equals(б)
            && !плохие.contains(к.asLong())
            && !лава(мир, к.below())
            && !лава(мир, к.below(2))
            && (!сыплется || к.getX() != б.getX() || к.getZ() != б.getZ() || к.getY() >= б.getY())) {
            net.minecraft.world.phys.Vec3 глаза = глазаВ(who, к);
            if (!(new net.minecraft.world.phys.AABB(б).distanceToSqr(глаза) > рука)) {
               double оценка = к.distSqr(who.blockPosition()) + 0.5 * net.minecraft.world.phys.Vec3.atCenterOf(б).distanceToSqr(глаза);
               boolean горячо = жар.body(к) < 3;
               if ((горячо ? !уЛавы[0] : !(оценка >= лучше)) && Terrain.standable(мир, к, who.getBbHeight()) && дотянется(мир, who, глаза, б)) {
                  if (горячо) {
                     уЛавы[0] = true;
                  } else {
                     лучшая = к.immutable();
                     лучше = оценка;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   static net.minecraft.core.BlockPos гдеСтроить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      return гдеСтроить(мир, who, б, who.кирка().плохиеМеста);
   }

   private static net.minecraft.core.BlockPos гдеСтроить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б, Set<Long> плохие) {
      return гдеСтроить(мир, who, б, плохие, Heat.of(мир), new boolean[1]);
   }

   private static net.minecraft.core.BlockPos гдеСтроить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б, Set<Long> плохие, Heat жар, boolean[] уЛавы) {
      if (!who.естьЧемСтроить()) {
         return null;
      } else {
         boolean сыплется = сыплетсяСверху(мир, б);
         int рост = net.minecraft.util.Mth.ceil(who.getBbHeight());
         double рука = 13.690000000000001;
         List<net.minecraft.core.BlockPos> годные = new ArrayList<>();
         List<net.minecraft.core.BlockPos> горячие = new ArrayList<>();

         for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(б.offset(-4, -6, -4), б.offset(4, 2, 4))) {
            if (!к.equals(б)
               && !к.below().equals(б)
               && !плохие.contains(к.asLong())
               && (к.getX() != б.getX() || к.getZ() != б.getZ() || к.getY() <= б.getY())
               && (!сыплется || к.getX() != б.getX() || к.getZ() != б.getZ() || к.getY() >= б.getY())
               && !(new net.minecraft.world.phys.AABB(б).distanceToSqr(глазаВ(who, к)) > рука)
               && !лава(мир, к.below())
               && !лава(мир, к.below(2))) {
               boolean пусто = true;

               for (int y = 0; y < рост && пусто; y++) {
                  net.minecraft.core.BlockPos клетка = к.above(y);
                  пусто = мир.getBlockState(клетка).getCollisionShape(мир, клетка).isEmpty() && мир.getFluidState(клетка).isEmpty();
               }

               if (пусто && !Terrain.standable(мир, к, who.getBbHeight())) {
                  (жар.body(к) < 3 ? горячие : годные).add(к.immutable());
               }
            }
         }

         net.minecraft.core.BlockPos я = who.blockPosition();
         годные.sort(Comparator.comparingDouble(кx -> кx.distSqr(я) + 0.5 * net.minecraft.world.phys.Vec3.atCenterOf(б).distanceToSqr(глазаВ(who, кx))));

         for (net.minecraft.core.BlockPos кx : годные) {
            if (дотянется(мир, who, глазаВ(who, кx), б, 3.7)) {
               return кx;
            }
         }

         for (net.minecraft.core.BlockPos кxx : горячие) {
            if (дотянется(мир, who, глазаВ(who, кxx), б, 3.7)) {
               уЛавы[0] = true;
               break;
            }
         }

         return null;
      }
   }

   net.minecraft.core.BlockPos найти(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (who.tickCount - this.искалВ < 20 && who.tickCount >= this.искалВ) {
         return this.нашёл;
      } else {
         this.искалВ = who.tickCount;
         this.нашёл = this.искать(мир, who);
         return this.нашёл;
      }
   }

   static int приоритетРуды(ПодЗемлёй.Руда руда) {
      if (руда == null || руда == ПодЗемлёй.Руда.МЕДЬ) return 3;
      if (руда == ПодЗемлёй.Руда.УГОЛЬ) return 2;
      if (руда == ПодЗемлёй.Руда.ЖЕЛЕЗО) return 1;
      return 0;
   }

   private net.minecraft.core.BlockPos искать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      boolean сам = this.сам();
      if (умеет() && !Tiredness.устал(who) && (сам || Теснота.подЗемлёй(мир, who.blockPosition())) && !(who.getHealth() <= who.getMaxHealth() / 2.0F)) {
         net.minecraft.world.entity.player.Player ты = ты(мир, who, 40.0);
         if (ты == null && !сам) {
            return null;
         } else {
            long сейчас = мир.getGameTime();
            this.неТрогать.values().removeIf(до -> до <= сейчас);
            this.снятьЗапретыПоМесту();
            this.тыСломал.removeIf(т -> сейчас - т.когда() > 100L);
            net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
            net.minecraft.core.BlockPos центр = net.minecraft.core.BlockPos.containing(глаза);
            int r = 16;
            List<net.minecraft.core.BlockPos> годные = new ArrayList<>();
            net.minecraft.core.BlockPos.MutableBlockPos к = new net.minecraft.core.BlockPos.MutableBlockPos();

            for (int dx = -r; dx <= r; dx++) {
               for (int dy = -r; dy <= r; dy++) {
                  for (int dz = -r; dz <= r; dz++) {
                     if (dx * dx + dy * dy + dz * dz <= r * r) {
                        к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                        if (!мир.isLoaded(к)
                            || (сам ? к.distSqr(this.самОт) > 256.0 : net.minecraft.world.phys.Vec3.atCenterOf(к).distanceToSqr(ты.position()) > 576.0)) continue;
                        net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
                        if (поНавыку(s)
                           && !this.неТрогать.containsKey(к)) {
                           годные.add(к.immutable());
                        }
                     }
                  }
               }
            }

            годные.sort(Comparator.<net.minecraft.core.BlockPos>comparingInt(б -> приоритетРуды(ПодЗемлёй.руда(мир.getBlockState(б))))
               .thenComparingDouble(б -> net.minecraft.world.phys.Vec3.atCenterOf(б).distanceToSqr(глаза)));
            Set<net.minecraft.core.BlockPos> мимо = new HashSet<>();
            int неВижу = 0;
            int неБерёт = 0;
            int лаваВода = 0;

            for (net.minecraft.core.BlockPos б : годные) {
               if (мимо.contains(б)) {
                  лаваВода++;
               } else {
                  net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(б);
                  if (!естьЧем(who, s)) {
                     неБерёт++;
                  } else if (!ПодЗемлёй.видит(мир, who, б)) {
                     неВижу++;
                  } else if (!who.подЗемлёй().тыЛомалЖилу(б) && !подТобой(ты, б) && !Placed.of(мир).есть(б) && !this.тыВскрылНедавно(б)) {
                     Кирка.Решение р = решитьЖилу(мир, who, б);
                     if (р == Кирка.Решение.ДОБУДЕТ) {
                        return б;
                     }

                     мимо.addAll(ПодЗемлёй.жила(мир, б, ПодЗемлёй.руда(s)));
                     лаваВода++;
                     if (!сам && (р == Кирка.Решение.ЛАВА_У || р == Кирка.Решение.ЛАВА_ЗА) && who.подЗемлёй().лаваПоказ(мир, who, б, р)) {
                        return null;
                     }
                  }
               }
            }

            if (сам && !годные.isEmpty()) {
               String итог = годные.size() + " бл, не вижу " + неВижу + ", у лавы или воды " + лаваВода + ", кирка не берёт " + неБерёт;
               if (!итог.equals(this.самЛог) && who.tickCount - this.самЛогВ >= 200) {
                  this.самЛог = итог;
                  this.самЛогВ = who.tickCount;
                  McFriend.LOGGER
                     .info(
                        "Боря: добыча — руда не дальше {} бл от моего хода: {}; не беру; я в {}, смотрю от {}",
                        new Object[]{16, итог, who.blockPosition().toShortString(), this.самОт.toShortString()}
                     );
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private boolean тыВскрылНедавно(net.minecraft.core.BlockPos б) {
      for (Кирка.ТыСломал т : this.тыСломал) {
         if (т.где().distSqr(б) <= 3.0) {
            return true;
         }
      }

      return false;
   }

   void тыСломалБлок(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      this.тыСломал.add(new Кирка.ТыСломал(где.immutable(), мир.getGameTime()));

      while (this.тыСломал.size() > 32) {
         this.тыСломал.remove(0);
      }
   }

   boolean начать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos начало) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(начало);
      ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
      if (какая == null) {
         return false;
      } else {
         this.жила = new Кирка.Жила(ПодЗемлёй.жила(мир, начало, какая), какая, s);
         this.мои.addAll(this.жила.блоки);
         this.плохиеМеста.clear();
         this.отложены.clear();
         this.нашёл = null;
         this.искалВ = -1073741824;
         McFriend.LOGGER
            .info(
               "Боря: добыча — беру жилу: {} в {}, блоков {}, ты в {} бл",
               new Object[]{
                  какая.метка,
                  начало.toShortString(),
                  this.жила.блоки.size(),
                  String.format(Locale.ROOT, "%.0f", Math.sqrt(начало.distToCenterSqr(who.position())))
               }
            );
         return true;
      }
   }

   net.minecraft.core.BlockPos следующий(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos прошлая) {
      if (this.жила == null) {
         return null;
      } else {
         net.minecraft.world.entity.player.Player ты = ты(мир, who, 64.0);
         net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
         net.minecraft.core.BlockPos лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (net.minecraft.core.BlockPos б : this.жила.блоки) {
            double д = net.minecraft.world.phys.Vec3.atCenterOf(б).distanceToSqr(глаза);
            if (!(д >= ближе)
               && рудаЛи(мир, б, this.жила.какая)
               && открыт(мир, б)
               && ПодЗемлёй.видит(мир, who, б)
               && !this.неТрогать.containsKey(б)
               && !подТобой(ты, б)
               && !Placed.of(мир).есть(б)
               && лаваУ(мир, who, б) == null
               && !водаУ(мир, б)
               && !this.отложен(б)) {
               лучшая = б;
               ближе = д;
            }
         }

         return лучшая;
      }
   }

   int осталось(net.minecraft.server.level.ServerLevel мир) {
      if (this.жила == null) {
         return 0;
      } else {
         int n = 0;

         for (net.minecraft.core.BlockPos б : this.жила.блоки) {
            if (рудаЛи(мир, б, this.жила.какая)) {
               n++;
            }
         }

         return n;
      }
   }

   boolean докопать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      return this.жила != null
         && (this.сам() || ты(мир, who, 24.0) != null)
         && who.getHealth() > who.getMaxHealth() / 2.0F
         && !Tiredness.устал(who)
         && естьЧем(who, this.жила.образец)
         && this.осталось(мир) > 0
         && this.жила.безТебя <= 600;
   }

   void бросить(net.minecraft.server.level.ServerLevel мир, String почему) {
      if (this.жила != null) {
         long до = мир.getGameTime() + (this.сам() ? 24000L : 3600L);

         for (net.minecraft.core.BlockPos б : this.жила.блоки) {
            this.неТрогать.put(б, до);
         }

         McFriend.LOGGER
            .info(
               "Боря: добыча — бросаю жилу ({}): {}, добыл {}, копал {} с", new Object[]{почему, this.жила.какая.метка, this.жила.добыто, this.жила.тиков / 20}
            );
         this.отложены.clear();
         this.жила = null;
      }
   }

   void докопал(net.minecraft.server.level.ServerLevel мир) {
      if (this.жила != null) {
         for (net.minecraft.core.BlockPos б : this.отложены.keySet()) {
            if (рудаЛи(мир, б, this.жила.какая)) {
               this.недостать(мир, б);
            }
         }
      }

      this.отложены.clear();
      this.жила = null;
   }

   void недостать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos б) {
      this.неТрогать.put(б.immutable(), мир.getGameTime() + (this.сам() ? 24000L : 1200L));
      if (this.сам()) {
         int[] было = this.запретОт.get(б);
         this.запретОт
            .put(б.immutable(), new int[]{this.самОт.getX(), this.самОт.getY(), this.самОт.getZ(), было == null ? 0 : было[3] + 1});
      }
   }

   private void снятьЗапретыПоМесту() {
      if (this.сам() && !this.запретОт.isEmpty()) {
         for (Entry<net.minecraft.core.BlockPos, int[]> е : this.запретОт.entrySet()) {
            int[] о = е.getValue();
            if (о[3] < 2 && this.самОт.distSqr(new net.minecraft.core.BlockPos(о[0], о[1], о[2])) >= 9.0) {
               this.неТрогать.remove(е.getKey());
               о[3]++;
               о[0] = -536870912;
            }
         }
      }
   }

   void отложить(net.minecraft.core.BlockPos б) {
      if (this.жила != null) {
         this.отложены.put(б.immutable(), this.жила.добыто);
      }
   }

   private boolean отложен(net.minecraft.core.BlockPos б) {
      Integer было = this.отложены.get(б);
      return было != null && this.жила != null && было >= this.жила.добыто;
   }

   static net.minecraft.core.BlockPos помеха(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      if (new net.minecraft.world.phys.AABB(б).distanceToSqr(глаза) > 20.25) {
         return null;
      } else {
         double[] сдвиги = ТОЧКИ_ГРАНИ;
         net.minecraft.core.BlockPos лучшая = null;
         double ближе = Double.MAX_VALUE;

         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            net.minecraft.core.BlockPos перед = б.relative(d);
            if (мир.getBlockState(перед).getCollisionShape(мир, перед).isEmpty()) {
               net.minecraft.world.phys.Vec3 нормаль = new net.minecraft.world.phys.Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
               net.minecraft.world.phys.Vec3 у = d.getAxis() == net.minecraft.core.Direction.Axis.Y ? new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0) : new net.minecraft.world.phys.Vec3(0.0, 1.0, 0.0);
               net.minecraft.world.phys.Vec3 в = d.getAxis() == net.minecraft.core.Direction.Axis.Z ? new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0) : new net.minecraft.world.phys.Vec3(0.0, 0.0, 1.0);

               for (double а : сдвиги) {
                  for (double бб : сдвиги) {
                     net.minecraft.world.phys.Vec3 точка = net.minecraft.world.phys.Vec3.atCenterOf(б)
                        .add(нормаль.scale(0.45))
                        .add(у.scale(а))
                        .add(в.scale(бб));
                     if (!(глаза.subtract(точка).dot(нормаль) <= 0.0)) {
                        net.minecraft.world.phys.BlockHitResult луч = мир.clip(new net.minecraft.world.level.ClipContext(глаза, точка, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who));
                        if (луч.getType() != net.minecraft.world.phys.HitResult.Type.MISS && !луч.getBlockPos().equals(б)) {
                           net.minecraft.core.BlockPos к = луч.getBlockPos();
                           double даль = к.distSqr(б);
                           if (даль < ближе && годнаПомеха(мир, who, к, глаза)) {
                              ближе = даль;
                              лучшая = к.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   static net.minecraft.core.BlockPos заслон(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      if (new net.minecraft.world.phys.AABB(б).distanceToSqr(глаза) > 20.25) {
         return null;
      } else {
         net.minecraft.world.entity.player.Player ты = ты(мир, who, 64.0);
         net.minecraft.core.BlockPos лучший = null;
         double ближе = Double.MAX_VALUE;

         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            net.minecraft.world.phys.Vec3 нормаль = new net.minecraft.world.phys.Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
            if (!(глаза.subtract(net.minecraft.world.phys.Vec3.atCenterOf(б).add(нормаль.scale(0.5))).dot(нормаль) <= 0.0)) {
               net.minecraft.core.BlockPos к = б.relative(d);
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
               if (!s.getCollisionShape(мир, к).isEmpty() && ПодЗемлёй.руда(s) == null && !подТобой(ты, к) && годнаПомеха(мир, who, к, глаза)) {
                  net.minecraft.world.phys.BlockHitResult луч = мир.clip(new net.minecraft.world.level.ClipContext(глаза, net.minecraft.world.phys.Vec3.atCenterOf(к), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who));
                  if (луч.getType() != net.minecraft.world.phys.HitResult.Type.MISS && луч.getBlockPos().equals(к)) {
                     double даль = net.minecraft.world.phys.Vec3.atCenterOf(к).distanceToSqr(глаза);
                     if (даль < ближе) {
                        ближе = даль;
                        лучший = к.immutable();
                     }
                  }
               }
            }
         }

         return лучший;
      }
   }

   private static boolean годнаПомеха(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos к, net.minecraft.world.phys.Vec3 глаза) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
      if (Terrain.natural(s)
         && !(s.getDestroySpeed(мир, к) < 0.0F)
         && !(new net.minecraft.world.phys.AABB(к).distanceToSqr(глаза) > 20.25)
         && !who.свояШахта().пол(к)
         && !к.equals(who.blockPosition().below())
         && !Placed.of(мир).есть(к)
         && !(мир.getBlockState(к.above()).getBlock() instanceof net.minecraft.world.level.block.FallingBlock)) {
         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!мир.getFluidState(к.relative(d)).isEmpty()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static net.minecraft.core.BlockPos гдеВстатьБезЛуча(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      Heat жар = Heat.of(мир);
      net.minecraft.core.BlockPos лучшая = null;
      double лучше = Double.MAX_VALUE;
      double рука = 16.0;

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(б.offset(-4, -5, -4), б.offset(4, 1, 4))) {
         if (!к.equals(б)
            && !к.below().equals(б)
            && !лава(мир, к.below())
            && !лава(мир, к.below(2))
            && жар.body(к) >= 3
            && !(new net.minecraft.world.phys.AABB(б).distanceToSqr(глазаВ(who, к)) > рука)) {
            double оценка = к.distSqr(who.blockPosition()) + 0.5 * net.minecraft.world.phys.Vec3.atCenterOf(б).distanceToSqr(глазаВ(who, к));
            if (оценка < лучше && Terrain.standable(мир, к, who.getBbHeight())) {
               лучшая = к.immutable();
               лучше = оценка;
            }
         }
      }

      return лучшая;
   }

   static String почемуОстался(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      String почему = почемуОсталсяБлок(мир, who, б);
      return who.свояШахта().пол(б) ? "в полу его хода; " + почему : почему;
   }

   private static String почемуОсталсяБлок(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos б) {
      if (лаваУ(мир, who, б) == null && !водаУ(мир, б)) {
         if (who.кирка().местаУЛавы.contains(б)) {
            return "у лавы или воды (не берёт по правилу): встать можно только ближе трёх клеток к лаве";
         } else {
            net.minecraft.core.BlockPos поПравилу = null;
            double ближе = Double.MAX_VALUE;

            for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(б.offset(-4, -6, -4), б.offset(4, 2, 4))) {
               if (!к.equals(б) && !к.below().equals(б) && Terrain.standable(мир, к, who.getBbHeight())) {
                  net.minecraft.world.phys.Vec3 глаза = глазаВ(who, к);
                  double даль = new net.minecraft.world.phys.AABB(б).distanceToSqr(глаза);
                  if (даль < ближе && даль <= 20.25 && дотянется(мир, who, глаза, б)) {
                     ближе = даль;
                     поПравилу = к.immutable();
                  }
               }
            }

            if (поПравилу != null) {
               return String.format(
                  Locale.ROOT, "место есть в %s, оттуда достаёт (%.1f бл): не дошёл или место записано плохим", поПравилу.toShortString(), Math.sqrt(ближе)
               );
            } else if (!who.естьЧемСтроить()) {
               return "готового места нет, а строить нечем";
            } else {
               net.minecraft.core.BlockPos точка = гдеСтроить(мир, who, б, Set.of());
               return точка != null
                  ? "точка для стройки есть в "
                     + точка.toShortString()
                     + (
                        who.кирка().плохиеМеста.contains(точка.asLong())
                           ? ": записана плохой (ходок к ней не дошёл или оттуда не достал)"
                           : ": к ней не шёл или не дошёл"
                     )
                  : "ни готового места, ни точки для стройки (грань в тесной щели или под точкой лава)";
            }
         }
      } else {
         return "у лавы или воды (не берёт по правилу)";
      }
   }

   static int[] осталосьОткрыто(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, Кирка.Жила жила) {
      int[] счёт = new int[3];

      for (net.minecraft.core.BlockPos б : жила.блоки) {
         if (рудаЛи(мир, б, жила.какая)) {
            счёт[0]++;
            if (открыт(мир, б)) {
               счёт[1]++;
               if (лаваУ(мир, who, б) != null || водаУ(мир, б) || who.кирка().местаУЛавы.contains(б)) {
                  счёт[2]++;
               }
            }
         }
      }

      return счёт;
   }

   void плохоеМесто(net.minecraft.core.BlockPos к) {
      this.плохиеМеста.add(к.asLong());
   }

   static Map<net.minecraft.world.item.Item, Integer> рудноеУНего(BoryaEntity who) {
      Map<net.minecraft.world.item.Item, Integer> есть = new HashMap<>();
      if (ПодЗемлёй.рудное(who.getMainHandItem())) {
         есть.merge(who.getMainHandItem().getItem(), who.getMainHandItem().getCount(), Integer::sum);
      }

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (ПодЗемлёй.рудное(s)) {
            есть.merge(s.getItem(), s.getCount(), Integer::sum);
         }
      }

      return есть;
   }

   static boolean показная(net.minecraft.world.item.ItemStack s) {
      return Добывает.показывает(s);
   }

   static void убратьПоказ(BoryaEntity who) {
      who.показывать(false);
      Получил.убратьИзРуки(who);
      Кирка к = who.кирка();
      if (к.показано != null && who.getOffhandItem().is(к.показано)) {
         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
         who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.085F);
      }

      к.показано = null;
   }

   net.minecraft.world.entity.player.Player рудуТебе(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = this.рудуТебеКому == null ? null : who.level().getPlayerByUUID(this.рудуТебеКому);
      return ты != null && ты.isAlive() && !ты.isSpectator() && who.distanceTo(ты) <= 64.0 ? ты : null;
   }

   static boolean естьХозяйкина(BoryaEntity who) {
      if (КиркаХозяйки.она(who.getMainHandItem())) {
         return true;
      } else {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (КиркаХозяйки.она(who.bag().getItem(i))) {
               return true;
            }
         }

         return false;
      }
   }

   public void сломалась(BoryaEntity who, net.minecraft.world.item.Item что) {
      if (что.getDefaultInstance().is(net.minecraft.tags.ItemTags.PICKAXES) && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         boolean хозяйкина = this.былаХозяйкина && !естьХозяйкина(who);
         this.былаХозяйкина = естьХозяйкина(who);
         this.сломаласьВ = мир.getGameTime();
         if (хозяйкина) {
            this.грустьДо = мир.getGameTime() + 60L;
         }

         Remark.сказать(who, хозяйкина ? Lines.ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ : Lines.ШАХТА_КИРКА_ВСЁ, null);
         McFriend.LOGGER.info("Боря: кирка сломалась — {}", хозяйкина ? "кирка хозяйки" : что);
      }
   }

   private void проситьКирку(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      this.былаХозяйкина = естьХозяйкина(who);
      if (!who.шахта().заперта()) {
         this.просилЗаСпуск = false;
      }

      if (this.сломаласьВ >= 0L) {
         if (who.естьКирка()) {
            this.сломаласьВ = -1L;
         } else if (умеет()
            && who.шахта().заперта()
            && !this.просилЗаСпуск
            && мир.getGameTime() - this.сломаласьВ >= 1200L
            && ПодЗемлёй.свободен(who)
            && !who.bubble().говорит()
            && ты(мир, who, 24.0) != null) {
            if (Remark.сказать(who, Lines.ШАХТА_ДАЙ_КИРКУ, null, Set.of(), Set.of(), Map.of("кирка", какойУмеет()))) {
               this.просилЗаСпуск = true;
               McFriend.LOGGER.info("Боря: кирка сломалась минуту назад, новой нет — прошу у тебя ({})", какойУмеет());
            }
         }
      }
   }

   public net.minecraft.core.BlockPos тыПоставилКровать(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         for (net.minecraft.core.BlockPos p : Placed.of(мир).свежие(who.blockPosition(), 8, мир.getGameTime() - 2400L)) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
            if (s.getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
               return ПослеСна.изголовье(p, s);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public void проснулсяВШахте(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos кровать) {
      net.minecraft.world.entity.player.Player ты = ты(мир, who, 512.0);
      this.кроватьПослеСна = кровать == null ? null : кровать.immutable();
      this.тыБылТут = ты != null && who.distanceTo(ты) <= 8.0;
      this.проснулсяВ = мир.getGameTime();
      McFriend.LOGGER.info("Боря: сон в шахте — выспался до 7, ты {}", ты == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", who.distanceTo(ты)));
   }

   private void нетВторой(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      if (!who.шахта().заперта() || who.isSleeping() || !Sleep.тыЛёг(мир, who)) {
         this.сказалНетВторой = false;
      } else if (!this.сказалНетВторой && Sleep.кудаЛечь(мир, who) == null && !who.bubble().говорит()) {
         this.сказалНетВторой = Remark.сказать(who, Lines.СОН_НЕТ_ВТОРОЙ, null);
         if (this.сказалНетВторой) {
            McFriend.LOGGER.info("Боря: сон в шахте — ты лёг, а второй кровати рядом нет");
         }
      }
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

      for (Entry<net.minecraft.world.item.Item, Integer> е : this.своя.entrySet()) {
         net.minecraft.nbt.CompoundTag т = new net.minecraft.nbt.CompoundTag();
         т.putString("id", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(е.getKey()).toString());
         т.putInt("n", е.getValue());
         список.add(т);
      }

      tag.put("КиркаСвояРуда", список);
      net.minecraft.nbt.ListTag показал = new net.minecraft.nbt.ListTag();

      for (Кирка.Показанная п : this.показал) {
         net.minecraft.nbt.CompoundTag т = new net.minecraft.nbt.CompoundTag();
         т.putLong("где", п.где().asLong());
         т.putString("руда", п.какая().name());
         т.putLong("когда", п.когда());
         показал.add(т);
      }

      tag.put("КиркаПоказал", показал);
      tag.putBoolean("КиркаОкноЖдёт", this.окноЖдёт);
      tag.putBoolean("КиркаТрещала", this.трещалаСказал);
      tag.putLong("КиркаСломалась", this.сломаласьВ);
      tag.putBoolean("КиркаПросил", this.просилЗаСпуск);
      if (this.кроватьПослеСна != null) {
         tag.putLong("КиркаКроватьСна", this.кроватьПослеСна.asLong());
      }

      tag.putBoolean("КиркаТыБылТут", this.тыБылТут);
      tag.putLong("КиркаПроснулся", this.проснулсяВ);
      tag.putBoolean("КиркаНесётКровать", this.несётКровать);
   }

   public void load(net.minecraft.nbt.CompoundTag tag) {
      this.своя.clear();

      for (net.minecraft.nbt.Tag т : tag.getListOrEmpty("КиркаСвояРуда")) {
         net.minecraft.nbt.CompoundTag к = (net.minecraft.nbt.CompoundTag)т;
         net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(к.getString("id").orElse(""));
         if (id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id) && к.getInt("n").orElse(0) > 0) {
            this.своя.merge((net.minecraft.world.item.Item)net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id), к.getInt("n").orElse(0), Integer::sum);
         }
      }

      this.показал.clear();

      for (net.minecraft.nbt.Tag тx : tag.getListOrEmpty("КиркаПоказал")) {
         net.minecraft.nbt.CompoundTag к = (net.minecraft.nbt.CompoundTag)тx;

         try {
            this.показал
               .add(
                  new Кирка.Показанная(net.minecraft.core.BlockPos.of(к.getLong("где").orElse(0L)), ПодЗемлёй.Руда.valueOf(к.getString("руда").orElse("")), к.getLong("когда").orElse(0L))
               );
         } catch (IllegalArgumentException var6) {
         }
      }

      this.окноЖдёт = tag.getBoolean("КиркаОкноЖдёт").orElse(false);
      this.трещалаСказал = tag.getBoolean("КиркаТрещала").orElse(false);
      this.сломаласьВ = tag.contains("КиркаСломалась") ? tag.getLong("КиркаСломалась").orElse(0L) : -1L;
      this.просилЗаСпуск = tag.getBoolean("КиркаПросил").orElse(false);
      this.кроватьПослеСна = tag.contains("КиркаКроватьСна") ? net.minecraft.core.BlockPos.of(tag.getLong("КиркаКроватьСна").orElse(0L)) : null;
      this.тыБылТут = tag.getBoolean("КиркаТыБылТут").orElse(false);
      this.проснулсяВ = tag.contains("КиркаПроснулся") ? tag.getLong("КиркаПроснулся").orElse(0L) : -1L;
      this.несётКровать = tag.getBoolean("КиркаНесётКровать").orElse(false);
   }

   static final class Жила {
      final Set<net.minecraft.core.BlockPos> блоки;
      final ПодЗемлёй.Руда какая;
      final net.minecraft.world.level.block.state.BlockState образец;
      int тиков;
      int безТебя;
      int добыто;

      Жила(Set<net.minecraft.core.BlockPos> блоки, ПодЗемлёй.Руда какая, net.minecraft.world.level.block.state.BlockState образец) {
         this.блоки = блоки;
         this.какая = какая;
         this.образец = образец;
      }

      net.minecraft.world.level.block.state.BlockState руда() {
         return this.образец;
      }
   }

   private record Показанная(net.minecraft.core.BlockPos где, ПодЗемлёй.Руда какая, long когда) {
   }

   public static enum Решение {
      ДОБУДЕТ,
      ЛАВА_ЗА,
      ЛАВА_У,
      МОЛЧА;
   }

   private record ТыСломал(net.minecraft.core.BlockPos где, long когда) {
   }
}

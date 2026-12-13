package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class Ягоды implements Task {
   static final int RANK = 11;
   static final int ЛОЗА_ДАЛЬ = 8;
   static final double ДОТЯНЕТСЯ = 2.6;
   static final int ДОЛЬШЕ = 800;
   static final int ПОТОМ_РАЗ_ИЗ = 3;
   static final int СТОЛБ_ДО = 6;
   static final long НЕ_ДОСТАТЬ_ТИКОВ = 1200L;
   private static final Map<net.minecraft.core.BlockPos, Long> НЕ_ДОСТАТЬ = new HashMap<>();
   private Ягоды.Шаг шаг = Ягоды.Шаг.ИДЁТ;
   private net.minecraft.core.BlockPos лоза;
   private net.minecraft.world.entity.player.Player ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean впервые;
   private boolean спросил;
   private boolean засвечусь;
   private boolean съел;
   private boolean кончил;
   private Pillar столб;
   private net.minecraft.core.BlockPos низ;
   private int съедено;
   private boolean ест;
   private int наВерху;
   static final int НА_ВЕРХУ = 15;
   static final int ПОДНЯТЬ_ТИКОВ = 160;
   static final double ПОДНЯТЬ_ДАЛЬ = 6.0;
   static final String ХОЧУ = "ягоды";
   private long сбилВ = -1L;
   private long поднимаетС = -1L;
   private boolean ягодаВнизу;
   private net.minecraft.world.item.ItemStack вМешке = net.minecraft.world.item.ItemStack.EMPTY;
   private net.minecraft.world.item.ItemStack костюм = net.minecraft.world.item.ItemStack.EMPTY;
   private boolean вРуке;
   private int ждал;
   private int пауза;
   private int жевал;
   private int жевать;
   private static final Map<BoryaEntity, long[]> РЯДОМ = new WeakHashMap<>();
   private int искалВ = -1073741824;
   private boolean нашёл;

   @Override
   public String name() {
      return "рвёт ягоды";
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case ИДЁТ -> "идёт к ягодам";
         case СТРОИТ -> "строит столб к ягодам";
         case РВЁТ -> this.съел ? "съел ягоду" : "рвёт";
         case ПОДБИРАЕТ -> "поднимает ягоду";
         case ЖУЁТ -> "жуёт ягоду";
         case РАЗБИРАЕТ -> "разбирает столб";
      };
   }

   @Override
   public int rank() {
      return 11;
   }

   static boolean впервые(BoryaEntity who) {
      return who.met().встреч(Lines.ШАХТА_ЯГОДЫ_ЧТО) == 0;
   }

   static boolean голоден(BoryaEntity who) {
      double сыт = Поесть.сытость(who);
      return сыт < 5.0 && Поесть.выбрать(who, сыт).isEmpty();
   }

   static boolean голодКЯгодам(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (голоден(who) && Теснота.подЗемлёй(мир, who.blockPosition())) {
         long[] было = РЯДОМ.get(who);
         if (было != null && who.tickCount - было[0] < 10L && who.tickCount >= было[0]) {
            return было[1] != 0L;
         } else {
            boolean есть = лоза(мир, who) != null;
            РЯДОМ.put(who, new long[]{who.tickCount, есть ? 1L : 0L});
            return есть;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (!(who.level() instanceof net.minecraft.server.level.ServerLevel мир && Теснота.подЗемлёй(мир, who.blockPosition()) && ПодЗемлёй.свободен(who))) {
         return false;
      } else if (Lines.ШАХТА_ПЫШНАЯ.equals(ПодЗемлёй.пещера(мир, who.blockPosition())) && who.met().встреч(Lines.ШАХТА_ПЫШНАЯ) == 0) {
         return false;
      } else {
         net.minecraft.world.entity.player.Player ты = ПодЗемлёй.ты(who);
         boolean попробовать = впервые(who) && ты != null && who.distanceTo(ты) <= 8.0;
         if (!попробовать && !голоден(who)) {
            return false;
         } else {
            if (who.tickCount - this.искалВ >= 10 || who.tickCount < this.искалВ) {
               this.искалВ = who.tickCount;
               this.нашёл = лоза(мир, who) != null;
            }

            return this.нашёл;
         }
      }
   }

   static net.minecraft.core.BlockPos лоза(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      long сейчас = мир.getGameTime();
      НЕ_ДОСТАТЬ.values().removeIf(до -> до <= сейчас);
      net.minecraft.core.BlockPos я = who.blockPosition();
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      net.minecraft.core.BlockPos лучшая = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(я.offset(-8, -2, -8), я.offset(8, 9, 8))) {
         net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(к);
         if (что.getBlock() instanceof net.minecraft.world.level.block.CaveVines && net.minecraft.world.level.block.CaveVines.hasGlowBerries(что) && !НЕ_ДОСТАТЬ.containsKey(к)) {
            net.minecraft.world.phys.Vec3 ягода = net.minecraft.world.phys.Vec3.atCenterOf(к);
            double даль = ягода.distanceToSqr(глаза);
            if (!(даль >= ближе)
               && мир.clip(new net.minecraft.world.level.ClipContext(глаза, ягода, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
               ближе = даль;
               лучшая = к.immutable();
            }
         }
      }

      return лучшая;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.лоза = who.level() instanceof net.minecraft.server.level.ServerLevel мир ? лоза(мир, who) : null;
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.tickCount;
      this.впервые = впервые(who);
      this.ест = голоден(who);
      this.съедено = 0;
      this.кончил = this.лоза == null;
      this.кЛозе();
      if (this.кончил) {
         this.нашёл = false;
         this.искалВ = who.tickCount;
      }

      if (!this.кончил) {
         who.строить(true);
         who.копатьЗаБлоками(true);
         McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", this.впервые ? "впервые вижу" : "голоден", this.лоза.toShortString());
      }
   }

   private void кЛозе() {
      this.шаг = Ягоды.Шаг.ИДЁТ;
      this.посылка.сброс();
      this.trip = -1;
      this.спросил = false;
      this.засвечусь = false;
      this.съел = false;
      this.низ = null;
      this.наВерху = 0;
      this.сбилВ = -1L;
      this.поднимаетС = -1L;
      this.ягодаВнизу = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         if (who.tickCount - this.с > 800 && this.шаг != Ягоды.Шаг.РАЗБИРАЕТ) {
            this.ест = false;
            if (this.столб != null) {
               this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
            } else {
               this.кончил = true;
            }
         } else if (this.шаг == Ягоды.Шаг.РАЗБИРАЕТ) {
            if (this.столб == null || this.столб.разобрать(who, мир)) {
               this.столб = null;
               if (this.ягодаВнизу) {
                  this.ягодаВнизу = false;
                  this.шаг = Ягоды.Шаг.ПОДБИРАЕТ;
                  this.поднимаетС = мир.getGameTime();
                  return;
               }

               this.дальше(who, мир);
            }
         } else if (this.съел) {
            if (!who.bubble().моя(this)) {
               this.слезтьИли(who, мир);
            }
         } else if (this.шаг == Ягоды.Шаг.ПОДБИРАЕТ) {
            this.подбирать(who, мир);
         } else if (this.шаг == Ягоды.Шаг.ЖУЁТ) {
            this.жевать(who, мир);
         } else if (this.впервые && this.ты != null && who.distanceTo(this.ты) > 8.0 && !who.bubble().моя(this)) {
            McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.ты)));
            this.бросить(who, мир);
         } else {
            net.minecraft.world.level.block.state.BlockState что = мир.getBlockState(this.лоза);
            if (что.getBlock() instanceof net.minecraft.world.level.block.CaveVines && net.minecraft.world.level.block.CaveVines.hasGlowBerries(что)) {
               net.minecraft.world.phys.Vec3 ягода = net.minecraft.world.phys.Vec3.atCenterOf(this.лоза);
               Gaze.глазами(who, ягода);
               if (who.getEyePosition().distanceTo(ягода) <= 2.6 && (this.шаг != Ягоды.Шаг.СТРОИТ || who.onGround())) {
                  this.рвать(who, мир, что);
               } else if (this.шаг == Ягоды.Шаг.СТРОИТ) {
                  if (this.столб.готов()) {
                     this.столб.держать(who);
                     if (++this.наВерху > 15) {
                        this.недостать(who, мир, "достроил столб, а не дотянуться");
                     }
                  } else if (!this.столб.строить(who, мир)) {
                     this.недостать(who, мир, "столб не строится");
                  }
               } else if (this.посылка.пора(who, ягода, 1.5)) {
                  this.посылка.отметить(who);
                  net.minecraft.core.BlockPos к = this.низ == null ? this.гдеВстать(мир, who) : null;
                  if (к != null && who.sendTo(к)) {
                     this.trip = who.trip();
                     this.посылка.послал(who, ягода);
                  } else {
                     if (this.низ == null) {
                        this.низ = this.подЛозой(мир, who);
                        if (this.низ == null) {
                           this.недостать(who, мир, "под лозой встать негде");
                           return;
                        }
                     }

                     if (who.blockPosition().equals(this.низ) && who.onGround()) {
                        int высота = net.minecraft.util.Mth.ceil(
                           this.лоза.getY() + 0.5 - 2.3000000000000003 - (this.низ.getY() + who.getEyeHeight())
                        );
                        this.столб = высота > 6 ? null : Pillar.вверх(who, мир, Math.max(1, высота));
                        if (this.столб == null) {
                           this.недостать(who, мир, высота > 6 ? "высоко, столб в " + высота : "столб не поставить");
                        } else {
                           who.stop();
                           this.шаг = Ягоды.Шаг.СТРОИТ;
                           McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", высота, this.низ.toShortString());
                        }
                     } else if (!who.sendTo(this.низ)) {
                        this.недостать(who, мир, "под лозу не дойти");
                     } else {
                        this.trip = who.trip();
                        this.посылка.послал(who, ягода);
                     }
                  }
               }
            } else {
               this.слезтьИли(who, мир);
            }
         }
      }
   }

   private void рвать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.level.block.state.BlockState что) {
      if (this.шаг == Ягоды.Шаг.СТРОИТ && this.столб != null) {
         this.столб.держать(who);
      } else {
         who.stop();
      }

      if (!this.спросил) {
         this.спросил = true;
         if (впервые(who)) {
            this.засвечусь = who.getRandom().nextInt(6) == 0;
            Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
            if (Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_ЧТО, this, метки, метки)) {
               return;
            }

            this.засвечусь = false;
         }
      }

      if (!who.bubble().моя(this)) {
         this.сбить(мир, who, что);
      }
   }

   private void слезтьИли(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.столб != null) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.дальше(who, мир);
      }
   }

   private void дальше(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      double сыт = Поесть.сытость(who);
      boolean ещё = this.ест && сыт < 7.0 && Поесть.выбрать(who, сыт).isEmpty() && who.tickCount - this.с < 800;
      net.minecraft.core.BlockPos следующая = ещё ? лоза(мир, who) : null;
      if (следующая == null) {
         this.кончил = true;
      } else {
         this.лоза = следующая;
         this.впервые = false;
         this.кЛозе();
      }
   }

   private void бросить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      this.впервые = false;
      this.ест = false;
      if (this.столб != null) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.кончил = true;
      }
   }

   private void недостать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, String почему) {
      НЕ_ДОСТАТЬ.put(this.лоза, мир.getGameTime() + 1200L);
      McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.лоза.toShortString(), почему);
      if (this.столб != null && !this.столб.блоки.isEmpty()) {
         this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
      } else {
         this.столб = null;
         this.дальше(who, мир);
      }
   }

   private net.minecraft.core.BlockPos гдеВстать(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.core.BlockPos лучшая = null;

      for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(this.лоза.offset(-2, -4, -2), this.лоза.offset(2, 0, 2))) {
         if (Terrain.standable(мир, к, who.getBbHeight())
            && !(net.minecraft.world.phys.Vec3.atBottomCenterOf(к).add(0.0, who.getEyeHeight(), 0.0).distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(this.лоза)) > 2.4)
            && (лучшая == null || к.distSqr(who.blockPosition()) < лучшая.distSqr(who.blockPosition()))) {
            лучшая = к.immutable();
         }
      }

      return лучшая;
   }

   private net.minecraft.core.BlockPos подЛозой(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      for (int dy = 1; dy <= 12; dy++) {
         net.minecraft.core.BlockPos к = this.лоза.below(dy);
         if (Terrain.standable(мир, к, who.getBbHeight())) {
            return к.immutable();
         }

         if (!мир.getBlockState(к).getCollisionShape(мир, к).isEmpty()) {
            return null;
         }
      }

      return null;
   }

   private void сбить(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.world.level.block.state.BlockState что) {
      who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      net.minecraft.world.level.block.CaveVines.use(who, что, мир, this.лоза);
      this.сбилВ = мир.getGameTime();
      this.поднимаетС = this.сбилВ;
      this.ягодаВнизу = false;
      this.шаг = Ягоды.Шаг.ПОДБИРАЕТ;
      net.minecraft.world.phys.Vec3 откуда = net.minecraft.world.phys.Vec3.atCenterOf(this.лоза);
      who.хочу("ягоды", лежит -> лежит.getItem().is(net.minecraft.world.item.Items.GLOW_BERRIES) && лежит.position().distanceTo(откуда) <= 6.0, this.сбилВ + 800L);
      McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.лоза.toShortString());
   }

   private net.minecraft.world.entity.item.ItemEntity упавшая(net.minecraft.server.level.ServerLevel мир, BoryaEntity who) {
      net.minecraft.world.phys.Vec3 откуда = net.minecraft.world.phys.Vec3.atCenterOf(this.лоза);
      net.minecraft.world.entity.item.ItemEntity лучшая = null;

      for (net.minecraft.world.entity.item.ItemEntity лежит : мир.getEntitiesOfClass(
         net.minecraft.world.entity.item.ItemEntity.class,
         new net.minecraft.world.phys.AABB(this.лоза).inflate(6.0),
         л -> л.isAlive() && л.getItem().is(net.minecraft.world.item.Items.GLOW_BERRIES) && л.position().distanceTo(откуда) <= 6.0
      )) {
         if (лучшая == null || лежит.distanceToSqr(who) < лучшая.distanceToSqr(who)) {
            лучшая = лежит;
         }
      }

      return лучшая;
   }

   private void подбирать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      BoryaEntity.Подобрал п = who.подобрал();
      if (п != null && п.что().is(net.minecraft.world.item.Items.GLOW_BERRIES) && п.когда() >= this.сбилВ) {
         who.неХочу("ягоды");
         this.начатьЖевать(who, мир);
      } else {
         net.minecraft.world.entity.item.ItemEntity лежит = this.упавшая(мир, who);
         long ждёт = мир.getGameTime() - this.поднимаетС;
         if ((лежит != null || ждёт <= 20L) && ждёт <= 160L) {
            if (лежит != null) {
               Gaze.глазами(who, лежит);
               if (лежит.onGround()) {
                  if (this.столб != null) {
                     if (лежит.getY() < who.getY() - 0.6) {
                        McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                        this.ягодаВнизу = true;
                        this.шаг = Ягоды.Шаг.РАЗБИРАЕТ;
                     }
                  } else {
                     if (who.distanceTo(лежит) > 1.2 && this.посылка.пора(who, лежит.position(), 1.5)) {
                        this.посылка.отметить(who);
                        if (who.sendTo(лежит.blockPosition())) {
                           this.trip = who.trip();
                           this.посылка.послал(who, лежит.position());
                        }
                     }
                  }
               }
            }
         } else {
            who.неХочу("ягоды");
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", лежит == null ? "её нет" : "не достать, в " + лежит.blockPosition().toShortString());
            this.слезтьИли(who, мир);
         }
      }
   }

   private void начатьЖевать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      this.вМешке = net.minecraft.world.item.ItemStack.EMPTY;
      net.minecraft.world.Container мешок = who.bag();

      for (int i = 0; i < мешок.getContainerSize(); i++) {
         if (мешок.getItem(i).is(net.minecraft.world.item.Items.GLOW_BERRIES)) {
            this.вМешке = мешок.getItem(i);
            break;
         }
      }

      if (this.вМешке.isEmpty()) {
         McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
         this.слезтьИли(who, мир);
      } else {
         if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
         }

         this.шаг = Ягоды.Шаг.ЖУЁТ;
         this.вРуке = false;
         this.костюм = net.minecraft.world.item.ItemStack.EMPTY;
         net.minecraft.world.item.ItemStack держал = who.getMainHandItem();
         net.minecraft.world.item.ItemStack неВлезло = держал.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : who.stow(держал);
         if (неВлезло.isEmpty()) {
            this.костюм = this.вМешке.copyWithCount(1);
            who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, this.костюм);
            who.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.0F);
            this.вРуке = true;
         } else {
            who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, неВлезло);
         }

         this.пауза = Settings.get().eatPause();
         this.ждал = 0;
         this.жевал = 0;
         this.жевать = Math.max(1, Food.chewTicks(this.вМешке) - 1);
         McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
      }
   }

   private void жевать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.столб != null) {
         this.столб.держать(who);
      }

      if (this.ждал < this.пауза) {
         this.ждал++;
         if (this.ждал == this.пауза && this.вРуке) {
            who.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
         }
      } else if (++this.жевал >= this.жевать) {
         if (this.вРуке && !who.isUsingItem()) {
            this.снятьКостюм(who);
            this.съел = true;
            this.шаг = Ягоды.Шаг.РВЁТ;
         } else {
            if (this.вРуке) {
               who.stopUsingItem();
            }

            double даёт = Food.eat(who.bag(), this.вМешке);
            Meter сытость = who.meters().get("сытость");
            if (сытость != null) {
               сытость.add(даёт);
            }

            who.усталость().поел(who);
            мир.playSound(null, who.getX(), who.getY(), who.getZ(), net.minecraft.sounds.SoundEvents.PLAYER_BURP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4F, 1.0F);
            this.снятьКостюм(who);
            this.съел = true;
            this.съедено++;
            this.шаг = Ягоды.Шаг.РВЁТ;
            McFriend.LOGGER
               .info(
                  "Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}",
                  String.format(Locale.ROOT, "%.1f", даёт),
                  String.format(Locale.ROOT, "%.1f", Поесть.сытость(who))
               );
            boolean послеВопроса = who.met().встреч(Lines.ШАХТА_ЯГОДЫ_СЪЕЛ) == 0 || this.засвечусь;
            if (послеВопроса || who.getRandom().nextInt(3) == 0) {
               Set<String> метки = this.засвечусь ? Set.of("засвечусь") : Set.of();
               Remark.сказать(who, Lines.ШАХТА_ЯГОДЫ_СЪЕЛ, this, метки, метки);
            }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || who.tickCount - this.с > 800 && this.столб == null;
   }

   private void снятьКостюм(BoryaEntity who) {
      this.вМешке = net.minecraft.world.item.ItemStack.EMPTY;
      if (this.вРуке) {
         this.вРуке = false;
         if (who.isUsingItem()) {
            who.stopUsingItem();
         }

         if (who.getMainHandItem() == this.костюм) {
            who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            who.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2.0F);
         } else {
            net.minecraft.world.Container мешок = who.bag();

            for (int i = 0; i < мешок.getContainerSize(); i++) {
               if (мешок.getItem(i) == this.костюм) {
                  мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
                  break;
               }
            }
         }

         this.костюм = net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.неХочу("ягоды");
      this.снятьКостюм(who);
      who.строить(false);
      who.копатьЗаБлоками(false);
      if (this.лоза != null) {
         Gaze.отпустить(who, net.minecraft.world.phys.Vec3.atCenterOf(this.лоза));
      }

      this.лоза = null;
      this.ты = null;
      this.trip = -1;
      this.столб = null;
      this.низ = null;
   }

   private static enum Шаг {
      ИДЁТ,
      СТРОИТ,
      РВЁТ,
      ПОДБИРАЕТ,
      ЖУЁТ,
      РАЗБИРАЕТ;
   }
}

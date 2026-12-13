package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.NeutralMob;

public final class Enemies {
   static final int КАЖДЫЕ = 5;
   public static final double ВИДНО = 32.0;
   static final double СЛЫШНО = 16.0;
   static final double ИЩЕТ = 48.0;
   static final int ПОМНИТ = 200;
   static final int ПОДХОДИТ_ЗА = 20;
   static final double ПОДХОДИТ_НА = 0.6;
   static final int ЗАБЫЛ = 600;
   static final int ОГЛЯДЫВАЕТСЯ_НЕ_ЧАЩЕ = 200;
   static final int СТОРОНИТСЯ_НЕ_ЧАЩЕ = 300;
   static final double ПРИСМАТРИВАЕТ = 16.0;
   static final double СЗАДИ_БЛИЖЕ = 6.0;
   static final double СЗАДИ_УГОЛ = 100.0;
   static final int ОБОРАЧИВАЕТСЯ_ЗА_ТЕБЯ = 30;
   static final int ДЕРЁШЬСЯ = 60;
   public static final int РЕАКЦИЯ = 4;
   static final int ВЗГЛЯД_ОПАЗДЫВАЕТ = 2;
   static final double СТЕРЕЧЬ = 32.0;
   static final double СТЕРЕЧЬ_ДРУГОГО = 3.0;
   static final int НЕ_ВИДНО_ТЕБЯ = 40;
   static final int ПОГЛЯДЫВАЕТ_НА = 20;
   static final int ПОГЛЯДЫВАЕТ_ПАУЗА = 80;
   static final double СПОКОЕН_ДАЛЬШЕ = 10.0;
   private final List<net.minecraft.world.entity.Mob> злые = new ArrayList<>();
   private final Map<UUID, Long> видел = new HashMap<>();
   private final Map<UUID, Long> слышал = new HashMap<>();
   private final Map<UUID, Long> засчитан = new HashMap<>();
   private final Map<UUID, Long> заметил = new HashMap<>();
   private final Map<UUID, Long> оглядывался = new HashMap<>();
   private final Map<UUID, Long> сторонился = new HashMap<>();
   private final Map<UUID, Long> предупредил = new HashMap<>();
   private final Map<UUID, Long> увиделСзади = new HashMap<>();
   private final Map<UUID, Long> обернулсяЗаТебя = new HashMap<>();
   private final Map<UUID, Long> тыБил = new HashMap<>();
   private final Map<UUID, Long> заТебя = new HashMap<>();
   private final Set<UUID> испугалсяЗаТебя = new HashSet<>();
   private final Map<UUID, Long> впервые = new HashMap<>();
   private final Map<UUID, Long> шипитС = new HashMap<>();
   private final Map<UUID, Long> нацелилсяС = new HashMap<>();
   private final Map<UUID, net.minecraft.world.phys.Vec3> гдеБыл = new HashMap<>();
   private final Map<UUID, Long> когдаБыл = new HashMap<>();
   private final Map<UUID, Long> подходил = new HashMap<>();
   private net.minecraft.world.entity.Mob стережёт;
   private long невидноС = -1L;
   private net.minecraft.world.entity.Mob поглядываетНа;
   private long поглядываетС;
   private boolean пауза;
   private long последнийРаз = -4611686018427387904L;
   private long убит = -4611686018427387904L;
   private long сейчас;
   static final double ЗАПАС = 1.0;
   public static final List<String> ПРИМЕТЫ = List.of("арбалет", "топор", "зелёный", "утопленник", "вызыватель", "трезубец");
   public static final List<String> ГРУППЫ = List.of("зомби", "скелет", "паук", "крипер", "ведьма", "разбойник", "слизень", "эндермен", "фантом", "зверь");
   static final double НОРА_НИЖЕ = 3.0;
   private net.minecraft.world.phys.Vec3 стонГде;
   private long стонВ = Long.MIN_VALUE;
   private boolean тыДрался;
   static final double ДРАКА_РЯДОМ = 8.0;

   public void tick(BoryaEntity who) {
      if (!who.level().isClientSide() && who.isAlive()) {
         this.сейчас = who.level().getGameTime();

         for (net.minecraft.world.entity.Mob м : this.злые) {
            UUID кто = м.getUUID();
            if (м.isAlive() && шипит(м)) {
               this.шипитС.putIfAbsent(кто, this.сейчас);
            } else {
               this.шипитС.remove(кто);
            }

            if (м.isAlive() && Threat.наКого(м) == who) {
               this.нацелилсяС.putIfAbsent(кто, this.сейчас);
            } else {
               this.нацелилсяС.remove(кто);
            }
         }

         this.присмотр(who);
         this.стеречьГлазами(who);
         if (who.tickCount % 5 == 0) {
            for (net.minecraft.world.entity.Mob м : this.злые) {
               if (м.isDeadOrDying()) {
                  this.убит = this.сейчас;
               }
            }

            this.злые.clear();
            if (!who.погиб() && !who.isSleeping()) {
               for (net.minecraft.world.entity.Mob мx : who.level()
                  .getEntitiesOfClass(net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(48.0), мxx -> злой(мxx) && мxx.distanceToSqr(who) <= 2304.0)) {
                  this.злые.add(мx);
                  UUID ктоx = мx.getUUID();
                  double даль = мx.distanceTo(who);
                  boolean знал = this.знаетСразу(ктоx);
                  if (даль <= 32.0 && !мx.isInvisible() && Sights.видитЧастьСпереди(who, мx)) {
                     this.видел.put(ктоx, this.сейчас);
                     if (даль <= 16.0 || Threat.наКого(мx) != null) {
                        this.последнийРаз = this.сейчас;
                     }
                  }

                  if (даль <= 16.0 && шипит(мx)) {
                     this.слышал.put(ктоx, this.сейчас);
                     this.последнийРаз = this.сейчас;
                  }

                  if (даль <= 16.0 && мx instanceof Enemies.Голос голос) {
                     long звук = голос.mcfriend$звучал();
                     Long был = this.засчитан.get(ктоx);
                     if (звук > Long.MIN_VALUE && (был == null || звук > был) && this.сейчас - звук <= 10L) {
                        this.засчитан.put(ктоx, звук);
                        this.слышал.put(ктоx, this.сейчас);
                        this.последнийРаз = this.сейчас;
                        this.стонГде = мx.getEyePosition();
                        this.стонВ = this.сейчас;
                     }
                  }

                  this.узнал(ктоx, знал);
                  this.замеритьХод(who, мx, ктоx);
               }

               if (who.getLastHurtByMob() instanceof net.minecraft.world.entity.Mob мx && злой(мx) && who.tickCount - who.getLastHurtByMobTimestamp() <= 10) {
                  boolean зналx = this.знаетСразу(мx.getUUID());
                  this.видел.put(мx.getUUID(), this.сейчас);
                  this.последнийРаз = this.сейчас;
                  this.узнал(мx.getUUID(), зналx);
                  if (!this.злые.contains(мx)) {
                     this.злые.add(мx);
                  }
               }

               this.забыть();
               this.выбратьКогоСтеречь(who);
            } else {
               this.стережёт = null;
               this.невидноС = -1L;
            }
         }
      }
   }

   private void узнал(UUID кто, boolean знал) {
      if (!знал && this.знаетСразу(кто)) {
         this.впервые.put(кто, this.сейчас - 2L);
      }
   }

   private void забыть() {
      this.видел.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.слышал.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.засчитан.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.заметил.keySet().removeIf(кто -> !this.видел.containsKey(кто));
      this.оглядывался.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.сторонился.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.предупредил.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.увиделСзади.keySet().removeIf(кто -> !this.видел.containsKey(кто));
      this.обернулсяЗаТебя.values().removeIf(когда -> this.сейчас - когда > 200L);
      this.тыБил.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.заТебя.values().removeIf(когда -> this.сейчас - когда > 600L);
      this.испугалсяЗаТебя.removeIf(кто -> !this.заТебя.containsKey(кто));
      this.впервые.keySet().removeIf(кто -> !this.видел.containsKey(кто) && !this.слышал.containsKey(кто));
      Set<UUID> рядом = new HashSet<>();

      for (net.minecraft.world.entity.Mob м : this.злые) {
         рядом.add(м.getUUID());
      }

      this.шипитС.keySet().retainAll(рядом);
      this.нацелилсяС.keySet().retainAll(рядом);
      this.гдеБыл.keySet().retainAll(рядом);
      this.когдаБыл.keySet().retainAll(рядом);
      this.подходил.keySet().retainAll(рядом);
   }

   private void замеритьХод(BoryaEntity who, net.minecraft.world.entity.Mob м, UUID кто) {
      Long когда = this.когдаБыл.get(кто);
      if (когда == null || this.сейчас - когда >= 20L) {
         net.minecraft.world.phys.Vec3 был = this.гдеБыл.get(кто);
         if (когда != null && был != null && this.сейчас - когда <= 40L) {
            double кX = who.getX() - был.x;
            double кZ = who.getZ() - был.z;
            double длина = Math.hypot(кX, кZ);
            double шагнул = длина < 0.01 ? 0.0 : ((м.getX() - был.x) * кX + (м.getZ() - был.z) * кZ) / длина;
            if (шагнул >= 0.6) {
               this.подходил.put(кто, this.сейчас);
            } else {
               this.подходил.remove(кто);
            }
         }

         this.гдеБыл.put(кто, м.position());
         this.когдаБыл.put(кто, this.сейчас);
      }
   }

   public boolean подходит(net.minecraft.world.entity.Mob м) {
      Long когда = this.подходил.get(м.getUUID());
      return когда != null && this.сейчас - когда <= 40L;
   }

   public net.minecraft.world.entity.Mob подходит(BoryaEntity who, double радиус) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = радиус * радиус;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && this.видит(м) && this.подходит(м)) {
            double даль = м.distanceToSqr(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static boolean ближеДругой(net.minecraft.world.entity.Mob моб, net.minecraft.world.entity.LivingEntity цель, net.minecraft.world.entity.ai.targeting.TargetingConditions условия) {
      if (!(моб.level() instanceof net.minecraft.server.level.ServerLevel world)) return false;
      double x = моб.getX();
      double y = моб.getEyeY();
      double z = моб.getZ();
      net.minecraft.world.entity.LivingEntity другой;
      if (цель instanceof BoryaEntity боря) {
         if (Foe.бежитКТебе(боря)) {
            return false;
         }

         другой = world.getNearestPlayer(условия, моб, x, y, z);
      } else {
         if (!(цель instanceof net.minecraft.world.entity.player.Player)) {
            return false;
         }

         double даль = моб.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
         List<BoryaEntity> бори = моб.level()
            .getEntitiesOfClass(BoryaEntity.class, моб.getBoundingBox().inflate(даль, 4.0, даль), боряx -> Foe.прячетсяЗа(боряx) == null);
         другой = бори.isEmpty() ? null : world.getNearestEntity(бори, условия, моб, x, y, z);
      }

      return другой != null && Math.sqrt(другой.distanceToSqr(x, y, z)) < Math.sqrt(цель.distanceToSqr(x, y, z)) - 1.0;
   }

   public static boolean злой(net.minecraft.world.entity.Mob м) {
      if (м.isAlive() && !м.isRemoved()) {
         if (м.entityTags().contains("mcfriend_povtor")) {
            return false;
         } else if (Threat.угроза(м)) {
            return true;
         } else {
            return !(м instanceof net.minecraft.world.entity.monster.Enemy) ? false : !(м instanceof net.minecraft.world.entity.NeutralMob нейтральный && !нейтральный.isAngry());
         }
      } else {
         return false;
      }
   }

   static boolean невраждебенСейчас(net.minecraft.world.entity.Mob м) {
      return м instanceof net.minecraft.world.entity.monster.spider.Spider && Threat.наКого(м) == null && м.getLightLevelDependentMagicValue() >= 0.5F;
   }

   public boolean знает(net.minecraft.world.entity.Mob м) {
      return this.знаетСразу(м.getUUID()) && this.отозвался(this.впервые, м);
   }

   private boolean знаетСразу(UUID кто) {
      Long в = this.видел.get(кто);
      Long с = this.слышал.get(кто);
      return в != null && this.сейчас - в <= 200L || с != null && this.сейчас - с <= 200L;
   }

   private boolean отозвался(Map<UUID, Long> с, net.minecraft.world.entity.Mob м) {
      Long когда = с.get(м.getUUID());
      return когда == null || this.сейчас - когда >= 4L;
   }

   public boolean помнит(UUID кто) {
      return this.видел.containsKey(кто) || this.слышал.containsKey(кто);
   }

   public boolean видит(net.minecraft.world.entity.Mob м) {
      Long в = this.видел.get(м.getUUID());
      return в != null && this.сейчас - в <= 5L && this.отозвался(this.впервые, м);
   }

   public net.minecraft.world.entity.Mob нацелился(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && Threat.наКого(м) == who && this.знает(м) && this.отозвался(this.нацелилсяС, м)) {
            double даль = м.distanceToSqr(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static String группа(net.minecraft.world.entity.Mob м) {
      if (м instanceof net.minecraft.world.entity.monster.zombie.Zombie) {
         return "зомби";
      } else if (м instanceof net.minecraft.world.entity.monster.skeleton.AbstractSkeleton) {
         return "скелет";
      } else if (м instanceof net.minecraft.world.entity.monster.spider.Spider) {
         return "паук";
      } else if (м instanceof net.minecraft.world.entity.monster.Creeper) {
         return "крипер";
      } else if (м instanceof net.minecraft.world.entity.monster.Witch) {
         return "ведьма";
      } else if (м instanceof net.minecraft.world.entity.raid.Raider && !(м instanceof net.minecraft.world.entity.monster.Ravager)) {
         return "разбойник";
      } else if (м instanceof net.minecraft.world.entity.monster.cubemob.Slime) {
         return "слизень";
      } else if (м instanceof net.minecraft.world.entity.monster.Enderman) {
         return "эндермен";
      } else if (м instanceof net.minecraft.world.entity.monster.Phantom) {
         return "фантом";
      } else {
         return м instanceof net.minecraft.world.entity.monster.Enemy ? "" : "зверь";
      }
   }

   public static Set<String> про(net.minecraft.world.entity.Mob м) {
      String группа = м == null ? "" : группа(м);
      if (группа.isEmpty()) {
         return Set.of();
      } else {
         Set<String> метки = new HashSet<>();
         метки.add(группа);
         if (м instanceof net.minecraft.world.entity.monster.illager.Pillager) {
            метки.add("арбалет");
         } else if (м instanceof net.minecraft.world.entity.monster.illager.Vindicator) {
            метки.add("топор");
         } else if (м.getType() == net.minecraft.world.entity.EntityTypes.ZOMBIE || м.getType() == net.minecraft.world.entity.EntityTypes.ZOMBIE_VILLAGER) {
            метки.add("зелёный");
         } else if (м instanceof net.minecraft.world.entity.monster.zombie.Drowned) {
            метки.add("утопленник");
         } else if (м instanceof net.minecraft.world.entity.monster.illager.Evoker) {
            метки.add("вызыватель");
         }

         if (м.getMainHandItem().is(net.minecraft.world.item.Items.TRIDENT)) {
            метки.add("трезубец");
         }

         return метки;
      }
   }

   public static boolean шипит(net.minecraft.world.entity.Mob м) {
      return м instanceof net.minecraft.world.entity.monster.Creeper крипер && крипер.isAlive() && (крипер.getSwellDir() > 0 || крипер.isIgnited());
   }

   public net.minecraft.world.entity.Mob шипит(BoryaEntity who, double радиус) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = радиус * радиус;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (шипит(м) && this.знает(м) && this.отозвался(this.шипитС, м)) {
            double даль = м.distanceToSqr(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public static boolean стрелок(net.minecraft.world.entity.Mob м) {
      return !(м instanceof net.minecraft.world.entity.monster.RangedAttackMob) ? false : м instanceof net.minecraft.world.entity.monster.Witch || оружие(м.getMainHandItem().getItem()) || оружие(м.getOffhandItem().getItem());
   }

   private static boolean оружие(net.minecraft.world.item.Item что) {
      return что instanceof net.minecraft.world.item.ProjectileWeaponItem || что instanceof net.minecraft.world.item.TridentItem;
   }

   static double бьётДо(net.minecraft.world.entity.Mob м) {
      net.minecraft.world.item.Item в = м.getMainHandItem().getItem();
      if (в instanceof net.minecraft.world.item.BowItem) {
         return 15.0;
      } else {
         return в instanceof net.minecraft.world.item.CrossbowItem ? 8.0 : 10.0;
      }
   }

   public net.minecraft.world.entity.Mob стрелок(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive()
            && стрелок(м)
            && Threat.наКого(м) == who
            && this.знает(м)
            && this.отозвался(this.нацелилсяС, м)
            && м.hasLineOfSight(who)
            && !(м.distanceTo(who) > бьётДо(м))) {
            double даль = м.distanceToSqr(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public net.minecraft.world.entity.Mob ближний(BoryaEntity who, double радиус) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = радиус * радиус;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && this.видит(м)) {
            double даль = м.distanceToSqr(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   List<net.minecraft.world.entity.Mob> уНоры(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      List<net.minecraft.world.entity.Mob> кто = new ArrayList<>();

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && (Threat.наКого(м) == who || м.distanceTo(who) <= 16.0 && м.getY() >= who.getY() - 3.0 && ты.hasLineOfSight(м))) {
            кто.add(м);
         }
      }

      return кто;
   }

   public net.minecraft.world.entity.Mob новый(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && this.видит(м) && !this.заметил.containsKey(м.getUUID())) {
            double даль = м.distanceToSqr(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public boolean замечен(net.minecraft.world.entity.Mob м) {
      return this.заметил.containsKey(м.getUUID());
   }

   public void заметил(net.minecraft.world.entity.Mob м) {
      this.заметил.put(м.getUUID(), this.сейчас);

      for (net.minecraft.world.entity.Mob другой : this.злые) {
         if (this.видит(другой)) {
            this.заметил.put(другой.getUUID(), this.сейчас);
         }
      }
   }

   public net.minecraft.world.entity.Mob услышан(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         UUID кто = м.getUUID();
         Long с = this.слышал.get(кто);
         Long огл = this.оглядывался.get(кто);
         if (м.isAlive() && с != null && this.сейчас - с <= 10L && this.сейчас - с >= 2L && !this.видит(м) && (огл == null || this.сейчас - огл >= 200L)) {
            double даль = м.distanceToSqr(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public void оглянулся(net.minecraft.world.entity.Mob м) {
      this.оглядывался.put(м.getUUID(), this.сейчас);
   }

   public net.minecraft.world.entity.Mob слышуНевидного(BoryaEntity who, Predicate<net.minecraft.world.entity.Mob> годится) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         Long с = this.слышал.get(м.getUUID());
         if (м.isAlive() && с != null && this.сейчас - с <= 10L && !this.видит(м) && годится.test(м)) {
            double даль = м.distanceToSqr(who);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public net.minecraft.world.entity.Mob злойРядом(net.minecraft.world.entity.Entity who, double даль) {
      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && м.level() == who.level() && !(м.distanceTo(who) > даль)) {
            Long с = this.слышал.get(м.getUUID());
            if (this.замечен(м) || this.видит(м) || с != null && this.сейчас - с <= 200L) {
               return м;
            }
         }
      }

      return null;
   }

   public int слышноНевидных() {
      int всего = 0;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         Long с = this.слышал.get(м.getUUID());
         if (м.isAlive() && с != null && this.сейчас - с <= 200L && !this.видит(м)) {
            всего++;
         }
      }

      return всего;
   }

   public boolean сторонился(net.minecraft.world.entity.Mob м) {
      Long когда = this.сторонился.get(м.getUUID());
      return когда != null && this.сейчас - когда < 300L;
   }

   public void сторонится(net.minecraft.world.entity.Mob м) {
      this.сторонился.put(м.getUUID(), this.сейчас);
   }

   public long тихо() {
      return this.сейчас - this.последнийРаз;
   }

   public net.minecraft.world.phys.Vec3 стонПосле(long после) {
      return this.стонВ > после ? this.стонГде : null;
   }

   public long стонВ() {
      return this.стонВ;
   }

   public boolean рядом(BoryaEntity who, double радиус) {
      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && м.distanceToSqr(who) < радиус * радиус) {
            return true;
         }
      }

      return false;
   }

   public boolean убилиПоследнего() {
      return this.убит > this.последнийРаз;
   }

   public net.minecraft.world.entity.Mob вДоме(BoryaEntity who, Set<net.minecraft.core.BlockPos> места) {
      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && места.contains(м.blockPosition()) && м.hasLineOfSight(who)) {
            return м;
         }
      }

      return null;
   }

   public net.minecraft.world.entity.Mob наТебя(net.minecraft.world.entity.player.Player ты) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && Threat.наКого(м) == ты && this.знает(м)) {
            double даль = м.distanceToSqr(ты);
            if (даль < ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   public List<net.minecraft.world.entity.Mob> злые() {
      return Collections.unmodifiableList(this.злые);
   }

   private void присмотр(BoryaEntity who) {
      if (!Faint.лежит(who) && !Foe.лежит(who) && !who.погиб() && !who.isSleeping()) {
         net.minecraft.world.entity.player.Player ты = who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
         if (ты == null) {
            this.тыДрался = false;
         } else {
            int ударДавно = ты.tickCount - ты.getLastHurtMobTimestamp();
            if (ты.getLastHurtMob() instanceof net.minecraft.world.entity.Mob битый && ударДавно <= 600) {
               this.тыБил.merge(битый.getUUID(), this.сейчас - ударДавно, Math::max);
            }

            for (net.minecraft.world.entity.Mob м : this.злые) {
               if (м.isAlive() && Threat.наКого(м) == ты && this.знает(м)) {
                  UUID кто = м.getUUID();
                  if (!this.заТебя.containsKey(кто)) {
                     this.заТебя.put(кто, this.сейчас);
                  }

                  if (this.сейчас - this.заТебя.get(кто) >= 4L) {
                     if (м.distanceTo(who) < 8.0 && !(who.tasks().current() instanceof Foe) && this.испугалсяЗаТебя.add(кто)) {
                        who.eyes().выходка(5, 1.0F);
                     }

                     if (!this.предупредил.containsKey(кто)
                        && !this.тыБил.containsKey(кто)
                        && м.distanceTo(ты) <= 6.0
                        && сзади(ты, м)
                        && м.hasLineOfSight(ты)
                        && !Fight.бьёт(who, м)) {
                        this.сзадиТебя(who, м);
                     } else {
                        this.увиделСзади.remove(кто);
                     }
                  }
               }
            }

            if (ты.getLastHurtMob() instanceof net.minecraft.world.entity.Mob мx
               && злой(мx)
               && ты.tickCount - ты.getLastHurtMobTimestamp() <= 60
               && мx.distanceTo(who) <= 16.0
               && (this.видит(мx) || Sights.видитЧастьСпереди(who, ты))) {
               boolean сам = who.дерётсяСейчас()
                  || (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки") && Уверенность.осилит(who, мx);
               if (!сам) {
                  Remark.сказать(who, Lines.БОЙ_ДЕРЖИСЬ, null);
               }

               if (!this.тыДрался) {
                  McFriend.LOGGER.info("Боря: ты дерёшься рядом — {}", мx.getType().getDescription().getString());
               }

               this.тыДрался = true;
            }

            if (this.тыДрался && !this.злыеУ(ты) && !(who.tasks().current() instanceof Foe)) {
               this.тыДрался = false;
               McFriend.LOGGER.info("Боря: злые у тебя кончились — гляну на тебя");
               who.послеДраки(ты);
            }
         }
      }
   }

   private void сзадиТебя(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      UUID кто = м.getUUID();
      if (Foe.повёрнут(who, м) && Sights.видноЧасть(who, м)) {
         this.увиделСзади.putIfAbsent(кто, this.сейчас);
         if (this.сейчас - this.увиделСзади.get(кто) >= 4L && Remark.сказать(who, Lines.БОЙ_СЗАДИ, null, про(м))) {
            this.предупредил.put(кто, this.сейчас);
            this.увиделСзади.remove(кто);
         }
      } else {
         this.увиделСзади.remove(кто);
         if (who.стеречьМожно() && !who.дерётсяСейчас()) {
            Long с = this.обернулсяЗаТебя.get(кто);
            if (с == null) {
               McFriend.LOGGER.info("Боря: злой у тебя за спиной, а я его не вижу — оборачиваюсь ({})", м.getType().getDescription().getString());
               this.обернулсяЗаТебя.put(кто, this.сейчас);
               с = this.сейчас;
            }

            if (this.сейчас - с < 30L) {
               who.eyes().вздрогнуть(м.getEyePosition(), 2);
            }
         }
      }
   }

   public void забытьДраку() {
      this.тыДрался = false;
   }

   boolean злыеУ(net.minecraft.world.entity.player.Player ты) {
      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && this.знает(м)) {
            net.minecraft.world.entity.LivingEntity на = Threat.наКого(м);
            if (на == ты || на instanceof BoryaEntity || м.distanceTo(ты) <= 8.0) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean сзади(net.minecraft.world.entity.player.Player ты, net.minecraft.world.entity.Mob м) {
      net.minecraft.world.phys.Vec3 взгляд = ты.getViewVector(1.0F);
      net.minecraft.world.phys.Vec3 до = м.position().subtract(ты.position());
      double в = Math.hypot(взгляд.x, взгляд.z);
      double д = Math.hypot(до.x, до.z);
      return !(в < 1.0E-4) && !(д < 1.0E-4)
         ? (взгляд.x * до.x + взгляд.z * до.z) / (в * д) < Math.cos(Math.toRadians(100.0))
         : false;
   }

   private void стеречьГлазами(BoryaEntity who) {
      net.minecraft.world.entity.Mob кого = this.стережёт;
      boolean можно = who.стеречьМожно() && !Foe.лежит(who) && !Faint.лежит(who) && !Follow.наХоду(who);
      if (кого != null && (!кого.isAlive() || кого.isRemoved() || !можно)) {
         кого = null;
      }

      this.пауза = false;
      if (кого != null && this.спокойный(who, кого)) {
         if (this.поглядываетНа != кого) {
            this.поглядываетНа = кого;
            this.поглядываетС = this.сейчас;
         }

         this.пауза = (this.сейчас - this.поглядываетС) % 100L >= 20L;
      } else {
         this.поглядываетНа = null;
      }

      net.minecraft.world.entity.Entity глазам = this.пауза ? null : кого;
      if (this.стережёт == null && можно && this.невидноС >= 0L && this.сейчас - this.невидноС >= 40L) {
         net.minecraft.world.entity.player.Player ты = who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
         if (ты != null && Sights.видноЧасть(who, ты)) {
            глазам = ты;
         }
      }

      who.eyes().стеречь(глазам);
   }

   private boolean спокойный(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      net.minecraft.world.entity.LivingEntity на = Threat.наКого(м);
      return !(на instanceof net.minecraft.world.entity.player.Player) && !(на instanceof BoryaEntity) && !шипит(м)
         ? Foe.сидитДома(who) || !this.подходит(м) && (м.distanceTo(who) > 10.0 || this.сторонился(м))
         : false;
   }

   public net.minecraft.world.entity.Mob неспокойный(BoryaEntity who, double радиус) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = радиус * радиус;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && this.видит(м) && !this.спокойный(who, м)) {
            double даль = м.distanceToSqr(who);
            if (даль <= ближе) {
               ближе = даль;
               ближний = м;
            }
         }
      }

      return ближний;
   }

   private boolean знаетКого(BoryaEntity who) {
      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && !м.isRemoved() && м.level() == who.level() && м.distanceTo(who) <= 32.0 && this.знает(м)) {
            return true;
         }
      }

      return false;
   }

   public boolean настороже() {
      return this.стережёт != null || this.невидноС >= 0L;
   }

   public String почемуНеСтережёт(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м.isAlive() && !м.isRemoved() && м.level() == who.level() && м.distanceTo(who) < ближе) {
            ближе = м.distanceTo(who);
            ближний = м;
         }
      }

      if (ближний == null) {
         return "";
      } else if (this.пауза && this.стережёт != null) {
         return this.стережёт.getName().getString() + ": спокойный — поглядывает";
      } else {
         String кто = ближний.getName().getString() + ": ";
         String нельзя = who.почемуНеСтеречь();
         if (!нельзя.isEmpty()) {
            return кто + "нельзя — " + нельзя;
         } else if (Foe.лежит(who) || Faint.лежит(who)) {
            return кто + "нельзя — лежит";
         } else if (ближний.isInvisible()) {
            return кто + "невидимый";
         } else if (ближе > 32.0) {
            return кто + "дальше 32";
         } else if (!this.знает(ближний)) {
            return кто + "не знает — не видел и не слышал 10 с";
         } else {
            return Sights.видноЧасть(who, ближний) ? кто + "ещё не выбрал" : кто + "не видно";
         }
      }
   }

   private void выбратьКогоСтеречь(BoryaEntity who) {
      net.minecraft.world.entity.Mob лучший = this.стережёт != null && this.годенСтеречь(who, this.стережёт) ? this.стережёт : null;
      double ближе = лучший != null ? лучший.distanceTo(who) - 3.0 : 32.0;

      for (net.minecraft.world.entity.Mob м : this.злые) {
         if (м != лучший && this.годенСтеречь(who, м)) {
            double даль = м.distanceTo(who);
            if (даль < ближе) {
               ближе = даль;
               лучший = м;
            }
         }
      }

      this.стережёт = лучший;
      if (лучший != null) {
         this.невидноС = -1L;
      } else if (this.знаетКого(who)) {
         if (this.невидноС < 0L) {
            this.невидноС = this.сейчас;
         }
      } else {
         this.невидноС = -1L;
      }
   }

   private boolean годенСтеречь(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      return м.isAlive()
         && !м.isRemoved()
         && !м.isInvisible()
         && м.level() == who.level()
         && м.distanceTo(who) <= 32.0
         && this.знает(м)
         && Sights.видноЧасть(who, м);
   }

   public net.minecraft.world.entity.Mob стережёт() {
      return this.стережёт;
   }

   public void стеречь(net.minecraft.world.entity.Mob м) {
      this.стережёт = м;
   }

   public interface Голос {
      long mcfriend$звучал();
   }

   public interface Цель {
      boolean mcfriend$наИгрока();

      net.minecraft.world.entity.ai.targeting.TargetingConditions mcfriend$условия();
   }
}
